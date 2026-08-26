package com.zuhaibjahn.workflow.io;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Bundles a workflow together with the constraints that belong to it.
 *
 * This makes it easier to pass a full WSP instance around as one object when
 * loading from files, running demos, or building experiment tooling.
 */
public final class WorkflowInstance {
    private final Workflow workflow;
    private final List<Constraint> constraints;

    /**
     * Creates a workflow instance wrapper.
     */
    public WorkflowInstance(Workflow workflow, List<Constraint> constraints) {
        this.workflow = Objects.requireNonNull(workflow, "workflow");
        this.constraints = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(constraints, "constraints")));
    }

    /**
     * Returns the workflow part of the instance.
     */
    public Workflow getWorkflow() {
        return workflow;
    }

    /**
     * Returns the constraints part of the instance.
     */
    public List<Constraint> getConstraints() {
        return constraints;
    }
}
