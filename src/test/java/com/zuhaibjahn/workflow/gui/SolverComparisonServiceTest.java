package com.zuhaibjahn.workflow.gui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.demo.FinanceWorkflowScenarios;
import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.model.Workflow;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Tests for the GUI comparison service.
 */
public class SolverComparisonServiceTest {

    @Test
    public void comparesBuiltInScenarioAcrossThreeSolvers() {
        SolverComparisonSummary summary = new SolverComparisonService().compareScenario(
                new FinanceWorkflowScenarios().invoiceApprovalScenario()
        );

        Assert.assertTrue(summary.isAgreement());
        Assert.assertEquals(3, summary.getRows().size());
        Assert.assertTrue(summary.getDiagnosisTitle().contains("SAT"));
        Assert.assertTrue(summary.getDiagnosisText().contains("satisfiable"));
        Assert.assertTrue(summary.getOverviewText().contains("Analyst highlights"));
        Assert.assertTrue(summary.getStepDetailsText().contains("EnterInvoice"));
        Assert.assertTrue(summary.getUserDetailsText().contains("Alice"));
        Assert.assertTrue(summary.getConstraintDetailsText().contains("Separation of Duty"));
        Assert.assertTrue(summary.getScenarioConcept().contains("separation"));
        Assert.assertTrue(summary.getExpectedOutcome().contains("SAT"));
        Assert.assertTrue(summary.getTeachingNote().contains("workflow"));
        Assert.assertEquals(3, summary.getStepDetails().size());
        Assert.assertEquals(2, summary.getUserDetails().size());
        Assert.assertEquals(1, summary.getConstraintDetails().size());
        Assert.assertEquals(3, summary.getMatrixStepHeaders().size());
        Assert.assertEquals(2, summary.getMatrixUserHeaders().size());
        Assert.assertTrue(summary.getExportSummaryText().contains("Analyst Brief Export"));
        Assert.assertEquals("Payments", summary.getScenarioDomain());
        Assert.assertEquals("Small", summary.getWorkflowComplexity());

        SolverDisplayRow satRow = findRow(summary.getRows(), "SAT-Based");
        Assert.assertNotNull(satRow);
        Assert.assertFalse(satRow.hasExplicitSearchMetrics());
        Assert.assertEquals("N/A", satRow.getNodesDisplay());
        Assert.assertEquals("N/A", satRow.getBacktracksDisplay());
        Assert.assertTrue(summary.getExportSummaryText().contains("SAT-Based: SAT"));
        Assert.assertTrue(summary.getExportSummaryText().contains("nodes n/a, backtracks n/a"));
    }

    @Test
    public void comparesLoadedInstanceFileAcrossThreeSolvers() throws IOException {
        SolverComparisonSummary summary = new SolverComparisonService().compareInstanceFile(
                Paths.get("instances", "invoice-approval.wsp")
        );

        Assert.assertTrue(summary.isAgreement());
        Assert.assertEquals(3, summary.getRows().size());
        Assert.assertEquals(1, summary.getSeparationOfDutyCount());
        Assert.assertEquals(0, summary.getBindingOfDutyCount());
        Assert.assertTrue(summary.getOverviewText().contains("Authorisation links"));
        Assert.assertEquals("Imported .wsp Workflow", summary.getSourceLabel());
        Assert.assertTrue(summary.getScenarioConcept().toLowerCase().contains("workflow"));
        Assert.assertTrue(summary.getTeachingNote().contains("first-class workflows"));
        Assert.assertEquals(3, summary.getAuthorisationMatrix().length);
        Assert.assertEquals(2, summary.getAuthorisationMatrix()[0].length);
    }

    @Test
    public void comparesLargerBuiltInScenarioAcrossThreeSolvers() {
        SolverComparisonSummary summary = new SolverComparisonService().compareScenario(
                new FinanceWorkflowScenarios().crossBorderHedgeReleaseScenario()
        );

        Assert.assertTrue(summary.isAgreement());
        Assert.assertEquals("SAT", summary.getOverallStatus());
        Assert.assertTrue(summary.getStepCount() >= 8);
        Assert.assertTrue(summary.getUserCount() >= 8);
        Assert.assertTrue(summary.getAuthorisationCount() >= 16);
        Assert.assertTrue(summary.getRiskFlags().size() >= 1);
        Assert.assertEquals(summary.getStepCount(), summary.getAuthorisationMatrix().length);
    }

