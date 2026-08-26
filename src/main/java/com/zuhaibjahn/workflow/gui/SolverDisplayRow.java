package com.zuhaibjahn.workflow.gui;

import java.util.Objects;

/**
 * Stores one row of solver output for the GUI.
 */
public final class SolverDisplayRow {
    private final String solverName;
    private final String status;
    private final long nodes;
    private final long backtracks;
    private final long runtimeMillis;
    private final String assignmentText;

    /**
     * Creates one solver output row.
     */
    public SolverDisplayRow(
            String solverName,
            String status,
            long nodes,
            long backtracks,
            long runtimeMillis,
            String assignmentText
    ) {
        this.solverName = Objects.requireNonNull(solverName, "solverName");
        this.status = Objects.requireNonNull(status, "status");
        this.nodes = nodes;
        this.backtracks = backtracks;
        this.runtimeMillis = runtimeMillis;
        this.assignmentText = Objects.requireNonNull(assignmentText, "assignmentText");
    }

    public String getSolverName() {
        return solverName;
    }

    public String getStatus() {
        return status;
    }

    public long getNodes() {
        return nodes;
    }

    public long getBacktracks() {
        return backtracks;
    }

    /**
     * Returns whether this row exposes workflow-level search metrics that the
     * GUI can compare directly across solver cards and tables.
     */
    public boolean hasExplicitSearchMetrics() {
        return !isSatBasedSolver();
    }

    public String getNodesDisplay() {
        return hasExplicitSearchMetrics() ? String.valueOf(nodes) : "N/A";
    }

    public String getBacktracksDisplay() {
        return hasExplicitSearchMetrics() ? String.valueOf(backtracks) : "N/A";
    }

    public long getRuntimeMillis() {
        return runtimeMillis;
    }

    public String getAssignmentText() {
        return assignmentText;
    }

    private boolean isSatBasedSolver() {
        return "SAT-Based".equals(solverName);
    }
}
