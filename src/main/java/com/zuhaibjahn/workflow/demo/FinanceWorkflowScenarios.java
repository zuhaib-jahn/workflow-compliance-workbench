package com.zuhaibjahn.workflow.demo;

import java.util.Arrays;
import java.util.List;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Builds a curated set of finance-flavoured workflow examples.
 *
 * These scenarios are more than placeholder demos: together they provide the
 * shared case library used by the CLI, the GUI workbench, screenshots, solver
 * comparisons, and several of the evaluation/report examples.
 */
public final class FinanceWorkflowScenarios {

    /**
     * Returns the default built-in scenarios used by the current demo.
     */
    public List<WorkflowScenario> defaultScenarios() {
        return Arrays.asList(
                invoiceApprovalScenario(),
                paymentReleaseWithBindingScenario(),
                singleApproverBottleneckScenario(),
                quarterEndCloseReviewScenario(),
                expenseReimbursementEscalationScenario(),
                treasuryTransferBottleneckScenario(),
                monthEndCloseGovernanceScenario(),
                crossBorderHedgeReleaseScenario(),
                globalPayrollSegregationFailureScenario()
        );
    }

    /*
     * Foundational small cases
     * ------------------------
     * These scenarios are the easiest entry point for demos and for explaining
     * basic SoD/BoD behaviour before moving to denser workflows.
     */

    /**
     * SAT example where invoice entry and approval must be separated.
     */
    public WorkflowScenario invoiceApprovalScenario() {
        Step enter = new Step("EnterInvoice");
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                Arrays.asList(enter, approve, release),
                Arrays.asList(alice, bob)
        );

