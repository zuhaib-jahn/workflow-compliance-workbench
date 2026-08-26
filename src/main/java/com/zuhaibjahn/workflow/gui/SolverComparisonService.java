package com.zuhaibjahn.workflow.gui;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.demo.WorkflowScenario;
import com.zuhaibjahn.workflow.fpt.PatternBasedWspSolver;
import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.io.WorkflowInstanceLoader;
import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;
import com.zuhaibjahn.workflow.sat.SatBasedWspSolver;
import com.zuhaibjahn.workflow.solver.BacktrackingSolver;
import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Runs solver comparisons for the GUI without mixing the logic into Swing code.
 *
 * The service acts as the workbench's read-model builder: it runs the three
 * solver routes, derives the explanatory text used throughout the GUI, and then
 * packages everything into one immutable summary object that the Swing layer can
 * project into different pages and widgets.
 */
public final class SolverComparisonService {
    private final WorkflowInstanceLoader loader = new WorkflowInstanceLoader();

    /**
     * Compares all three solvers on one built-in scenario.
     */
    public SolverComparisonSummary compareScenario(WorkflowScenario scenario) {
        return compare(
                scenario.getName(),
                scenario.getDescription(),
                "Built-In Finance Scenario",
                scenario.getConcept(),
                scenario.getExpectedOutcome(),
                scenario.getTeachingNote(),
                scenario.getDomain(),
                scenario.getGroup(),
                scenario.getSizeLabel(),
                scenario.getTags(),
                scenario.getWorkflow(),
                scenario.getConstraints()
        );
    }

    /**
     * Loads one instance file and compares all three solvers on it.
     */
    public SolverComparisonSummary compareInstanceFile(Path path) throws IOException {
        WorkflowInstance instance = loader.load(path);
        String complexity = deriveComplexityLabel(instance.getWorkflow());
        String title = path.getFileName().toString();
        return compare(
                title,
                "Imported from disk as a reusable workflow instance: " + path,
                "Imported .wsp Workflow",
                buildWorkflowOrientation(instance.getWorkflow(), instance.getConstraints(), "imported workflow file"),
                "Solver-derived outcome for the imported workflow",
                "Treat imported files as first-class workflows: confirm the structure in Workflow, compare solver evidence in Solvers, and use Analysis before citing the case in a demo or report.",
                "Imported Workflow",
                "Workflow Files",
                complexity,
                buildImportedTags("Imported", instance.getWorkflow(), instance.getConstraints()),
                instance.getWorkflow(),
                instance.getConstraints()
        );
    }

    /**
     * Compares a workflow composed inside the GUI.
     */
    public SolverComparisonSummary compareComposedWorkflow(
            String title,
            String description,
            WorkflowInstance instance,
            boolean savedToLibrary
    ) {
        String complexity = deriveComplexityLabel(instance.getWorkflow());
        List<String> tags = buildImportedTags(savedToLibrary ? "Saved" : "Composed", instance.getWorkflow(), instance.getConstraints());
        return compare(
                title,
                description,
                savedToLibrary ? "Saved Workflow Library" : "Composed Workflow",
                buildWorkflowOrientation(instance.getWorkflow(), instance.getConstraints(), savedToLibrary ? "saved workflow design" : "draft workflow design"),
                savedToLibrary ? "Solver-derived outcome for the saved design" : "Solver-derived outcome for the drafted design",
                savedToLibrary
                        ? "Saved workflows behave like reusable cases in the workbench. Reopen them from the library, compare solver evidence, and use Analysis before you treat the design as stable."
                        : "Treat this drafted workflow as a first-class design under review: use Workflow for coverage checks, Solvers for evidence, and Analysis for the governance read.",
                "Custom Workflow",
                savedToLibrary ? "Saved Workflows" : "Scratch Workflows",
                complexity,
                tags,
                instance.getWorkflow(),
                instance.getConstraints()
        );
    }

    /**
     * Compares a workflow that was previously saved in the local workflow library.
     */
    public SolverComparisonSummary compareSavedWorkflow(SavedWorkflowSummary summary) throws IOException {
        WorkflowInstance instance = loader.load(summary.getPath());
        String complexity = deriveComplexityLabel(instance.getWorkflow());
        List<String> tags = buildImportedTags("Saved", instance.getWorkflow(), instance.getConstraints());
        return compare(
                summary.getTitle(),
                summary.getDescription(),
                "Saved Workflow Library",
                buildWorkflowOrientation(instance.getWorkflow(), instance.getConstraints(), "saved workflow design"),
                "Solver-derived outcome for the saved design",
                "Saved workflows should read like first-class cases in the workbench. Use Workflow to re-check the structure, Solvers for evidence, and Analysis for the plain-English interpretation.",
                "Custom Workflow",
                "Saved Workflows",
                complexity,
                tags,
                instance.getWorkflow(),
                instance.getConstraints()
        );
    }

    /*
     * Summary assembly
     * ----------------
     * All entry routes eventually flow through this method so the workbench gets
     * one consistent summary structure regardless of whether the workflow came
     * from a built-in scenario, an imported file, a saved case, or the composer.
     */

