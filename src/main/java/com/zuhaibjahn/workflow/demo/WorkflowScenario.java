package com.zuhaibjahn.workflow.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Small container for one built-in demo scenario.
 *
 * A scenario has a name, a short explanation, a workflow, the constraints that
 * should be checked against that workflow, and a small amount of teaching and
 * catalogue metadata for the GUI.
 */
public final class WorkflowScenario {
    private final String name;
    private final String description;
    private final String concept;
    private final String expectedOutcome;
    private final String teachingNote;
    private final String domain;
    private final String group;
    private final String sizeLabel;
    private final List<String> tags;
    private final Workflow workflow;
    private final List<Constraint> constraints;

    /**
     * Creates a new demo scenario.
     */
    public WorkflowScenario(String name, String description, Workflow workflow, List<Constraint> constraints) {
        this(
                name,
                description,
                "General workflow case",
                "Derived from current constraints and authorisations",
                "Use the workflow, solver, and analysis pages to understand why this case is SAT or UNSAT.",
                "Finance",
                "General Cases",
                deriveSizeLabel(workflow),
                Collections.singletonList("Workflow"),
                workflow,
                constraints
        );
    }

    /**
     * Creates a new demo scenario with educational metadata.
     */
    public WorkflowScenario(
            String name,
            String description,
            String concept,
            String expectedOutcome,
            String teachingNote,
            Workflow workflow,
            List<Constraint> constraints
    ) {
        this(
                name,
                description,
                concept,
                expectedOutcome,
                teachingNote,
                "Finance",
                "General Cases",
                deriveSizeLabel(workflow),
                Collections.singletonList("Workflow"),
                workflow,
                constraints
        );
    }

    /**
     * Creates a new demo scenario with catalogue metadata used by the GUI.
     */
    public WorkflowScenario(
            String name,
            String description,
            String concept,
            String expectedOutcome,
            String teachingNote,
            String domain,
            String group,
            String sizeLabel,
            List<String> tags,
            Workflow workflow,
            List<Constraint> constraints
    ) {
        this.name = Objects.requireNonNull(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.concept = Objects.requireNonNull(concept, "concept");
        this.expectedOutcome = Objects.requireNonNull(expectedOutcome, "expectedOutcome");
        this.teachingNote = Objects.requireNonNull(teachingNote, "teachingNote");
        this.domain = Objects.requireNonNull(domain, "domain");
        this.group = Objects.requireNonNull(group, "group");
        this.sizeLabel = Objects.requireNonNull(sizeLabel, "sizeLabel");
        this.tags = Collections.unmodifiableList(new ArrayList<String>(Objects.requireNonNull(tags, "tags")));
        this.workflow = Objects.requireNonNull(workflow, "workflow");
        this.constraints = Collections.unmodifiableList(new ArrayList<Constraint>(Objects.requireNonNull(constraints, "constraints")));
    }

    private static String deriveSizeLabel(Workflow workflow) {
        int steps = workflow.getSteps().size();
        if (steps >= 7) {
            return "Large";
        }
        if (steps >= 4) {
            return "Medium";
        }
        return "Small";
    }

    /**
     * Returns the scenario name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a short explanation of what the scenario represents.
     */
    public String getDescription() {
        return description;
    }

    public String getConcept() {
        return concept;
    }

    public String getExpectedOutcome() {
        return expectedOutcome;
    }

    public String getTeachingNote() {
        return teachingNote;
    }

    public String getDomain() {
        return domain;
    }

    public String getGroup() {
        return group;
    }

    public String getSizeLabel() {
        return sizeLabel;
    }

    public List<String> getTags() {
        return tags;
    }

    /**
     * Returns the workflow used in the scenario.
     */
    public Workflow getWorkflow() {
        return workflow;
    }

    /**
     * Returns the constraints used in the scenario.
     */
    public List<Constraint> getConstraints() {
        return constraints;
    }

    @Override
    public String toString() {
        return name;
    }
}
