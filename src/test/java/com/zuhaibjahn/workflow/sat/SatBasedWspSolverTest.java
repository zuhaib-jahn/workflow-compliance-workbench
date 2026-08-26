package com.zuhaibjahn.workflow.sat;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.demo.FinanceWorkflowScenarios;
import com.zuhaibjahn.workflow.demo.WorkflowScenario;
import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.io.WorkflowInstanceLoader;
import com.zuhaibjahn.workflow.solver.BacktrackingSolver;
import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Checks that the SAT baseline agrees with the existing baseline solver.
 */
public class SatBasedWspSolverTest {

    @Test
    public void matchesBacktrackingOnBuiltInFinanceScenarios() {
        FinanceWorkflowScenarios scenarios = new FinanceWorkflowScenarios();
        SatBasedWspSolver satSolver = new SatBasedWspSolver();
        BacktrackingSolver baseline = new BacktrackingSolver();

        for (WorkflowScenario scenario : scenarios.defaultScenarios()) {
            SolverResult baselineResult = baseline.solve(scenario.getWorkflow(), scenario.getConstraints());
            SolverResult satResult = satSolver.solve(scenario.getWorkflow(), scenario.getConstraints());

            Assert.assertEquals("SAT baseline should match built-in scenario: " + scenario.getName(),
                    baselineResult.getStatus(), satResult.getStatus());
        }
    }

    @Test
    public void matchesBacktrackingOnInstanceFiles() throws IOException {
        WorkflowInstanceLoader loader = new WorkflowInstanceLoader();
        SatBasedWspSolver satSolver = new SatBasedWspSolver();
        BacktrackingSolver baseline = new BacktrackingSolver();

        for (String fileName : Arrays.asList(
                "invoice-approval.wsp",
                "payment-release-bod.wsp",
                "single-approver-bottleneck.wsp"
        )) {
            WorkflowInstance instance = loader.load(Paths.get("instances", fileName));
            SolverResult baselineResult = baseline.solve(instance.getWorkflow(), instance.getConstraints());
            SolverResult satResult = satSolver.solve(instance.getWorkflow(), instance.getConstraints());

            Assert.assertEquals("SAT baseline should match file: " + fileName,
                    baselineResult.getStatus(), satResult.getStatus());
        }
    }
}