    private SolverComparisonSummary compare(
            String title,
            String description,
            String sourceLabel,
            String scenarioConcept,
            String expectedOutcome,
            String teachingNote,
            String scenarioDomain,
            String scenarioGroup,
            String workflowComplexity,
            List<String> scenarioTags,
            Workflow workflow,
            List<Constraint> constraints
    ) {
        SolverResult backtracking = new BacktrackingSolver().solve(workflow, constraints);
        SolverResult patternBased = new PatternBasedWspSolver().solve(workflow, constraints);
        SolverResult satBased = new SatBasedWspSolver().solve(workflow, constraints);

        List<SolverDisplayRow> rows = new ArrayList<SolverDisplayRow>();
        rows.add(toRow("Backtracking", workflow.getSteps(), backtracking));
        rows.add(toRow("Pattern-Based", workflow.getSteps(), patternBased));
        rows.add(toRow("SAT-Based", workflow.getSteps(), satBased));

        boolean agreement = backtracking.getStatus() == patternBased.getStatus()
                && backtracking.getStatus() == satBased.getStatus();

        String overallStatus = agreement ? backtracking.getStatus().name() : "DISAGREE";
        int authorisationCount = countAuthorisations(workflow);
        int separationOfDutyCount = countSeparationOfDuty(constraints);
        int bindingOfDutyCount = countBindingOfDuty(constraints);
        List<String> riskFlags = buildRiskFlags(workflow, constraints, overallStatus);
        String diagnosisTitle = buildDiagnosisTitle(overallStatus, agreement);
        String diagnosisText = buildDiagnosisText(workflow, constraints, overallStatus, agreement);
        List<String> riskBadgeLabels = buildRiskBadgeLabels(workflow, constraints, overallStatus);
        List<WorkflowStepDetail> stepDetails = buildStepDetails(workflow, constraints);
        List<WorkflowUserDetail> userDetails = buildUserDetails(workflow);
        List<WorkflowConstraintDetail> constraintDetails = buildConstraintDetails(constraints);
        List<String> matrixUserHeaders = buildUserHeaders(workflow);
        List<String> matrixStepHeaders = buildStepHeaders(workflow);
        boolean[][] authorisationMatrix = buildAuthorisationMatrix(workflow, matrixStepHeaders, matrixUserHeaders);
        List<String> orderedTags = normaliseTags(scenarioTags, expectedOutcome, workflowComplexity, scenarioDomain, constraints);
        String complexityNote = buildComplexityNote(workflow, constraints, workflowComplexity);
        String recommendedNextStep = buildRecommendedNextStep(overallStatus, agreement, workflow, constraints);
        String analystTakeaway = buildAnalystTakeaway(overallStatus, agreement, workflow, constraints, scenarioConcept);
        String exportSummaryText = buildExportSummary(
                title,
                description,
                sourceLabel,
                scenarioConcept,
                expectedOutcome,
                teachingNote,
                scenarioDomain,
                scenarioGroup,
                workflowComplexity,
                complexityNote,
                orderedTags,
                recommendedNextStep,
                analystTakeaway,
                overallStatus,
                agreement,
                workflow,
                constraints,
                rows,
                riskFlags,
                diagnosisTitle,
                diagnosisText
        );

        return new SolverComparisonSummary(
                title,
                description,
                sourceLabel,
                scenarioConcept,
                expectedOutcome,
                teachingNote,
                scenarioDomain,
                scenarioGroup,
                workflowComplexity,
                complexityNote,
                orderedTags,
                recommendedNextStep,
                analystTakeaway,
                overallStatus,
                agreement,
                workflow.getSteps().size(),
                workflow.getUsers().size(),
                constraints.size(),
                authorisationCount,
                separationOfDutyCount,
                bindingOfDutyCount,
                diagnosisTitle,
                diagnosisText,
                buildOverviewText(workflow, constraints, sourceLabel, scenarioDomain, scenarioGroup, workflowComplexity,
                        overallStatus, agreement, authorisationCount, separationOfDutyCount, bindingOfDutyCount),
                buildStepDetailsText(workflow),
                buildUserDetailsText(workflow),
                buildConstraintDetailsText(constraints),
                stepDetails,
                userDetails,
                constraintDetails,
                matrixUserHeaders,
                matrixStepHeaders,
                authorisationMatrix,
                riskFlags,
                riskBadgeLabels,
                exportSummaryText,
                rows
        );
    }

    private SolverDisplayRow toRow(String solverName, List<Step> steps, SolverResult result) {
        return new SolverDisplayRow(
                solverName,
                result.getStatus().name(),
                result.getMetrics().getNodes(),
                result.getMetrics().getBacktracks(),
                result.getMetrics().getRuntimeMillis(),
                formatAssignment(steps, result.getAssignment().orElse(null))
        );
    }

    private String formatAssignment(List<Step> steps, Assignment assignment) {
        if (assignment == null) {
            return "No assignment exists.";
        }

        StringBuilder builder = new StringBuilder();
        for (Step step : steps) {
            if (builder.length() > 0) {
                builder.append(System.lineSeparator());
            }
            builder.append(step.getId()).append(" -> ").append(assignment.getUserForStep(step));
        }
        return builder.toString();
    }

