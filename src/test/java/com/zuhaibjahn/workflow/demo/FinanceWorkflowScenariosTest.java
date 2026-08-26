package com.zuhaibjahn.workflow.demo;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.fpt.PatternBasedWspSolver;
import com.zuhaibjahn.workflow.sat.SatBasedWspSolver;
import com.zuhaibjahn.workflow.solver.BacktrackingSolver;
import com.zuhaibjahn.workflow.solver.SolverResult;
import com.zuhaibjahn.workflow.solver.SolverStatus;

/**
 * Checks that the built-in finance scenarios behave as expected.
 */
public class FinanceWorkflowScenariosTest {

    @Test
    public void curatedLibraryIncludesLargerStressTestScenarios() {
        FinanceWorkflowScenarios scenarios = new FinanceWorkflowScenarios();

        Assert.assertTrue(scenarios.defaultScenarios().size() >= 9);
        Assert.assertTrue(scenarios.monthEndCloseGovernanceScenario().getWorkflow().getSteps().size() >= 8);
        Assert.assertTrue(scenarios.crossBorderHedgeReleaseScenario().getWorkflow().getUsers().size() >= 8);
        Assert.assertTrue(scenarios.invoiceApprovalScenario().getConcept().length() > 5);
        Assert.assertTrue(scenarios.globalPayrollSegregationFailureScenario().getExpectedOutcome().contains("UNSAT"));
    }

    @Test
    public void curatedScenariosGiveConsistentResultsAcrossSolvers() {
        FinanceWorkflowScenarios scenarios = new FinanceWorkflowScenarios();

        for (WorkflowScenario scenario : scenarios.defaultScenarios()) {
            SolverResult baseline = new BacktrackingSolver().solve(
                    scenario.getWorkflow(),
                    scenario.getConstraints()
            );

            SolverResult patternBased = new PatternBasedWspSolver().solve(
                    scenario.getWorkflow(),
                    scenario.getConstraints()
            );

            Assert.assertEquals(
                    "Solvers should agree on scenario: " + scenario.getName(),
                    baseline.getStatus(),
                    patternBased.getStatus()
            );
        }
    }
    @Test
    public void curatedScenariosMatchTheirAdvertisedExpectedOutcome() {
        FinanceWorkflowScenarios scenarios = new FinanceWorkflowScenarios();

        for (WorkflowScenario scenario : scenarios.defaultScenarios()) {
            SolverResult baseline = new BacktrackingSolver().solve(
                    scenario.getWorkflow(),
                    scenario.getConstraints()
            );
            SolverResult patternBased = new PatternBasedWspSolver().solve(
                    scenario.getWorkflow(),
                    scenario.getConstraints()
            );
            SolverResult satBased = new SatBasedWspSolver().solve(
                    scenario.getWorkflow(),
                    scenario.getConstraints()
            );

            SolverStatus expected = scenario.getExpectedOutcome().contains("UNSAT")
                    ? SolverStatus.UNSAT
                    : SolverStatus.SAT;

            Assert.assertEquals("Expected outcome should match scenario: " + scenario.getName(), expected, baseline.getStatus());
            Assert.assertEquals(expected, patternBased.getStatus());
            Assert.assertEquals(expected, satBased.getStatus());
        }
    }

}
