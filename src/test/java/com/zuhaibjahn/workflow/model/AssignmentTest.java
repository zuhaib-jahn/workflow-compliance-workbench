package com.zuhaibjahn.workflow.model;

import org.junit.Assert;
import org.junit.Test;

public class AssignmentTest {

    @Test
    public void canAssignUserToStep() {
        Step step = new Step("s1");
        User user = new User("u1");
        Assignment assignment = new Assignment();

        assignment.assign(step, user);

        Assert.assertTrue(assignment.isAssigned(step));
        Assert.assertEquals(user, assignment.getUserForStep(step));
    }

    @Test
    public void canUnassignStep() {
        Step step = new Step("s1");
        User user = new User("u1");
        Assignment assignment = new Assignment();

        assignment.assign(step, user);
        assignment.unassign(step);

        Assert.assertFalse(assignment.isAssigned(step));
        Assert.assertNull(assignment.getUserForStep(step));
        Assert.assertEquals(0, assignment.size());
    }

    @Test
    public void copyPreservesSnapshot() {
        Step first = new Step("s1");
        Step second = new Step("s2");
        User alice = new User("alice");
        User bob = new User("bob");
        Assignment assignment = new Assignment();
        assignment.assign(first, alice);

        Assignment copy = assignment.copy();
        assignment.assign(second, bob);
        assignment.unassign(first);

        Assert.assertTrue(copy.isAssigned(first));
        Assert.assertEquals(alice, copy.getUserForStep(first));
        Assert.assertFalse(copy.isAssigned(second));
        Assert.assertEquals(1, copy.size());
    }
}