    private int countAuthorisations(Workflow workflow) {
        int count = 0;
        for (Step step : workflow.getSteps()) {
            count += workflow.getAuthorisedUsers(step).size();
        }
        return count;
    }

    private int countSeparationOfDuty(List<Constraint> constraints) {
        int count = 0;
        for (Constraint constraint : constraints) {
            if (constraint instanceof SeparationOfDuty) {
                count++;
            }
        }
        return count;
    }

    private int countBindingOfDuty(List<Constraint> constraints) {
        int count = 0;
        for (Constraint constraint : constraints) {
            if (constraint instanceof BindingOfDuty) {
                count++;
            }
        }
        return count;
    }

    /*
     * Narrative text builders
     * -----------------------
     * The following helpers convert raw workflow and solver metrics into the
     * plain-English guidance used by the dashboard, explorer, analysis view, and
     * analyst-brief export. Keeping this text generation here avoids duplicating
     * report/demo phrasing across multiple Swing components.
     */

    private String buildOverviewText(
            Workflow workflow,
            List<Constraint> constraints,
            String sourceLabel,
            String scenarioDomain,
            String scenarioGroup,
            String workflowComplexity,
            String overallStatus,
            boolean agreement,
            int authorisationCount,
            int separationOfDutyCount,
            int bindingOfDutyCount
    ) {
        StringBuilder builder = new StringBuilder();
        builder.append("Source: ").append(sourceLabel).append(System.lineSeparator());
        builder.append("Domain: ").append(scenarioDomain).append(" | Group: ").append(scenarioGroup).append(System.lineSeparator());
        builder.append("Complexity: ").append(workflowComplexity).append(System.lineSeparator());
        builder.append("Overall result: ").append(overallStatus).append(System.lineSeparator());
        builder.append("Solver agreement: ").append(agreement ? "Yes" : "No").append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Workflow size: ")
                .append(workflow.getSteps().size()).append(" steps, ")
                .append(workflow.getUsers().size()).append(" users, ")
                .append(constraints.size()).append(" constraints").append(System.lineSeparator());
        builder.append("Authorisation links: ").append(authorisationCount).append(System.lineSeparator());
        builder.append("Constraint mix: ")
                .append(separationOfDutyCount).append(" SoD, ")
                .append(bindingOfDutyCount).append(" BoD").append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Analyst highlights").append(System.lineSeparator());
        builder.append("- Tightest step: ").append(findTightestStep(workflow)).append(System.lineSeparator());
        builder.append("- Broadest step: ").append(findBroadestStep(workflow)).append(System.lineSeparator());
        builder.append("- Highest coverage user: ").append(findHighestCoverageUser(workflow)).append(System.lineSeparator());
        builder.append("- Constraint signal: ").append(describeConstraintSignal(constraints)).append(System.lineSeparator());
        return builder.toString();
    }

    private String buildDiagnosisTitle(String overallStatus, boolean agreement) {
        if (!agreement) {
            return "Comparison needs review";
        }
        if ("UNSAT".equals(overallStatus)) {
            return "Why this workflow is UNSAT";
        }
        if ("SAT".equals(overallStatus)) {
            return "Why this workflow remains SAT";
        }
        return "Current diagnosis";
    }

    private String buildDiagnosisText(
            Workflow workflow,
            List<Constraint> constraints,
            String overallStatus,
            boolean agreement
    ) {
        if (!agreement) {
            return "At least one solver disagreed with the others, so this case should be reviewed before it is used as report evidence.";
        }

        if ("UNSAT".equals(overallStatus)) {
            String sodConflict = findUnsatSeparationConflict(workflow, constraints);
            if (sodConflict != null) {
                return sodConflict;
            }

            String bodConflict = findUnsatBindingConflict(workflow, constraints);
            if (bodConflict != null) {
                return bodConflict;
            }

            return "The workflow is unsatisfiable because the current authorisations and control rules leave no valid assignment. "
                    + "The strongest structural clue is the tightest step, " + findTightestStep(workflow)
                    + ", which should be reviewed together with the active duty constraints.";
        }

        if ("SAT".equals(overallStatus)) {
            boolean hasSod = countSeparationOfDuty(constraints) > 0;
            boolean hasBod = countBindingOfDuty(constraints) > 0;
            if (hasSod && hasBod) {
                return "The workflow remains satisfiable because the available user pool still supports different users where separation is required and a shared authorised user where binding is required.";
            }
            if (hasSod) {
                return "The workflow remains satisfiable because each separation-of-duty rule still has enough authorised coverage to place the linked steps on different users.";
            }
            if (hasBod) {
                return "The workflow remains satisfiable because each binding-of-duty chain still has at least one authorised user who can carry both linked steps.";
            }
            return "The workflow remains satisfiable because the current authorisations provide enough coverage across the workflow steps without any conflicting duty rules.";
        }

        return "No diagnosis is currently available for this workflow.";
    }

