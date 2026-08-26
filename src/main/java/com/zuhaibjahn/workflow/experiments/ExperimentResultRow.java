package com.zuhaibjahn.workflow.experiments;

import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Stores one CSV row from an experiment run.
 */
public final class ExperimentResultRow {
    private final String caseName;
    private final long seed;
    private final int stepCount;
    private final int userCount;
    private final double authorisationDensity;
    private final double constraintDensity;
    private final int authorisationCount;
    private final int sodCount;
    private final int bodCount;
    private final String solverName;
    private final String status;
    private final long nodes;
    private final long backtracks;
    private final long runtimeMillis;

    /**
     * Creates one experiment output row.
     */
    public ExperimentResultRow(
            GeneratedExperimentInstance instance,
            String solverName,
            SolverResult result
    ) {
        ExperimentCase experimentCase = instance.getExperimentCase();
        this.caseName = experimentCase.getName();
        this.seed = experimentCase.getSeed();
        this.stepCount = experimentCase.getStepCount();
        this.userCount = experimentCase.getUserCount();
        this.authorisationDensity = experimentCase.getAuthorisationDensity();
        this.constraintDensity = experimentCase.getConstraintDensity();
        this.authorisationCount = instance.getAuthorisationCount();
        this.sodCount = instance.getSodCount();
        this.bodCount = instance.getBodCount();
        this.solverName = solverName;
        this.status = result.getStatus().name();
        this.nodes = result.getMetrics().getNodes();
        this.backtracks = result.getMetrics().getBacktracks();
        this.runtimeMillis = result.getMetrics().getRuntimeMillis();
    }

    /**
     * Returns the CSV header used by the experiment harness.
     */
    public static String header() {
        return String.join(",",
                "case_name",
                "seed",
                "steps",
                "users",
                "authorisation_density",
                "constraint_density",
                "authorisation_count",
                "sod_count",
                "bod_count",
                "solver",
                "status",
                "nodes",
                "backtracks",
                "runtime_ms"
        );
    }

    /**
     * Converts the row into one CSV line.
     */
    public String toCsvLine() {
        return String.join(",",
                caseName,
                String.valueOf(seed),
                String.valueOf(stepCount),
                String.valueOf(userCount),
                String.valueOf(authorisationDensity),
                String.valueOf(constraintDensity),
                String.valueOf(authorisationCount),
                String.valueOf(sodCount),
                String.valueOf(bodCount),
                solverName,
                status,
                String.valueOf(nodes),
                String.valueOf(backtracks),
                String.valueOf(runtimeMillis)
        );
    }
}
