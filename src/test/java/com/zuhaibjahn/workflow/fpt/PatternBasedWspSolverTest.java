package com.zuhaibjahn.workflow.fpt;

import java.util.List;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.demo.FinanceWorkflowScenarios;
import com.zuhaibjahn.workflow.demo.WorkflowScenario;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;
import com.zuhaibjahn.workflow.solver.BacktrackingSolver;
import com.zuhaibjahn.workflow.solver.SolverResult;
import com.zuhaibjahn.workflow.solver.SolverStatus;

public class PatternBasedWspSolverTest {

    @Test
    public void matchesBacktrackingOnSimpleFinanceExample() {
        Step enter = new Step("EnterInvoice");
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                List.of(enter, approve, release),
                Set.of(alice, bob)
        );

        workflow.authorise(enter, alice);
        workflow.authorise(enter, bob);
        workflow.authorise(approve, bob);
        workflow.authorise(release, alice);
        workflow.authorise(release, bob);

        List<Constraint> constraints = List.of(
                new SeparationOfDuty(enter, approve)
        );

        SolverResult baseline = new BacktrackingSolver().solve(workflow, constraints);
        SolverResult fpt = new PatternBasedWspSolver().solve(workflow, constraints);

        Assert.assertEquals(SolverStatus.SAT, baseline.getStatus());
        Assert.assertEquals(baseline.getStatus(), fpt.getStatus());
        Assert.assertTrue(fpt.getAssignment().isPresent());
    }

    @Test
    public void matchesBacktrackingOnUnsatAuthorisationCase() {
        Step enter = new Step("EnterInvoice");
        Step approve = new Step("ApprovePayment");

        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                List.of(enter, approve),
                Set.of(bob)
        );

        workflow.authorise(enter, bob);
        workflow.authorise(approve, bob);

        List<Constraint> constraints = List.of(
                new SeparationOfDuty(enter, approve)
        );

        SolverResult baseline = new BacktrackingSolver().solve(workflow, constraints);
        SolverResult fpt = new PatternBasedWspSolver().solve(workflow, constraints);

        Assert.assertEquals(SolverStatus.UNSAT, baseline.getStatus());
        Assert.assertEquals(baseline.getStatus(), fpt.getStatus());
        Assert.assertTrue(fpt.getAssignment().isEmpty());
    }

    @Test
    public void matchesBacktrackingOnBoDExample() {
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                List.of(approve, release),
                Set.of(alice, bob)
        );

        workflow.authorise(approve, bob);
        workflow.authorise(release, bob);
        workflow.authorise(release, alice);

        List<Constraint> constraints = List.of(
                new BindingOfDuty(approve, release)
        );

        SolverResult baseline = new BacktrackingSolver().solve(workflow, constraints);
        SolverResult fpt = new PatternBasedWspSolver().solve(workflow, constraints);

        Assert.assertEquals(SolverStatus.SAT, baseline.getStatus());
        Assert.assertEquals(baseline.getStatus(), fpt.getStatus());
        Assert.assertTrue(fpt.getAssignment().isPresent());
        Assert.assertEquals(
                fpt.getAssignment().get().getUserForStep(approve),
                fpt.getAssignment().get().getUserForStep(release)
        );
    }

    @Test
    public void prunesPatternSearchOnLargerCuratedScenarios() {
        FinanceWorkflowScenarios scenarios = new FinanceWorkflowScenarios();
        List<WorkflowScenario> largerCases = List.of(
                scenarios.monthEndCloseGovernanceScenario(),
                scenarios.crossBorderHedgeReleaseScenario(),
                scenarios.globalPayrollSegregationFailureScenario()
        );

        for (WorkflowScenario scenario : largerCases) {
            SolverResult baseline = new BacktrackingSolver().solve(
                    scenario.getWorkflow(),
                    scenario.getConstraints()
            );
            SolverResult fpt = new PatternBasedWspSolver().solve(
                    scenario.getWorkflow(),
                    scenario.getConstraints()
            );

            Assert.assertEquals(
                    "Solvers should agree on scenario: " + scenario.getName(),
                    baseline.getStatus(),
                    fpt.getStatus()
            );
            Assert.assertTrue(
                    "Pattern search should not explode on curated larger scenario: " + scenario.getName()
                            + " | baseline nodes=" + baseline.getMetrics().getNodes()
                            + " | fpt nodes=" + fpt.getMetrics().getNodes(),
                    fpt.getMetrics().getNodes() <= baseline.getMetrics().getNodes()
            );
        }
    }
}
