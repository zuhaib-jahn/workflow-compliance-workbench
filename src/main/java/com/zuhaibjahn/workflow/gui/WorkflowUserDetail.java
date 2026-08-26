package com.zuhaibjahn.workflow.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * GUI-facing detail for one workflow user.
 */
public final class WorkflowUserDetail {
    private final String userId;
    private final List<String> reachableSteps;

    public WorkflowUserDetail(String userId, List<String> reachableSteps) {
        this.userId = Objects.requireNonNull(userId, "userId");
        this.reachableSteps = Collections.unmodifiableList(new ArrayList<String>(
                Objects.requireNonNull(reachableSteps, "reachableSteps")));
    }

    public String getUserId() {
        return userId;
    }

    public List<String> getReachableSteps() {
        return reachableSteps;
    }
}
