package com.zuhaibjahn.workflow.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Represents one workflow instance.
 *
 * A workflow contains the steps that need to be completed, the users who may
 * perform them, and the authorisation relation between steps and users.
 */
public final class Workflow {
    private final List<Step> steps;
    private final Set<User> users;
    private final Map<Step, Set<User>> authorisations;

    /**
     * Creates a workflow with the given steps and users.
     *
     * Each step starts with an empty set of authorised users. Those links are
     * added later with {@link #authorise(Step, User)}.
     */
    public Workflow(List<Step> steps, Collection<User> users) {
        Objects.requireNonNull(steps, "steps");
        Objects.requireNonNull(users, "users");

        this.steps = Collections.unmodifiableList(new ArrayList<>(steps));
        this.users = Collections.unmodifiableSet(new HashSet<>(users));

        Map<Step, Set<User>> auth = new HashMap<>();
        for (Step s : steps) {
            auth.put(s, new HashSet<>());
        }
        this.authorisations = auth;
    }

    /**
     * Returns the workflow steps in their stored order.
     */
    public List<Step> getSteps() {
        return steps;
    }

    /**
     * Returns the set of users known to the workflow.
     */
    public Set<User> getUsers() {
        return users;
    }

    /**
     * Grants permission for a user to perform a step.
     */
    public void authorise(Step step, User user) {
        Objects.requireNonNull(step, "step");
        Objects.requireNonNull(user, "user");
        if (!steps.contains(step)) {
            throw new IllegalArgumentException("Unknown workflow step: " + step.getId());
        }
        if (!users.contains(user)) {
            throw new IllegalArgumentException("Unknown workflow user: " + user.getId());
        }
        authorisations.get(step).add(user);
    }

    /**
     * Returns true if the user is authorised for the step.
     */
    public boolean isAuthorised(Step step, User user) {
        Set<User> us = authorisations.get(step);
        return us != null && us.contains(user);
    }

    /**
     * Returns the users authorised for the step.
     *
     * An empty set means that no currently known user is allowed to perform the
     * step.
     */
    public Set<User> getAuthorisedUsers(Step step) {
        Set<User> us = authorisations.get(step);
        if (us == null) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(us);
    }
}