    private String buildStepDetailsText(Workflow workflow) {
        StringBuilder builder = new StringBuilder();
        for (Step step : workflow.getSteps()) {
            if (builder.length() > 0) {
                builder.append(System.lineSeparator()).append(System.lineSeparator());
            }
            List<User> users = sortedUsers(workflow.getAuthorisedUsers(step));
            builder.append(step.getId()).append(System.lineSeparator());
            builder.append("Authorised users (").append(users.size()).append("): ");
            if (users.isEmpty()) {
                builder.append("none");
            } else {
                builder.append(joinUserIds(users));
            }
        }
        return builder.toString();
    }

    private String buildUserDetailsText(Workflow workflow) {
        StringBuilder builder = new StringBuilder();
        for (User user : sortedUsers(workflow.getUsers())) {
            if (builder.length() > 0) {
                builder.append(System.lineSeparator()).append(System.lineSeparator());
            }
            builder.append(user.getId()).append(System.lineSeparator());
            builder.append("Can perform: ").append(joinStepIds(findStepsForUser(workflow, user)));
        }
        return builder.toString();
    }

    private String buildConstraintDetailsText(List<Constraint> constraints) {
        if (constraints.isEmpty()) {
            return "No constraints are attached to this workflow.";
        }

        StringBuilder builder = new StringBuilder();
        for (Constraint constraint : constraints) {
            if (builder.length() > 0) {
                builder.append(System.lineSeparator()).append(System.lineSeparator());
            }
            if (constraint instanceof SeparationOfDuty) {
                SeparationOfDuty sod = (SeparationOfDuty) constraint;
                builder.append("Separation of Duty").append(System.lineSeparator());
                builder.append(sod.getFirstStep().getId())
                        .append(" and ")
                        .append(sod.getSecondStep().getId())
                        .append(" must be completed by different users.");
            } else if (constraint instanceof BindingOfDuty) {
                BindingOfDuty bod = (BindingOfDuty) constraint;
                builder.append("Binding of Duty").append(System.lineSeparator());
                builder.append(bod.getFirstStep().getId())
                        .append(" and ")
                        .append(bod.getSecondStep().getId())
                        .append(" must be completed by the same user.");
            } else {
                builder.append(constraint.getName());
            }
        }
        return builder.toString();
    }

    /*
     * Structured detail builders
     * --------------------------
     * These helpers prepare the richer step, user, and constraint objects that
     * feed the explorer cards, matrix, graph, and exported analyst brief.
     */

    private List<WorkflowStepDetail> buildStepDetails(Workflow workflow, List<Constraint> constraints) {
        List<WorkflowStepDetail> details = new ArrayList<WorkflowStepDetail>();
        for (Step step : workflow.getSteps()) {
            List<User> users = sortedUsers(workflow.getAuthorisedUsers(step));
            List<String> userIds = new ArrayList<String>();
            for (User user : users) {
                userIds.add(user.getId());
            }
            details.add(new WorkflowStepDetail(step.getId(), userIds, countLinkedConstraints(step, constraints)));
        }
        return details;
    }

    private List<WorkflowUserDetail> buildUserDetails(Workflow workflow) {
        List<WorkflowUserDetail> details = new ArrayList<WorkflowUserDetail>();
        for (User user : sortedUsers(workflow.getUsers())) {
            List<String> stepIds = new ArrayList<String>();
            for (Step step : findStepsForUser(workflow, user)) {
                stepIds.add(step.getId());
            }
            details.add(new WorkflowUserDetail(user.getId(), stepIds));
        }
        return details;
    }

    private List<WorkflowConstraintDetail> buildConstraintDetails(List<Constraint> constraints) {
        List<WorkflowConstraintDetail> details = new ArrayList<WorkflowConstraintDetail>();
        for (Constraint constraint : constraints) {
            if (constraint instanceof SeparationOfDuty) {
                SeparationOfDuty sod = (SeparationOfDuty) constraint;
                details.add(new WorkflowConstraintDetail(
                        "Separation of Duty",
                        sod.getFirstStep().getId() + " vs " + sod.getSecondStep().getId(),
                        sod.getFirstStep().getId() + " and " + sod.getSecondStep().getId()
                                + " must be completed by different users.",
                        sod.getFirstStep().getId(),
                        sod.getSecondStep().getId()
                ));
            } else if (constraint instanceof BindingOfDuty) {
                BindingOfDuty bod = (BindingOfDuty) constraint;
                details.add(new WorkflowConstraintDetail(
                        "Binding of Duty",
                        bod.getFirstStep().getId() + " + " + bod.getSecondStep().getId(),
                        bod.getFirstStep().getId() + " and " + bod.getSecondStep().getId()
                                + " must be completed by the same user.",
                        bod.getFirstStep().getId(),
                        bod.getSecondStep().getId()
                ));
            } else {
                details.add(new WorkflowConstraintDetail("Constraint", constraint.getName(), constraint.getName(), "n/a", "n/a"));
            }
        }
        return details;
    }

    private List<String> buildUserHeaders(Workflow workflow) {
        List<String> headers = new ArrayList<String>();
        for (User user : sortedUsers(workflow.getUsers())) {
            headers.add(user.getId());
        }
        return headers;
    }

