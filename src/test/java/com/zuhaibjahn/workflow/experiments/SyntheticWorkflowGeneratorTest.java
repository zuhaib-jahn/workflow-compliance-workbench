package com.zuhaibjahn.workflow.experiments;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.model.Step;

/**
 * Tests for the synthetic workflow generator.
 */
public class SyntheticWorkflowGeneratorTest {

    @Test
    public void generatedInstanceHasRequestedSizeAndNoUnassignedStepAuthorisations() {
        ExperimentCase experimentCase = new ExperimentCase("test", 42L, 5, 4, 0.50, 0.30);
        GeneratedExperimentInstance instance = new SyntheticWorkflowGenerator().generate(experimentCase);

        Assert.assertEquals(5, instance.getWorkflowInstance().getWorkflow().getSteps().size());
        Assert.assertEquals(4, instance.getWorkflowInstance().getWorkflow().getUsers().size());

        for (Step step : instance.getWorkflowInstance().getWorkflow().getSteps()) {
            Assert.assertFalse(instance.getWorkflowInstance().getWorkflow().getAuthorisedUsers(step).isEmpty());
        }
    }
}
