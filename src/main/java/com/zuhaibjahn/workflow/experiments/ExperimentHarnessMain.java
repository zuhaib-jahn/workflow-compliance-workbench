package com.zuhaibjahn.workflow.experiments;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Command-line entry point for the experiment harness.
 *
 * This wrapper keeps the report/demo workflow simple by letting the caller pick
 * a named preset and, optionally, an output path. The defaults are intentionally
 * lightweight so the harness can be exercised from the report appendix, the demo
 * video, or quick local verification without extra setup.
 */
public final class ExperimentHarnessMain {
    public static void main(String[] args) throws IOException {
        String presetName = args.length >= 1 ? args[0] : "small";
        Path outputPath = args.length >= 2
                ? Paths.get(args[1])
                // Default to the shared results folder so the harness writes into
                // the same evidence location used by the final report.
                : Paths.get("..", "documents", "experiments", "results", presetName + ".csv");

        ExperimentPresets presets = new ExperimentPresets();
        ExperimentHarness harness = new ExperimentHarness();
        List<ExperimentCase> cases = presets.getPreset(presetName);
        List<ExperimentResultRow> rows = harness.runCases(cases);
        harness.writeCsv(outputPath, rows);

        System.out.println("Preset: " + presetName);
        System.out.println("Cases: " + cases.size());
        System.out.println("Rows written: " + rows.size());
        System.out.println("Output: " + outputPath.toAbsolutePath());
    }
}