    private List<String> buildStepHeaders(Workflow workflow) {
        List<String> headers = new ArrayList<String>();
        for (Step step : workflow.getSteps()) {
            headers.add(step.getId());
        }
        return headers;
    }

    private boolean[][] buildAuthorisationMatrix(Workflow workflow, List<String> stepHeaders, List<String> userHeaders) {
        boolean[][] matrix = new boolean[stepHeaders.size()][userHeaders.size()];
        for (int row = 0; row < stepHeaders.size(); row++) {
            Step step = workflow.getSteps().get(row);
            for (int col = 0; col < userHeaders.size(); col++) {
                String userId = userHeaders.get(col);
                for (User user : workflow.getUsers()) {
                    if (user.getId().equals(userId)) {
                        matrix[row][col] = workflow.isAuthorised(step, user);
                        break;
                    }
                }
            }
        }
        return matrix;
    }

    private String findTightestStep(Workflow workflow) {
        Step best = null;
        int bestCount = Integer.MAX_VALUE;
        for (Step step : workflow.getSteps()) {
            int authorised = workflow.getAuthorisedUsers(step).size();
            if (authorised < bestCount) {
                best = step;
                bestCount = authorised;
            }
        }
        return best == null ? "n/a" : best.getId() + " (" + bestCount + " authorised user" + (bestCount == 1 ? "" : "s") + ")";
    }

    private String findBroadestStep(Workflow workflow) {
        Step best = null;
        int bestCount = -1;
        for (Step step : workflow.getSteps()) {
            int authorised = workflow.getAuthorisedUsers(step).size();
            if (authorised > bestCount) {
                best = step;
                bestCount = authorised;
            }
        }
        return best == null ? "n/a" : best.getId() + " (" + bestCount + " authorised user" + (bestCount == 1 ? "" : "s") + ")";
    }

    private String findHighestCoverageUser(Workflow workflow) {
        User best = null;
        int bestCount = -1;
        for (User user : sortedUsers(workflow.getUsers())) {
            int coverage = findStepsForUser(workflow, user).size();
            if (coverage > bestCount) {
                best = user;
                bestCount = coverage;
            }
        }
        return best == null ? "n/a" : best.getId() + " (" + bestCount + " step" + (bestCount == 1 ? "" : "s") + ")";
    }

    private int countLinkedConstraints(Step step, List<Constraint> constraints) {
        int count = 0;
        for (Constraint constraint : constraints) {
            if (constraint instanceof SeparationOfDuty) {
                SeparationOfDuty sod = (SeparationOfDuty) constraint;
                if (sod.getFirstStep().equals(step) || sod.getSecondStep().equals(step)) {
                    count++;
                }
            } else if (constraint instanceof BindingOfDuty) {
                BindingOfDuty bod = (BindingOfDuty) constraint;
                if (bod.getFirstStep().equals(step) || bod.getSecondStep().equals(step)) {
                    count++;
                }
            }
        }
        return count;
    }

    private String describeConstraintSignal(List<Constraint> constraints) {
        if (constraints.isEmpty()) {
            return "No separation or binding rules are active.";
        }
        int sodCount = countSeparationOfDuty(constraints);
        int bodCount = countBindingOfDuty(constraints);
        if (sodCount > 0 && bodCount > 0) {
            return "Mixed control design with both separation and binding rules.";
        }
        if (sodCount > 0) {
            return "Focused on separation-of-duty control.";
        }
        if (bodCount > 0) {
            return "Focused on binding-of-duty continuity.";
        }
        return "Custom constraint mix.";
    }

    private String findUnsatSeparationConflict(Workflow workflow, List<Constraint> constraints) {
        for (Constraint constraint : constraints) {
            if (!(constraint instanceof SeparationOfDuty)) {
                continue;
            }
            SeparationOfDuty sod = (SeparationOfDuty) constraint;
            Set<User> firstUsers = workflow.getAuthorisedUsers(sod.getFirstStep());
            Set<User> secondUsers = workflow.getAuthorisedUsers(sod.getSecondStep());
            if (!existsDistinctAuthorisedPair(firstUsers, secondUsers)) {
                String shared = sharedAuthorisedLabel(firstUsers, secondUsers);
                return "The separation-of-duty rule between " + sod.getFirstStep().getId() + " and "
                        + sod.getSecondStep().getId() + " cannot be satisfied because the authorised coverage does not provide two distinct assignees"
                        + (shared == null ? "." : ". The same narrow coverage centres on " + shared + ".");
            }
        }
        return null;
    }

    private String findUnsatBindingConflict(Workflow workflow, List<Constraint> constraints) {
        for (Constraint constraint : constraints) {
            if (!(constraint instanceof BindingOfDuty)) {
                continue;
            }
            BindingOfDuty bod = (BindingOfDuty) constraint;
            Set<User> firstUsers = workflow.getAuthorisedUsers(bod.getFirstStep());
            Set<User> secondUsers = workflow.getAuthorisedUsers(bod.getSecondStep());
            if (sharedAuthorisedUser(firstUsers, secondUsers) == null) {
                return "The binding-of-duty rule between " + bod.getFirstStep().getId() + " and "
                        + bod.getSecondStep().getId() + " cannot be satisfied because there is no shared authorised user who can perform both steps.";
            }
        }
        return null;
    }

