package com.zuhaibjahn.workflow.model;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class WorkflowTest {

    @Test
    public void authorisedUserIsReturnedForStep() {
        Step step = new Step("s1");
        User user = new User("u1");

        Workflow wf = new Workflow(
                Collections.singletonList(step),
                Collections.singletonList(user)
        );

        wf.authorise(step, user);

        Assert.assertTrue(wf.getAuthorisedUsers(step).contains(user));
    }

    @Test
    public void rejectsAuthorisingUnknownStep() {
        Step knownStep = new Step("known");
        Step unknownStep = new Step("unknown");
        User user = new User("u1");

        Workflow wf = new Workflow(
                Collections.singletonList(knownStep),
                Collections.singletonList(user)
        );

        IllegalArgumentException error = Assert.assertThrows(
                IllegalArgumentException.class,
                () -> wf.authorise(unknownStep, user)
        );

        Assert.assertTrue(error.getMessage().contains("Unknown workflow step"));
    }

    @Test
    public void rejectsAuthorisingUnknownUser() {
        Step step = new Step("s1");
        User knownUser = new User("known");
        User unknownUser = new User("unknown");

        Workflow wf = new Workflow(
                Collections.singletonList(step),
                Arrays.asList(knownUser)
        );

        IllegalArgumentException error = Assert.assertThrows(
                IllegalArgumentException.class,
                () -> wf.authorise(step, unknownUser)
        );

        Assert.assertTrue(error.getMessage().contains("Unknown workflow user"));
    }
}
