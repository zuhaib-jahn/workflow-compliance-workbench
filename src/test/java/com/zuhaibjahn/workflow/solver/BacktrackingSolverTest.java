package com.zuhaibjahn.workflow.solver;

import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

public class BacktrackingSolverTest {

    @Test
    public void findsAssignmentForSimpleFinanceExample() {
        Step enter = new Step("EnterInvoice");
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow wf = new Workflow(
                Arrays.asList(enter, approve, release),
                Arrays.asList(alice, bob));

        wf.authorise(enter, alice);
        wf.authorise(enter, bob);
        wf.authorise(approve, bob);
        wf.authorise(release, alice);
        wf.authorise(release, bob);

        List<Constraint> constraints = Arrays.asList(
                new SeparationOfDuty(enter, approve));

        BacktrackingSolver solver = new BacktrackingSolver();
        SolverResult res = solver.solve(wf, constraints);

        Assert.assertEquals(SolverStatus.SAT, res.getStatus());
        Assert.assertTrue(res.getAssignment().isPresent());
        Assert.assertNotEquals(
                res.getAssignment().get().getUserForStep(enter),
                res.getAssignment().get().getUserForStep(approve));
    }

    @Test
    public void returnsUnsatWhenSoDImpossibleDueToAuthorisations() {
        Step enter = new Step("EnterInvoice");
        Step approve = new Step("ApprovePayment");

        User bob = new User("Bob");

        Workflow wf = new Workflow(
                Arrays.asList(enter, approve),
                Arrays.asList(bob));

        wf.authorise(enter, bob);
        wf.authorise(approve, bob);

        List<Constraint> constraints = Arrays.asList(
                new SeparationOfDuty(enter, approve));

        BacktrackingSolver solver = new BacktrackingSolver();
        SolverResult res = solver.solve(wf, constraints);

        Assert.assertEquals(SolverStatus.UNSAT, res.getStatus());
        Assert.assertFalse(res.getAssignment().isPresent());
    }

    @Test
    public void respectsBoDWhenAuthorisationsAllowOverlap() {
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow wf = new Workflow(
                Arrays.asList(approve, release),
                Arrays.asList(alice, bob));

        wf.authorise(approve, bob);
        wf.authorise(release, bob);
        wf.authorise(release, alice);

        List<Constraint> constraints = Arrays.asList(
                new BindingOfDuty(approve, release));

        BacktrackingSolver solver = new BacktrackingSolver();
        SolverResult res = solver.solve(wf, constraints);

        Assert.assertEquals(SolverStatus.SAT, res.getStatus());
        Assert.assertTrue(res.getAssignment().isPresent());
        Assert.assertEquals(
                res.getAssignment().get().getUserForStep(approve),
                res.getAssignment().get().getUserForStep(release));
    }

}
