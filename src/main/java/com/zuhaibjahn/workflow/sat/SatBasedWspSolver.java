package com.zuhaibjahn.workflow.sat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.sat4j.core.VecInt;
import org.sat4j.minisat.SolverFactory;
import org.sat4j.specs.ContradictionException;
import org.sat4j.specs.ISolver;
import org.sat4j.specs.TimeoutException;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;
import com.zuhaibjahn.workflow.solver.Solver;
import com.zuhaibjahn.workflow.solver.SolverMetrics;
import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Solves WSP instances by encoding them as a SAT problem.
 *
 * Each SAT variable means "user u performs step s". The solver then adds
 * clauses for authorisations, exactly-one assignment, and the supported duty
 * constraints.
 */
public final class SatBasedWspSolver implements Solver {

    @Override
    public SolverResult solve(Workflow workflow, List<Constraint> constraints) {
        Objects.requireNonNull(workflow, "workflow");
        Objects.requireNonNull(constraints, "constraints");

        SolverMetrics metrics = new SolverMetrics();
        metrics.start();

        try {
            SatEncoding encoding = buildEncoding(workflow, constraints);
            ISolver solver = SolverFactory.newDefault();
            solver.newVar(encoding.getMaxVariable());
            solver.setExpectedNumberOfClauses(encoding.getClauses().size());

            for (int[] clause : encoding.getClauses()) {
                solver.addClause(new VecInt(clause));
            }

            boolean satisfiable = solver.isSatisfiable();
            metrics.stop();
            if (!satisfiable) {
                return SolverResult.unsat(metrics);
            }

            Assignment assignment = decodeAssignment(workflow, encoding, solver);
            return SolverResult.sat(assignment, metrics);
        } catch (ContradictionException e) {
            metrics.stop();
            return SolverResult.unsat(metrics);
        } catch (TimeoutException e) {
            metrics.stop();
            throw new IllegalStateException("SAT solver timed out unexpectedly", e);
        }
    }

    /**
     * Builds the SAT variables and clauses for one workflow instance.
     */
    private SatEncoding buildEncoding(Workflow workflow, List<Constraint> constraints) {
        SatEncoding encoding = new SatEncoding();

        createVariables(workflow, encoding);
        addExactlyOneClauses(workflow, encoding);
        addConstraintClauses(workflow, constraints, encoding);

        return encoding;
    }

    /**
     * Creates one SAT variable for each authorised step-user pair.
     */
    private void createVariables(Workflow workflow, SatEncoding encoding) {
        for (Step step : workflow.getSteps()) {
            for (User user : workflow.getAuthorisedUsers(step)) {
                encoding.createVariable(step, user);
            }
        }
    }

    /**
     * Adds clauses saying each step must be assigned to exactly one user.
     */
    private void addExactlyOneClauses(Workflow workflow, SatEncoding encoding) {
        for (Step step : workflow.getSteps()) {
            List<Integer> variables = encoding.getVariablesForStep(step);
            if (variables.isEmpty()) {
                encoding.addClause(new int[0]);
                continue;
            }

            encoding.addClause(toArray(variables));

            for (int i = 0; i < variables.size(); i++) {
                for (int j = i + 1; j < variables.size(); j++) {
                    encoding.addClause(new int[] { -variables.get(i), -variables.get(j) });
                }
            }
        }
    }

    /**
     * Adds SAT clauses for the currently supported duty constraints.
     */
    private void addConstraintClauses(Workflow workflow, List<Constraint> constraints, SatEncoding encoding) {
        for (Constraint constraint : constraints) {
            if (constraint instanceof SeparationOfDuty) {
                addSeparationClauses((SeparationOfDuty) constraint, workflow, encoding);
            } else if (constraint instanceof BindingOfDuty) {
                addBindingClauses((BindingOfDuty) constraint, workflow, encoding);
            } else {
                throw new IllegalArgumentException("SAT solver does not support constraint type: "
                        + constraint.getClass().getSimpleName());
            }
        }
    }

    /**
     * Adds clauses saying the two steps cannot use the same user.
     */
    private void addSeparationClauses(SeparationOfDuty constraint, Workflow workflow, SatEncoding encoding) {
        Step first = constraint.getFirstStep();
        Step second = constraint.getSecondStep();

        for (User user : workflow.getUsers()) {
            Integer firstVar = encoding.getVariable(first, user);
            Integer secondVar = encoding.getVariable(second, user);
            if (firstVar != null && secondVar != null) {
                encoding.addClause(new int[] { -firstVar, -secondVar });
            }
        }
    }

    /**
     * Adds clauses saying the two steps must use the same user.
     */
    private void addBindingClauses(BindingOfDuty constraint, Workflow workflow, SatEncoding encoding) {
        Step first = constraint.getFirstStep();
        Step second = constraint.getSecondStep();

        for (User firstUser : workflow.getAuthorisedUsers(first)) {
            Integer firstVar = encoding.getVariable(first, firstUser);
            for (User secondUser : workflow.getAuthorisedUsers(second)) {
                Integer secondVar = encoding.getVariable(second, secondUser);
                if (firstVar != null && secondVar != null && !firstUser.equals(secondUser)) {
                    encoding.addClause(new int[] { -firstVar, -secondVar });
                }
            }
        }
    }

    /**
     * Converts a satisfying SAT model back into a workflow assignment.
     */
    private Assignment decodeAssignment(Workflow workflow, SatEncoding encoding, ISolver solver) {
        Assignment assignment = new Assignment();

        for (Step step : workflow.getSteps()) {
            for (User user : workflow.getAuthorisedUsers(step)) {
                Integer variable = encoding.getVariable(step, user);
                if (variable != null && solver.model(variable)) {
                    assignment.assign(step, user);
                    break;
                }
            }
        }

        return assignment;
    }

    private int[] toArray(List<Integer> values) {
        int[] array = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            array[i] = values.get(i);
        }
        return array;
    }

    /**
     * Small helper that stores SAT variables and clauses while encoding.
     */
    private static final class SatEncoding {
        private final Map<Step, Map<User, Integer>> variables = new LinkedHashMap<Step, Map<User, Integer>>();
        private final List<int[]> clauses = new ArrayList<int[]>();
        private int nextVariable = 1;

        private int createVariable(Step step, User user) {
            Map<User, Integer> stepVariables = variables.get(step);
            if (stepVariables == null) {
                stepVariables = new LinkedHashMap<User, Integer>();
                variables.put(step, stepVariables);
            }

            Integer existing = stepVariables.get(user);
            if (existing != null) {
                return existing;
            }

            int variable = nextVariable++;
            stepVariables.put(user, variable);
            return variable;
        }

        private Integer getVariable(Step step, User user) {
            Map<User, Integer> stepVariables = variables.get(step);
            if (stepVariables == null) {
                return null;
            }
            return stepVariables.get(user);
        }

        private List<Integer> getVariablesForStep(Step step) {
            Map<User, Integer> stepVariables = variables.get(step);
            if (stepVariables == null) {
                return new ArrayList<Integer>();
            }
            return new ArrayList<Integer>(stepVariables.values());
        }

        private void addClause(int[] clause) {
            clauses.add(clause);
        }

        private int getMaxVariable() {
            return nextVariable - 1;
        }

        private List<int[]> getClauses() {
            return clauses;
        }
    }
}
