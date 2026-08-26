package com.zuhaibjahn.workflow.experiments;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

/**
 * Tests for the named experiment presets used by the harness.
 */
public class ExperimentPresetsTest {

    @Test
    public void knownPresetsExposeExpectedCaseCounts() {
        ExperimentPresets presets = new ExperimentPresets();

        Assert.assertEquals(3, presets.getPreset("small").size());
        Assert.assertEquals(6, presets.getPreset("medium").size());
        Assert.assertEquals(12, presets.getPreset("comparison").size());
    }

    @Test
    public void comparisonPresetUsesUniqueStableCaseNames() {
        List<ExperimentCase> cases = new ExperimentPresets().getPreset("comparison");
        Set<String> names = new HashSet<String>();

        for (ExperimentCase experimentCase : cases) {
            names.add(experimentCase.getName());
        }

        Assert.assertEquals(cases.size(), names.size());
        Assert.assertTrue(names.contains("compare-k4-u4-a40"));
        Assert.assertTrue(names.contains("compare-k8-u8-a70"));
    }

    @Test
    public void rejectsUnknownPresetName() {
        try {
            new ExperimentPresets().getPreset("not-a-real-preset");
            Assert.fail("Expected an IllegalArgumentException for an unknown preset.");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("Unknown preset"));
        }
    }
}
