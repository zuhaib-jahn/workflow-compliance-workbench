package com.zuhaibjahn.workflow.gui;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Objects;

/**
 * Lightweight catalogue entry for one saved workflow in the local library.
 */
public final class SavedWorkflowSummary {
    private final String title;
    private final String description;
    private final Path path;
    private final Instant lastModified;

    public SavedWorkflowSummary(String title, String description, Path path, Instant lastModified) {
        this.title = Objects.requireNonNull(title, "title");
        this.description = Objects.requireNonNull(description, "description");
        this.path = Objects.requireNonNull(path, "path");
        this.lastModified = Objects.requireNonNull(lastModified, "lastModified");
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Path getPath() {
        return path;
    }

    public Instant getLastModified() {
        return lastModified;
    }
}
