package com.zuhaibjahn.workflow.fpt;

import java.util.List;
import java.util.Objects;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;

/**
 * Checks whether a pattern matches the current user-independent constraints.
 *
 * This class only looks at the structure of the pattern. It does not look at
 * actual user identities.
 */
public final class PatternValidator {

    /**
     * Returns true if the pattern is still compatible with the constraints.
     *
     * Partial patterns are allowed during search. If one of the steps in a
     * constraint has not been placed yet, the method treats that constraint as
     * undecided rather than broken.
     */
    public boolean isValid(Pattern pattern, List<Constraint> constraints) {
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(constraints, "constraints");

        for (Constraint constraint : constraints) {
            if (constraint instanceof SeparationOfDuty) {
                SeparationOfDuty sod = (SeparationOfDuty) constraint;
                if (!pattern.containsStep(sod.getFirstStep()) || !pattern.containsStep(sod.getSecondStep())) {
                    continue;
                }
                if (pattern.inSameBlock(sod.getFirstStep(), sod.getSecondStep())) {
                    return false;
                }
            } else if (constraint instanceof BindingOfDuty) {
                BindingOfDuty bod = (BindingOfDuty) constraint;
                if (!pattern.containsStep(bod.getFirstStep()) || !pattern.containsStep(bod.getSecondStep())) {
                    continue;
                }
                if (!pattern.inSameBlock(bod.getFirstStep(), bod.getSecondStep())) {
                    return false;
                }
            }
        }

        return true;
    }
}
