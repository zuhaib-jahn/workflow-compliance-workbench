package com.zuhaibjahn.workflow.model;

import org.junit.Assert;
import org.junit.Test;

public class StepTest {

    @Test
    public void stepShouldReturnGivenId() {
        Step step = new Step("s1");
        Assert.assertEquals("s1", step.getId());
    }
}
