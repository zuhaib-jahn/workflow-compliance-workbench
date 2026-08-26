package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Explorer panel for inspecting the currently selected workflow in focused,
 * structured views.
 *
 * The explorer keeps several complementary readings of the same summary alive at
 * once: a high-level overview, step and user drill-downs, constraint details,
 * and more visual matrix/graph views. The goal is to let the user move between
 * these perspectives without leaving the main workbench page flow.
 */
public final class WorkflowExplorerPanel extends JPanel {
    private static final String TAB_OVERVIEW = "Overview";
    private static final String TAB_STEPS = "Steps";
    private static final String TAB_USERS = "Users";
    private static final String TAB_CONSTRAINTS = "Constraints";
    private static final String TAB_MATRIX = "Matrix";
    private static final String TAB_GRAPH = "Graph";

    private final JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel contentHost = new JPanel(new CardLayout());
    private final JTextField searchField = new JTextField();
    private final JLabel searchStatusLabel = new JLabel("Search steps, users, or rules");

    private final JPanel overviewView = new JPanel(new BorderLayout(0, 14));
    private final JPanel stepsView = new JPanel(new BorderLayout(0, 14));
    private final JPanel usersView = new JPanel(new BorderLayout(0, 14));
    private final JPanel constraintsView = new JPanel(new BorderLayout(0, 14));
    private final AuthorisationMatrixPanel matrixPanel = new AuthorisationMatrixPanel();
    private final ConstraintGraphPanel graphPanel = new ConstraintGraphPanel();
    private final JScrollPane overviewScroll = buildScrollableView(overviewView);
    private final JScrollPane stepsScroll = buildScrollableView(stepsView);
    private final JScrollPane usersScroll = buildScrollableView(usersView);
    private final JScrollPane constraintsScroll = buildScrollableView(constraintsView);

    private final JButton overviewButton = buildSelectorButton(TAB_OVERVIEW);
    private final JButton stepsButton = buildSelectorButton(TAB_STEPS);
    private final JButton usersButton = buildSelectorButton(TAB_USERS);
    private final JButton constraintsButton = buildSelectorButton(TAB_CONSTRAINTS);
    private final JButton matrixButton = buildSelectorButton(TAB_MATRIX);
    private final JButton graphButton = buildSelectorButton(TAB_GRAPH);

    private String currentTab = TAB_OVERVIEW;
    private SolverComparisonSummary currentSummary;
    private String selectedStepId;
    private String selectedUserId;
    private String selectedConstraintTitle;

    public WorkflowExplorerPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        selectorRow.setOpaque(false);
        contentHost.setOpaque(false);

        selectorRow.add(overviewButton);
        selectorRow.add(stepsButton);
        selectorRow.add(usersButton);
        selectorRow.add(constraintsButton);
        selectorRow.add(matrixButton);
        selectorRow.add(graphButton);

        overviewButton.addActionListener(event -> selectTab(TAB_OVERVIEW));
        stepsButton.addActionListener(event -> selectTab(TAB_STEPS));
        usersButton.addActionListener(event -> selectTab(TAB_USERS));
        constraintsButton.addActionListener(event -> selectTab(TAB_CONSTRAINTS));
        matrixButton.addActionListener(event -> selectTab(TAB_MATRIX));
        graphButton.addActionListener(event -> selectTab(TAB_GRAPH));

        overviewButton.setToolTipText("Use Overview for the quickest structural reading of the current workflow.");
        stepsButton.setToolTipText("Use Steps to inspect who can perform each step and how constrained each step is.");
        usersButton.setToolTipText("Use Users to inspect which steps each user can reach.");
        constraintsButton.setToolTipText("Use Constraints to read the SoD and BoD rules in plain English.");
        matrixButton.setToolTipText("Use Matrix to scan the full step-by-user authorisation map.");
        graphButton.setToolTipText("Use Graph to inspect the step relationship network under the current constraints.");

        contentHost.add(overviewScroll, TAB_OVERVIEW);
        contentHost.add(stepsScroll, TAB_STEPS);
        contentHost.add(usersScroll, TAB_USERS);
        contentHost.add(constraintsScroll, TAB_CONSTRAINTS);
        contentHost.add(matrixPanel, TAB_MATRIX);
        contentHost.add(graphPanel, TAB_GRAPH);

