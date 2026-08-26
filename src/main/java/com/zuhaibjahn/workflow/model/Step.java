package com.zuhaibjahn.workflow.model;

import java.util.Objects;

/**
 * One step in a workflow.
 *
 * A step is a task that needs to be completed, such as entering an invoice or
 * approving a payment.
 */
public final class Step {
    private final String id;

    /**
     * Creates a step with a readable identifier.
     */
    public Step(String id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    /**
     * Returns the step identifier.
     */
    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Step)) {
            return false;
        }
        Step step = (Step) o;
        return id.equals(step.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Step{" + id + "}";
    }
}