    private List<User> sortedUsers(Set<User> users) {
        List<User> ordered = new ArrayList<User>(users);
        Collections.sort(ordered, Comparator.comparing(User::getId));
        return ordered;
    }

    private List<Step> findStepsForUser(Workflow workflow, User user) {
        List<Step> steps = new ArrayList<Step>();
        for (Step step : workflow.getSteps()) {
            if (workflow.isAuthorised(step, user)) {
                steps.add(step);
            }
        }
        return steps;
    }

    private String joinUserIds(List<User> users) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < users.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(users.get(i).getId());
        }
        return builder.toString();
    }

    private String joinStepIds(List<Step> steps) {
        if (steps.isEmpty()) {
            return "none";
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < steps.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(steps.get(i).getId());
        }
        return builder.toString();
    }

    /*
     * Risk and recommendation signals
     * -------------------------------
     * The workbench uses a small set of derived flags, badges, and next-step
     * hints so an analyst can move from raw SAT/UNSAT status to a more governance-
     * oriented reading of the workflow without reverse-engineering the data.
     */

    private List<String> buildRiskFlags(Workflow workflow, List<Constraint> constraints, String overallStatus) {
        List<String> flags = new ArrayList<String>();

        if ("UNSAT".equals(overallStatus)) {
            flags.add("Current workflow is unsatisfiable. At least one rule or authorisation bottleneck blocks every valid assignment.");
        }

        String tightestStep = findTightestStep(workflow);
        if (!"n/a".equals(tightestStep) && tightestStep.contains("(1 authorised user")) {
            flags.add("Single-user bottleneck detected around " + tightestStep + ".");
        }

        String highestCoverageUser = findHighestCoverageUser(workflow);
        if (!"n/a".equals(highestCoverageUser)) {
            int countStart = highestCoverageUser.indexOf('(');
            int countEnd = highestCoverageUser.indexOf(' ', countStart + 1);
            if (countStart >= 0 && countEnd > countStart) {
                int coverage = Integer.parseInt(highestCoverageUser.substring(countStart + 1, countEnd));
                if (coverage >= Math.max(2, workflow.getSteps().size() - 1)) {
                    flags.add("Authorisation is highly centralised around " + highestCoverageUser + ".");
                }
            }
        }

        if (constraints.isEmpty()) {
            flags.add("No duty constraints are configured, so the workflow currently has no SoD or BoD control checks.");
        }

        int sodCount = countSeparationOfDuty(constraints);
        int bodCount = countBindingOfDuty(constraints);
        if (sodCount > 0 && bodCount > 0) {
            flags.add("This workflow mixes separation and binding rules, so conflicting control intent should be reviewed carefully.");
        }

        if (countAuthorisations(workflow) <= workflow.getSteps().size() * 2) {
            flags.add("Authorisation coverage is relatively thin, so small rule changes could make the workflow infeasible.");
        }

        if (flags.isEmpty()) {
            flags.add("No immediate structural risks stand out in this workflow. The current authorisations and controls look balanced.");
        }

        return flags;
    }

    private List<String> buildRiskBadgeLabels(Workflow workflow, List<Constraint> constraints, String overallStatus) {
        List<String> badges = new ArrayList<String>();

        if ("UNSAT".equals(overallStatus)) {
            badges.add("UNSAT workflow");
        } else if ("SAT".equals(overallStatus)) {
            badges.add("Solver agreement");
        }

        if (findUnsatSeparationConflict(workflow, constraints) != null) {
            badges.add("SoD bottleneck");
        } else if (findUnsatBindingConflict(workflow, constraints) != null) {
            badges.add("BoD conflict");
        }

        String tightestStep = findTightestStep(workflow);
        if (tightestStep.contains("(1 authorised user")) {
            badges.add("Single-user step");
        }

        String highestCoverageUser = findHighestCoverageUser(workflow);
        if (!"n/a".equals(highestCoverageUser)) {
            int countStart = highestCoverageUser.indexOf('(');
            int countEnd = highestCoverageUser.indexOf(' ', countStart + 1);
            if (countStart >= 0 && countEnd > countStart) {
                int coverage = Integer.parseInt(highestCoverageUser.substring(countStart + 1, countEnd));
                if (coverage >= Math.max(2, workflow.getSteps().size() - 1)) {
                    badges.add("Centralised authority");
                }
            }
        }

        if (countSeparationOfDuty(constraints) > 0 && countBindingOfDuty(constraints) > 0) {
            badges.add("Mixed controls");
        }

        if (countAuthorisations(workflow) <= workflow.getSteps().size() * 2) {
            badges.add("Thin coverage");
        }

        if (badges.isEmpty()) {
            badges.add("Balanced control design");
        }
        return badges;
    }

    private String buildExportSummary(
            String title,
            String description,
            String sourceLabel,
            String scenarioConcept,
            String expectedOutcome,
            String teachingNote,
            String scenarioDomain,
            String scenarioGroup,
            String workflowComplexity,
            String workflowComplexityNote,
            List<String> tags,
            String recommendedNextStep,
            String analystTakeaway,
            String overallStatus,
            boolean agreement,
            Workflow workflow,
            List<Constraint> constraints,
            List<SolverDisplayRow> rows,
            List<String> riskFlags,
            String diagnosisTitle,
            String diagnosisText
    ) {
        StringBuilder builder = new StringBuilder();
        builder.append("Finance Workflow Compliance Workbench").append(System.lineSeparator());
        builder.append("Analyst Brief Export").append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Title: ").append(title).append(System.lineSeparator());
        builder.append("Source: ").append(sourceLabel).append(System.lineSeparator());
        builder.append("Domain: ").append(scenarioDomain).append(System.lineSeparator());
        builder.append("Library group: ").append(scenarioGroup).append(System.lineSeparator());
        builder.append("Complexity: ").append(workflowComplexity).append(" - ").append(workflowComplexityNote).append(System.lineSeparator());
        builder.append("Tags: ").append(String.join(", ", tags)).append(System.lineSeparator());
        builder.append("Description: ").append(description).append(System.lineSeparator());
        builder.append("Concept: ").append(scenarioConcept).append(System.lineSeparator());
        builder.append("Expected outcome: ").append(expectedOutcome).append(System.lineSeparator());
        builder.append("Teaching note: ").append(teachingNote).append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Outcome").append(System.lineSeparator());
        builder.append("- Overall status: ").append(overallStatus).append(System.lineSeparator());
        builder.append("- Solver agreement: ").append(agreement ? "Yes" : "No").append(System.lineSeparator());
        builder.append("- Workflow size: ").append(workflow.getSteps().size()).append(" steps, ")
                .append(workflow.getUsers().size()).append(" users, ")
                .append(constraints.size()).append(" constraints").append(System.lineSeparator());
        builder.append("- Authorisation links: ").append(countAuthorisations(workflow)).append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Dashboard Read").append(System.lineSeparator());
        builder.append("- Lesson: ").append(scenarioConcept).append(System.lineSeparator());
        builder.append("- First takeaway: ").append(analystTakeaway).append(System.lineSeparator());
        builder.append("- Next click: ").append(recommendedNextStep).append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Analyst takeaway").append(System.lineSeparator());
        builder.append(analystTakeaway).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append(diagnosisTitle).append(System.lineSeparator());
        builder.append(diagnosisText).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Recommended next step").append(System.lineSeparator());
        builder.append(recommendedNextStep).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Risk Signals").append(System.lineSeparator());
        for (String flag : riskFlags) {
            builder.append("- ").append(flag).append(System.lineSeparator());
        }
        builder.append(System.lineSeparator());
        builder.append("Solver Comparison").append(System.lineSeparator());
        for (SolverDisplayRow row : rows) {
            builder.append("- ").append(row.getSolverName())
                    .append(": ").append(row.getStatus())
                    .append(", runtime ").append(row.getRuntimeMillis()).append(" ms")
                    .append(", nodes ").append(row.getNodesDisplay().toLowerCase(Locale.UK))
                    .append(", backtracks ").append(row.getBacktracksDisplay().toLowerCase(Locale.UK))
                    .append(", assignment ")
                    .append(row.getAssignmentText().startsWith("No assignment") ? "not available" : "available")
                    .append(System.lineSeparator());
        }
        builder.append(System.lineSeparator());
        builder.append("Report And Demo Use").append(System.lineSeparator());
        builder.append("- Suggested caption: ").append(title).append(" (").append(overallStatus)
                .append(", ").append(agreement ? "solver agreement" : "solver disagreement").append(").")
                .append(System.lineSeparator());
        builder.append("- Suggested comparison angle: ").append(shortComparisonAngle(overallStatus, riskFlags)).append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Constraints").append(System.lineSeparator());
        builder.append(buildConstraintDetailsText(constraints)).append(System.lineSeparator());
        return builder.toString();
    }

    private String shortComparisonAngle(String overallStatus, List<String> riskFlags) {
        if ("UNSAT".equals(overallStatus)) {
            return "Use this case to explain why control rules and authorisations can jointly eliminate every feasible assignment.";
        }
        if (hasRiskFlagKeyword(riskFlags, "single-user") || hasRiskFlagKeyword(riskFlags, "centralised")) {
            return "Use this case to discuss feasible but fragile workflow design under finance control constraints.";
        }
        return "Use this case as a balanced SAT example that still reveals the effect of structural control rules.";
    }

    private boolean hasRiskFlagKeyword(List<String> riskFlags, String keyword) {
        for (String flag : riskFlags) {
            if (flag.toLowerCase(Locale.UK).contains(keyword.toLowerCase(Locale.UK))) {
                return true;
            }
        }
        return false;
    }

    private boolean existsDistinctAuthorisedPair(Set<User> firstUsers, Set<User> secondUsers) {
        for (User first : firstUsers) {
            for (User second : secondUsers) {
                if (!first.equals(second)) {
                    return true;
                }
            }
        }
        return false;
    }

    private User sharedAuthorisedUser(Set<User> firstUsers, Set<User> secondUsers) {
        for (User first : firstUsers) {
            if (secondUsers.contains(first)) {
                return first;
            }
        }
        return null;
    }

    private String sharedAuthorisedLabel(Set<User> firstUsers, Set<User> secondUsers) {
        User shared = sharedAuthorisedUser(firstUsers, secondUsers);
        return shared == null ? null : shared.getId();
    }

    /*
     * Tagging and framing helpers
     * ---------------------------
     * Tags and framing labels help keep imported, saved, and custom workflows in
     * the same mental model as the curated scenarios so the GUI can present every
     * case as a first-class workflow-analysis example.
     */

    private List<String> buildImportedTags(String sourceTag, Workflow workflow, List<Constraint> constraints) {
        List<String> tags = new ArrayList<String>();
        tags.add(sourceTag);
        tags.add(deriveComplexityLabel(workflow));
        if (countSeparationOfDuty(constraints) > 0) {
            tags.add("SoD");
        }
        if (countBindingOfDuty(constraints) > 0) {
            tags.add("BoD");
        }
        return tags;
    }

    private String buildWorkflowOrientation(Workflow workflow, List<Constraint> constraints, String subject) {
        int sod = countSeparationOfDuty(constraints);
        int bod = countBindingOfDuty(constraints);
        if (sod > 0 && bod > 0) {
            return "Mixed-control " + subject + " with both segregation and binding rules";
        }
        if (sod > 0) {
            return "Segregation-focused " + subject + " with explicit separation-of-duty controls";
        }
        if (bod > 0) {
            return "Binding-focused " + subject + " with linked ownership across key steps";
        }
        if (workflow.getSteps().size() >= 7) {
            return "Larger " + subject + " intended for deeper structural and solver inspection";
        }
        return "Compact " + subject + " ready for structural, solver, and analysis review";
    }

    private List<String> normaliseTags(List<String> providedTags, String expectedOutcome, String complexity, String domain, List<Constraint> constraints) {
        LinkedHashSet<String> tags = new LinkedHashSet<String>();
        if (providedTags != null) {
            tags.addAll(providedTags);
        }
        tags.add(domain);
        tags.add(complexity);
        String shortOutcome = expectedOutcome.replace("Expected ", "").trim();
        if (!shortOutcome.isEmpty()) {
            tags.add(shortOutcome);
        }
        if (countSeparationOfDuty(constraints) > 0) {
            tags.add("SoD");
        }
        if (countBindingOfDuty(constraints) > 0) {
            tags.add("BoD");
        }
        return new ArrayList<String>(tags);
    }

    private String buildComplexityNote(Workflow workflow, List<Constraint> constraints, String workflowComplexity) {
        return workflowComplexity + " workflow with " + workflow.getSteps().size() + " steps, "
                + workflow.getUsers().size() + " users, and " + constraints.size() + " control rules.";
    }

    private String buildRecommendedNextStep(String overallStatus, boolean agreement, Workflow workflow, List<Constraint> constraints) {
        if (!agreement) {
            return "Open Solvers first, confirm the disagreement, then export the analyst brief before citing this case as evidence.";
        }
        if ("UNSAT".equals(overallStatus)) {
            return "Open Analysis for the failure diagnosis, then use Workflow > Matrix and Graph to locate the blocking bottleneck.";
        }
        if (workflow.getSteps().size() >= 7) {
            return "Open Workflow > Matrix or Graph to inspect how the larger structure distributes authority across the workflow.";
        }
        if (countSeparationOfDuty(constraints) > 0 && countBindingOfDuty(constraints) > 0) {
            return "Open Workflow > Constraints to confirm the mixed control design is intentional, then use Solvers for report-ready evidence.";
        }
        return "Open Solvers for the dense comparison evidence, then use Assignments if you want the operational assignment pattern.";
    }

    private String buildAnalystTakeaway(String overallStatus, boolean agreement, Workflow workflow, List<Constraint> constraints, String scenarioConcept) {
        if (!agreement) {
            return "This case currently needs review because the solver outcomes do not align well enough for confident reporting.";
        }
        if ("UNSAT".equals(overallStatus)) {
            return "This workflow currently fails the satisfiability check. The most likely reason is a control rule colliding with thin authorisation coverage.";
        }
        if (countSeparationOfDuty(constraints) > 0 && countBindingOfDuty(constraints) > 0) {
            return "This workflow is still feasible even with a mixed control design, which makes it a useful teaching case for " + scenarioConcept.toLowerCase(Locale.UK) + ".";
        }
        if (workflow.getSteps().size() >= 7) {
            return "This larger workflow remains feasible, so it works well as a stress-test case for the GUI, the comparison layer, and the final report narrative.";
        }
        return "This workflow is a clean demonstration case for " + scenarioConcept.toLowerCase(Locale.UK) + " and reads well in screenshots, demos, and report discussion.";
    }

    private String deriveComplexityLabel(Workflow workflow) {
        int steps = workflow.getSteps().size();
        if (steps >= 7) {
            return "Large";
        }
        if (steps >= 4) {
            return "Medium";
        }
        return "Small";
    }
}