        styleSearchField();
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                rebuildFilteredViews();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                rebuildFilteredViews();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                rebuildFilteredViews();
            }
        });

        JPanel topControls = new JPanel(new BorderLayout(0, 10));
        topControls.setOpaque(false);
        topControls.add(selectorRow, BorderLayout.NORTH);
        topControls.add(buildSearchRow(), BorderLayout.SOUTH);

        add(topControls, BorderLayout.NORTH);
        add(contentHost, BorderLayout.CENTER);
        selectTab(TAB_OVERVIEW);
    }

    /**
     * Loads a new comparison summary into every explorer view and resets the
     * focused selections so the workflow can be read from a consistent starting
     * point.
     */
    public void showDetails(SolverComparisonSummary summary) {
        currentSummary = summary;
        selectedStepId = summary.getStepDetails().isEmpty() ? null : summary.getStepDetails().get(0).getStepId();
        selectedUserId = summary.getUserDetails().isEmpty() ? null : summary.getUserDetails().get(0).getUserId();
        selectedConstraintTitle = summary.getConstraintDetails().isEmpty() ? null : summary.getConstraintDetails().get(0).getTitle();
        matrixPanel.showMatrix(summary.getMatrixStepHeaders(), summary.getMatrixUserHeaders(), summary.getAuthorisationMatrix());
        graphPanel.showGraph(summary.getStepDetails(), summary.getConstraintDetails());
        applyHighlights();
        rebuildFilteredViews();
        scrollToTop();
        selectTab(TAB_OVERVIEW);
    }

    public void scrollToTop() {
        overviewScroll.getVerticalScrollBar().setValue(0);
        stepsScroll.getVerticalScrollBar().setValue(0);
        usersScroll.getVerticalScrollBar().setValue(0);
        constraintsScroll.getVerticalScrollBar().setValue(0);
    }

    public String getCurrentTab() {
        return currentTab;
    }

    /*
     * Filter and selection refresh pipeline
     * -------------------------------------
     * Search changes do not mutate the underlying summary; they simply rebuild the
     * visible cards from the existing details and then reapply the current visual
     * highlights so selection state stays predictable during exploration.
     */

    private void rebuildFilteredViews() {
        if (currentSummary == null) {
            return;
        }
        rebuildOverview(currentSummary);
        rebuildSteps(currentSummary);
        rebuildUsers(currentSummary);
        rebuildConstraints(currentSummary);
        applyHighlights();
        updateSearchStatus();
    }

    /*
     * Tab rebuilders
     * --------------
     * Each tab reconstructs a lightweight view from the current summary so the UI
     * remains easy to reason about and does not depend on long-lived nested state.
     */

    private void rebuildOverview(SolverComparisonSummary summary) {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        boolean compact = getWidth() > 0 && getWidth() <= 920;
        JPanel topStats = new JPanel(new GridLayout(0, compact ? 2 : 4, 12, 12));
        topStats.setOpaque(false);
        topStats.setAlignmentX(Component.LEFT_ALIGNMENT);
        topStats.add(buildFactCard("Authorisation Links", String.valueOf(summary.getAuthorisationCount()), "Step-user relationships"));
        topStats.add(buildFactCard("SoD Rules", String.valueOf(summary.getSeparationOfDutyCount()), "Different-user constraints"));
        topStats.add(buildFactCard("BoD Rules", String.valueOf(summary.getBindingOfDutyCount()), "Same-user constraints"));
        topStats.add(buildFactCard("Authorisation Density", density(summary), "Used authorisations vs possible links"));
        topStats.add(buildFactCard("Avg Coverage", averageCoverage(summary), "Average authorised users per step"));
        topStats.add(buildFactCard("Tightest Step", tightestStep(summary), tightestStepNote(summary)));
        topStats.add(buildFactCard("Broadest Step", broadestStep(summary), broadestStepNote(summary)));
        topStats.add(buildFactCard("Coverage Leader", coverageLeader(summary), coverageLeaderNote(summary)));

        JPanel lowerGrid = new JPanel(new GridLayout(compact ? 4 : 2, compact ? 1 : 2, 12, 12));
        lowerGrid.setOpaque(false);
        lowerGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        lowerGrid.add(buildNarrativeCard(summary));
        lowerGrid.add(buildEducationCard(summary));
        lowerGrid.add(buildControlPostureCard(summary));
        lowerGrid.add(buildVisualAnalyticsCard(summary));

        content.add(topStats);
        content.add(Box.createVerticalStrut(12));
        content.add(lowerGrid);

        overviewView.removeAll();
        overviewView.add(content, BorderLayout.NORTH);
        overviewView.revalidate();
        overviewView.repaint();
    }

    private void rebuildSteps(SolverComparisonSummary summary) {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(buildTabLead(
                "Workflow Steps",
                "Review each step, click a card to focus it, then jump to Matrix or Graph to see the same step in context."
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        List<WorkflowStepDetail> filtered = filterSteps(summary.getStepDetails());
        if (filtered.isEmpty()) {
            body.add(buildEmptyCard("No matching steps", "Adjust the search term to restore the step list."), BorderLayout.CENTER);
        } else {
            body.add(buildStepGrid(filtered), BorderLayout.CENTER);
            body.add(buildSelectedStepDetail(summary), BorderLayout.SOUTH);
        }
        content.add(body, BorderLayout.CENTER);

        stepsView.removeAll();
        stepsView.add(content, BorderLayout.NORTH);
        stepsView.revalidate();
        stepsView.repaint();
    }

    private void rebuildUsers(SolverComparisonSummary summary) {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(buildTabLead(
                "Workflow Users",
                "Inspect reachable work per user, click a user for depth, then jump to Matrix to test coverage and concentration."
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        List<WorkflowUserDetail> filtered = filterUsers(summary.getUserDetails());
        if (filtered.isEmpty()) {
            body.add(buildEmptyCard("No matching users", "Adjust the search term to restore the user list."), BorderLayout.CENTER);
        } else {
            body.add(buildUserGrid(filtered), BorderLayout.CENTER);
            body.add(buildSelectedUserDetail(summary), BorderLayout.SOUTH);
        }
        content.add(body, BorderLayout.CENTER);

        usersView.removeAll();
        usersView.add(content, BorderLayout.NORTH);
        usersView.revalidate();
        usersView.repaint();
    }

    private void rebuildConstraints(SolverComparisonSummary summary) {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(buildTabLead(
                "Control Rules",
                "Read the active SoD and BoD rules in plain English, then jump to Graph to see which workflow steps they connect."
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        List<WorkflowConstraintDetail> filtered = filterConstraints(summary.getConstraintDetails());
        if (filtered.isEmpty()) {
            body.add(buildEmptyCard("No matching constraints", "Adjust the search term to restore the constraint list."), BorderLayout.CENTER);
        } else {
            body.add(buildConstraintGrid(filtered), BorderLayout.CENTER);
            body.add(buildSelectedConstraintDetail(summary), BorderLayout.SOUTH);
        }
        content.add(body, BorderLayout.CENTER);

        constraintsView.removeAll();
        constraintsView.add(content, BorderLayout.NORTH);
        constraintsView.revalidate();
        constraintsView.repaint();
    }

    private JScrollPane buildScrollableView(JPanel content) {
        content.setOpaque(false);
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(WorkbenchTheme.PANEL);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JComponent buildSearchRow() {
        SurfacePanel row = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 18);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 52));

        JLabel label = new JLabel("Filter Workflow View");
        label.setForeground(WorkbenchTheme.TEXT_FAINT);
        label.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        searchStatusLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        searchStatusLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT);
        searchStatusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        SurfacePanel inputShell = new SurfacePanel(WorkbenchTheme.INPUT, WorkbenchTheme.BORDER, 14);
        inputShell.setLayout(new BorderLayout());
        inputShell.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        inputShell.add(searchField, BorderLayout.CENTER);

        row.add(label, BorderLayout.WEST);
        row.add(inputShell, BorderLayout.CENTER);
        row.add(searchStatusLabel, BorderLayout.EAST);
        return row;
    }

    private void styleSearchField() {
        searchField.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        searchField.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(12f));
        searchField.setForeground(WorkbenchTheme.TEXT);
        searchField.setBackground(WorkbenchTheme.CHROME);
        searchField.setCaretColor(WorkbenchTheme.TEXT);
        searchField.setOpaque(true);
        searchField.setColumns(22);
        searchField.setPreferredSize(new java.awt.Dimension(240, 34));
        searchField.setToolTipText("Filter the current workflow view by title, step, user, or control rule.");
    }

    private List<WorkflowStepDetail> filterSteps(List<WorkflowStepDetail> details) {
        String filter = currentFilter();
        if (filter.isEmpty()) {
            return details;
        }
        List<WorkflowStepDetail> filtered = new ArrayList<WorkflowStepDetail>();
        for (WorkflowStepDetail detail : details) {
            String haystack = (detail.getStepId() + " " + detail.getAuthorisedUsers()).toLowerCase(Locale.UK);
            if (haystack.contains(filter)) {
                filtered.add(detail);
            }
        }
        return filtered;
    }

    private List<WorkflowUserDetail> filterUsers(List<WorkflowUserDetail> details) {
        String filter = currentFilter();
        if (filter.isEmpty()) {
            return details;
        }
        List<WorkflowUserDetail> filtered = new ArrayList<WorkflowUserDetail>();
        for (WorkflowUserDetail detail : details) {
            String haystack = (detail.getUserId() + " " + detail.getReachableSteps()).toLowerCase(Locale.UK);
            if (haystack.contains(filter)) {
                filtered.add(detail);
            }
        }
        return filtered;
    }

    private List<WorkflowConstraintDetail> filterConstraints(List<WorkflowConstraintDetail> details) {
        String filter = currentFilter();
        if (filter.isEmpty()) {
            return details;
        }
        List<WorkflowConstraintDetail> filtered = new ArrayList<WorkflowConstraintDetail>();
        for (WorkflowConstraintDetail detail : details) {
            String haystack = (detail.getKind() + " " + detail.getTitle() + " " + detail.getDescription()).toLowerCase(Locale.UK);
            if (haystack.contains(filter)) {
                filtered.add(detail);
            }
        }
        return filtered;
    }

    private String currentFilter() {
        return searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.UK);
    }

    private void updateSearchStatus() {
        if (currentSummary == null) {
            searchStatusLabel.setText("No workflow loaded");
            return;
        }
        if (TAB_STEPS.equals(currentTab)) {
            searchStatusLabel.setText(filterSteps(currentSummary.getStepDetails()).size() + " steps shown");
        } else if (TAB_USERS.equals(currentTab)) {
            searchStatusLabel.setText(filterUsers(currentSummary.getUserDetails()).size() + " users shown");
        } else if (TAB_CONSTRAINTS.equals(currentTab)) {
            searchStatusLabel.setText(filterConstraints(currentSummary.getConstraintDetails()).size() + " rules shown");
        } else if (TAB_MATRIX.equals(currentTab)) {
            searchStatusLabel.setText("Highlights follow selected steps and users");
        } else if (TAB_GRAPH.equals(currentTab)) {
            searchStatusLabel.setText("Click a node to inspect connected rules");
        } else {
            searchStatusLabel.setText("Use search on Steps, Users, or Constraints");
        }
    }

    private JComponent buildStepGrid(List<WorkflowStepDetail> details) {
        JPanel grid = new JPanel(new GridLayout(0, useSingleColumnCards(details.size()) ? 1 : 2, 12, 12));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (WorkflowStepDetail detail : details) {
            grid.add(buildStepCard(detail));
        }
        return grid;
    }

    private JComponent buildUserGrid(List<WorkflowUserDetail> details) {
        JPanel grid = new JPanel(new GridLayout(0, useSingleColumnCards(details.size()) ? 1 : 2, 12, 12));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (WorkflowUserDetail detail : details) {
            grid.add(buildUserCard(detail));
        }
        return grid;
    }

    private JComponent buildConstraintGrid(List<WorkflowConstraintDetail> details) {
        JPanel grid = new JPanel(new GridLayout(0, 1, 0, 12));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (WorkflowConstraintDetail detail : details) {
            grid.add(buildConstraintCard(detail));
        }
        return grid;
    }

    /*
     * Interactive drill-down cards
     * ----------------------------
     * The cards act as both summaries and navigation handles: clicking a step,
     * user, or constraint updates the focused detail section and the matrix/graph
     * highlights without leaving the current tab.
     */

    private JComponent buildStepCard(WorkflowStepDetail detail) {
        SurfacePanel card = new SurfacePanel(isSelectedStep(detail.getStepId()) ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.PANEL_ALT,
                isSelectedStep(detail.getStepId()) ? WorkbenchTheme.ACCENT : WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel title = new JLabel(detail.getStepId());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JPanel signals = new JPanel(new GridLayout(1, 2, 8, 0));
        signals.setOpaque(false);
        signals.add(buildMiniSignal("Authorised Users", String.valueOf(detail.getAuthorisedUsers().size())));
        signals.add(buildMiniSignal("Linked Rules", String.valueOf(detail.getLinkedConstraintCount())));

        JTextArea body = buildBodyArea(joinList(detail.getAuthorisedUsers(), "No users are authorised for this step."));
        body.setRows(3);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(buildInteractiveCue("Focus"), BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(signals, BorderLayout.SOUTH);
        wireClickable(card, () -> selectStep(detail.getStepId()));
        return card;
    }

    private JComponent buildUserCard(WorkflowUserDetail detail) {
        SurfacePanel card = new SurfacePanel(isSelectedUser(detail.getUserId()) ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.PANEL_ALT,
                isSelectedUser(detail.getUserId()) ? WorkbenchTheme.ACCENT : WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel title = new JLabel(detail.getUserId());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JPanel signals = new JPanel(new GridLayout(1, 2, 8, 0));
        signals.setOpaque(false);
        signals.add(buildMiniSignal("Reachable Steps", String.valueOf(detail.getReachableSteps().size())));
        signals.add(buildMiniSignal("Coverage %", coveragePercent(detail, currentSummary)));

        JTextArea body = buildBodyArea(joinList(detail.getReachableSteps(), "This user is not authorised for any workflow step."));
        body.setRows(3);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(buildInteractiveCue("Focus"), BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(signals, BorderLayout.SOUTH);
        wireClickable(card, () -> selectUser(detail.getUserId()));
        return card;
    }

    private JComponent buildConstraintCard(WorkflowConstraintDetail detail) {
        SurfacePanel card = new SurfacePanel(isSelectedConstraint(detail.getTitle()) ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.PANEL_ALT,
                isSelectedConstraint(detail.getTitle()) ? WorkbenchTheme.ACCENT : WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel badge = new JLabel(detail.getKind());
        badge.setOpaque(true);
        badge.setBackground("Separation of Duty".equals(detail.getKind()) ? WorkbenchTheme.SOLVER_ACCENT : WorkbenchTheme.WORKFLOW_ACCENT);
        badge.setForeground(java.awt.Color.WHITE);
        badge.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel title = new JLabel(detail.getTitle());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 14f));

        JTextArea body = buildBodyArea(detail.getDescription());
        body.setRows(3);
        body.setAlignmentX(Component.LEFT_ALIGNMENT);

        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JComponent focusCue = buildInteractiveCue("Focus");
        focusCue.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(badge);
        top.add(Box.createVerticalStrut(8));
        top.add(title);
        top.add(Box.createVerticalStrut(6));
        top.add(focusCue);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        wireClickable(card, () -> selectConstraint(detail));
        return card;
    }

    private void wireClickable(JComponent card, Runnable action) {
        MouseAdapter listener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                action.run();
            }
        };
        attachClickListener(card, listener);
    }

    private void attachClickListener(Component component, MouseListener listener) {
        component.addMouseListener(listener);
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents()) {
                attachClickListener(child, listener);
            }
        }
    }

    private JComponent buildSelectedStepDetail(SolverComparisonSummary summary) {
        WorkflowStepDetail detail = findSelectedStep(summary);
        if (detail == null) {
            return buildEmptyCard("No selected step", "Click a step card to inspect it in more detail.");
        }

        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Selected Step: " + detail.getStepId());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JPanel metrics = new JPanel(new GridLayout(1, 3, 8, 0));
        metrics.setOpaque(false);
        metrics.add(buildMiniSignal("Authorised Users", String.valueOf(detail.getAuthorisedUsers().size())));
        metrics.add(buildMiniSignal("Linked Rules", String.valueOf(detail.getLinkedConstraintCount())));
        metrics.add(buildMiniSignal("Coverage", densityForStep(summary, detail.getStepId())));

        JTextArea body = buildBodyArea(
                "Authorised users: " + joinInline(detail.getAuthorisedUsers()) + System.lineSeparator() + System.lineSeparator()
                        + "Use Matrix to see row-level authorisation coverage and Graph to inspect connected control rules."
        );

        card.add(title, BorderLayout.NORTH);
        card.add(metrics, BorderLayout.CENTER);
        card.add(body, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildSelectedUserDetail(SolverComparisonSummary summary) {
        WorkflowUserDetail detail = findSelectedUser(summary);
        if (detail == null) {
            return buildEmptyCard("No selected user", "Click a user card to inspect reachable steps and concentration more closely.");
        }

        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Selected User: " + detail.getUserId());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JPanel metrics = new JPanel(new GridLayout(1, 3, 8, 0));
        metrics.setOpaque(false);
        metrics.add(buildMiniSignal("Reachable Steps", String.valueOf(detail.getReachableSteps().size())));
        metrics.add(buildMiniSignal("Coverage %", coveragePercent(detail, summary)));
        metrics.add(buildMiniSignal("Posture", userPosture(detail, summary)));

        JTextArea body = buildBodyArea(
                "Reachable steps: " + joinInline(detail.getReachableSteps()) + System.lineSeparator() + System.lineSeparator()
                        + "Use Matrix to highlight this user's coverage and check whether responsibility is overly concentrated."
        );

        card.add(title, BorderLayout.NORTH);
        card.add(metrics, BorderLayout.CENTER);
        card.add(body, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildSelectedConstraintDetail(SolverComparisonSummary summary) {
        WorkflowConstraintDetail detail = findSelectedConstraint(summary);
        if (detail == null) {
            return buildEmptyCard("No selected rule", "Click a control rule to inspect its endpoints and relation on the graph.");
        }

        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Selected Rule: " + detail.getTitle());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JPanel metrics = new JPanel(new GridLayout(1, 2, 8, 0));
        metrics.setOpaque(false);
        metrics.add(buildMiniSignal("Rule Type", detail.getKind()));
        metrics.add(buildMiniSignal("Endpoints", detail.getFirstStepId() + " / " + detail.getSecondStepId()));

        JTextArea body = buildBodyArea(detail.getDescription() + System.lineSeparator() + System.lineSeparator()
                + "Open Graph to inspect how this rule connects the workflow structure visually.");

        card.add(title, BorderLayout.NORTH);
        card.add(metrics, BorderLayout.CENTER);
        card.add(body, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildTabLead(String title, String subtitle) {
        SurfacePanel lead = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 18);
        lead.setLayout(new BorderLayout(0, 6));
        lead.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        lead.setAlignmentX(Component.LEFT_ALIGNMENT);
        lead.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 106));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 16f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea subtitleLabel = buildBodyArea(subtitle);
        subtitleLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitleLabel.setFont(WorkbenchTheme.LABEL_FONT);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel cueLabel = new JLabel(tabCue(title));
        cueLabel.setForeground(WorkbenchTheme.WORKFLOW_ACCENT);
        cueLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        cueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(titleLabel);
        stack.add(Box.createVerticalStrut(4));
        stack.add(subtitleLabel);
        stack.add(Box.createVerticalStrut(6));
        stack.add(cueLabel);

        lead.add(stack, BorderLayout.CENTER);
        return lead;
    }

    private boolean useSingleColumnCards(int itemCount) {
        return getWidth() > 0 && getWidth() <= 980 || itemCount <= 1;
    }

    private JComponent buildMiniSignal(String label, String value) {
        SurfacePanel signal = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 14);
        signal.setLayout(new BorderLayout(6, 0));
        signal.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));

        JLabel labelView = new JLabel(label);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JLabel valueView = new JLabel(value);
        valueView.setForeground(WorkbenchTheme.TEXT);
        valueView.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        valueView.setHorizontalAlignment(JLabel.RIGHT);

        signal.add(labelView, BorderLayout.WEST);
        signal.add(valueView, BorderLayout.EAST);
        return signal;
    }

    private JComponent buildFactCard(String label, String value, String note) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel labelView = new JLabel(label);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.LABEL_FONT);
        labelView.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueView = new JLabel(toHtml(value));
        valueView.setForeground(WorkbenchTheme.TEXT);
        valueView.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 14f));
        valueView.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel noteView = new JLabel(toHtml(note));
        noteView.setForeground(WorkbenchTheme.TEXT_MUTED);
        noteView.setFont(WorkbenchTheme.SMALL_LABEL_FONT);
        noteView.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(labelView);
        card.add(Box.createVerticalStrut(6));
        card.add(valueView);
        card.add(Box.createVerticalStrut(6));
        card.add(noteView);
        return card;
    }

    private JComponent buildNarrativeCard(SolverComparisonSummary summary) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Workflow Brief");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JTextArea body = buildBodyArea(
                "Source: " + summary.getSourceLabel() + System.lineSeparator() + System.lineSeparator()
                        + summary.getDescription() + System.lineSeparator() + System.lineSeparator()
                        + "Overall result: " + summary.getOverallStatus() + "."
        );

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildEducationCard(SolverComparisonSummary summary) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Workflow Orientation");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JTextArea body = buildBodyArea(
                "Focus: " + summary.getScenarioConcept() + System.lineSeparator() + System.lineSeparator()
                        + "Expected read: " + summary.getExpectedOutcome() + System.lineSeparator() + System.lineSeparator()
                        + summary.getTeachingNote()
        );

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildControlPostureCard(SolverComparisonSummary summary) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Control Posture");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        StringBuilder builder = new StringBuilder();
        builder.append("Authorisation density: ").append(density(summary))
                .append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Average coverage per step: ").append(averageCoverage(summary)).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Constraint posture: ");
        if (summary.getSeparationOfDutyCount() > 0 && summary.getBindingOfDutyCount() > 0) {
            builder.append("mixed separation and binding controls");
        } else if (summary.getSeparationOfDutyCount() > 0) {
            builder.append("separation-focused controls");
        } else if (summary.getBindingOfDutyCount() > 0) {
            builder.append("binding-focused controls");
        } else {
            builder.append("no explicit duty controls");
        }
        builder.append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Use Matrix, Graph, and Analysis together when you need to explain why a workflow is structurally balanced or fragile.");

        JTextArea body = buildBodyArea(builder.toString());

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildVisualAnalyticsCard(SolverComparisonSummary summary) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Visual Signals");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(buildMeter("Authorisation Density", percentage(summary.getAuthorisationCount(),
                Math.max(1, summary.getStepCount() * summary.getUserCount())), WorkbenchTheme.SOLVER_ACCENT));
        stack.add(Box.createVerticalStrut(8));
        stack.add(buildMeter("SoD Share", percentage(summary.getSeparationOfDutyCount(),
                Math.max(1, summary.getConstraintCount())), WorkbenchTheme.SOLVER_ACCENT));
        stack.add(Box.createVerticalStrut(8));
        stack.add(buildMeter("BoD Share", percentage(summary.getBindingOfDutyCount(),
                Math.max(1, summary.getConstraintCount())), WorkbenchTheme.WORKFLOW_ACCENT));
        stack.add(Box.createVerticalStrut(8));
        stack.add(buildMeter("Coverage Breadth", percentage(Math.min(summary.getAuthorisationCount(), summary.getStepCount() * 3),
                Math.max(1, summary.getStepCount() * 3)), WorkbenchTheme.INFO));

        card.add(title, BorderLayout.NORTH);
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildEmptyCard(String title, String description) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));
        JTextArea body = buildBodyArea(description);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildMeter(String label, int percent, java.awt.Color color) {
        JPanel row = new JPanel(new BorderLayout(8, 6));
        row.setOpaque(false);

        JLabel labelView = new JLabel(label);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.8f));

        JLabel valueView = new JLabel(percent + "%");
        valueView.setForeground(WorkbenchTheme.TEXT);
        valueView.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.8f));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(labelView, BorderLayout.WEST);
        top.add(valueView, BorderLayout.EAST);

        SurfacePanel track = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 10);
        track.setLayout(new BorderLayout());
        track.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        track.setPreferredSize(new java.awt.Dimension(0, 12));

        JPanel fill = new JPanel();
        fill.setOpaque(true);
        fill.setBackground(color);
        int width = Math.max(24, Math.min(100, percent));
        fill.setPreferredSize(new java.awt.Dimension(width, 12));
        track.add(fill, BorderLayout.WEST);

        row.add(top, BorderLayout.NORTH);
        row.add(track, BorderLayout.CENTER);
        return row;
    }

    private int percentage(int numerator, int denominator) {
        if (denominator <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(100, (int) Math.round((100.0 * numerator) / denominator)));
    }

    private JComponent buildInteractiveCue(String text) {
        JLabel cue = new JLabel(text);
        cue.setOpaque(true);
        cue.setForeground(java.awt.Color.WHITE);
        cue.setBackground(WorkbenchTheme.ANALYSIS_ACCENT);
        cue.setAlignmentX(Component.LEFT_ALIGNMENT);
        cue.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10f));
        cue.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        return cue;
    }

    private JTextArea buildBodyArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        area.setForeground(WorkbenchTheme.TEXT_MUTED);
        area.setFont(WorkbenchTheme.BODY_FONT);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    private void selectStep(String stepId) {
        selectedStepId = stepId;
        applyHighlights();
        rebuildFilteredViews();
    }

    private void selectUser(String userId) {
        selectedUserId = userId;
        applyHighlights();
        rebuildFilteredViews();
    }

    private void selectConstraint(WorkflowConstraintDetail detail) {
        selectedConstraintTitle = detail.getTitle();
        selectedStepId = detail.getFirstStepId();
        applyHighlights();
        rebuildFilteredViews();
    }

    /*
     * Shared highlighting
     * -------------------
     * Matrix and graph highlights are derived from the same selected ids used by
     * the cards below, which keeps the different visual views aligned while the
     * user drills into one workflow element at a time.
     */

    private void applyHighlights() {
        matrixPanel.clearHighlights();
        if (selectedStepId != null) {
            matrixPanel.highlightStep(selectedStepId);
            graphPanel.highlightStep(selectedStepId);
        }
        if (selectedUserId != null) {
            matrixPanel.highlightUser(selectedUserId);
        }
    }

    private WorkflowStepDetail findSelectedStep(SolverComparisonSummary summary) {
        for (WorkflowStepDetail detail : summary.getStepDetails()) {
            if (detail.getStepId().equals(selectedStepId)) {
                return detail;
            }
        }
        return summary.getStepDetails().isEmpty() ? null : summary.getStepDetails().get(0);
    }

    private WorkflowUserDetail findSelectedUser(SolverComparisonSummary summary) {
        for (WorkflowUserDetail detail : summary.getUserDetails()) {
            if (detail.getUserId().equals(selectedUserId)) {
                return detail;
            }
        }
        return summary.getUserDetails().isEmpty() ? null : summary.getUserDetails().get(0);
    }

    private WorkflowConstraintDetail findSelectedConstraint(SolverComparisonSummary summary) {
        for (WorkflowConstraintDetail detail : summary.getConstraintDetails()) {
            if (detail.getTitle().equals(selectedConstraintTitle)) {
                return detail;
            }
        }
        return summary.getConstraintDetails().isEmpty() ? null : summary.getConstraintDetails().get(0);
    }

    private boolean isSelectedStep(String stepId) {
        return stepId != null && stepId.equals(selectedStepId);
    }

    private boolean isSelectedUser(String userId) {
        return userId != null && userId.equals(selectedUserId);
    }

    private boolean isSelectedConstraint(String title) {
        return title != null && title.equals(selectedConstraintTitle);
    }

    private String density(SolverComparisonSummary summary) {
        if (summary.getStepCount() == 0 || summary.getUserCount() == 0) {
            return "0%";
        }
        double density = (100.0 * summary.getAuthorisationCount()) / (summary.getStepCount() * summary.getUserCount());
        return String.format(Locale.UK, "%.0f%%", density);
    }

    private String averageCoverage(SolverComparisonSummary summary) {
        if (summary.getStepCount() == 0) {
            return "0.0";
        }
        double average = (1.0 * summary.getAuthorisationCount()) / summary.getStepCount();
        return String.format(Locale.UK, "%.1f users", average);
    }

    private String densityForStep(SolverComparisonSummary summary, String stepId) {
        WorkflowStepDetail detail = findSelectedStep(summary);
        if (detail == null || summary.getUserCount() == 0) {
            return "0%";
        }
        double value = (100.0 * detail.getAuthorisedUsers().size()) / summary.getUserCount();
        return String.format(Locale.UK, "%.0f%%", value);
    }

    private String coveragePercent(WorkflowUserDetail detail, SolverComparisonSummary summary) {
        if (summary == null || summary.getStepCount() == 0) {
            return "0%";
        }
        double value = (100.0 * detail.getReachableSteps().size()) / summary.getStepCount();
        return String.format(Locale.UK, "%.0f%%", value);
    }

    private String userPosture(WorkflowUserDetail detail, SolverComparisonSummary summary) {
        if (summary == null) {
            return "n/a";
        }
        if (detail.getReachableSteps().size() >= Math.max(2, summary.getStepCount() - 1)) {
            return "Centralised";
        }
        if (detail.getReachableSteps().size() <= 1) {
            return "Narrow";
        }
        return "Balanced";
    }

    private String tightestStep(SolverComparisonSummary summary) {
        WorkflowStepDetail best = null;
        for (WorkflowStepDetail detail : summary.getStepDetails()) {
            if (best == null || detail.getAuthorisedUsers().size() < best.getAuthorisedUsers().size()) {
                best = detail;
            }
        }
        return best == null ? "n/a" : best.getStepId();
    }

    private String tightestStepNote(SolverComparisonSummary summary) {
        WorkflowStepDetail best = null;
        for (WorkflowStepDetail detail : summary.getStepDetails()) {
            if (best == null || detail.getAuthorisedUsers().size() < best.getAuthorisedUsers().size()) {
                best = detail;
            }
        }
        return best == null ? "No step data available" : best.getAuthorisedUsers().size() + " authorised users";
    }

    private String broadestStep(SolverComparisonSummary summary) {
        WorkflowStepDetail best = null;
        for (WorkflowStepDetail detail : summary.getStepDetails()) {
            if (best == null || detail.getAuthorisedUsers().size() > best.getAuthorisedUsers().size()) {
                best = detail;
            }
        }
        return best == null ? "n/a" : best.getStepId();
    }

    private String broadestStepNote(SolverComparisonSummary summary) {
        WorkflowStepDetail best = null;
        for (WorkflowStepDetail detail : summary.getStepDetails()) {
            if (best == null || detail.getAuthorisedUsers().size() > best.getAuthorisedUsers().size()) {
                best = detail;
            }
        }
        return best == null ? "No step data available" : best.getAuthorisedUsers().size() + " authorised users";
    }

    private String coverageLeader(SolverComparisonSummary summary) {
        WorkflowUserDetail best = null;
        for (WorkflowUserDetail detail : summary.getUserDetails()) {
            if (best == null || detail.getReachableSteps().size() > best.getReachableSteps().size()) {
                best = detail;
            }
        }
        return best == null ? "n/a" : best.getUserId();
    }

    private String coverageLeaderNote(SolverComparisonSummary summary) {
        WorkflowUserDetail best = null;
        for (WorkflowUserDetail detail : summary.getUserDetails()) {
            if (best == null || detail.getReachableSteps().size() > best.getReachableSteps().size()) {
                best = detail;
            }
        }
        return best == null ? "No user coverage data available" : best.getReachableSteps().size() + " reachable steps";
    }

    private String joinList(List<String> items, String emptyMessage) {
        if (items.isEmpty()) {
            return emptyMessage;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(System.lineSeparator());
            }
            builder.append("- ").append(items.get(i));
        }
        return builder.toString();
    }

    private String joinInline(List<String> items) {
        if (items.isEmpty()) {
            return "none";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(items.get(i));
        }
        return builder.toString();
    }

    private String toHtml(String text) {
        return "<html><body style='width:160px'>" + text + "</body></html>";
    }

    private JButton buildSelectorButton(String label) {
        JButton button = new JButton(label);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        button.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 11f));
        button.setForeground(WorkbenchTheme.TEXT_MUTED);
        button.setBackground(WorkbenchTheme.OUTLINE_BUTTON);
        button.setAlignmentY(Component.CENTER_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Switches the visible explorer tab and keeps the selector styling in sync
     * with the active card in the content host.
     */
    private void selectTab(String key) {
        currentTab = key;
        ((CardLayout) contentHost.getLayout()).show(contentHost, key);
        updateButtonState(overviewButton, TAB_OVERVIEW.equals(key));
        updateButtonState(stepsButton, TAB_STEPS.equals(key));
        updateButtonState(usersButton, TAB_USERS.equals(key));
        updateButtonState(constraintsButton, TAB_CONSTRAINTS.equals(key));
        updateButtonState(matrixButton, TAB_MATRIX.equals(key));
        updateButtonState(graphButton, TAB_GRAPH.equals(key));
        updateSearchStatus();
    }

    private void updateButtonState(JButton button, boolean active) {
        button.setBackground(active ? tabAccent(button.getText()) : WorkbenchTheme.OUTLINE_BUTTON);
        button.setForeground(active ? java.awt.Color.WHITE : WorkbenchTheme.TEXT_MUTED);
    }

    private String tabCue(String title) {
        if ("Workflow Steps".equals(title)) {
            return "Click a step card, then jump to Matrix or Graph for visual confirmation.";
        }
        if ("Workflow Users".equals(title)) {
            return "Click a user card to highlight the same coverage inside the authorisation matrix.";
        }
        if ("Control Rules".equals(title)) {
            return "Click a rule card, then open Graph to see the connected control relationship.";
        }
        return "Use this view to move from structure into evidence and analysis without losing context.";
    }

    private java.awt.Color tabAccent(String label) {
        if (TAB_MATRIX.equals(label)) {
            return WorkbenchTheme.SOLVER_ACCENT;
        }
        if (TAB_GRAPH.equals(label)) {
            return WorkbenchTheme.ANALYSIS_ACCENT;
        }
        if (TAB_CONSTRAINTS.equals(label)) {
            return WorkbenchTheme.ERROR;
        }
        if (TAB_USERS.equals(label)) {
            return WorkbenchTheme.WORKFLOW_ACCENT;
        }
        return WorkbenchTheme.ACCENT;
    }
}