    @Test
    public void buildsUnsatDiagnosisForLargerBottleneckScenario() {
        SolverComparisonSummary summary = new SolverComparisonService().compareScenario(
                new FinanceWorkflowScenarios().globalPayrollSegregationFailureScenario()
        );

        Assert.assertEquals("UNSAT", summary.getOverallStatus());
        Assert.assertTrue(summary.getDiagnosisTitle().contains("UNSAT"));
        Assert.assertTrue(summary.getDiagnosisText().contains("ApprovePayroll"));
        Assert.assertTrue(summary.getDiagnosisText().contains("ReleasePayroll"));
        Assert.assertTrue(summary.getRiskBadgeLabels().contains("UNSAT workflow"));
    }

    @Test
    public void comparesSavedWorkflowAcrossThreeSolvers() throws IOException {
        Path tempDir = Files.createTempDirectory("saved-workflow-service");
        SavedWorkflowStore store = new SavedWorkflowStore(tempDir);

        Step approve = new Step("Approve");
        Step release = new Step("Release");
        User alice = new User("Alice");
        User bob = new User("Bob");
        Workflow workflow = new Workflow(Arrays.asList(approve, release), Arrays.asList(alice, bob));
        workflow.authorise(approve, bob);
        workflow.authorise(release, bob);

        store.save(
                "Saved Treasury Workflow",
                "Stored from the GUI library.",
                new WorkflowInstance(workflow, Collections.singletonList(new SeparationOfDuty(approve, release)))
        );

        SavedWorkflowSummary saved = store.listSavedWorkflows().get(0);
        SolverComparisonSummary summary = new SolverComparisonService().compareSavedWorkflow(saved);

        Assert.assertEquals("Saved Workflow Library", summary.getSourceLabel());
        Assert.assertEquals("Saved Treasury Workflow", summary.getTitle());
        Assert.assertTrue(summary.getDescription().contains("GUI library"));
        Assert.assertEquals(3, summary.getRows().size());
        Assert.assertTrue(summary.getScenarioGroup().contains("Saved"));
    }

    @Test
    public void comparesComposedWorkflowAcrossThreeSolvers() {
        Step enter = new Step("Enter");
        Step approve = new Step("Approve");
        User alice = new User("Alice");
        User bob = new User("Bob");
        Workflow workflow = new Workflow(Arrays.asList(enter, approve), Arrays.asList(alice, bob));
        workflow.authorise(enter, alice);
        workflow.authorise(approve, bob);

        SolverComparisonSummary summary = new SolverComparisonService().compareComposedWorkflow(
                "Composed Workflow",
                "Built inside the GUI.",
                new WorkflowInstance(workflow, Collections.singletonList(new SeparationOfDuty(enter, approve))),
                true
        );

        Assert.assertEquals("Saved Workflow Library", summary.getSourceLabel());
        Assert.assertEquals("Composed Workflow", summary.getTitle());
        Assert.assertEquals(2, summary.getStepCount());
        Assert.assertTrue(summary.getScenarioDomain().contains("Custom"));
    }

    @Test
    public void exportSummaryRecognisesCentralisedAuthorityRisks() {
        Step draft = new Step("Draft");
        Step review = new Step("Review");
        Step release = new Step("Release");
        User alice = new User("Alice");
        User bob = new User("Bob");
        User carol = new User("Carol");
        Workflow workflow = new Workflow(Arrays.asList(draft, review, release), Arrays.asList(alice, bob, carol));
        workflow.authorise(draft, alice);
        workflow.authorise(draft, bob);
        workflow.authorise(review, alice);
        workflow.authorise(release, alice);
        workflow.authorise(release, carol);

        SolverComparisonSummary summary = new SolverComparisonService().compareComposedWorkflow(
                "Centralised SAT Workflow",
                "Highlights a feasible but fragile authorisation structure.",
                new WorkflowInstance(workflow, Collections.<com.zuhaibjahn.workflow.constraints.Constraint>emptyList()),
                false
        );

        Assert.assertEquals("SAT", summary.getOverallStatus());
        Assert.assertTrue(containsFlagKeyword(summary.getRiskFlags(), "centralised"));
        Assert.assertTrue(summary.getExportSummaryText().contains("feasible but fragile workflow design"));
    }

    private SolverDisplayRow findRow(List<SolverDisplayRow> rows, String solverName) {
        for (SolverDisplayRow row : rows) {
            if (solverName.equals(row.getSolverName())) {
                return row;
            }
        }
        return null;
    }

    private boolean containsFlagKeyword(List<String> flags, String keyword) {
        for (String flag : flags) {
            if (flag.toLowerCase().contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
