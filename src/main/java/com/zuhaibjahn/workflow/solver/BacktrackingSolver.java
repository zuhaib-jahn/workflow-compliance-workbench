package com.zuhaibjahn.workflow.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Baseline solver that assigns users to steps directly.
 *
 * This solver is intentionally simple. It gives the project a reliable
 * reference point that can be compared with the pattern-based solver later.
 */
public final class BacktrackingSolver implements Solver {

    /**
     * Solves the workflow by trying authorised users one step at a time.
     *
     * Steps with fewer authorised users are tried first because they are often
     * the hardest choices in the search.
     */
    @Override
    public SolverResult solve(Workflow workflow, List<Constraint> constraints) {
        Objects.requireNonNull(workflow, "workflow");
        Objects.requireNonNull(constraints, "constraints");

        SolverMetrics metrics = new SolverMetrics();
        metrics.start();

        List<Step> orderedSteps = new ArrayList<>(workflow.getSteps());
        orderedSteps.sort(Comparator.comparingInt(step -> workflow.getAuthorisedUsers(step).size()));

        Assignment partial = new Assignment();
        Assignment solution = backtrack(workflow, constraints, orderedSteps, 0, partial, metrics);

        metrics.stop();
        if (solution != null) {
            return SolverResult.sat(solution, metrics);
        }
        return SolverResult.unsat(metrics);
    }

    /**
     * Recursively extends a partial assignment.
     *
     * @param workflow the workflow instance being solved
     * @param constraints the rules that must stay satisfied
     * @param steps the chosen step order for the search
     * @param index which step we are assigning now
     * @param partial the current partial assignment
     * @param metrics counters used for later evaluation
     * @return a full satisfying assignment, or {@code null} if this branch fails
     */
    private Assignment backtrack(
            Workflow workflow,
            List<Constraint> constraints,
            List<Step> steps,
            int index,
            Assignment partial,
            SolverMetrics metrics
    ) {
        metrics.incNodes();

        if (index >= steps.size()) {
            return partial.copy();
        }

        Step step = steps.get(index);

        for (User user : workflow.getAuthorisedUsers(step)) {
            partial.assign(step, user);

            // Check the constraints straight away so bad branches are cut off
            // early instead of being explored all the way down.
            if (allConstraintsSatisfied(workflow, constraints, partial)) {
                Assignment result = backtrack(workflow, constraints, steps, index + 1, partial, metrics);
                if (result != null) {
                    return result;
                }
            }

            // Undo the choice before trying the next user.
            partial.unassign(step);
            metrics.incBacktracks();
        }

        return null;
    }

    /**
     * Returns true only when every constraint accepts the current assignment.
     */
    private boolean allConstraintsSatisfied(
            Workflow workflow,
            List<Constraint> constraints,
            Assignment assignment
    ) {
        for (Constraint constraint : constraints) {
            if (!constraint.isSatisfied(workflow, assignment)) {
                return false;
            }
        }
        return true;
    }
}
