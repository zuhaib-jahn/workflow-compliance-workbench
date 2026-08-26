package com.zuhaibjahn.workflow.experiments;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

/**
 * Smoke tests for the experiment harness command-line entry point.
 */
public class ExperimentHarnessMainTest {

    @Test
    public void writesCsvAndPrintsSummaryForExplicitOutputPath() throws Exception {
        Path output = Files.createTempFile("wsp-harness-main", ".csv");
        Files.deleteIfExists(output);

        String stdout = captureStdout(() -> ExperimentHarnessMain.main(new String[] {"small", output.toString()}));
        List<String> lines = Files.readAllLines(output, StandardCharsets.UTF_8);

        Assert.assertTrue(Files.exists(output));
        Assert.assertFalse(lines.isEmpty());
        Assert.assertEquals(ExperimentResultRow.header(), lines.get(0));
        Assert.assertEquals(1 + new ExperimentPresets().getPreset("small").size() * 3, lines.size());
        Assert.assertTrue(stdout.contains("Preset: small"));
        Assert.assertTrue(stdout.contains("Rows written: 9"));
    }

    @Test
    public void rejectsUnknownPresetName() throws Exception {
        try {
            ExperimentHarnessMain.main(new String[] {"unknown-preset"});
            Assert.fail("Expected an IllegalArgumentException for an unknown preset.");
        } catch (IllegalArgumentException expected) {
            Assert.assertTrue(expected.getMessage().contains("Unknown preset"));
        }
    }

    private static String captureStdout(IoRunnable runnable) throws Exception {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(stdout, true, StandardCharsets.UTF_8.name()));
            runnable.run();
            return stdout.toString(StandardCharsets.UTF_8.name());
        } finally {
            System.setOut(originalOut);
        }
    }

    private interface IoRunnable {
        void run() throws Exception;
    }
}
