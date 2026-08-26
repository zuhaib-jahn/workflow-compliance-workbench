package com.zuhaibjahn.workflow.gui;

import java.util.Objects;

/**
 * GUI-facing detail for one workflow control rule.
 */
public final class WorkflowConstraintDetail {
    private final String kind;
    private final String title;
    private final String description;
    private final String firstStepId;
    private final String secondStepId;

    public WorkflowConstraintDetail(String kind, String title, String description, String firstStepId, String secondStepId) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.title = Objects.requireNonNull(title, "title");
        this.description = Objects.requireNonNull(description, "description");
        this.firstStepId = Objects.requireNonNull(firstStepId, "firstStepId");
        this.secondStepId = Objects.requireNonNull(secondStepId, "secondStepId");
    }

    public String getKind() {
        return kind;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getFirstStepId() {
        return firstStepId;
    }

    public String getSecondStepId() {
        return secondStepId;
    }
}
