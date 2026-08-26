package com.zuhaibjahn.workflow.constraints;

import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * A rule that must hold for a workflow assignment.
 *
 * Constraints are checked on both partial assignments and complete assignments.
 * This lets solvers stop early when a branch has already become impossible.
 */
public interface Constraint {
    /**
     * Returns true if the current assignment does not break the constraint.
     */
    boolean isSatisfied(Workflow workflow, Assignment assignment);

    /**
     * Returns a short readable name for debugging or display.
     */
    String getName();
}