        workflow.authorise(enter, alice);
        workflow.authorise(enter, bob);
        workflow.authorise(approve, bob);
        workflow.authorise(release, alice);
        workflow.authorise(release, bob);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(enter, approve)
        );

        return new WorkflowScenario(
                "Invoice Approval With Separation Of Duty",
                "A simple finance approval workflow where the user who enters the invoice must not also approve it.",
                "Basic separation-of-duty control",
                "Expected SAT",
                "Shows that a workflow can still remain feasible when invoice entry and approval are separated cleanly.",
                "Payments",
                "Foundational Cases",
                "Small",
                Arrays.asList("SAT", "SoD", "Starter"),
                workflow,
                constraints
        );
    }

    /**
     * SAT example where approval and release must stay with the same person.
     */
    public WorkflowScenario paymentReleaseWithBindingScenario() {
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");
        Step audit = new Step("AuditRecord");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                Arrays.asList(approve, release, audit),
                Arrays.asList(alice, bob)
        );

        workflow.authorise(approve, bob);
        workflow.authorise(release, bob);
        workflow.authorise(release, alice);
        workflow.authorise(audit, alice);
        workflow.authorise(audit, bob);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new BindingOfDuty(approve, release)
        );

        return new WorkflowScenario(
                "Payment Release With Binding Of Duty",
                "A finance workflow where approval and release must stay with the same responsible user.",
                "Binding-of-duty continuity",
                "Expected SAT",
                "Shows that approval and release can stay with one responsible owner without making the workflow infeasible.",
                "Payments",
                "Foundational Cases",
                "Small",
                Arrays.asList("SAT", "BoD", "Starter"),
                workflow,
                constraints
        );
    }

    /**
     * UNSAT example where the SoD rule cannot be satisfied because only one
     * user is available for both important steps.
     */
    public WorkflowScenario singleApproverBottleneckScenario() {
        Step create = new Step("CreatePayment");
        Step approve = new Step("ApprovePayment");

        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                Arrays.asList(create, approve),
                Arrays.asList(bob)
        );

        workflow.authorise(create, bob);
        workflow.authorise(approve, bob);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(create, approve)
        );

        return new WorkflowScenario(
                "Single Approver Bottleneck",
                "An unsatisfiable workflow where one user is authorised for both steps but a separation rule requires two different users.",
                "Single-user bottleneck",
                "Expected UNSAT",
                "Shows the classic failure mode where a valid SoD rule cannot be satisfied because only one authorised user covers both steps.",
                "Payments",
                "Failure Modes",
                "Small",
                Arrays.asList("UNSAT", "SoD", "Bottleneck"),
                workflow,
                constraints
        );
    }

    /*
     * Medium control-mix cases
     * ------------------------
     * These examples combine more steps, users, and control interactions so the
     * solver comparison starts to look more like a realistic workflow-analysis
     * exercise rather than a minimal textbook example.
     */

    /**
     * SAT example with a richer month-end close structure and mixed controls.
     */
    public WorkflowScenario quarterEndCloseReviewScenario() {
        Step prepare = new Step("PrepareClose");
        Step review = new Step("ReviewAdjustments");
        Step approve = new Step("ApproveAdjustments");
        Step finalise = new Step("FinaliseClose");
        Step archive = new Step("ArchiveClose");

        User alice = new User("Alice");
        User bob = new User("Bob");
        User carol = new User("Carol");

        Workflow workflow = new Workflow(
                Arrays.asList(prepare, review, approve, finalise, archive),
                Arrays.asList(alice, bob, carol)
        );

        workflow.authorise(prepare, alice);
        workflow.authorise(prepare, bob);
        workflow.authorise(review, bob);
        workflow.authorise(review, carol);
        workflow.authorise(approve, carol);
        workflow.authorise(finalise, bob);
        workflow.authorise(finalise, carol);
        workflow.authorise(archive, bob);
        workflow.authorise(archive, carol);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(prepare, approve),
                new BindingOfDuty(finalise, archive)
        );

        return new WorkflowScenario(
                "Quarter-End Close Review",
                "A richer close process where preparer and approver must be separated while the final close owner also archives the close pack.",
                "Month-end control layering",
                "Expected SAT",
                "Demonstrates a richer control mix where separation and continuity rules can coexist without blocking the close process.",
                "Close",
                "Control Mix",
                "Medium",
                Arrays.asList("SAT", "SoD", "BoD", "Close"),
                workflow,
                constraints
        );
    }

    /**
     * SAT example for a reimbursement flow with escalation and release.
     */
    public WorkflowScenario expenseReimbursementEscalationScenario() {
        Step submit = new Step("SubmitExpense");
        Step review = new Step("ReviewExpense");
        Step approve = new Step("ApproveExpense");
        Step release = new Step("ReleaseReimbursement");

        User alice = new User("Alice");
        User bob = new User("Bob");
        User carol = new User("Carol");

        Workflow workflow = new Workflow(
                Arrays.asList(submit, review, approve, release),
                Arrays.asList(alice, bob, carol)
        );

        workflow.authorise(submit, alice);
        workflow.authorise(review, bob);
        workflow.authorise(review, carol);
        workflow.authorise(approve, carol);
        workflow.authorise(release, bob);
        workflow.authorise(release, carol);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(submit, approve),
                new BindingOfDuty(approve, release)
        );

        return new WorkflowScenario(
                "Expense Reimbursement Escalation",
                "A reimbursement flow where submission and approval must be separated, while the final approver also releases the reimbursement.",
                "Escalation with controlled release",
                "Expected SAT",
                "Demonstrates how separation and binding can be combined in a small escalation workflow without breaking feasibility.",
                "Expenses",
                "Control Mix",
                "Medium",
                Arrays.asList("SAT", "Escalation", "BoD", "SoD"),
                workflow,
                constraints
        );
    }

    /**
     * UNSAT example with a treasury release bottleneck.
     */
    public WorkflowScenario treasuryTransferBottleneckScenario() {
        Step prepare = new Step("PrepareTransfer");
        Step approve = new Step("ApproveTransfer");
        Step release = new Step("ReleaseTransfer");
        Step log = new Step("LogTransfer");

        User dana = new User("Dana");
        User erin = new User("Erin");

        Workflow workflow = new Workflow(
                Arrays.asList(prepare, approve, release, log),
                Arrays.asList(dana, erin)
        );

        workflow.authorise(prepare, dana);
        workflow.authorise(prepare, erin);
        workflow.authorise(approve, erin);
        workflow.authorise(release, erin);
        workflow.authorise(log, dana);
        workflow.authorise(log, erin);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(approve, release),
                new BindingOfDuty(prepare, log)
        );

        return new WorkflowScenario(
                "Treasury Transfer Bottleneck",
                "An unsatisfiable treasury workflow where approval and release should be separated but only one authorised operator can perform both.",
                "Treasury release bottleneck",
                "Expected UNSAT",
                "Shows how thin authorisation coverage can make a sensible treasury control policy impossible to execute.",
                "Treasury",
                "Failure Modes",
                "Medium",
                Arrays.asList("UNSAT", "Treasury", "SoD", "BoD"),
                workflow,
                constraints
        );
    }

    /*
     * Larger stress and governance cases
     * ----------------------------------
     * The final three scenarios give the project broader, richer workflows for
     * screenshots, solver-pruning comparisons, and the stronger end of the demo.
     */

    /**
     * SAT example with a larger close workflow and layered review structure.
     */
    public WorkflowScenario monthEndCloseGovernanceScenario() {
        Step collect = new Step("CollectEntries");
        Step reviewAccruals = new Step("ReviewAccruals");
        Step approveAccruals = new Step("ApproveAccruals");
        Step runConsolidation = new Step("RunConsolidation");
        Step validateFx = new Step("ValidateFX");
        Step approveClose = new Step("ApproveClose");
        Step publishPack = new Step("PublishPack");
        Step archivePack = new Step("ArchivePack");
        Step notifyLeadership = new Step("NotifyLeadership");

        User alice = new User("Alice");
        User bob = new User("Bob");
        User carol = new User("Carol");
        User dana = new User("Dana");
        User erin = new User("Erin");
        User farah = new User("Farah");
        User gavin = new User("Gavin");

        Workflow workflow = new Workflow(
                Arrays.asList(
                        collect,
                        reviewAccruals,
                        approveAccruals,
                        runConsolidation,
                        validateFx,
                        approveClose,
                        publishPack,
                        archivePack,
                        notifyLeadership
                ),
                Arrays.asList(alice, bob, carol, dana, erin, farah, gavin)
        );

        workflow.authorise(collect, alice);
        workflow.authorise(collect, bob);
        workflow.authorise(reviewAccruals, bob);
        workflow.authorise(reviewAccruals, carol);
        workflow.authorise(approveAccruals, dana);
        workflow.authorise(runConsolidation, carol);
        workflow.authorise(runConsolidation, erin);
        workflow.authorise(validateFx, erin);
        workflow.authorise(validateFx, farah);
        workflow.authorise(approveClose, farah);
        workflow.authorise(approveClose, gavin);
        workflow.authorise(publishPack, gavin);
        workflow.authorise(archivePack, bob);
        workflow.authorise(archivePack, gavin);
        workflow.authorise(notifyLeadership, alice);
        workflow.authorise(notifyLeadership, gavin);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(collect, approveAccruals),
                new SeparationOfDuty(reviewAccruals, approveClose),
                new BindingOfDuty(publishPack, archivePack),
                new BindingOfDuty(approveClose, notifyLeadership)
        );

        return new WorkflowScenario(
                "Month-End Close Governance",
                "A larger close workflow where preparation and approval stay separated while the final close owner also publishes and closes out the pack.",
                "Large close-process governance",
                "Expected SAT",
                "Shows that a larger finance workflow with layered controls can still remain feasible when authority is distributed well.",
                "Close",
                "Stress Tests",
                "Large",
                Arrays.asList("SAT", "Close", "Large", "Governance"),
                workflow,
                constraints
        );
    }

    /**
     * SAT example with more users and a treasury release chain.
     */
    public WorkflowScenario crossBorderHedgeReleaseScenario() {
        Step initiate = new Step("InitiateHedge");
        Step validateExposure = new Step("ValidateExposure");
        Step reviewCounterparty = new Step("ReviewCounterparty");
        Step approveTrade = new Step("ApproveTrade");
        Step bookTrade = new Step("BookTrade");
        Step confirmSettlement = new Step("ConfirmSettlement");
        Step releaseFunds = new Step("ReleaseFunds");
        Step archiveTrade = new Step("ArchiveTrade");

        User alice = new User("Alice");
        User bob = new User("Bob");
        User carol = new User("Carol");
        User dana = new User("Dana");
        User erin = new User("Erin");
        User farah = new User("Farah");
        User gavin = new User("Gavin");
        User helen = new User("Helen");
        User ivan = new User("Ivan");

        Workflow workflow = new Workflow(
                Arrays.asList(
                        initiate,
                        validateExposure,
                        reviewCounterparty,
                        approveTrade,
                        bookTrade,
                        confirmSettlement,
                        releaseFunds,
                        archiveTrade
                ),
                Arrays.asList(alice, bob, carol, dana, erin, farah, gavin, helen, ivan)
        );

        workflow.authorise(initiate, alice);
        workflow.authorise(initiate, bob);
        workflow.authorise(validateExposure, bob);
        workflow.authorise(validateExposure, carol);
        workflow.authorise(reviewCounterparty, carol);
        workflow.authorise(reviewCounterparty, dana);
        workflow.authorise(approveTrade, erin);
        workflow.authorise(approveTrade, farah);
        workflow.authorise(bookTrade, farah);
        workflow.authorise(bookTrade, gavin);
        workflow.authorise(confirmSettlement, gavin);
        workflow.authorise(confirmSettlement, helen);
        workflow.authorise(releaseFunds, helen);
        workflow.authorise(releaseFunds, ivan);
        workflow.authorise(archiveTrade, bob);
        workflow.authorise(archiveTrade, ivan);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(initiate, approveTrade),
                new SeparationOfDuty(approveTrade, releaseFunds),
                new BindingOfDuty(bookTrade, confirmSettlement),
                new BindingOfDuty(releaseFunds, archiveTrade)
        );

        return new WorkflowScenario(
                "Cross-Border Hedge Release",
                "A deeper treasury scenario with a longer approval and settlement chain across more users and a final release owner who also archives the trade record.",
                "Large treasury release chain",
                "Expected SAT",
                "Demonstrates a deeper treasury flow with more steps and users, useful for stress-testing the GUI and solver comparison.",
                "Treasury",
                "Stress Tests",
                "Large",
                Arrays.asList("SAT", "Treasury", "Large", "Settlement"),
                workflow,
                constraints
        );
    }

    /**
     * UNSAT example with more steps and a clear approval-release bottleneck.
     */
    public WorkflowScenario globalPayrollSegregationFailureScenario() {
        Step preparePayroll = new Step("PreparePayroll");
        Step validatePayroll = new Step("ValidatePayroll");
        Step approvePayroll = new Step("ApprovePayroll");
        Step releasePayroll = new Step("ReleasePayroll");
        Step distributePayslips = new Step("DistributePayslips");
        Step archivePayroll = new Step("ArchivePayroll");
        Step auditTrail = new Step("AuditTrail");

        User alice = new User("Alice");
        User bob = new User("Bob");
        User carol = new User("Carol");
        User dana = new User("Dana");
        User erin = new User("Erin");
        User farah = new User("Farah");

        Workflow workflow = new Workflow(
                Arrays.asList(
                        preparePayroll,
                        validatePayroll,
                        approvePayroll,
                        releasePayroll,
                        distributePayslips,
                        archivePayroll,
                        auditTrail
                ),
                Arrays.asList(alice, bob, carol, dana, erin, farah)
        );

        workflow.authorise(preparePayroll, alice);
        workflow.authorise(preparePayroll, bob);
        workflow.authorise(validatePayroll, bob);
        workflow.authorise(validatePayroll, carol);
        workflow.authorise(approvePayroll, dana);
        workflow.authorise(releasePayroll, dana);
        workflow.authorise(distributePayslips, erin);
        workflow.authorise(distributePayslips, farah);
        workflow.authorise(archivePayroll, bob);
        workflow.authorise(archivePayroll, farah);
        workflow.authorise(auditTrail, carol);
        workflow.authorise(auditTrail, erin);

        List<Constraint> constraints = Arrays.<Constraint>asList(
                new SeparationOfDuty(preparePayroll, approvePayroll),
                new SeparationOfDuty(approvePayroll, releasePayroll),
                new BindingOfDuty(preparePayroll, archivePayroll)
        );

        return new WorkflowScenario(
                "Global Payroll Segregation Failure",
                "A larger payroll flow that still fails because approval and release must be separated even though only one authorised operator can perform both.",
                "Large UNSAT segregation failure",
                "Expected UNSAT",
                "Shows that a bigger workflow can still collapse on a single approval-release bottleneck despite having many surrounding steps.",
                "Payroll",
                "Stress Tests",
                "Large",
                Arrays.asList("UNSAT", "Payroll", "Large", "Bottleneck"),
                workflow,
                constraints
        );
    }
}
