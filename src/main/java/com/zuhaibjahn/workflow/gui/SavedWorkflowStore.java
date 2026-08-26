package com.zuhaibjahn.workflow.gui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.io.WorkflowInstanceLoader;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Stores and discovers user-authored workflow files for the GUI library.
 *
 * The GUI treats saved workflows as lightweight first-class cases: the store is
 * responsible for turning an in-memory workflow into a readable `.wsp` file and
 * for recovering enough metadata to present that file back in the landing-page
 * library without involving Swing code.
 */
public final class SavedWorkflowStore {
    private final Path rootDirectory;
    private final WorkflowInstanceLoader loader = new WorkflowInstanceLoader();

    /**
     * Uses a `saved-workflows/` directory relative to the current launch path.
     */
    public SavedWorkflowStore() {
        this(Path.of(System.getProperty("user.dir"), "saved-workflows"));
    }

    /**
     * Uses an explicit root directory, which is mainly helpful for tests and
     * for keeping report/demo verification deterministic.
     */
    public SavedWorkflowStore(Path rootDirectory) {
        this.rootDirectory = rootDirectory;
    }

    /**
     * Returns the directory where saved workflow files live.
     */
    public Path getRootDirectory() {
        return rootDirectory;
    }

    /**
     * Lists saved workflows in reverse modification order so the most recently
     * edited items surface first in the GUI library.
     */
    public List<SavedWorkflowSummary> listSavedWorkflows() throws IOException {
        if (!Files.isDirectory(rootDirectory)) {
            return new ArrayList<SavedWorkflowSummary>();
        }

        List<SavedWorkflowSummary> summaries = new ArrayList<SavedWorkflowSummary>();
        try (Stream<Path> paths = Files.list(rootDirectory)) {
            paths.filter(path -> path.getFileName().toString().toLowerCase(Locale.UK).endsWith(".wsp"))
                    .sorted(Comparator.comparing(this::lastModified).reversed())
                    .forEach(path -> summaries.add(readSummary(path)));
        }
        return summaries;
    }

    /**
     * Loads one previously saved workflow instance from disk.
     */
    public WorkflowInstance load(Path path) throws IOException {
        return loader.load(path);
    }

    /**
     * Saves a workflow instance using a stable slug, adding a numeric suffix if
     * the same human-facing title has already been used before.
     */
    public Path save(String title, String description, WorkflowInstance instance) throws IOException {
        Files.createDirectories(rootDirectory);
        String slug = slugify(title.isBlank() ? "workflow" : title);
        Path path = rootDirectory.resolve(slug + ".wsp");
        int index = 2;
        while (Files.exists(path)) {
            // Preserve existing saved cases by allocating the next available suffix
            // instead of overwriting a previously exported workflow.
            path = rootDirectory.resolve(slug + "-" + index + ".wsp");
            index++;
        }

        Files.writeString(path, buildFileText(title, description, instance), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        return path;
    }

    private SavedWorkflowSummary readSummary(Path path) {
        String title = stripExtension(path.getFileName().toString());
        String description = "User-authored workflow saved in the local library.";
        try {
            // Read only the initial metadata comments so the GUI library can show
            // a friendly title/description without loading the whole instance.
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (String raw : lines) {
                String line = raw.trim();
                if (!line.startsWith("#")) {
                    break;
                }
                String lower = line.toLowerCase(Locale.UK);
                if (lower.startsWith("# title:")) {
                    title = line.substring(8).trim();
                } else if (lower.startsWith("# description:")) {
                    description = line.substring(14).trim();
                }
            }
        } catch (IOException ignored) {
            // Fall back to filename-based metadata if the summary cannot be read.
        }
        return new SavedWorkflowSummary(title, description, path, lastModified(path).toInstant());
    }

    private FileTime lastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path);
        } catch (IOException e) {
            return FileTime.from(Instant.EPOCH);
        }
    }

    private String buildFileText(String title, String description, WorkflowInstance instance) {
        Workflow workflow = instance.getWorkflow();
        StringBuilder builder = new StringBuilder();
        builder.append("# title: ").append(title).append(System.lineSeparator());
        builder.append("# description: ").append(description).append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("steps: ").append(joinSteps(workflow.getSteps())).append(System.lineSeparator());
        builder.append("users: ").append(joinUsers(workflow)).append(System.lineSeparator());
        for (Step step : workflow.getSteps()) {
            builder.append("auth: ").append(step.getId()).append("=")
                    .append(joinAuthorisedUsers(workflow, step)).append(System.lineSeparator());
        }
        for (Constraint constraint : instance.getConstraints()) {
            if (constraint instanceof SeparationOfDuty) {
                SeparationOfDuty sod = (SeparationOfDuty) constraint;
                builder.append("sod: ").append(sod.getFirstStep().getId()).append(",")
                        .append(sod.getSecondStep().getId()).append(System.lineSeparator());
            } else if (constraint instanceof BindingOfDuty) {
                BindingOfDuty bod = (BindingOfDuty) constraint;
                builder.append("bod: ").append(bod.getFirstStep().getId()).append(",")
                        .append(bod.getSecondStep().getId()).append(System.lineSeparator());
            }
        }
        return builder.toString();
    }

    private String joinSteps(List<Step> steps) {
        List<String> ids = new ArrayList<String>();
        for (Step step : steps) {
            ids.add(step.getId());
        }
        return String.join(",", ids);
    }

    private String joinUsers(Workflow workflow) {
        List<String> ids = new ArrayList<String>();
        workflow.getUsers().stream().map(User::getId).sorted().forEach(ids::add);
        return String.join(",", ids);
    }

    private String joinAuthorisedUsers(Workflow workflow, Step step) {
        List<String> ids = new ArrayList<String>();
        workflow.getAuthorisedUsers(step).stream().map(User::getId).sorted().forEach(ids::add);
        return String.join(",", ids);
    }

    private String slugify(String text) {
        return text.toLowerCase(Locale.UK).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    private String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(0, dot) : name;
    }
}
