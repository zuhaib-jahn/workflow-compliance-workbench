package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Point;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.zuhaibjahn.workflow.demo.FinanceWorkflowScenarios;
import com.zuhaibjahn.workflow.demo.WorkflowScenario;

/**
 * Main Swing window for the finance workflow compliance workbench.
 *
 * The frame keeps the long-lived product shell alive while different workflow
 * sources are loaded into the same analysis surface. Its main job is to route
 * users from the calmer start page into the workflow, solver, and analysis
 * pages without mixing the heavier comparison logic into the Swing event code.
 */
public final class WorkbenchFrame extends JFrame {
    private static final String PAGE_START = "Start";
    private static final String PAGE_OVERVIEW = "Dashboard";
    private static final String PAGE_WORKFLOW = "Workflow";
    private static final String PAGE_SOLVERS = "Solvers";
    private static final String PAGE_ANALYSIS = "Analysis";
    private static final String SOLVER_VIEW_OVERVIEW = "Overview";
    private static final String SOLVER_VIEW_ASSIGNMENTS = "Assignments";
    private static boolean welcomeShown;

    private final SolverComparisonService comparisonService = new SolverComparisonService();
    private final SavedWorkflowStore savedWorkflowStore = new SavedWorkflowStore();
    private final List<WorkflowScenario> scenarios = new FinanceWorkflowScenarios().defaultScenarios();
    private final List<ScenarioSelectionButton> scenarioButtons = new ArrayList<ScenarioSelectionButton>();
    private WorkflowScenario selectedScenario;
    private SolverComparisonSummary currentSummary;

    private final JTextArea sourceValueArea = createBodyText("Built-in finance scenario");
    private final JTextArea sourceMetaArea = createBodyText("Concept, expected outcome, and workflow posture will appear here.");
    private final JTextArea titleArea = createBodyText("Finance Workflow Compliance Workbench");
    private final JTextArea descriptionArea = createBodyText("Select a workflow and compare the solver results.");
    private final JTextArea lessonArea = createBodyText("Concept and expected outcome will appear here.");
    private final JTextArea nextStepArea = createBodyText("Recommended next steps will appear here.");
    private final JTextArea takeawayArea = createBodyText("Analyst takeaway will appear here.");
    private final JLabel headerContextLabel = new JLabel("Choose a scenario or open a .wsp file to begin.");
    private final JLabel statusBadge = new JLabel("READY", SwingConstants.CENTER);
    private final JTextArea agreementArea = createBodyText("Compare the three solver strategies from one desktop workbench.");
    private final JTextArea solverHighlightsArea = createBodyText("Run a workflow comparison to generate solver-specific notes.");
    private final JTextField scenarioFilterField = new JTextField();
    private final JLabel scenarioFilterStatus = new JLabel("9 curated scenarios");
    private final JPanel scenarioOptionsPanel = new JPanel();
    private final JPanel sourceTagPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JPanel summaryMetaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JPanel headerActionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final JPanel startActionsPanel = new JPanel();
    private final JTextArea scenarioPreviewArea = createBodyText("Select a scenario to see what it teaches before you load it.");
    private final JPanel scenarioPreviewTags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JPanel scenarioFacetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final List<JButton> scenarioFacetButtons = new ArrayList<JButton>();
    private String activeScenarioFacet = "All";

    private final JPanel dashboardTopSummaryPanel = new JPanel();
    private final JPanel dashboardGuidancePanel = new JPanel();
    private final JPanel dashboardActionPanel = new JPanel();
    private final JPanel statsPanel = new JPanel();
    private final RiskBadgeStripPanel dashboardRiskStripPanel = new RiskBadgeStripPanel();
    private final JPanel dashboardSolverCardsPanel = new JPanel();
    private final JScrollPane dashboardScrollPane = new JScrollPane();
    private final JScrollPane sidebarScrollPane = new JScrollPane();
    private final JPanel solverCardsPanel = new JPanel();
    private final JPanel solverOverviewLowerRow = new JPanel();
    private final JScrollPane solverOverviewScrollPane = new JScrollPane();
    private final JScrollPane solverReadoutScrollPane = new JScrollPane();
    private final SolverComparisonTablePanel solverComparisonTablePanel = new SolverComparisonTablePanel(
            "Solver Evidence Grid",
            "Review runtime, search effort, solver role, and assignment availability side by side."
    );
    private final JComponent solverHighlightCard = buildSolverHighlightCard();

    private final AssignmentViewerPanel assignmentViewerPanel = new AssignmentViewerPanel();
    private final WorkflowExplorerPanel workflowExplorerPanel = new WorkflowExplorerPanel();
    private final InsightBoardPanel insightBoardPanel = new InsightBoardPanel();
    private final JPanel pageHost = new JPanel(new CardLayout());
    private final JPanel solverDetailHost = new JPanel(new CardLayout());
    private JComponent sidebarComponent;
    private JComponent pageNavigationComponent;
    private final WorkbenchSectionButton overviewButton = new WorkbenchSectionButton(PAGE_OVERVIEW, WorkbenchTheme.DASHBOARD_ACCENT);
    private final WorkbenchSectionButton workflowButton = new WorkbenchSectionButton(PAGE_WORKFLOW, WorkbenchTheme.WORKFLOW_ACCENT);
    private final WorkbenchSectionButton solversButton = new WorkbenchSectionButton(PAGE_SOLVERS, WorkbenchTheme.SOLVER_ACCENT);
    private final WorkbenchSectionButton analysisButton = new WorkbenchSectionButton(PAGE_ANALYSIS, WorkbenchTheme.ANALYSIS_ACCENT);
    private final WorkbenchSectionButton solverOverviewButton = new WorkbenchSectionButton(SOLVER_VIEW_OVERVIEW, WorkbenchTheme.SOLVER_ACCENT);
    private final WorkbenchSectionButton solverAssignmentsButton = new WorkbenchSectionButton(SOLVER_VIEW_ASSIGNMENTS, WorkbenchTheme.ACCENT);
    private final WorkbenchButton guideButton = new WorkbenchButton("Open Guide", false);
    private final WorkbenchButton exportButton = new WorkbenchButton("Export Analyst Brief", false);
    private final WorkbenchButton walkthroughButton = new WorkbenchButton("Demo Tour", false);
    private final WorkbenchButton workflowActionButton = new WorkbenchButton("Inspect Structure", false);
    private final WorkbenchButton solverActionButton = new WorkbenchButton("Review Solver Evidence", false);
    private final WorkbenchButton analysisActionButton = new WorkbenchButton("Read Analysis", false);
    private final WorkbenchButton copyBriefButton = new WorkbenchButton("Copy Analyst Brief", false);
    private String currentPage = PAGE_START;
    private String currentSolverView = SOLVER_VIEW_OVERVIEW;

    // The window keeps one live summary and simply refreshes the relevant cards
    // as the user moves between pages, rather than rebuilding the whole shell on
    // every navigation or workflow-load action.

