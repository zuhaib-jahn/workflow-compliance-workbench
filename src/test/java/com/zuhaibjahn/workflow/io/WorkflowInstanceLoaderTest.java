package com.zuhaibjahn.workflow.io;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.fpt.PatternBasedWspSolver;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.solver.BacktrackingSolver;
import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Tests for the text-file workflow instance loader.
 */
public class WorkflowInstanceLoaderTest {

    @Test
    public void loadsInvoiceApprovalFileAndMatchesExpectedContent() throws IOException {
        WorkflowInstanceLoader loader = new WorkflowInstanceLoader();
        WorkflowInstance instance = loader.load(Paths.get("instances", "invoice-approval.wsp"));

        Assert.assertEquals(3, instance.getWorkflow().getSteps().size());
        Assert.assertEquals(2, instance.getWorkflow().getUsers().size());
        Assert.assertEquals(1, instance.getConstraints().size());
        Assert.assertTrue(instance.getConstraints().get(0) instanceof SeparationOfDuty);

        Step enter = findStep(instance, "EnterInvoice");
        User alice = findUser(instance, "Alice");
        User bob = findUser(instance, "Bob");

        Assert.assertTrue(instance.getWorkflow().isAuthorised(enter, alice));
        Assert.assertTrue(instance.getWorkflow().isAuthorised(enter, bob));
    }

    @Test
    public void parsesInlineTextIntoWorkflowAndConstraints() {
        WorkflowInstanceLoader loader = new WorkflowInstanceLoader();
        WorkflowInstance instance = loader.parse(Arrays.asList(
                "steps: ApprovePayment, ReleaseFunds, AuditRecord",
                "users: Alice, Bob",
                "auth: ApprovePayment=Bob",
                "auth: ReleaseFunds=Alice, Bob",
                "auth: AuditRecord=Alice, Bob",
                "bod: ApprovePayment, ReleaseFunds"
        ));

        Assert.assertEquals(3, instance.getWorkflow().getSteps().size());
        Assert.assertEquals(2, instance.getWorkflow().getUsers().size());
        Assert.assertEquals(1, instance.getConstraints().size());
        Assert.assertTrue(instance.getConstraints().get(0) instanceof BindingOfDuty);
    }

    @Test
    public void loadedInstancesGiveConsistentResultsAcrossSolvers() throws IOException {
        WorkflowInstanceLoader loader = new WorkflowInstanceLoader();

        for (String fileName : Arrays.asList(
                "invoice-approval.wsp",
                "payment-release-bod.wsp",
                "single-approver-bottleneck.wsp"
        )) {
            WorkflowInstance instance = loader.load(Paths.get("instances", fileName));
            SolverResult baseline = new BacktrackingSolver().solve(instance.getWorkflow(), instance.getConstraints());
            SolverResult patternBased = new PatternBasedWspSolver().solve(instance.getWorkflow(), instance.getConstraints());

            Assert.assertEquals("Solvers should agree for file: " + fileName,
                    baseline.getStatus(), patternBased.getStatus());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnknownLineType() {
        WorkflowInstanceLoader loader = new WorkflowInstanceLoader();
        loader.parse(Arrays.asList(
                "steps: s1",
                "users: u1",
                "mystery: something"
        ));
    }

    private Step findStep(WorkflowInstance instance, String id) {
        for (Step step : instance.getWorkflow().getSteps()) {
            if (step.getId().equals(id)) {
                return step;
            }
        }
        throw new AssertionError("Missing step: " + id);
    }

    private User findUser(WorkflowInstance instance, String name) {
        for (User user : instance.getWorkflow().getUsers()) {
            if (user.getId().equals(name)) {
                return user;
            }
        }
        throw new AssertionError("Missing user: " + name);
    }
}
