package com.zuhaibjahn.workflow.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Loads a workflow instance from a simple text file format.
 *
 * Supported lines are:
 * - steps: step1,step2,...
 * - users: user1,user2,...
 * - auth: Step=User1,User2
 * - sod: Step1,Step2
 * - bod: Step1,Step2
 *
 * Blank lines and lines starting with # are ignored.
 */
public final class WorkflowInstanceLoader {

    /**
     * Loads and parses a workflow instance file from disk.
     */
    public WorkflowInstance load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        return parse(lines);
    }

    /**
     * Parses a workflow instance from already loaded text lines.
     */
    public WorkflowInstance parse(List<String> lines) {
        Map<String, Step> steps = new LinkedHashMap<>();
        Map<String, User> users = new LinkedHashMap<>();
        List<Constraint> constraints = new ArrayList<>();
        List<String> authLines = new ArrayList<>();

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            if (line.startsWith("steps:")) {
                readSteps(line.substring("steps:".length()), steps);
            } else if (line.startsWith("users:")) {
                readUsers(line.substring("users:".length()), users);
            } else if (line.startsWith("auth:")) {
                authLines.add(line.substring("auth:".length()).trim());
            } else if (line.startsWith("sod:")) {
                constraints.add(parseSeparationOfDuty(line.substring("sod:".length()), steps));
            } else if (line.startsWith("bod:")) {
                constraints.add(parseBindingOfDuty(line.substring("bod:".length()), steps));
            } else {
                throw new IllegalArgumentException("Unknown line type: " + line);
            }
        }

        if (steps.isEmpty()) {
            throw new IllegalArgumentException("Instance must define at least one step");
        }
        if (users.isEmpty()) {
            throw new IllegalArgumentException("Instance must define at least one user");
        }

        Workflow workflow = new Workflow(new ArrayList<>(steps.values()), new ArrayList<>(users.values()));
        applyAuthorisations(workflow, authLines, steps, users);
        return new WorkflowInstance(workflow, constraints);
    }

    /**
     * Reads the step declaration line.
     */
    private void readSteps(String text, Map<String, Step> steps) {
        for (String name : splitCsv(text)) {
            if (steps.containsKey(name)) {
                throw new IllegalArgumentException("Duplicate step: " + name);
            }
            steps.put(name, new Step(name));
        }
    }

    /**
     * Reads the user declaration line.
     */
    private void readUsers(String text, Map<String, User> users) {
        for (String name : splitCsv(text)) {
            if (users.containsKey(name)) {
                throw new IllegalArgumentException("Duplicate user: " + name);
            }
            users.put(name, new User(name));
        }
    }

    /**
     * Applies all authorisation lines after the steps and users have been built.
     */
    private void applyAuthorisations(
            Workflow workflow,
            List<String> authLines,
            Map<String, Step> steps,
            Map<String, User> users
    ) {
        for (String authLine : authLines) {
            String[] parts = authLine.split("=", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid auth line: " + authLine);
            }

            String stepName = parts[0].trim();
            Step step = steps.get(stepName);
            if (step == null) {
                throw new IllegalArgumentException("Unknown step in auth line: " + stepName);
            }

            for (String userName : splitCsv(parts[1])) {
                User user = users.get(userName);
                if (user == null) {
                    throw new IllegalArgumentException("Unknown user in auth line: " + userName);
                }
                workflow.authorise(step, user);
            }
        }
    }

    /**
     * Parses one separation-of-duty rule.
     */
    private Constraint parseSeparationOfDuty(String text, Map<String, Step> steps) {
        List<String> names = splitCsv(text);
        if (names.size() != 2) {
            throw new IllegalArgumentException("SoD line must mention exactly two steps: " + text);
        }
        return new SeparationOfDuty(getStep(steps, names.get(0)), getStep(steps, names.get(1)));
    }

    /**
     * Parses one binding-of-duty rule.
     */
    private Constraint parseBindingOfDuty(String text, Map<String, Step> steps) {
        List<String> names = splitCsv(text);
        if (names.size() != 2) {
            throw new IllegalArgumentException("BoD line must mention exactly two steps: " + text);
        }
        return new BindingOfDuty(getStep(steps, names.get(0)), getStep(steps, names.get(1)));
    }

    /**
     * Looks up a step by name and raises a clear error if it is missing.
     */
    private Step getStep(Map<String, Step> steps, String name) {
        Step step = steps.get(name);
        if (step == null) {
            throw new IllegalArgumentException("Unknown step: " + name);
        }
        return step;
    }

    /**
     * Splits a comma-separated list while trimming spaces and removing blanks.
     */
    private List<String> splitCsv(String text) {
        String[] rawParts = text.split(",");
        Set<String> values = new LinkedHashSet<>();
        for (String rawPart : rawParts) {
            String value = rawPart.trim();
            if (!value.isEmpty()) {
                values.add(value);
            }
        }
        return new ArrayList<>(values);
    }
}
