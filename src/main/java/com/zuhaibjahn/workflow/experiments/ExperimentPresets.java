package com.zuhaibjahn.workflow.experiments;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides named experiment presets for the harness.
 *
 * The presets deliberately cover three different report needs:
 * - `small` for quick sanity checks
 * - `medium` for a more balanced SAT/UNSAT evaluation set
 * - `comparison` for a broader grid used in the final solver discussion
 */
public final class ExperimentPresets {

    /**
     * Returns the cases for a named preset.
     */
    public List<ExperimentCase> getPreset(String presetName) {
        if ("small".equalsIgnoreCase(presetName)) {
            return smallPreset();
        }
        if ("medium".equalsIgnoreCase(presetName)) {
            return mediumPreset();
        }
        if ("comparison".equalsIgnoreCase(presetName)) {
            return comparisonPreset();
        }
        throw new IllegalArgumentException("Unknown preset: " + presetName);
    }

    /*
     * Preset families
     * ---------------
     * Each preset is curated rather than random at call time so the report can
     * cite stable case names and regenerate the same CSVs when needed.
     */

    private List<ExperimentCase> smallPreset() {
        List<ExperimentCase> cases = new ArrayList<ExperimentCase>();
        cases.add(new ExperimentCase("small-1", 11L, 4, 3, 0.60, 0.20));
        cases.add(new ExperimentCase("small-2", 12L, 5, 4, 0.50, 0.30));
        cases.add(new ExperimentCase("small-3", 13L, 6, 4, 0.70, 0.20));
        return cases;
    }

    private List<ExperimentCase> mediumPreset() {
        List<ExperimentCase> cases = new ArrayList<ExperimentCase>();
        cases.add(new ExperimentCase("medium-1", 21L, 6, 4, 0.50, 0.30));
        cases.add(new ExperimentCase("medium-2", 22L, 6, 5, 0.60, 0.40));
        cases.add(new ExperimentCase("medium-3", 23L, 7, 5, 0.50, 0.30));
        cases.add(new ExperimentCase("medium-4", 24L, 7, 6, 0.70, 0.40));
        cases.add(new ExperimentCase("medium-5", 25L, 8, 5, 0.60, 0.30));
        cases.add(new ExperimentCase("medium-6", 26L, 8, 6, 0.70, 0.40));
        return cases;
    }

    private List<ExperimentCase> comparisonPreset() {
        List<ExperimentCase> cases = new ArrayList<ExperimentCase>();
        long seed = 100L;

        for (int stepCount : new int[] { 4, 6, 8 }) {
            for (int userCount : new int[] { 4, 8 }) {
                for (double authDensity : new double[] { 0.40, 0.70 }) {
                    cases.add(new ExperimentCase(
                            "compare-k" + stepCount + "-u" + userCount + "-a" + (int) (authDensity * 100),
                            seed++,
                            stepCount,
                            userCount,
                            authDensity,
                            0.30
                    ));
                }
            }
        }

        return cases;
    }
}
