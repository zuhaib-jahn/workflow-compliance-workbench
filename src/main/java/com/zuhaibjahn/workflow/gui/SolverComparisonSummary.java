package com.zuhaibjahn.workflow.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Bundles the information shown in the GUI after one comparison run.
 */
public final class SolverComparisonSummary {
    private final String title;
    private final String description;
    private final String sourceLabel;
    private final String scenarioConcept;
    private final String expectedOutcome;
    private final String teachingNote;
    private final String scenarioDomain;
    private final String scenarioGroup;
    private final String workflowComplexity;
    private final String workflowComplexityNote;
    private final List<String> scenarioTags;
    private final String recommendedNextStep;
    private final String analystTakeaway;
    private final String overallStatus;
    private final boolean agreement;
    private final int stepCount;
    private final int userCount;
    private final int constraintCount;
    private final int authorisationCount;
    private final int separationOfDutyCount;
    private final int bindingOfDutyCount;
    private final String diagnosisTitle;
    private final String diagnosisText;
    private final String overviewText;
    private final String stepDetailsText;
    private final String userDetailsText;
    private final String constraintDetailsText;
    private final List<WorkflowStepDetail> stepDetails;
    private final List<WorkflowUserDetail> userDetails;
    private final List<WorkflowConstraintDetail> constraintDetails;
    private final List<String> matrixUserHeaders;
    private final List<String> matrixStepHeaders;
    private final boolean[][] authorisationMatrix;
    private final List<String> riskFlags;
    private final List<String> riskBadgeLabels;
    private final String exportSummaryText;
    private final List<SolverDisplayRow> rows;

    public SolverComparisonSummary(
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
            List<String> scenarioTags,
            String recommendedNextStep,
            String analystTakeaway,
            String overallStatus,
            boolean agreement,
            int stepCount,
            int userCount,
            int constraintCount,
            int authorisationCount,
            int separationOfDutyCount,
            int bindingOfDutyCount,
            String diagnosisTitle,
            String diagnosisText,
            String overviewText,
            String stepDetailsText,
            String userDetailsText,
            String constraintDetailsText,
            List<WorkflowStepDetail> stepDetails,
            List<WorkflowUserDetail> userDetails,
            List<WorkflowConstraintDetail> constraintDetails,
            List<String> matrixUserHeaders,
            List<String> matrixStepHeaders,
            boolean[][] authorisationMatrix,
            List<String> riskFlags,
            List<String> riskBadgeLabels,
            String exportSummaryText,
            List<SolverDisplayRow> rows
    ) {
        this.title = Objects.requireNonNull(title, "title");
        this.description = Objects.requireNonNull(description, "description");
        this.sourceLabel = Objects.requireNonNull(sourceLabel, "sourceLabel");
        this.scenarioConcept = Objects.requireNonNull(scenarioConcept, "scenarioConcept");
        this.expectedOutcome = Objects.requireNonNull(expectedOutcome, "expectedOutcome");
        this.teachingNote = Objects.requireNonNull(teachingNote, "teachingNote");
        this.scenarioDomain = Objects.requireNonNull(scenarioDomain, "scenarioDomain");
        this.scenarioGroup = Objects.requireNonNull(scenarioGroup, "scenarioGroup");
        this.workflowComplexity = Objects.requireNonNull(workflowComplexity, "workflowComplexity");
        this.workflowComplexityNote = Objects.requireNonNull(workflowComplexityNote, "workflowComplexityNote");
        this.scenarioTags = Collections.unmodifiableList(new ArrayList<String>(Objects.requireNonNull(scenarioTags, "scenarioTags")));
        this.recommendedNextStep = Objects.requireNonNull(recommendedNextStep, "recommendedNextStep");
        this.analystTakeaway = Objects.requireNonNull(analystTakeaway, "analystTakeaway");
        this.overallStatus = Objects.requireNonNull(overallStatus, "overallStatus");
        this.agreement = agreement;
        this.stepCount = stepCount;
        this.userCount = userCount;
        this.constraintCount = constraintCount;
        this.authorisationCount = authorisationCount;
        this.separationOfDutyCount = separationOfDutyCount;
        this.bindingOfDutyCount = bindingOfDutyCount;
        this.diagnosisTitle = Objects.requireNonNull(diagnosisTitle, "diagnosisTitle");
        this.diagnosisText = Objects.requireNonNull(diagnosisText, "diagnosisText");
        this.overviewText = Objects.requireNonNull(overviewText, "overviewText");
        this.stepDetailsText = Objects.requireNonNull(stepDetailsText, "stepDetailsText");
        this.userDetailsText = Objects.requireNonNull(userDetailsText, "userDetailsText");
        this.constraintDetailsText = Objects.requireNonNull(constraintDetailsText, "constraintDetailsText");
        this.stepDetails = Collections.unmodifiableList(new ArrayList<WorkflowStepDetail>(Objects.requireNonNull(stepDetails, "stepDetails")));
        this.userDetails = Collections.unmodifiableList(new ArrayList<WorkflowUserDetail>(Objects.requireNonNull(userDetails, "userDetails")));
        this.constraintDetails = Collections.unmodifiableList(new ArrayList<WorkflowConstraintDetail>(Objects.requireNonNull(constraintDetails, "constraintDetails")));
        this.matrixUserHeaders = Collections.unmodifiableList(new ArrayList<String>(Objects.requireNonNull(matrixUserHeaders, "matrixUserHeaders")));
        this.matrixStepHeaders = Collections.unmodifiableList(new ArrayList<String>(Objects.requireNonNull(matrixStepHeaders, "matrixStepHeaders")));
        this.authorisationMatrix = copyMatrix(Objects.requireNonNull(authorisationMatrix, "authorisationMatrix"));
        this.riskFlags = Collections.unmodifiableList(new ArrayList<String>(Objects.requireNonNull(riskFlags, "riskFlags")));
        this.riskBadgeLabels = Collections.unmodifiableList(new ArrayList<String>(Objects.requireNonNull(riskBadgeLabels, "riskBadgeLabels")));
        this.exportSummaryText = Objects.requireNonNull(exportSummaryText, "exportSummaryText");
        this.rows = Collections.unmodifiableList(new ArrayList<SolverDisplayRow>(Objects.requireNonNull(rows, "rows")));
    }

