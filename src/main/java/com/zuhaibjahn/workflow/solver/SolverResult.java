package com.zuhaibjahn.workflow.solver;

import java.util.Optional;

import com.zuhaibjahn.workflow.model.Assignment;

/**
 * Wraps the outcome of a solver run.
 *
 * A result contains the SAT/UNSAT status, an assignment when one exists, and
 * the metrics collected during the run.
 */
public final class SolverResult {
    private final SolverStatus status;
    private final Assignment assignment;
    private final SolverMetrics metrics;

    private SolverResult(SolverStatus status, Assignment assignment, SolverMetrics metrics) {
        this.status = status;
        this.assignment = assignment;
        this.metrics = metrics;
    }

    /**
     * Creates a SAT result.
     */
    public static SolverResult sat(Assignment assignment, SolverMetrics metrics) {
        return new SolverResult(SolverStatus.SAT, assignment, metrics);
    }

    /**
     * Creates an UNSAT result.
     */
    public static SolverResult unsat(SolverMetrics metrics) {
        return new SolverResult(SolverStatus.UNSAT, null, metrics);
    }

    /**
     * Returns the final solver status.
     */
    public SolverStatus getStatus() {
        return status;
    }

    /**
     * Returns the assignment if a solution was found.
     */
    public Optional<Assignment> getAssignment() {
        return Optional.ofNullable(assignment);
    }

    /**
     * Returns the collected solver metrics.
     */
    public SolverMetrics getMetrics() {
        return metrics;
    }
}
