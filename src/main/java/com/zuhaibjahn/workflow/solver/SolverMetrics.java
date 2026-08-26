package com.zuhaibjahn.workflow.solver;

/**
 * Stores simple counters about a solver run.
 *
 * These metrics are useful both for debugging and for later experiments.
 */
public final class SolverMetrics {
    private long nodes;
    private long backtracks;
    private long startNanos;
    private long endNanos;

    /**
     * Records the start time of a solver run.
     */
    public void start() {
        startNanos = System.nanoTime();
    }

    /**
     * Records the end time of a solver run.
     */
    public void stop() {
        endNanos = System.nanoTime();
    }

    /**
     * Increases the count of visited search nodes.
     */
    public void incNodes() {
        nodes++;
    }

    /**
     * Increases the count of backtracking steps.
     */
    public void incBacktracks() {
        backtracks++;
    }

    /**
     * Returns how many search nodes were visited.
     */
    public long getNodes() {
        return nodes;
    }

    /**
     * Returns how many times the solver had to backtrack.
     */
    public long getBacktracks() {
        return backtracks;
    }

    /**
     * Returns the runtime in milliseconds.
     */
    public long getRuntimeMillis() {
        long end = endNanos == 0 ? System.nanoTime() : endNanos;
        return (end - startNanos) / 1_000_000L;
    }

    @Override
    public String toString() {
        return "SolverMetrics{nodes=" + nodes + ", backtracks=" + backtracks + ", runtimeMs=" + getRuntimeMillis() + "}";
    }
}