    private boolean[][] copyMatrix(boolean[][] matrix) {
        boolean[][] copy = new boolean[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            copy[i] = new boolean[matrix[i].length];
            System.arraycopy(matrix[i], 0, copy[i], 0, matrix[i].length);
        }
        return copy;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getSourceLabel() {
        return sourceLabel;
    }

    public String getScenarioConcept() {
        return scenarioConcept;
    }

    public String getExpectedOutcome() {
        return expectedOutcome;
    }

    public String getTeachingNote() {
        return teachingNote;
    }

    public String getScenarioDomain() {
        return scenarioDomain;
    }

    public String getScenarioGroup() {
        return scenarioGroup;
    }

    public String getWorkflowComplexity() {
        return workflowComplexity;
    }

    public String getWorkflowComplexityNote() {
        return workflowComplexityNote;
    }

    public List<String> getScenarioTags() {
        return scenarioTags;
    }

    public String getRecommendedNextStep() {
        return recommendedNextStep;
    }

    public String getAnalystTakeaway() {
        return analystTakeaway;
    }

    public String getOverallStatus() {
        return overallStatus;
    }

    public boolean isAgreement() {
        return agreement;
    }

    public int getStepCount() {
        return stepCount;
    }

    public int getUserCount() {
        return userCount;
    }

    public int getConstraintCount() {
        return constraintCount;
    }

    public int getAuthorisationCount() {
        return authorisationCount;
    }

    public int getSeparationOfDutyCount() {
        return separationOfDutyCount;
    }

    public int getBindingOfDutyCount() {
        return bindingOfDutyCount;
    }

    public String getDiagnosisTitle() {
        return diagnosisTitle;
    }

    public String getDiagnosisText() {
        return diagnosisText;
    }

    public String getOverviewText() {
        return overviewText;
    }

    public String getStepDetailsText() {
        return stepDetailsText;
    }

    public String getUserDetailsText() {
        return userDetailsText;
    }

    public String getConstraintDetailsText() {
        return constraintDetailsText;
    }

    public List<WorkflowStepDetail> getStepDetails() {
        return stepDetails;
    }

    public List<WorkflowUserDetail> getUserDetails() {
        return userDetails;
    }

    public List<WorkflowConstraintDetail> getConstraintDetails() {
        return constraintDetails;
    }

    public List<String> getMatrixUserHeaders() {
        return matrixUserHeaders;
    }

    public List<String> getMatrixStepHeaders() {
        return matrixStepHeaders;
    }

    public boolean[][] getAuthorisationMatrix() {
        return copyMatrix(authorisationMatrix);
    }

    public List<String> getRiskFlags() {
        return riskFlags;
    }

    public List<String> getRiskBadgeLabels() {
        return riskBadgeLabels;
    }

    public String getExportSummaryText() {
        return exportSummaryText;
    }

    public List<SolverDisplayRow> getRows() {
        return rows;
    }
}