    /**
     * Builds the GUI window and loads the first built-in scenario.
     */
    public WorkbenchFrame() {
        super("Finance Workflow Compliance Workbench");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.min(1280, screen.width - 48);
        int height = Math.min(860, screen.height - 48);
        setSize(new Dimension(width, height));
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(WorkbenchTheme.BACKGROUND);
        setLayout(new BorderLayout(12, 12));

        dashboardTopSummaryPanel.setOpaque(false);
        dashboardGuidancePanel.setOpaque(false);
        dashboardActionPanel.setOpaque(false);
        statsPanel.setOpaque(false);
        dashboardSolverCardsPanel.setOpaque(false);
        dashboardSolverCardsPanel.setLayout(new BoxLayout(dashboardSolverCardsPanel, BoxLayout.Y_AXIS));
        solverCardsPanel.setOpaque(false);
        solverOverviewLowerRow.setOpaque(false);
        pageHost.setOpaque(false);
        sourceTagPanel.setOpaque(false);
        summaryMetaPanel.setOpaque(false);
        selectedScenario = scenarios.get(0);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        installHelpShortcuts();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                if (currentSummary != null) {
                    showSummary(currentSummary);
                }
            }
        });
        SwingUtilities.invokeLater(() -> {
            showPage(PAGE_START);
            updateLoadedUiState();
        });
    }

    /*
     * Header and shell construction
     * -----------------------------
     * The header stays visible on every page so the workbench always has a clear
     * identity, quick export/demo actions, and lightweight context about the
     * currently loaded workflow.
     */

    private JComponent buildHeader() {
        SurfacePanel header = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 28);
        header.setLayout(new BorderLayout(16, 16));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel left = new JPanel(new BorderLayout(12, 0));
        left.setOpaque(false);
        left.add(new WorkbenchMark(), BorderLayout.WEST);

        JLabel title = new JLabel("Finance Workflow Compliance Workbench");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.TITLE_FONT);

        JLabel subtitle = new JLabel("Governance-ready workflow analysis across baseline, pattern-guided, and SAT-based solving.");
        subtitle.setForeground(WorkbenchTheme.TEXT_MUTED);
        subtitle.setFont(WorkbenchTheme.SUBTITLE_FONT);

        headerContextLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        headerContextLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(title);
        stack.add(Box.createVerticalStrut(6));
        stack.add(subtitle);
        stack.add(Box.createVerticalStrut(6));
        stack.add(headerContextLabel);
        left.add(stack, BorderLayout.CENTER);

        guideButton.setPreferredSize(new Dimension(136, 38));
        guideButton.setMaximumSize(new Dimension(136, 38));
        guideButton.setToolTipText("Open a guide for the current page. Press F1 anywhere in the workbench.");
        guideButton.addActionListener(event -> openContextGuide());

        exportButton.setPreferredSize(new Dimension(168, 38));
        exportButton.setMaximumSize(new Dimension(168, 38));
        exportButton.setToolTipText("Export the current workflow as an analyst brief for reports, notes, demos, or appendices.");
        exportButton.addActionListener(event -> exportCurrentSummary());

        walkthroughButton.setPreferredSize(new Dimension(136, 38));
        walkthroughButton.setMaximumSize(new Dimension(136, 38));
        walkthroughButton.setToolTipText("Open the guided walkthrough used for first-time onboarding and demo support.");
        walkthroughButton.addActionListener(event -> showWelcomeWalkthroughIfNeeded(true));

        JLabel pill = new JLabel("Analyst Console", SwingConstants.CENTER);
        pill.setOpaque(true);
        pill.setBackground(WorkbenchTheme.PANEL_ALT);
        pill.setForeground(WorkbenchTheme.ACCENT);
        pill.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 12f));
        pill.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));

        headerActionsPanel.setOpaque(false);
        refreshHeaderActions();

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setOpaque(false);
        right.add(pill, BorderLayout.NORTH);
        right.add(headerActionsPanel, BorderLayout.CENTER);

        header.add(left, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        wrapper.add(header, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildBody() {
        JPanel shell = new JPanel(new BorderLayout(10, 10));
        shell.setOpaque(false);
        shell.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        sidebarComponent = buildSidebar();
        shell.add(sidebarComponent, BorderLayout.WEST);
        shell.add(buildMainContent(), BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(shell, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildSidebar() {
        SurfacePanel sidebar = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 28);
        sidebar.setPreferredSize(new Dimension(300, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 16, 18, 16));

        JLabel heading = new JLabel("Scenario Library");
        heading.setForeground(WorkbenchTheme.TEXT);
        heading.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 15f));
        heading.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JPanel headingRow = new JPanel(new BorderLayout(8, 0));
        headingRow.setOpaque(false);
        headingRow.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        headingRow.add(new WorkbenchMark(), BorderLayout.WEST);
        headingRow.add(heading, BorderLayout.CENTER);

        JTextArea helper = createBodyText(
                "Open a curated scenario, reopen a saved workflow, compose a new one, or import a .wsp file."
        );
        helper.setForeground(WorkbenchTheme.TEXT_MUTED);
        helper.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        WorkbenchButton composeButton = new WorkbenchButton("Create Workflow", false);
        composeButton.addActionListener(event -> openWorkflowComposer());
        composeButton.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        WorkbenchButton savedButton = new WorkbenchButton("Open Saved Workflow", false);
        savedButton.addActionListener(event -> openWorkflowLibrary());
        savedButton.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        WorkbenchButton loadButton = new WorkbenchButton("Import .wsp File", false);
        loadButton.addActionListener(event -> chooseInstanceFile());
        loadButton.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        styleScenarioFilterField();
        SurfacePanel selectionCard = new SurfacePanel(WorkbenchTheme.INPUT, WorkbenchTheme.BORDER, 22);
        selectionCard.setLayout(new BoxLayout(selectionCard, BoxLayout.Y_AXIS));
        selectionCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        selectionCard.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JLabel selectorLabel = new JLabel("Scenario Library");
        selectorLabel.setForeground(WorkbenchTheme.TEXT);
        selectorLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 14f));
        selectorLabel.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JLabel filterLabel = new JLabel("Search Scenarios");
        filterLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        filterLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        filterLabel.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        scenarioFilterStatus.setForeground(WorkbenchTheme.TEXT_FAINT);
        scenarioFilterStatus.setFont(WorkbenchTheme.SMALL_LABEL_FONT);
        scenarioFilterStatus.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JLabel facetLabel = new JLabel("Quick Filters");
        facetLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        facetLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        facetLabel.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JPanel optionsPanel = buildScenarioButtons();
        JScrollPane optionsScroll = new JScrollPane(optionsPanel);
        optionsScroll.setBorder(null);
        optionsScroll.setOpaque(false);
        optionsScroll.getViewport().setOpaque(false);
        optionsScroll.getViewport().setBackground(WorkbenchTheme.INPUT);
        optionsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        optionsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        optionsScroll.getVerticalScrollBar().setUnitIncrement(14);
        optionsScroll.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        optionsScroll.setPreferredSize(new Dimension(0, 164));
        optionsScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));

        selectionCard.add(selectorLabel);
        selectionCard.add(Box.createVerticalStrut(6));
        selectionCard.add(filterLabel);
        selectionCard.add(Box.createVerticalStrut(4));
        selectionCard.add(scenarioFilterField);
        selectionCard.add(Box.createVerticalStrut(4));
        selectionCard.add(scenarioFilterStatus);
        selectionCard.add(Box.createVerticalStrut(6));
        selectionCard.add(facetLabel);
        selectionCard.add(Box.createVerticalStrut(4));
        selectionCard.add(buildScenarioFacetPanel());
        selectionCard.add(Box.createVerticalStrut(8));
        selectionCard.add(buildScenarioPreviewCard());
        selectionCard.add(Box.createVerticalStrut(8));
        selectionCard.add(optionsScroll);
        selectionCard.add(Box.createVerticalStrut(10));
        selectionCard.add(composeButton);
        selectionCard.add(Box.createVerticalStrut(8));
        selectionCard.add(savedButton);
        selectionCard.add(Box.createVerticalStrut(10));
        selectionCard.add(loadButton);

        SurfacePanel sourceCard = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        sourceCard.setLayout(new BorderLayout(8, 8));
        sourceCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sourceCard.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JLabel sourceHeading = new JLabel("Current Source");
        sourceHeading.setForeground(WorkbenchTheme.TEXT_FAINT);
        sourceHeading.setFont(WorkbenchTheme.LABEL_FONT);

        sourceValueArea.setForeground(WorkbenchTheme.TEXT);
        sourceValueArea.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.PLAIN, 11.5f));
        sourceMetaArea.setForeground(WorkbenchTheme.TEXT_FAINT);
        sourceMetaArea.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(10.3f));

        JPanel sourceContent = new JPanel();
        sourceContent.setOpaque(false);
        sourceContent.setLayout(new BoxLayout(sourceContent, BoxLayout.Y_AXIS));
        sourceContent.add(sourceValueArea);
        sourceContent.add(Box.createVerticalStrut(8));
        sourceContent.add(sourceTagPanel);
        sourceContent.add(Box.createVerticalStrut(8));
        sourceContent.add(sourceMetaArea);
        sourceCard.add(sourceHeading, BorderLayout.NORTH);
        sourceCard.add(sourceContent, BorderLayout.CENTER);

        JPanel content = new ViewportFillPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(headingRow);
        content.add(Box.createVerticalStrut(8));
        content.add(helper);
        content.add(Box.createVerticalStrut(14));
        content.add(selectionCard);
        content.add(Box.createVerticalStrut(8));
        content.add(sourceCard);

        sidebarScrollPane.setViewportView(content);
        sidebarScrollPane.setBorder(null);
        sidebarScrollPane.setOpaque(false);
        sidebarScrollPane.getViewport().setOpaque(false);
        sidebarScrollPane.getViewport().setBackground(WorkbenchTheme.CHROME);
        sidebarScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScrollPane.getVerticalScrollBar().setUnitIncrement(14);
        sidebarScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));

        sidebar.add(sidebarScrollPane, BorderLayout.CENTER);
        updateScenarioPreview();
        return sidebar;
    }

    private JComponent buildScenarioPreviewCard() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        card.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JLabel title = new JLabel("What This Case Teaches");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 13.5f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        scenarioPreviewArea.setForeground(WorkbenchTheme.TEXT_FAINT);
        scenarioPreviewArea.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11f));
        scenarioPreviewTags.setOpaque(false);

        JPanel titleRow = new JPanel();
        titleRow.setOpaque(false);
        titleRow.setLayout(new BoxLayout(titleRow, BoxLayout.X_AXIS));
        titleRow.add(buildAccentPill(WorkbenchTheme.WORKFLOW_ACCENT, 8, 20));
        titleRow.add(Box.createHorizontalStrut(10));
        titleRow.add(title);
        titleRow.add(Box.createHorizontalGlue());

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(titleRow);
        stack.add(Box.createVerticalStrut(4));
        stack.add(scenarioPreviewArea);
        stack.add(Box.createVerticalStrut(6));
        stack.add(scenarioPreviewTags);

        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildScenarioFacetPanel() {
        scenarioFacetPanel.removeAll();
        scenarioFacetPanel.setOpaque(false);
        scenarioFacetPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        scenarioFacetPanel.setLayout(new GridLayout(2, 3, 6, 6));
        scenarioFacetButtons.clear();

        String[] facets = new String[] {"All", "SAT", "UNSAT", "Large", "SoD", "BoD"};
        for (String facet : facets) {
            JButton button = buildScenarioFacetButton(facet);
            scenarioFacetButtons.add(button);
            scenarioFacetPanel.add(button);
        }
        updateScenarioFacetState();
        return scenarioFacetPanel;
    }

    private JButton buildScenarioFacetButton(String facet) {
        JButton button = new JButton(facet);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.5f));
        button.setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 9));
        button.addActionListener(event -> {
            activeScenarioFacet = facet;
            updateScenarioFacetState();
            applyScenarioFilter();
        });
        return button;
    }

    private void updateScenarioFacetState() {
        for (JButton button : scenarioFacetButtons) {
            boolean active = button.getText().equals(activeScenarioFacet);
            button.setBackground(active ? facetColor(button.getText()) : WorkbenchTheme.CHROME);
            button.setForeground(active ? java.awt.Color.WHITE : WorkbenchTheme.TEXT_MUTED);
        }
        scenarioFacetPanel.revalidate();
        scenarioFacetPanel.repaint();
    }

    private java.awt.Color facetColor(String facet) {
        if ("UNSAT".equals(facet)) {
            return WorkbenchTheme.ERROR;
        }
        if ("SAT".equals(facet)) {
            return WorkbenchTheme.SUCCESS;
        }
        if ("Large".equals(facet)) {
            return WorkbenchTheme.SOLVER_ACCENT;
        }
        if ("SoD".equals(facet)) {
            return WorkbenchTheme.ANALYSIS_ACCENT;
        }
        if ("BoD".equals(facet)) {
            return WorkbenchTheme.INFO;
        }
        return WorkbenchTheme.ACCENT;
    }

    private JComponent buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        pageNavigationComponent = buildPageNavigation();
        content.add(pageNavigationComponent, BorderLayout.NORTH);
        content.add(buildPageHost(), BorderLayout.CENTER);
        return content;
    }

    private JComponent buildPageNavigation() {
        SurfacePanel nav = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 24);
        nav.setLayout(new BorderLayout());
        nav.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel buttonRow = new JPanel(new GridLayout(1, 4, 8, 0));
        buttonRow.setOpaque(false);

        overviewButton.addActionListener(event -> showPage(PAGE_OVERVIEW));
        workflowButton.addActionListener(event -> showPage(PAGE_WORKFLOW));
        solversButton.addActionListener(event -> showPage(PAGE_SOLVERS));
        analysisButton.addActionListener(event -> showPage(PAGE_ANALYSIS));

        overviewButton.setToolTipText("Start here for the opening story: what is loaded, what happened, and where to click next.");
        workflowButton.setToolTipText("Open Workflow to answer the structural question: who can do what and where fragility appears.");
        solversButton.setToolTipText("Open Solvers to answer the evidence question: how each solver behaved and what assignment it returned.");
        analysisButton.setToolTipText("Open Analysis to answer the interpretation question: what the result means and what to inspect next.");

        buttonRow.add(overviewButton);
        buttonRow.add(workflowButton);
        buttonRow.add(solversButton);
        buttonRow.add(analysisButton);

        nav.add(buttonRow, BorderLayout.CENTER);
        showPage(PAGE_OVERVIEW);
        return nav;
    }

    private JComponent buildPageHost() {
        pageHost.add(buildStartPage(), PAGE_START);
        pageHost.add(buildDashboardPage(), PAGE_OVERVIEW);
        pageHost.add(buildWorkflowPage(), PAGE_WORKFLOW);
        pageHost.add(buildSolversPage(), PAGE_SOLVERS);
        pageHost.add(buildAnalysisPage(), PAGE_ANALYSIS);
        return pageHost;
    }

    /*
     * Start-page entry flow
     * ---------------------
     * The start page is intentionally calmer than the analysis pages: it gives a
     * analyst or demo viewer a clear way to begin from curated, saved, imported,
     * or custom-authored workflows before the denser comparison views appear.
     */

    private JComponent buildStartPage() {
        ViewportFillPanel page = new ViewportFillPanel(new GridBagLayout());
        page.setOpaque(false);

        JPanel canvas = new JPanel(new BorderLayout(0, 18));
        canvas.setOpaque(false);
        canvas.setBorder(BorderFactory.createEmptyBorder(14, 14, 18, 14));

        SurfacePanel hero = new SurfacePanel(WorkbenchTheme.DASHBOARD_WASH, WorkbenchTheme.ACCENT_DIM, 28);
        hero.setLayout(new BorderLayout(0, 12));
        hero.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel eyebrow = new JLabel("START HERE");
        eyebrow.setForeground(WorkbenchTheme.ACCENT);
        eyebrow.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 12f));
        eyebrow.setHorizontalAlignment(SwingConstants.LEFT);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Choose How To Begin");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.TITLE_FONT);
        title.setHorizontalAlignment(SwingConstants.LEFT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea body = createBodyText(
                "Start with one clear action. Compose your own workflow, reopen something already saved, or import a .wsp file from disk. "
                        + "Once we have a workflow loaded, the dashboard and deeper analysis pages open automatically."
        );
        body.setForeground(WorkbenchTheme.TEXT_MUTED);
        body.setFont(WorkbenchTheme.BODY_FONT.deriveFont(13f));
        body.setRows(3);
        body.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leadRow = new JPanel();
        leadRow.setOpaque(false);
        leadRow.setLayout(new BoxLayout(leadRow, BoxLayout.X_AXIS));
        leadRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        leadRow.add(buildAccentPill(WorkbenchTheme.ACCENT, 10, 22));
        leadRow.add(Box.createHorizontalStrut(10));
        leadRow.add(eyebrow);
        leadRow.add(Box.createHorizontalGlue());

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(leadRow);
        stack.add(Box.createVerticalStrut(6));
        stack.add(title);
        stack.add(Box.createVerticalStrut(8));
        stack.add(body);

        hero.add(stack, BorderLayout.CENTER);

        startActionsPanel.setOpaque(false);
        rebuildStartActionsPanel();

        SurfacePanel note = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 22);
        note.setLayout(new BorderLayout());
        note.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JTextArea noteText = createBodyText(
                "What each route is best for:\n"
                        + "- Compose Workflow when you want to model a process from scratch.\n"
                        + "- Open Workflow Library when you want a curated finance case or a workflow you saved earlier.\n"
                        + "- Import .wsp File when you already have an instance prepared elsewhere."
        );
        noteText.setForeground(WorkbenchTheme.TEXT_FAINT);
        noteText.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11.5f));
        note.add(noteText, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(startActionsPanel, BorderLayout.NORTH);
        center.add(note, BorderLayout.CENTER);

        canvas.add(hero, BorderLayout.NORTH);
        canvas.add(center, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(0, 0, 0, 0);
        page.add(canvas, gbc);
        return page;
    }

    private JComponent buildStartActionCard(String title, String description, String buttonLabel, java.awt.Color accent, Runnable action) {
        SurfacePanel card = new SurfacePanel(tintedSurface(accent), accent, 24);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 17f));

        JTextArea descriptionText = createBodyText(description);
        descriptionText.setForeground(WorkbenchTheme.TEXT_MUTED);
        descriptionText.setFont(WorkbenchTheme.BODY_FONT.deriveFont(12f));
        descriptionText.setRows(2);

        WorkbenchButton button = new WorkbenchButton(buttonLabel, true);
        button.addActionListener(event -> action.run());
        button.setPreferredSize(new Dimension(220, 38));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(descriptionText, BorderLayout.CENTER);
        card.add(button, BorderLayout.SOUTH);
        wireSurfaceAction(card, action);
        return card;
    }

    private void rebuildStartActionsPanel() {
        startActionsPanel.removeAll();
        boolean wide = contentWidthEstimate() >= 980;
        startActionsPanel.setLayout(new GridLayout(wide ? 1 : 3, wide ? 3 : 1, 12, 12));
        startActionsPanel.add(buildStartActionCard(
                "Create Workflow",
                "Enter your own steps, users, authorisations, and SoD or BoD rules inside the workbench.",
                "Compose Workflow",
                WorkbenchTheme.WORKFLOW_ACCENT,
                this::openWorkflowComposer
        ));
        startActionsPanel.add(buildStartActionCard(
                "Open Saved Or Curated Workflow",
                "Choose a built-in finance scenario or reopen a saved custom workflow from the local library.",
                "Open Workflow Library",
                WorkbenchTheme.ACCENT,
                this::openWorkflowLibrary
        ));
        startActionsPanel.add(buildStartActionCard(
                "Import .wsp File",
                "Load an existing workflow instance file directly from disk and move straight into the dashboard.",
                "Import .wsp File",
                WorkbenchTheme.SOLVER_ACCENT,
                this::chooseInstanceFile
        ));
        startActionsPanel.revalidate();
        startActionsPanel.repaint();
    }

    private void refreshHeaderActions() {
        headerActionsPanel.removeAll();
        headerActionsPanel.add(guideButton);
        if (currentSummary != null) {
            headerActionsPanel.add(exportButton);
        }
        headerActionsPanel.add(walkthroughButton);
        headerActionsPanel.revalidate();
        headerActionsPanel.repaint();
    }

    private void updateLoadedUiState() {
        boolean loaded = currentSummary != null;
        if (sidebarComponent != null) {
            sidebarComponent.setVisible(loaded);
        }
        if (pageNavigationComponent != null) {
            pageNavigationComponent.setVisible(loaded);
        }
        exportButton.setEnabled(loaded);
        refreshHeaderActions();
        if (!loaded) {
            headerContextLabel.setText("Start by composing, selecting, or importing a workflow.");
        }
        revalidate();
        repaint();
    }

    /*
     * Dashboard / overview composition
     * --------------------------------
     * The overview page is the executive summary for the currently loaded case.
     * It surfaces the overall status, risk cues, and solver highlights before the
     * user dives into the more specialised workflow or solver tabs.
     */

    private JComponent buildDashboardPage() {
        JPanel content = new ViewportFillPanel(new GridBagLayout());
        content.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 14, 0);

        gbc.gridy = 0;
        gbc.weighty = 0.0;
        dashboardTopSummaryPanel.removeAll();
        dashboardTopSummaryPanel.setOpaque(false);
        content.add(buildDashboardTopSummaryPanel(), gbc);

        gbc.gridy = 1;
        content.add(buildDashboardGuidancePanel(), gbc);

        gbc.gridy = 2;
        content.add(buildDashboardActionPanel(), gbc);

        gbc.gridy = 3;
        content.add(buildDashboardSignalRow(), gbc);

        gbc.gridy = 4;
        content.add(statsPanel, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.weighty = 1.0;
        content.add(buildDashboardSnapshotSection(), gbc);

        dashboardScrollPane.setViewportView(content);
        dashboardScrollPane.setBorder(null);
        dashboardScrollPane.setOpaque(false);
        dashboardScrollPane.getViewport().setOpaque(false);
        dashboardScrollPane.getViewport().setBackground(WorkbenchTheme.BACKGROUND);
        dashboardScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        dashboardScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return dashboardScrollPane;
    }

    private JComponent buildDashboardTopSummaryPanel() {
        boolean narrow = dashboardAvailableWidth() <= 1040;
        dashboardTopSummaryPanel.setLayout(new GridLayout(narrow ? 2 : 1, narrow ? 1 : 2, 12, 12));
        dashboardTopSummaryPanel.add(buildScenarioSummaryCard());
        dashboardTopSummaryPanel.add(buildStatusCard());
        return dashboardTopSummaryPanel;
    }

    private JComponent buildDashboardGuidancePanel() {
        dashboardGuidancePanel.removeAll();
        boolean narrow = dashboardAvailableWidth() <= 1180;
        dashboardGuidancePanel.setLayout(new GridLayout(narrow ? 3 : 1, narrow ? 1 : 3, 12, 12));
        dashboardGuidancePanel.add(buildGuidanceCard(
                "Workflow Orientation",
                "Why this workflow matters",
                lessonArea,
                WorkbenchTheme.WORKFLOW_ACCENT
        ));
        dashboardGuidancePanel.add(buildGuidanceCard(
                "First Reading",
                "What matters most first",
                takeawayArea,
                WorkbenchTheme.ANALYSIS_ACCENT
        ));
        dashboardGuidancePanel.add(buildGuidanceCard(
                "Next Best View",
                "Where to go next",
                nextStepArea,
                WorkbenchTheme.SOLVER_ACCENT
        ));
        return dashboardGuidancePanel;
    }

    private JComponent buildGuidanceCard(String title, String subtitle, JTextArea body, java.awt.Color accent) {
        SurfacePanel card = new SurfacePanel(tintedSurface(accent), accent, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 14f));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitleLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(buildAccentPill(accent, 10, 20), BorderLayout.WEST);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(titleLabel);
        stack.add(Box.createVerticalStrut(3));
        stack.add(subtitleLabel);
        top.add(stack, BorderLayout.CENTER);

        body.setForeground(WorkbenchTheme.TEXT_MUTED);
        body.setRows(4);
        body.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11.5f));

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildDashboardSignalRow() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.ANALYSIS_WASH, WorkbenchTheme.ANALYSIS_ACCENT, 20);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Key Signals");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 14f));

        JLabel subtitle = new JLabel("Structural warnings and scenario cues worth keeping in view.");
        subtitle.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitle.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitle);

        card.add(top, BorderLayout.NORTH);
        card.add(dashboardRiskStripPanel, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildDashboardActionPanel() {
        dashboardActionPanel.removeAll();
        int width = dashboardAvailableWidth();
        if (width <= 920) {
            dashboardActionPanel.setLayout(new GridLayout(4, 1, 0, 10));
        } else {
            dashboardActionPanel.setLayout(new GridLayout(2, 2, 10, 10));
        }

        configureDashboardActionButton(
                workflowActionButton,
                "Inspect Structure",
                "Open Workflow and inspect steps, users, matrix, and graph.",
                () -> showPage(PAGE_WORKFLOW)
        );
        configureDashboardActionButton(
                solverActionButton,
                "Review Solver Evidence",
                "Open Solvers and inspect the evidence grid plus assignments.",
                () -> {
                    showPage(PAGE_SOLVERS);
                    showSolverDetailView(SOLVER_VIEW_OVERVIEW);
                }
        );
        configureDashboardActionButton(
                analysisActionButton,
                "Read Analysis",
                "Open Analysis for the plain-English diagnosis, posture, and next action.",
                () -> showPage(PAGE_ANALYSIS)
        );
        configureDashboardActionButton(
                copyBriefButton,
                "Copy Analyst Brief",
                "Copy the current analyst brief to the clipboard for notes, demos, or report drafting.",
                this::copyCurrentSummaryToClipboard
        );

        dashboardActionPanel.add(buildActionCard(
                "Analyst Action",
                "Open Workflow",
                "Inspect structure, control links, and authorisation coverage.",
                workflowActionButton,
                WorkbenchTheme.WORKFLOW_ACCENT,
                isRecommended("workflow")
        ));
        dashboardActionPanel.add(buildActionCard(
                "Evidence Action",
                "Open Solvers",
                "Check runtime, explicit-search metrics, and returned assignments.",
                solverActionButton,
                WorkbenchTheme.SOLVER_ACCENT,
                isRecommended("solver")
        ));
        dashboardActionPanel.add(buildActionCard(
                "Interpretation Action",
                "Open Analysis",
                "Read the diagnosis, severity tiers, and follow-up questions.",
                analysisActionButton,
                WorkbenchTheme.ANALYSIS_ACCENT,
                isRecommended("analysis")
        ));
        dashboardActionPanel.add(buildActionCard(
                "Reporting Action",
                "Copy Brief",
                "Push the current case into notes, demos, or report drafting quickly.",
                copyBriefButton,
                WorkbenchTheme.ACCENT,
                false
        ));
        return dashboardActionPanel;
    }

    private void configureDashboardActionButton(WorkbenchButton button, String text, String toolTip, Runnable action) {
        button.setText(text);
        button.setToolTipText(toolTip);
        button.setPreferredSize(new Dimension(172, 34));
        button.setMaximumSize(new Dimension(220, 34));
        for (java.awt.event.ActionListener listener : button.getActionListeners()) {
            button.removeActionListener(listener);
        }
        button.addActionListener(event -> action.run());
    }

    private JComponent buildActionCard(
            String eyebrow,
            String title,
            String body,
            WorkbenchButton button,
            java.awt.Color accent,
            boolean recommended
    ) {
        SurfacePanel card = new SurfacePanel(recommended ? tintedSurface(accent) : WorkbenchTheme.PANEL_ALT,
                recommended ? accent : WorkbenchTheme.BORDER_SUBTLE,
                20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel eyebrowLabel = new JLabel(recommended ? eyebrow + " | Recommended" : eyebrow);
        eyebrowLabel.setForeground(recommended ? accent : WorkbenchTheme.TEXT_FAINT);
        eyebrowLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.5f));
        eyebrowLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 13.5f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JTextArea bodyLabel = createBodyText(body);
        bodyLabel.setForeground(WorkbenchTheme.TEXT_MUTED);
        bodyLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11f));
        bodyLabel.setRows(2);
        bodyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(eyebrowLabel);
        top.add(Box.createVerticalStrut(4));
        top.add(titleLabel);
        top.add(Box.createVerticalStrut(4));
        top.add(bodyLabel);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(button, BorderLayout.WEST);

        card.add(top, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        wireSurfaceAction(card, () -> {
            if (button.isEnabled()) {
                button.doClick();
            }
        });
        return card;
    }

    private boolean isRecommended(String keyword) {
        return currentSummary != null
                && currentSummary.getRecommendedNextStep().toLowerCase(Locale.UK).contains(keyword);
    }

    private JComponent buildDashboardSnapshotSection() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL, WorkbenchTheme.BORDER, 24);
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Solver Snapshot");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.SECTION_FONT);

        JLabel subtitle = new JLabel("Use this quick read for the opening story, then open Solvers when you need the denser evidence workspace.");
        subtitle.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitle.setFont(WorkbenchTheme.LABEL_FONT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(dashboardSolverCardsPanel, BorderLayout.CENTER);

        JTextArea footer = createBodyText(
                "Use Workflow for structure, Solvers for evidence, and Analysis for the plain-English read and recommended action."
        );
        footer.setForeground(WorkbenchTheme.TEXT_FAINT);
        footer.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(10.5f));
        body.add(footer, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildDashboardSnapshotRow(SolverDisplayRow row) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel(row.getSolverName());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 14f));
        JTextArea note = createBodyText(shortSolverRole(row.getSolverName()));
        note.setForeground(WorkbenchTheme.TEXT_FAINT);
        note.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(10.8f));
        note.setRows(1);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(3));
        left.add(note);

        JPanel metrics = new JPanel(new GridLayout(2, 2, 8, 8));
        metrics.setOpaque(false);
        metrics.add(buildDashboardMetric("Runtime", row.getRuntimeMillis() + " ms"));
        metrics.add(buildDashboardMetric("Nodes", row.getNodesDisplay()));
        metrics.add(buildDashboardMetric("Backtracks", row.getBacktracksDisplay()));
        metrics.add(buildDashboardMetric("Assign.", row.getAssignmentText().startsWith("No assignment") ? "No" : "Yes"));

        JLabel badge = new JLabel(row.getStatus(), SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setForeground(java.awt.Color.WHITE);
        badge.setBackground(statusColor(row.getStatus()));
        badge.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        badge.setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 9));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(left, BorderLayout.CENTER);
        header.add(badge, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(metrics, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildCompactDashboardSnapshot(List<SolverDisplayRow> rows) {
        JPanel strip = new JPanel(new GridLayout(0, 1, 0, 8));
        strip.setOpaque(false);
        for (SolverDisplayRow row : rows) {
            strip.add(buildDashboardMiniCard(row));
        }
        return strip;
    }

    private boolean useCompactDashboardSnapshot() {
        return true;
    }

    private JComponent buildWorkflowPage() {
        return buildFocusPage(
                "Workflow",
                "Answer the structural question: who can do what, which controls apply, and where the workflow may already look fragile.",
                workflowExplorerPanel,
                WorkbenchTheme.WORKFLOW_ACCENT,
                "Structure"
        );
    }

    private JComponent buildSolversPage() {
        JPanel page = new JPanel(new BorderLayout(0, 10));
        page.setOpaque(false);
        page.add(buildPageIntroCard(
                "Solvers",
                "Answer the evidence question: how each solver behaved, which one searched least, and whether their assignments line up.",
                WorkbenchTheme.SOLVER_ACCENT,
                "Evidence"
        ), BorderLayout.NORTH);

        SurfacePanel bodyCard = new SurfacePanel(WorkbenchTheme.SOLVER_WASH, WorkbenchTheme.SOLVER_ACCENT, 24);
        bodyCard.setLayout(new BorderLayout(0, 14));
        bodyCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        bodyCard.add(buildSolverSubNavigation(), BorderLayout.NORTH);
        bodyCard.add(buildSolverDetailHost(), BorderLayout.CENTER);
        page.add(bodyCard, BorderLayout.CENTER);
        return page;
    }

    private JComponent buildAnalysisPage() {
        return buildFocusPage(
                "Analysis",
                "Answer the interpretation question: what the result means, what the risks are, and what you should inspect next.",
                insightBoardPanel,
                WorkbenchTheme.ANALYSIS_ACCENT,
                "Interpretation"
        );
    }

    private JComponent buildSolverSubNavigation() {
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);

        solverOverviewButton.addActionListener(event -> showSolverDetailView(SOLVER_VIEW_OVERVIEW));
        solverAssignmentsButton.addActionListener(event -> showSolverDetailView(SOLVER_VIEW_ASSIGNMENTS));

        solverOverviewButton.setToolTipText("Use Overview for the main solver metrics and comparison grid.");
        solverAssignmentsButton.setToolTipText("Use Assignments to compare the actual per-step assignment returned by each solver.");

        row.add(solverOverviewButton);
        row.add(solverAssignmentsButton);
        showSolverDetailView(SOLVER_VIEW_OVERVIEW);
        return row;
    }

    private JComponent buildSolverDetailHost() {
        solverDetailHost.setOpaque(false);
        solverDetailHost.add(buildSolverOverviewView(), SOLVER_VIEW_OVERVIEW);
        solverDetailHost.add(assignmentViewerPanel, SOLVER_VIEW_ASSIGNMENTS);
        return solverDetailHost;
    }

    private JComponent buildSolverOverviewView() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(solverCardsPanel, BorderLayout.NORTH);

        solverOverviewLowerRow.removeAll();
        solverOverviewLowerRow.add(solverComparisonTablePanel);
        solverOverviewLowerRow.add(solverHighlightCard);
        body.add(solverOverviewLowerRow, BorderLayout.CENTER);

        solverOverviewScrollPane.setViewportView(body);
        solverOverviewScrollPane.setBorder(null);
        solverOverviewScrollPane.setOpaque(false);
        solverOverviewScrollPane.getViewport().setOpaque(false);
        solverOverviewScrollPane.getViewport().setBackground(WorkbenchTheme.PANEL);
        solverOverviewScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        solverOverviewScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return solverOverviewScrollPane;
    }

    private JComponent buildFocusPage(String title, String description, JComponent body, java.awt.Color accent, String eyebrow) {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.add(buildPageIntroCard(title, description, accent, eyebrow), BorderLayout.NORTH);
        SurfacePanel bodyCard = new SurfacePanel(tintedSurface(accent), accent, 24);
        bodyCard.setLayout(new BorderLayout());
        bodyCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        bodyCard.add(body, BorderLayout.CENTER);
        page.add(bodyCard, BorderLayout.CENTER);
        return page;
    }

    private JComponent buildPageIntroCard(String title, String description, java.awt.Color accent, String eyebrow) {
        SurfacePanel card = new SurfacePanel(tintedSurface(accent), accent, 22);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        left.add(buildAccentPill(accent, 12, 36));
        left.add(Box.createHorizontalStrut(12));

        JLabel eyebrowLabel = new JLabel(eyebrow.toUpperCase(Locale.UK));
        eyebrowLabel.setForeground(accent);
        eyebrowLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        eyebrowLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 16.5f));
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descriptionText = createBodyText(description);
        descriptionText.setForeground(WorkbenchTheme.TEXT_FAINT);
        descriptionText.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11.5f));
        descriptionText.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(eyebrowLabel);
        stack.add(Box.createVerticalStrut(4));
        stack.add(titleLabel);
        stack.add(Box.createVerticalStrut(4));
        stack.add(descriptionText);
        left.add(stack);

        card.add(left, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildAccentPill(java.awt.Color color, int width, int height) {
        JPanel pill = new JPanel();
        pill.setOpaque(true);
        pill.setBackground(color);
        pill.setPreferredSize(new Dimension(width, height));
        pill.setMaximumSize(new Dimension(width, height));
        return pill;
    }

    private JComponent buildScenarioSummaryCard() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.DASHBOARD_WASH, WorkbenchTheme.ACCENT_DIM, 26);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel small = new JLabel("Current Workflow");
        small.setForeground(WorkbenchTheme.WORKFLOW_ACCENT);
        small.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 12f));

        titleArea.setForeground(WorkbenchTheme.TEXT);
        titleArea.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 18f));
        titleArea.setLineWrap(true);
        titleArea.setWrapStyleWord(true);
        titleArea.setRows(2);

        descriptionArea.setForeground(WorkbenchTheme.TEXT_MUTED);
        descriptionArea.setFont(WorkbenchTheme.BODY_FONT.deriveFont(12.2f));
        descriptionArea.setRows(2);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(titleArea);
        body.add(Box.createVerticalStrut(8));
        body.add(summaryMetaPanel);
        body.add(Box.createVerticalStrut(8));
        body.add(descriptionArea);

        card.add(small, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildStatusCard() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.SOLVER_WASH, WorkbenchTheme.SOLVER_ACCENT, 26);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel small = new JLabel("Overall Result");
        small.setForeground(WorkbenchTheme.SOLVER_ACCENT);
        small.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 12f));

        statusBadge.setOpaque(true);
        statusBadge.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 13f));
        statusBadge.setHorizontalAlignment(SwingConstants.CENTER);
        statusBadge.setPreferredSize(new Dimension(136, 36));
        statusBadge.setMaximumSize(new Dimension(136, 36));

        agreementArea.setForeground(WorkbenchTheme.TEXT_MUTED);
        agreementArea.setRows(3);
        agreementArea.setFont(WorkbenchTheme.BODY_FONT.deriveFont(12.2f));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(small, BorderLayout.WEST);
        headerRow.add(statusBadge, BorderLayout.EAST);

        card.add(headerRow, BorderLayout.NORTH);
        card.add(agreementArea, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildSolverHighlightCard() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 22);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Analyst Verdict");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 16f));

        JTextArea subtitle = createBodyText(
                "Compact judgement notes about solver speed, search effort, role, and assignment availability."
        );
        subtitle.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitle.setFont(WorkbenchTheme.LABEL_FONT);

        solverHighlightsArea.setForeground(WorkbenchTheme.TEXT_MUTED);
        solverHighlightsArea.setRows(11);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitle);

        solverReadoutScrollPane.setViewportView(solverHighlightsArea);
        solverReadoutScrollPane.setBorder(null);
        solverReadoutScrollPane.setOpaque(false);
        solverReadoutScrollPane.getViewport().setOpaque(false);
        solverReadoutScrollPane.getViewport().setBackground(WorkbenchTheme.PANEL_ALT);
        solverReadoutScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        card.add(top, BorderLayout.NORTH);
        card.add(solverReadoutScrollPane, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildDashboardMiniCard(SolverDisplayRow row) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel(row.getSolverName());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 14f));

        JTextArea role = createBodyText(shortSolverRole(row.getSolverName()));
        role.setForeground(WorkbenchTheme.TEXT_FAINT);
        role.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(10.6f));
        role.setRows(1);

        JLabel badge = new JLabel(row.getStatus(), SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setForeground(java.awt.Color.WHITE);
        badge.setBackground(statusColor(row.getStatus()));
        badge.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 11f));
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(3));
        left.add(role);

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(left, BorderLayout.CENTER);
        header.add(badge, BorderLayout.EAST);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 8, 0));
        metrics.setOpaque(false);
        metrics.add(buildDashboardMetric("Runtime", row.getRuntimeMillis() + " ms"));
        metrics.add(buildDashboardMetric("Nodes", row.getNodesDisplay()));
        metrics.add(buildDashboardMetric("Backtracks", row.getBacktracksDisplay()));

        JTextArea footnote = createBodyText(row.getAssignmentText().startsWith("No assignment")
                ? "No assignment returned."
                : "Assignment available.");
        footnote.setForeground(WorkbenchTheme.TEXT_FAINT);
        footnote.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(10.5f));

        card.add(header, BorderLayout.NORTH);
        card.add(metrics, BorderLayout.CENTER);
        card.add(footnote, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildDashboardMetric(String label, String value) {
        SurfacePanel metric = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 14);
        metric.setLayout(new BorderLayout(6, 0));
        metric.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));

        JLabel labelView = new JLabel(label);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JLabel valueView = new JLabel(value, SwingConstants.RIGHT);
        valueView.setForeground(WorkbenchTheme.TEXT);
        valueView.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 12f));
        metric.add(labelView, BorderLayout.WEST);
        metric.add(valueView, BorderLayout.EAST);
        return metric;
    }

    private java.awt.Color tintedSurface(java.awt.Color accent) {
        if (WorkbenchTheme.WORKFLOW_ACCENT.equals(accent)) {
            return WorkbenchTheme.WORKFLOW_WASH;
        }
        if (WorkbenchTheme.SOLVER_ACCENT.equals(accent)) {
            return WorkbenchTheme.SOLVER_WASH;
        }
        if (WorkbenchTheme.ANALYSIS_ACCENT.equals(accent)) {
            return WorkbenchTheme.ANALYSIS_WASH;
        }
        return WorkbenchTheme.DASHBOARD_WASH;
    }

    private JTextArea createBodyText(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(WorkbenchTheme.BODY_FONT);
        area.setBorder(null);
        return area;
    }

    /*
     * Scenario library and filtering
     * ------------------------------
     * These controls keep the curated scenario list navigable during demos and
     * screenshots by combining free-text filtering with lightweight facet chips.
     */

    private JPanel buildScenarioButtons() {
        scenarioOptionsPanel.setOpaque(false);
        scenarioOptionsPanel.setLayout(new GridBagLayout());
        scenarioOptionsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        scenarioFilterField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applyScenarioFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyScenarioFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applyScenarioFilter();
            }
        });
        applyScenarioFilter();
        updateScenarioSelection();
        return scenarioOptionsPanel;
    }

    private void styleScenarioFilterField() {
        scenarioFilterField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WorkbenchTheme.SOLVER_ACCENT),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        scenarioFilterField.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(12f));
        scenarioFilterField.setForeground(WorkbenchTheme.TEXT);
        scenarioFilterField.setBackground(WorkbenchTheme.PANEL_ALT);
        scenarioFilterField.setCaretColor(WorkbenchTheme.TEXT);
        scenarioFilterField.setOpaque(true);
        scenarioFilterField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        scenarioFilterField.setToolTipText("Search the built-in scenario catalogue by title, concept, teaching note, or tag.");
    }

    private void applyScenarioFilter() {
        String filterText = scenarioFilterField.getText() == null
                ? ""
                : scenarioFilterField.getText().trim().toLowerCase(Locale.UK);

        scenarioOptionsPanel.removeAll();
        scenarioButtons.clear();
        List<WorkflowScenario> matches = new ArrayList<WorkflowScenario>();
        for (WorkflowScenario scenario : scenarios) {
            String haystack = (scenario.getName() + " " + scenario.getDescription() + " " + scenario.getConcept()
                    + " " + scenario.getDomain() + " " + scenario.getGroup() + " " + scenario.getTags())
                    .toLowerCase(Locale.UK);
            if ((filterText.isEmpty() || haystack.contains(filterText)) && matchesScenarioFacet(scenario)) {
                matches.add(scenario);
            }
        }

        if (matches.isEmpty()) {
            scenarioFilterStatus.setText("0 curated scenarios shown");
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.NORTHWEST;
            scenarioOptionsPanel.add(buildEmptyScenarioState(), gbc);

            gbc.gridy = 1;
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            scenarioOptionsPanel.add(createTransparentSpacer(), gbc);
        } else {
            String suffix = "All".equals(activeScenarioFacet) ? "" : " | " + activeScenarioFacet + " focus";
            scenarioFilterStatus.setText(matches.size() + " curated scenario" + (matches.size() == 1 ? "" : "s") + " shown" + suffix);
            String previousGroup = null;
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.NORTHWEST;
            gbc.insets = new Insets(0, 0, 0, 0);
            int row = 0;
            for (int i = 0; i < matches.size(); i++) {
                WorkflowScenario scenario = matches.get(i);
                if (!scenario.getGroup().equals(previousGroup)) {
                    gbc.gridy = row++;
                    scenarioOptionsPanel.add(buildScenarioGroupHeading(scenario.getGroup(), countGroupMatches(matches, scenario.getGroup())), gbc);
                    gbc.gridy = row++;
                    gbc.insets = new Insets(0, 0, 8, 0);
                    scenarioOptionsPanel.add(Box.createVerticalStrut(8), gbc);
                    gbc.insets = new Insets(0, 0, 0, 0);
                    previousGroup = scenario.getGroup();
                }
                final WorkflowScenario target = scenario;
                ScenarioSelectionButton button = new ScenarioSelectionButton(scenario);
                button.addActionListener(event -> {
                    selectedScenario = target;
                    updateScenarioSelection();
                    loadSelectedScenario();
                });
                button.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent event) {
                        showScenarioPreview(target);
                    }
                });
                scenarioButtons.add(button);
                gbc.gridy = row++;
                scenarioOptionsPanel.add(button, gbc);
                if (i < matches.size() - 1) {
                    gbc.gridy = row++;
                    gbc.insets = new Insets(0, 0, 10, 0);
                    scenarioOptionsPanel.add(Box.createVerticalStrut(10), gbc);
                    gbc.insets = new Insets(0, 0, 0, 0);
                }
            }

            gbc.gridy = row;
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            scenarioOptionsPanel.add(createTransparentSpacer(), gbc);
        }

        updateScenarioSelection();
        scenarioOptionsPanel.revalidate();
        scenarioOptionsPanel.repaint();
    }

    private JComponent buildScenarioGroupHeading(String title, int count) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JPanel left = new JPanel(new BorderLayout(6, 0));
        left.setOpaque(false);

        JPanel dot = new JPanel();
        dot.setOpaque(true);
        dot.setBackground(groupColor(title));
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setMaximumSize(new Dimension(10, 10));

        JLabel label = new JLabel(title.toUpperCase(Locale.UK));
        label.setForeground(WorkbenchTheme.TEXT_FAINT);
        label.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        left.add(dot, BorderLayout.WEST);
        left.add(label, BorderLayout.CENTER);
        row.add(left, BorderLayout.WEST);

        JLabel countLabel = new JLabel(count + " case" + (count == 1 ? "" : "s"));
        countLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        countLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT);
        row.add(countLabel, BorderLayout.EAST);
        return row;
    }

    private java.awt.Color groupColor(String title) {
        String lower = title.toLowerCase(Locale.UK);
        if (lower.contains("foundational")) {
            return WorkbenchTheme.ACCENT;
        }
        if (lower.contains("stress") || lower.contains("larger")) {
            return WorkbenchTheme.SOLVER_ACCENT;
        }
        if (lower.contains("failure") || lower.contains("bottleneck")) {
            return WorkbenchTheme.ERROR;
        }
        return WorkbenchTheme.WORKFLOW_ACCENT;
    }

    private JPanel createTransparentSpacer() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    private JComponent buildEmptyScenarioState() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("No matching scenario");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 12f));

        JTextArea body = createBodyText("Try a shorter search term or switch the quick filter back to All to restore the full scenario library.");
        body.setForeground(WorkbenchTheme.TEXT_FAINT);
        body.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11f));

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void updateScenarioSelection() {
        String selectedName = selectedScenario == null ? null : selectedScenario.getName();
        for (ScenarioSelectionButton button : scenarioButtons) {
            button.setSelectedState(selectedName != null && selectedName.equals(button.getScenario().getName()));
        }
        showScenarioPreview(selectedScenario);
    }

    private int countGroupMatches(List<WorkflowScenario> matches, String group) {
        int count = 0;
        for (WorkflowScenario scenario : matches) {
            if (group.equals(scenario.getGroup())) {
                count++;
            }
        }
        return count;
    }

    private boolean matchesScenarioFacet(WorkflowScenario scenario) {
        if ("All".equals(activeScenarioFacet)) {
            return true;
        }
        if ("SAT".equals(activeScenarioFacet)) {
            return scenario.getExpectedOutcome().toUpperCase(Locale.UK).contains("SAT")
                    && !scenario.getExpectedOutcome().toUpperCase(Locale.UK).contains("UNSAT");
        }
        if ("UNSAT".equals(activeScenarioFacet)) {
            return scenario.getExpectedOutcome().toUpperCase(Locale.UK).contains("UNSAT");
        }
        if ("Large".equals(activeScenarioFacet)) {
            return "Large".equalsIgnoreCase(scenario.getSizeLabel());
        }
        if ("SoD".equals(activeScenarioFacet)) {
            return containsTagLike(scenario, "sod") || containsTagLike(scenario, "separation");
        }
        if ("BoD".equals(activeScenarioFacet)) {
            return containsTagLike(scenario, "bod") || containsTagLike(scenario, "binding");
        }
        return true;
    }

    private boolean containsTagLike(WorkflowScenario scenario, String term) {
        for (String tag : scenario.getTags()) {
            if (tag.toLowerCase(Locale.UK).contains(term)) {
                return true;
            }
        }
        return scenario.getConcept().toLowerCase(Locale.UK).contains(term)
                || scenario.getDescription().toLowerCase(Locale.UK).contains(term);
    }

    private void updateScenarioPreview() {
        showScenarioPreview(selectedScenario);
    }

    private void showScenarioPreview(WorkflowScenario scenario) {
        if (scenario == null) {
            scenarioPreviewArea.setText("Select a scenario to see what it teaches before you load it.");
            populateTagPanel(scenarioPreviewTags, java.util.Collections.<String>emptyList());
            return;
        }
        scenarioPreviewArea.setText("Concept: " + scenario.getConcept()
                + "\nExpected: " + scenario.getExpectedOutcome()
                + "\nUse: " + scenario.getTeachingNote());
        List<String> tags = new ArrayList<String>();
        tags.add(scenario.getExpectedOutcome().replace("Expected ", ""));
        tags.add(scenario.getSizeLabel());
        tags.add(scenario.getGroup());
        populateTagPanel(scenarioPreviewTags, tags);
    }

    /*
     * Navigation and workflow loading actions
     * ---------------------------------------
     * The following helpers keep the user on one consistent shell while swapping
     * content cards, loading new workflows, or opening guided entry points such as
     * the composer, library, and file chooser.
     */

    private void showPage(String pageKey) {
        currentPage = pageKey;
        ((CardLayout) pageHost.getLayout()).show(pageHost, pageKey);
        overviewButton.setActive(PAGE_OVERVIEW.equals(pageKey));
        workflowButton.setActive(PAGE_WORKFLOW.equals(pageKey));
        solversButton.setActive(PAGE_SOLVERS.equals(pageKey));
        analysisButton.setActive(PAGE_ANALYSIS.equals(pageKey));
        if (PAGE_OVERVIEW.equals(pageKey)) {
            resetScrollPosition(dashboardScrollPane);
        }
        if (PAGE_WORKFLOW.equals(pageKey)) {
            SwingUtilities.invokeLater(() -> workflowExplorerPanel.scrollToTop());
        }
        if (PAGE_SOLVERS.equals(pageKey)) {
            resetScrollPosition(solverOverviewScrollPane);
        }
        if (PAGE_ANALYSIS.equals(pageKey)) {
            insightBoardPanel.scrollToTop();
        }
        updateGuideTooltip();
    }

    private void showSolverDetailView(String viewKey) {
        currentSolverView = viewKey;
        ((CardLayout) solverDetailHost.getLayout()).show(solverDetailHost, viewKey);
        solverOverviewButton.setActive(SOLVER_VIEW_OVERVIEW.equals(viewKey));
        solverAssignmentsButton.setActive(SOLVER_VIEW_ASSIGNMENTS.equals(viewKey));
        if (SOLVER_VIEW_OVERVIEW.equals(viewKey)) {
            resetScrollPosition(solverOverviewScrollPane);
        }
        updateGuideTooltip();
    }

    private void loadSelectedScenario() {
        if (selectedScenario == null) {
            return;
        }
        showSummary(comparisonService.compareScenario(selectedScenario));
    }

    private void openWorkflowComposer() {
        WorkflowComposerDialog.ComposedWorkflowResult composed = WorkflowComposerDialog.showDialog(this, savedWorkflowStore);
        if (composed == null) {
            return;
        }
        showSummary(comparisonService.compareComposedWorkflow(
                composed.getTitle(),
                composed.getDescription(),
                composed.getInstance(),
                composed.getSavedPath() != null
        ));
    }

    private void openWorkflowLibrary() {
        WorkflowLibraryDialog.WorkflowSelection selection = WorkflowLibraryDialog.showDialog(this, scenarios, savedWorkflowStore);
        if (selection == null) {
            return;
        }
        try {
            if (selection.isScenario()) {
                selectedScenario = selection.getScenario();
                updateScenarioSelection();
                showSummary(comparisonService.compareScenario(selection.getScenario()));
            } else {
                showSummary(comparisonService.compareSavedWorkflow(selection.getSavedWorkflow()));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "The selected saved workflow could not be loaded.\n\n" + e.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chooseInstanceFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Open a workflow instance file");
        int choice = chooser.showOpenDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();
        try {
            showSummary(comparisonService.compareInstanceFile(path));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "The selected workflow file could not be loaded.\n\n" + e.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCurrentSummary() {
        if (currentSummary == null) {
            JOptionPane.showMessageDialog(this,
                    "Load a scenario or instance before exporting a brief.",
                    "Nothing To Export",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export workflow brief");
        chooser.setSelectedFile(new java.io.File(slugify(currentSummary.getTitle()) + "-brief.txt"));
        int choice = chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();
        try {
            Files.write(path, currentSummary.getExportSummaryText().getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(this,
                    "Brief exported to:\n" + path.toAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "The brief could not be exported.\n\n" + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copyCurrentSummaryToClipboard() {
        if (currentSummary == null) {
            JOptionPane.showMessageDialog(this,
                    "Load a scenario or instance before copying an analyst brief.",
                    "Nothing To Copy",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(currentSummary.getExportSummaryText()), null);
        JOptionPane.showMessageDialog(this,
                "The current analyst brief has been copied to the clipboard.",
                "Brief Copied",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /*
     * Summary-to-UI projection
     * ------------------------
     * `showSummary` is the main bridge from the comparison service into Swing. It
     * takes one immutable summary object and fans its data out across the current
     * dashboard, workflow explorer, solver panels, and analysis widgets.
     */

    private void showSummary(SolverComparisonSummary summary) {
        currentSummary = summary;
        updateLoadedUiState();
        showPage(PAGE_OVERVIEW);
        configureResponsiveLayouts();
        titleArea.setText(summary.getTitle());
        descriptionArea.setText(summary.getDescription());
        lessonArea.setText(summary.getScenarioConcept() + "\n\n" + summary.getTeachingNote());
        takeawayArea.setText(summary.getAnalystTakeaway());
        nextStepArea.setText(summary.getRecommendedNextStep());
        buildDashboardActionPanel();
        headerContextLabel.setText(summary.getSourceLabel() + " | " + summary.getScenarioDomain() + " | " + summary.getWorkflowComplexity());
        sourceValueArea.setText(summary.getSourceLabel() + "\n" + summary.getTitle());
        sourceMetaArea.setText(summary.getTeachingNote());
        if (summary.isAgreement()) {
            agreementArea.setText("All three solvers agree on " + summary.getOverallStatus()
                    + ". Open Solvers for the evidence grid or Analysis for the governance read.");
        } else {
            agreementArea.setText("Solver disagreement detected. Treat this case as a review item before using it in a demo, write-up, or teaching example.");
        }
        styleStatusBadge(summary.getOverallStatus());

        populateTagPanel(summaryMetaPanel, buildSummaryTags(summary));
        populateTagPanel(sourceTagPanel, buildSourceTags(summary));

        statsPanel.removeAll();
        statsPanel.add(new SummaryStatCard("Steps", String.valueOf(summary.getStepCount()), "Workflow size"));
        statsPanel.add(new SummaryStatCard("Users", String.valueOf(summary.getUserCount()), "Available assignees"));
        statsPanel.add(new SummaryStatCard("Constraints", String.valueOf(summary.getConstraintCount()), "SoD and BoD rules"));
        statsPanel.add(new SummaryStatCard("Authorisations", String.valueOf(summary.getAuthorisationCount()), "Step-user links"));
        statsPanel.add(new SummaryStatCard("Complexity", summary.getWorkflowComplexity(), "At-a-glance size band"));
        statsPanel.add(new SummaryStatCard("Control Mix", summary.getSeparationOfDutyCount() + " / " + summary.getBindingOfDutyCount(), "SoD vs BoD"));

        dashboardSolverCardsPanel.removeAll();
        solverCardsPanel.removeAll();
        if (useCompactDashboardSnapshot()) {
            dashboardSolverCardsPanel.add(buildCompactDashboardSnapshot(summary.getRows()));
        } else {
            for (int i = 0; i < summary.getRows().size(); i++) {
                SolverDisplayRow row = summary.getRows().get(i);
                dashboardSolverCardsPanel.add(buildDashboardSnapshotRow(row));
                if (i < summary.getRows().size() - 1) {
                    dashboardSolverCardsPanel.add(Box.createVerticalStrut(8));
                }
            }
        }
        for (SolverDisplayRow row : summary.getRows()) {
            solverCardsPanel.add(new SolverCardPanel(row));
        }
        solverComparisonTablePanel.showRows(summary.getRows());
        solverHighlightsArea.setText(buildSolverHighlights(summary));
        assignmentViewerPanel.showAssignments(summary.getRows());

        workflowExplorerPanel.showDetails(summary);
        insightBoardPanel.showInsights(summary, buildInterpretation(summary));
        dashboardRiskStripPanel.showBadges(summary.getRiskBadgeLabels());
        resetScrollPosition(sidebarScrollPane);
        resetScrollPosition(dashboardScrollPane);
        resetScrollPosition(solverOverviewScrollPane);
        resetScrollPosition(solverReadoutScrollPane);
        dashboardGuidancePanel.revalidate();
        dashboardActionPanel.revalidate();
        dashboardTopSummaryPanel.revalidate();
        statsPanel.revalidate();
        dashboardSolverCardsPanel.revalidate();
        solverCardsPanel.revalidate();
        solverComparisonTablePanel.revalidate();
        assignmentViewerPanel.revalidate();
        repaint();
    }

    private void populateTagPanel(JPanel panel, List<String> tags) {
        panel.removeAll();
        panel.setOpaque(false);
        for (String tag : tags) {
            panel.add(buildTagLabel(tag));
        }
        panel.revalidate();
        panel.repaint();
    }

    private List<String> buildSummaryTags(SolverComparisonSummary summary) {
        List<String> tags = new ArrayList<String>();
        tags.add(summary.getExpectedOutcome().replace("Expected ", ""));
        tags.add(summary.getWorkflowComplexity());
        tags.add(summary.getScenarioDomain());
        return tags;
    }

    private List<String> buildSourceTags(SolverComparisonSummary summary) {
        List<String> tags = new ArrayList<String>();
        tags.add(summary.getScenarioDomain());
        tags.add(summary.getOverallStatus());
        tags.add(summary.getScenarioGroup());
        return tags;
    }

    private void wireSurfaceAction(JComponent root, Runnable action) {
        MouseAdapter listener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    action.run();
                }
            }
        };
        attachSurfaceAction(root, listener);
    }

    private void attachSurfaceAction(Component component, MouseAdapter listener) {
        if (component instanceof AbstractButton) {
            return;
        }
        component.addMouseListener(listener);
        component.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents()) {
                attachSurfaceAction(child, listener);
            }
        }
    }

    private Component buildTagLabel(String text) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setForeground(java.awt.Color.WHITE);
        label.setBackground(tagColor(text));
        label.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.5f));
        label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return label;
    }

    private java.awt.Color tagColor(String text) {
        String lower = text.toLowerCase(Locale.UK);
        if (lower.contains("unsat") || lower.contains("bottleneck") || lower.contains("failure")) {
            return WorkbenchTheme.ERROR;
        }
        if (lower.contains("sat")) {
            return WorkbenchTheme.SUCCESS;
        }
        if (lower.contains("balanced")) {
            return WorkbenchTheme.INFO;
        }
        if (lower.contains("large") || lower.contains("stress")) {
            return WorkbenchTheme.SOLVER_ACCENT;
        }
        if (lower.contains("workflow") || lower.contains("close") || lower.contains("treasury") || lower.contains("payroll")
                || lower.contains("payments") || lower.contains("expenses")) {
            return WorkbenchTheme.WORKFLOW_ACCENT;
        }
        return WorkbenchTheme.ACCENT_DIM;
    }

    /*
     * Interaction polish and responsiveness
     * -------------------------------------
     * These helpers keep the workbench comfortable to drive in a live demo by
     * wiring keyboard access, page-aware help, and simple responsive layout rules.
     */

    private void installHelpShortcuts() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "openGuide");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SLASH, InputEvent.CTRL_DOWN_MASK), "openGuide");
        getRootPane().getActionMap().put("openGuide", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                openContextGuide();
            }
        });
    }

    private void openContextGuide() {
        WorkbenchHelpDialog.show(this, buildGuideTitle(), buildGuideSubtitle(), buildGuideBody());
    }

    private void showWelcomeWalkthroughIfNeeded(boolean forceShow) {
        if (!forceShow && welcomeShown) {
            return;
        }
        welcomeShown = true;
        WorkbenchHelpDialog.show(
                this,
                forceShow ? "Demo Tour" : "Welcome To The Workbench",
                forceShow
                        ? "Use this tour when you want to demo the product or re-orient yourself quickly."
                        : "A quick first-run walkthrough so the app teaches before it overwhelms.",
                buildWelcomeWalkthroughBody()
        );
    }

    private String buildWelcomeWalkthroughBody() {
        return "1. Start on the landing page and pick one of three clean entry paths: compose a workflow, open a saved or curated workflow, or import a .wsp file.\n\n"
                + "2. Once a workflow is loaded, the dashboard opens automatically and the deeper pages become available.\n\n"
                + "3. Use the Scenario Library on the left when you want to switch to another curated case, reopen a saved workflow, compose a new one, or import a different instance file.\n\n"
                + "4. Open Workflow when you want to inspect steps, users, control rules, the authorisation matrix, or the constraint graph.\n\n"
                + "5. Open Solvers when you want report-ready evidence about runtime, search effort, and returned assignments.\n\n"
                + "6. Open Analysis when you want the analyst-facing explanation: risks, recommendations, and plain-English interpretation.\n\n"
                + "7. Use Export Analyst Brief for write-up support, and Demo Tour whenever you want a guided walkthrough again.\n\n"
                + "Tip: press F1 from any page for focused help without cluttering the main interface.";
    }

    private void updateGuideTooltip() {
        guideButton.setToolTipText("Open a guide for " + buildGuideTitle().replace("Guide: ", "").toLowerCase(Locale.UK)
                + ". Press F1 anywhere in the workbench.");
    }

    private String buildGuideTitle() {
        if (PAGE_START.equals(currentPage)) {
            return "Guide: Start";
        }
        if (PAGE_SOLVERS.equals(currentPage)) {
            return SOLVER_VIEW_ASSIGNMENTS.equals(currentSolverView)
                    ? "Guide: Solver Assignments"
                    : "Guide: Solver Overview";
        }
        if (PAGE_WORKFLOW.equals(currentPage)) {
            return "Guide: Workflow " + workflowExplorerPanel.getCurrentTab();
        }
        if (PAGE_ANALYSIS.equals(currentPage)) {
            return "Guide: Analysis";
        }
        return "Guide: Dashboard";
    }

    private String buildGuideSubtitle() {
        if (currentSummary == null) {
            return "Use the landing page to compose, select, or import a workflow before you open the analysis pages.";
        }
        return "Current workflow: " + currentSummary.getTitle() + " - press F1 from anywhere in the workbench.";
    }

    private String buildGuideBody() {
        if (PAGE_START.equals(currentPage)) {
            return buildStartGuideBody();
        }
        if (PAGE_WORKFLOW.equals(currentPage)) {
            return buildWorkflowGuideBody();
        }
        if (PAGE_SOLVERS.equals(currentPage)) {
            return buildSolverGuideBody();
        }
        if (PAGE_ANALYSIS.equals(currentPage)) {
            return buildAnalysisGuideBody();
        }
        return buildOverviewGuideBody();
    }

    private String buildStartGuideBody() {
        return "What this page is for\n\n"
                + "- The start page is intentionally quiet. It exists so you can choose how to begin without being dropped straight into a dense dashboard.\n\n"
                + "Your three entry paths\n\n"
                + "- Compose Workflow: build your own workflow directly in the GUI and optionally save it into the local library.\n"
                + "- Open Saved Or Curated Workflow: choose a built-in finance scenario or reopen a workflow you saved earlier.\n"
                + "- Import .wsp File: load an existing workflow instance from disk.\n\n"
                + "What happens next\n\n"
                + "- After a workflow is loaded, the dashboard opens automatically.\n"
                + "- The scenario library appears on the left so you can switch workflows without returning to the start page.\n"
                + "- Workflow, Solvers, and Analysis pages then become available for deeper inspection.";
    }

    private String buildOverviewGuideBody() {
        return "What this page is for\n\n"
                + "- Start on Dashboard whenever you load a new scenario or .wsp file.\n"
                + "- It gives the fastest read of the workflow outcome, what the case teaches, and what you should open next.\n\n"
                + "How to read it\n\n"
                + "- Selected Workflow: the current scenario or file.\n"
                + "- Overall Result: whether the solvers agree on SAT or UNSAT.\n"
                + "- Scenario Lesson: the teaching angle behind the current case.\n"
                + "- Analyst Takeaway: the most useful first reading of the workflow.\n"
                + "- Recommended Next Step: the best next page based on the current result.\n"
                + "- Analyst Actions: direct shortcuts when you want structure, evidence, interpretation, or a copy-ready brief.\n"
                + "- Signals And Tags: control warnings and context chips worth keeping in view.\n\n"
                + "Best next clicks\n\n"
                + "- Open Workflow when you want structure.\n"
                + "- Open Solvers when you want evidence.\n"
                + "- Open Analysis when you want the plain-English interpretation.";
    }

    private String buildWorkflowGuideBody() {
        String tab = workflowExplorerPanel.getCurrentTab();
        StringBuilder builder = new StringBuilder();
        builder.append("What this page is for\n\n");
        builder.append("- Workflow is the structure workspace. Use it to explain why a workflow is feasible or fragile before focusing on solver performance.\n\n");
        builder.append("Tabs\n\n");
        builder.append("- Overview: quickest structural reading, complexity, and coverage posture.\n");
        builder.append("- Steps: who can perform each step and how constrained it is.\n");
        builder.append("- Users: which steps each user can reach and how centralised authority is.\n");
        builder.append("- Constraints: SoD and BoD rules in plain English.\n");
        builder.append("- Matrix: full step-by-user authorisation layout.\n");
        builder.append("- Graph: the relationship network created by the active control rules.\n\n");
        builder.append("Current tab\n\n");
        if ("Overview".equals(tab)) {
            builder.append("- Use this tab for the best structural summary without reading every card.");
        } else if ("Steps".equals(tab)) {
            builder.append("- Use this tab to spot bottleneck steps, thin authorisation, or heavily controlled activities.");
        } else if ("Users".equals(tab)) {
            builder.append("- Use this tab to spot concentrated authority or underused backup users.");
        } else if ("Constraints".equals(tab)) {
            builder.append("- Use this tab to verify that the current rules express the control policy you intended.");
        } else if ("Graph".equals(tab)) {
            builder.append("- Use this tab to see how control rules connect the workflow structure visually.");
        } else {
            builder.append("- Use this tab to scan the full authority layout at a glance. Dense rows or columns often reveal concentration problems.");
        }
        builder.append("\n\nBest next click\n\n");
        builder.append("- If the structure looks fragile, move next to Analysis.\n");
        builder.append("- If the structure looks balanced, move next to Solvers for the evidence grid.");
        return builder.toString();
    }

    private String buildSolverGuideBody() {
        if (SOLVER_VIEW_ASSIGNMENTS.equals(currentSolverView)) {
            return "What this page is for\n\n"
                    + "- Solver Assignments shows the operational assignment pattern returned by each solver.\n\n"
                    + "How to read it\n\n"
                    + "- The left grid compares returned users step by step across the solvers.\n"
                    + "- The selector buttons let you focus one solver at a time.\n"
                    + "- The right panel shows that solver's assignment pattern, handoffs, and distinct assignees.\n\n"
                    + "Use this when\n\n"
                    + "- you want to know whether the solvers agree operationally, not just on SAT or UNSAT.";
        }
        return "What this page is for\n\n"
                + "- Solver Overview is the evidence workspace. It answers whether the solvers agree, how much search they performed, and what role each solver plays in the project.\n\n"
                + "How to read it\n\n"
                + "- Solver cards give the quick read for each approach.\n"
                + "- Solver Evidence Grid is the report-ready comparison table.\n"
                + "- Analyst Verdict translates those metrics into a compact judgement.\n\n"
                + "Use this when\n\n"
                + "- you want the cleanest evidence for evaluation, screenshots, or report discussion.";
    }

    private String buildAnalysisGuideBody() {
        return "What this page is for\n\n"
                + "- Analysis translates the workflow and solver evidence into an analyst-facing reading.\n\n"
                + "How to read it\n\n"
                + "- The diagnosis card explains why the current result is SAT or UNSAT.\n"
                + "- Severity sections separate hard failures, watchlist items, and healthy signals.\n"
                + "- Recommendations tell you what to inspect next before treating the workflow as strong design.\n\n"
                + "Use this page when\n\n"
                + "- you need the business explanation behind the result, not just the raw metrics.";
    }

    private void configureResponsiveLayouts() {
        int width = contentWidthEstimate();
        boolean compact = width <= 980;
        boolean narrow = width <= 1120;

        rebuildStartActionsPanel();
        dashboardTopSummaryPanel.setLayout(new GridLayout(narrow ? 2 : 1, narrow ? 1 : 2, 12, 12));
        dashboardGuidancePanel.setLayout(new GridLayout(narrow ? 3 : 1, narrow ? 1 : 3, 12, 12));
        statsPanel.setLayout(new GridLayout(compact ? 3 : 2, compact ? 2 : 3, 12, 12));

        solverCardsPanel.setLayout(new GridLayout(compact ? 0 : 1, compact ? 1 : 3, 12, compact ? 10 : 0));

        solverOverviewLowerRow.removeAll();
        if (narrow) {
            solverOverviewLowerRow.setLayout(new GridLayout(2, 1, 0, 12));
            solverOverviewLowerRow.add(solverComparisonTablePanel);
            solverOverviewLowerRow.add(solverHighlightCard);
        } else {
            solverOverviewLowerRow.setLayout(new BorderLayout(14, 0));
            solverHighlightCard.setPreferredSize(new Dimension(340, 0));
            solverOverviewLowerRow.add(solverComparisonTablePanel, BorderLayout.CENTER);
            solverOverviewLowerRow.add(solverHighlightCard, BorderLayout.EAST);
        }
        solverOverviewLowerRow.revalidate();
        solverOverviewLowerRow.repaint();
    }

    private void styleStatusBadge(String overallStatus) {
        statusBadge.setText(overallStatus);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        statusBadge.setBackground(statusColor(overallStatus));
        statusBadge.setForeground(java.awt.Color.WHITE);
    }

    private java.awt.Color statusColor(String status) {
        if ("SAT".equals(status)) {
            return WorkbenchTheme.SUCCESS;
        }
        if ("UNSAT".equals(status)) {
            return WorkbenchTheme.ERROR;
        }
        return WorkbenchTheme.WARNING;
    }

    private String buildSolverHighlights(SolverComparisonSummary summary) {
        List<SolverDisplayRow> rows = summary.getRows();
        if (rows.isEmpty()) {
            return "No solver output is currently available.";
        }

        SolverDisplayRow fastest = rows.get(0);
        SolverDisplayRow lowestNodes = null;
        SolverDisplayRow lowestBacktracks = null;

        for (SolverDisplayRow row : rows) {
            if (row.getRuntimeMillis() < fastest.getRuntimeMillis()) {
                fastest = row;
            }
            if (!row.hasExplicitSearchMetrics()) {
                continue;
            }
            if (lowestNodes == null || row.getNodes() < lowestNodes.getNodes()) {
                lowestNodes = row;
            }
            if (lowestBacktracks == null || row.getBacktracks() < lowestBacktracks.getBacktracks()) {
                lowestBacktracks = row;
            }
        }

        StringBuilder builder = new StringBuilder();
        builder.append("Evidence read").append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("- Fastest runtime: ").append(fastest.getSolverName()).append(" at ")
                .append(fastest.getRuntimeMillis()).append(" ms.").append(System.lineSeparator());
        if (lowestNodes != null) {
            builder.append("- Lowest node count (explicit search solvers only): ")
                    .append(lowestNodes.getSolverName()).append(" with ")
                    .append(lowestNodes.getNodes()).append(" explored nodes.").append(System.lineSeparator());
        }
        if (lowestBacktracks != null) {
            builder.append("- Lowest backtracking cost (explicit search solvers only): ")
                    .append(lowestBacktracks.getSolverName()).append(" with ")
                    .append(lowestBacktracks.getBacktracks()).append(" backtracks.").append(System.lineSeparator());
        }
        builder.append("- Solver agreement: ").append(summary.isAgreement() ? "yes" : "no")
                .append(".").append(System.lineSeparator()).append(System.lineSeparator());

        builder.append("Solver roles").append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("- Backtracking: baseline direct-search solver.").append(System.lineSeparator());
        builder.append("- Pattern-Based: WSP specialist using structural grouping patterns.").append(System.lineSeparator());
        builder.append("- SAT-Based: general-purpose SAT comparison baseline.").append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Analyst takeaway").append(System.lineSeparator()).append(System.lineSeparator());
        builder.append(summary.getAnalystTakeaway()).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Open the Assignments tab for the per-step comparison view.");
        return builder.toString();
    }

    private String buildInterpretation(SolverComparisonSummary summary) {
        StringBuilder builder = new StringBuilder();
        builder.append("Source: ").append(summary.getSourceLabel()).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append(summary.getDescription()).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Concept: ").append(summary.getScenarioConcept()).append(System.lineSeparator());
        builder.append("Expected outcome: ").append(summary.getExpectedOutcome()).append(System.lineSeparator());
        builder.append("Complexity: ").append(summary.getWorkflowComplexity()).append(" - ").append(summary.getWorkflowComplexityNote()).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append(summary.getAnalystTakeaway()).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Recommended next step: ").append(summary.getRecommendedNextStep()).append(System.lineSeparator()).append(System.lineSeparator());

        if (summary.isAgreement()) {
            builder.append("All three solver strategies agree on the workflow outcome: ")
                    .append(summary.getOverallStatus())
                    .append(". ");
        } else {
            builder.append("At least one solver disagreed with the others, so this workflow should be reviewed before it is cited in the final report. ");
        }

        if ("SAT".equals(summary.getOverallStatus())) {
            builder.append("The authorisation structure and duty constraints still permit a valid assignment.");
        } else if ("UNSAT".equals(summary.getOverallStatus())) {
            builder.append("The current rules and authorisations create a bottleneck that prevents any valid assignment.");
        } else {
            builder.append("Inspect the solver cards and assignments to understand the disagreement.");
        }

        builder.append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Workflow size: ")
                .append(summary.getStepCount()).append(" steps, ")
                .append(summary.getUserCount()).append(" users, ")
                .append(summary.getConstraintCount()).append(" constraints.");

        return builder.toString();
    }

    private String shortSolverRole(String solverName) {
        if ("Backtracking".equals(solverName)) {
            return "Baseline direct search";
        }
        if ("Pattern-Based".equals(solverName)) {
            return "WSP specialist";
        }
        return "SAT baseline";
    }

    private String slugify(String text) {
        return text.toLowerCase(Locale.UK).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    private int contentWidthEstimate() {
        int width = pageHost.getWidth();
        if (width <= 0) {
            width = getWidth() - 380;
        }
        return Math.max(0, width);
    }

    private int dashboardAvailableWidth() {
        int width = pageHost.getWidth();
        if (width <= 0) {
            width = dashboardScrollPane.getViewport().getWidth();
        }
        if (width <= 0) {
            width = contentWidthEstimate();
        }
        return width;
    }

    private void resetScrollPosition(JScrollPane scrollPane) {
        SwingUtilities.invokeLater(() -> {
            scrollPane.getViewport().setViewPosition(new Point(0, 0));
            scrollPane.getVerticalScrollBar().setValue(0);
            scrollPane.getHorizontalScrollBar().setValue(0);
        });
    }

    private static final class ViewportFillPanel extends JPanel implements Scrollable {
        private ViewportFillPanel() {
            super();
        }

        private ViewportFillPanel(java.awt.LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(visibleRect.height - 32, 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
