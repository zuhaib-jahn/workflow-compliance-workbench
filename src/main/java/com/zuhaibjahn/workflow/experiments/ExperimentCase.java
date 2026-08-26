package com.zuhaibjahn.workflow.experiments;

import java.util.Objects;

/**
 * Stores the parameters for one synthetic experiment instance.
 */
public final class ExperimentCase {
    private final String name;
    private final long seed;
    private final int stepCount;
    private final int userCount;
    private final double authorisationDensity;
    private final double constraintDensity;

    /**
     * Creates one experiment case description.
     */
    public ExperimentCase(
            String name,
            long seed,
            int stepCount,
            int userCount,
            double authorisationDensity,
            double constraintDensity
    ) {
        this.name = Objects.requireNonNull(name, "name");
        this.seed = seed;
        this.stepCount = stepCount;
        this.userCount = userCount;
        this.authorisationDensity = authorisationDensity;
        this.constraintDensity = constraintDensity;
    }

    public String getName() {
        return name;
    }

    public long getSeed() {
        return seed;
    }

    public int getStepCount() {
        return stepCount;
    }

    public int getUserCount() {
        return userCount;
    }

    public double getAuthorisationDensity() {
        return authorisationDensity;
    }

    public double getConstraintDensity() {
        return constraintDensity;
    }
}
