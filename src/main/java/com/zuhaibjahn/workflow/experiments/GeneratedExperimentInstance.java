package com.zuhaibjahn.workflow.experiments;

import java.util.Objects;

import com.zuhaibjahn.workflow.io.WorkflowInstance;

/**
 * Wraps a generated workflow instance together with summary counts.
 */
public final class GeneratedExperimentInstance {
    private final ExperimentCase experimentCase;
    private final WorkflowInstance workflowInstance;
    private final int authorisationCount;
    private final int sodCount;
    private final int bodCount;

    /**
     * Creates a generated experiment wrapper.
     */
    public GeneratedExperimentInstance(
            ExperimentCase experimentCase,
            WorkflowInstance workflowInstance,
            int authorisationCount,
            int sodCount,
            int bodCount
    ) {
        this.experimentCase = Objects.requireNonNull(experimentCase, "experimentCase");
        this.workflowInstance = Objects.requireNonNull(workflowInstance, "workflowInstance");
        this.authorisationCount = authorisationCount;
        this.sodCount = sodCount;
        this.bodCount = bodCount;
    }

    public ExperimentCase getExperimentCase() {
        return experimentCase;
    }

    public WorkflowInstance getWorkflowInstance() {
        return workflowInstance;
    }

    public int getAuthorisationCount() {
        return authorisationCount;
    }

    public int getSodCount() {
        return sodCount;
    }

    public int getBodCount() {
        return bodCount;
    }

    public int getConstraintCount() {
        return sodCount + bodCount;
    }
}
