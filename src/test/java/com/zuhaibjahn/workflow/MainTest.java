package com.zuhaibjahn.workflow;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.Assert;
import org.junit.Test;

/**
 * Smoke tests for the main command-line entry point.
 */
public class MainTest {

    @Test
    public void printsSolverComparisonForWorkflowInstanceFile() throws Exception {
        CapturedIo io = capture(() -> Main.main(new String[] {"instances/payment-release-bod.wsp"}));

        Assert.assertTrue(io.stdout.contains("Scenario: payment-release-bod.wsp"));
        Assert.assertTrue(io.stdout.contains("Backtracking: SAT"));
        Assert.assertTrue(io.stdout.contains("Pattern-based: SAT"));
        Assert.assertTrue(io.stdout.contains("SAT-based: SAT"));
        Assert.assertTrue(io.stderr.isEmpty());
    }

    @Test
    public void reportsHelpfulErrorForMissingWorkflowInstanceFile() throws Exception {
        CapturedIo io = capture(() -> Main.main(new String[] {"instances/does-not-exist.wsp"}));

        Assert.assertTrue(io.stderr.contains("Could not load instance file 'instances/does-not-exist.wsp'"));
    }

    private static CapturedIo capture(IoRunnable runnable) throws Exception {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(stdout, true, StandardCharsets.UTF_8.name()));
            System.setErr(new PrintStream(stderr, true, StandardCharsets.UTF_8.name()));
            runnable.run();
            return new CapturedIo(
                    stdout.toString(StandardCharsets.UTF_8.name()),
                    stderr.toString(StandardCharsets.UTF_8.name())
            );
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }

    private interface IoRunnable {
        void run() throws Exception;
    }

    private static final class CapturedIo {
        private final String stdout;
        private final String stderr;

        private CapturedIo(String stdout, String stderr) {
            this.stdout = stdout;
            this.stderr = stderr;
        }
    }
}
