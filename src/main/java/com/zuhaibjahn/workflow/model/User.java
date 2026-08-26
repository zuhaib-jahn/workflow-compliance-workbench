package com.zuhaibjahn.workflow.model;

import java.util.Objects;

/**
 * One user who may be allowed to perform workflow steps.
 */
public final class User {
    private final String id;

    /**
     * Creates a user with a readable identifier.
     */
    public User(String id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    /**
     * Returns the user identifier.
     */
    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User)) {
            return false;
        }
        User user = (User) o;
        return id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "User{" + id + "}";
    }
}
