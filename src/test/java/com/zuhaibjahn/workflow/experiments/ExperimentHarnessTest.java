package com.zuhaibjahn.workflow.experiments;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

/**
 * Tests for the experiment harness.
 */
public class ExperimentHarnessTest {

    @Test
    public void smallPresetProducesThreeRowsPerCase() {
        ExperimentHarness harness = new ExperimentHarness();
        List<ExperimentCase> cases = new ExperimentPresets().getPreset("small");
        List<ExperimentResultRow> rows = harness.runCases(cases);

        Assert.assertEquals(cases.size() * 3, rows.size());
    }

    @Test
    public void harnessWritesCsvWithHeader() throws IOException {
        ExperimentHarness harness = new ExperimentHarness();
        List<ExperimentCase> cases = new ExperimentPresets().getPreset("small").subList(0, 1);
        List<ExperimentResultRow> rows = harness.runCases(cases);

        Path output = Files.createTempFile("wsp-experiment", ".csv");
        harness.writeCsv(output, rows);

        List<String> lines = Files.readAllLines(output, StandardCharsets.UTF_8);
        Assert.assertFalse(lines.isEmpty());
        Assert.assertEquals(ExperimentResultRow.header(), lines.get(0));
        Assert.assertEquals(1 + rows.size(), lines.size());
    }
}
