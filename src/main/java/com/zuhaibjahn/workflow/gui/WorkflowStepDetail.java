package com.zuhaibjahn.workflow.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Richer GUI-facing detail for one workflow step.
 */
public final class WorkflowStepDetail {
    private final String stepId;
    private final List<String> authorisedUsers;
    private final int linkedConstraintCount;

    public WorkflowStepDetail(String stepId, List<String> authorisedUsers, int linkedConstraintCount) {
        this.stepId = Objects.requireNonNull(stepId, "stepId");
        this.authorisedUsers = Collections.unmodifiableList(new ArrayList<String>(
                Objects.requireNonNull(authorisedUsers, "authorisedUsers")));
        this.linkedConstraintCount = linkedConstraintCount;
    }

    public String getStepId() {
        return stepId;
    }

    public List<String> getAuthorisedUsers() {
        return authorisedUsers;
    }

    public int getLinkedConstraintCount() {
        return linkedConstraintCount;
    }
}
