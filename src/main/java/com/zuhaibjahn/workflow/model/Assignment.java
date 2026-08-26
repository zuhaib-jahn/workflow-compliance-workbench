package com.zuhaibjahn.workflow.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Stores the current mapping from workflow steps to users.
 *
 * Solvers use this class for both partial assignments and finished solutions.
 */
public final class Assignment {
    private final Map<Step, User> mapping = new HashMap<>();

    /**
     * Records that a user has been chosen for a step.
     */
    public void assign(Step step, User user) {
        mapping.put(Objects.requireNonNull(step, "step"), Objects.requireNonNull(user, "user"));
    }

    /**
     * Removes any chosen user for the given step.
     *
     * This is used when a backtracking branch fails and needs to be undone.
     */
    public void unassign(Step step) {
        mapping.remove(step);
    }

    /**
     * Returns the user currently assigned to the step, or {@code null} if the
     * step has not been assigned yet.
     */
    public User getUserForStep(Step step) {
        return mapping.get(step);
    }

    /**
     * Returns true if the step already has a chosen user.
     */
    public boolean isAssigned(Step step) {
        return mapping.containsKey(step);
    }

    /**
     * Returns how many steps have been assigned so far.
     */
    public int size() {
        return mapping.size();
    }

    /**
     * Returns a read-only view of the full mapping.
     */
    public Map<Step, User> asMap() {
        return Collections.unmodifiableMap(mapping);
    }

    /**
     * Creates a copy of the current assignment.
     *
     * Solvers use this when they want to keep a finished solution without it
     * being changed by later backtracking.
     */
    public Assignment copy() {
        Assignment a = new Assignment();
        a.mapping.putAll(this.mapping);
        return a;
    }

    @Override
    public String toString() {
        return mapping.toString();
    }
}
