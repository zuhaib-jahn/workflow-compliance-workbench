package com.zuhaibjahn.workflow.solver;

import java.util.List;

import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Common interface for workflow solvers.
 */
public interface Solver {
    /**
     * Attempts to solve the given workflow under the given constraints.
     */
    SolverResult solve(Workflow workflow, List<Constraint> constraints);
}
