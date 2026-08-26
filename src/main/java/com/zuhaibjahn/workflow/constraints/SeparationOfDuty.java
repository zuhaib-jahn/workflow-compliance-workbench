package com.zuhaibjahn.workflow.constraints;

import java.util.Objects;

import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Separation of Duty means two steps must be done by different users.
 */
public final class SeparationOfDuty implements Constraint {
    private final Step a;
    private final Step b;

    /**
     * Creates a separation-of-duty rule for the two given steps.
     */
    public SeparationOfDuty(Step a, Step b) {
        this.a = Objects.requireNonNull(a, "a");
        this.b = Objects.requireNonNull(b, "b");
    }

    /**
     * Returns true if the current assignment still respects the rule.
     *
     * If either step is unassigned, the rule is treated as not yet broken.
     */
    @Override
    public boolean isSatisfied(Workflow workflow, Assignment assignment) {
        User ua = assignment.getUserForStep(a);
        User ub = assignment.getUserForStep(b);
        if (ua == null || ub == null) {
            return true;
        }
        return !ua.equals(ub);
    }

    @Override
    public String getName() {
        return "SoD(" + a.getId() + "," + b.getId() + ")";
    }

    /**
     * Returns the first step in the rule.
     */
    public Step getFirstStep() {
        return a;
    }

    /**
     * Returns the second step in the rule.
     */
    public Step getSecondStep() {
        return b;
    }
}
