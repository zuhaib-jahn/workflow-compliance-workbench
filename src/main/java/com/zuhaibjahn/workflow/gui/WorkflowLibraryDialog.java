package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Component;
import java.awt.Font;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.AbstractButton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.zuhaibjahn.workflow.demo.WorkflowScenario;

/**
 * Picks either a curated scenario or a saved user-authored workflow.
 *
 * This dialog is the shared library entry point for the landing page: it keeps
 * built-in teaching cases and locally saved custom workflows in one searchable
 * place so both routes feed the same workbench flow.
 */
public final class WorkflowLibraryDialog extends JDialog {
    private static final DateTimeFormatter UPDATED_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm")
            .withLocale(Locale.UK)
            .withZone(ZoneId.systemDefault());

    private final List<WorkflowScenario> scenarios;
    private final SavedWorkflowStore store;
    private final JTextField searchField = new JTextField();
    private final JPanel curatedPanel = new JPanel();
    private final JPanel savedPanel = new JPanel();
    private final JLabel savedEmptyLabel = new JLabel("No saved workflows yet.");
    private WorkflowSelection selection;

    private WorkflowLibraryDialog(Frame owner, List<WorkflowScenario> scenarios, SavedWorkflowStore store) {
        super(owner, "Open Workflow Library", true);
        this.scenarios = scenarios;
        this.store = store;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(new Dimension(920, 760));
        setMinimumSize(new Dimension(840, 680));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(WorkbenchTheme.BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        add(buildContent(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        refreshLists();
    }

    public static WorkflowSelection showDialog(Frame owner, List<WorkflowScenario> scenarios, SavedWorkflowStore store) {
        WorkflowLibraryDialog dialog = new WorkflowLibraryDialog(owner, scenarios, store);
        dialog.setVisible(true);
        return dialog.selection;
    }

    private JPanel buildContent() {
        JPanel shell = new JPanel(new BorderLayout(12, 12));
        shell.setOpaque(false);
        shell.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));

        SurfacePanel intro = new SurfacePanel(WorkbenchTheme.DASHBOARD_WASH, WorkbenchTheme.ACCENT_DIM, 24);
        intro.setLayout(new BorderLayout(0, 8));
        intro.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Open A Workflow");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.SECTION_FONT);

        JTextArea subtitle = createReadOnlyArea(
                "Choose a curated finance case or reopen a saved custom workflow. Both load into the same dashboard, workflow, solver, and analysis views."
        );
        subtitle.setRows(2);

        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WorkbenchTheme.SOLVER_ACCENT),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        searchField.setBackground(WorkbenchTheme.PANEL_ALT);
        searchField.setForeground(WorkbenchTheme.TEXT);
        searchField.setCaretColor(WorkbenchTheme.TEXT);
        searchField.setToolTipText("Search by scenario title, concept, or saved workflow title.");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshLists();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshLists();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshLists();
            }
        });

        JPanel introStack = new JPanel();
        introStack.setOpaque(false);
        introStack.setLayout(new BoxLayout(introStack, BoxLayout.Y_AXIS));
        introStack.add(title);
        introStack.add(Box.createVerticalStrut(6));
        introStack.add(subtitle);
        introStack.add(Box.createVerticalStrut(10));
        introStack.add(searchField);

        intro.add(introStack, BorderLayout.CENTER);

        curatedPanel.setOpaque(false);
        curatedPanel.setLayout(new BoxLayout(curatedPanel, BoxLayout.Y_AXIS));

        savedPanel.setOpaque(false);
        savedPanel.setLayout(new BoxLayout(savedPanel, BoxLayout.Y_AXIS));

        JPanel sections = new JPanel(new GridLayout(1, 2, 12, 0));
        sections.setOpaque(false);
        sections.add(buildSectionCard("Curated Scenarios", "Built-in teaching cases ready to load.", curatedPanel));
        sections.add(buildSectionCard("Saved Workflows", "Your locally saved custom workflows.", savedPanel));

        JScrollPane scrollPane = new JScrollPane(sections);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(WorkbenchTheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        shell.add(intro, BorderLayout.NORTH);
        shell.add(scrollPane, BorderLayout.CENTER);
        return shell;
    }

    private SurfacePanel buildSectionCard(String title, String subtitle, JPanel body) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 22);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD, 14f));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitleLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitleLabel);

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(null);
        bodyScroll.setOpaque(false);
        bodyScroll.getViewport().setOpaque(false);
        bodyScroll.getViewport().setBackground(WorkbenchTheme.PANEL_ALT);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(14);
        bodyScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        card.add(header, BorderLayout.NORTH);
        card.add(bodyScroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 14, 14, 14));

        JLabel note = new JLabel("Use the landing page to compose a new workflow if nothing suitable is saved yet.");
        note.setForeground(WorkbenchTheme.TEXT_FAINT);
        note.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        WorkbenchButton closeButton = new WorkbenchButton("Close", false);
        closeButton.addActionListener(event -> dispose());

        footer.add(note, BorderLayout.WEST);
        footer.add(closeButton, BorderLayout.EAST);
        return footer;
    }

    /*
     * Library refresh
     * ---------------
     * Search text filters both curated and saved sections at once so the dialog
     * behaves like one workflow library rather than two unrelated pickers.
     */

    private void refreshLists() {
        String term = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.UK);

        curatedPanel.removeAll();
        for (WorkflowScenario scenario : scenarios) {
            String haystack = (scenario.getName() + " " + scenario.getDescription() + " " + scenario.getConcept() + " "
                    + scenario.getTeachingNote()).toLowerCase(Locale.UK);
            if (term.isEmpty() || haystack.contains(term)) {
                curatedPanel.add(buildScenarioCard(scenario));
                curatedPanel.add(Box.createVerticalStrut(10));
            }
        }
        if (curatedPanel.getComponentCount() == 0) {
            curatedPanel.add(buildEmptyState("No curated scenarios match the current search."));
        }

        savedPanel.removeAll();
        try {
            List<SavedWorkflowSummary> summaries = store.listSavedWorkflows();
            List<SavedWorkflowSummary> matches = new ArrayList<SavedWorkflowSummary>();
            for (SavedWorkflowSummary summary : summaries) {
                String haystack = (summary.getTitle() + " " + summary.getDescription()).toLowerCase(Locale.UK);
                if (term.isEmpty() || haystack.contains(term)) {
                    matches.add(summary);
                }
            }
            if (matches.isEmpty()) {
                savedPanel.add(buildEmptyState("No saved workflows match the current search."));
            } else {
                for (SavedWorkflowSummary summary : matches) {
                    savedPanel.add(buildSavedCard(summary));
                    savedPanel.add(Box.createVerticalStrut(10));
                }
            }
        } catch (IOException e) {
            savedEmptyLabel.setText("Saved workflows could not be read.");
            savedPanel.add(buildEmptyState(savedEmptyLabel.getText()));
        }

        curatedPanel.revalidate();
        curatedPanel.repaint();
        savedPanel.revalidate();
        savedPanel.repaint();
    }

    private SurfacePanel buildScenarioCard(WorkflowScenario scenario) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL, WorkbenchTheme.BORDER, 18);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        JLabel title = new JLabel(scenario.getName());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD, 13.5f));

        JTextArea body = createReadOnlyArea(scenario.getDescription() + "\n\nFocus: " + scenario.getConcept()
                + "\nTeaches: " + scenario.getTeachingNote());
        body.setRows(4);

        JPanel tags = buildTagRow(
                scenario.getExpectedOutcome().replace("Expected ", ""),
                scenario.getSizeLabel(),
                scenario.getDomain()
        );

        WorkbenchButton openButton = new WorkbenchButton("Load Scenario", true);
        openButton.addActionListener(event -> {
            selection = WorkflowSelection.forScenario(scenario);
            dispose();
        });

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.add(tags);
        footer.add(Box.createVerticalStrut(8));
        footer.add(openButton);

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        wireCardSelection(card, () -> {
            selection = WorkflowSelection.forScenario(scenario);
            dispose();
        });
        return card;
    }

    private SurfacePanel buildSavedCard(SavedWorkflowSummary summary) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL, WorkbenchTheme.BORDER, 18);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        JLabel title = new JLabel(summary.getTitle());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD, 13.5f));

        JTextArea body = createReadOnlyArea(summary.getDescription() + "\n\nUpdated: "
                + UPDATED_FORMAT.format(summary.getLastModified()));
        body.setRows(4);

        JPanel tags = buildTagRow("Saved", "Custom Workflow");

        WorkbenchButton openButton = new WorkbenchButton("Load Saved Workflow", true);
        openButton.addActionListener(event -> {
            selection = WorkflowSelection.forSaved(summary);
            dispose();
        });

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.add(tags);
        footer.add(Box.createVerticalStrut(8));
        footer.add(openButton);

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        wireCardSelection(card, () -> {
            selection = WorkflowSelection.forSaved(summary);
            dispose();
        });
        return card;
    }

    private SurfacePanel buildEmptyState(String message) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 18);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTextArea body = createReadOnlyArea(message);
        body.setRows(3);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private static JTextArea createReadOnlyArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(WorkbenchTheme.TEXT_MUTED);
        area.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11.2f));
        area.setBorder(null);
        return area;
    }

    private JPanel buildTagRow(String... tags) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        for (int i = 0; i < tags.length; i++) {
            if (tags[i] == null || tags[i].trim().isEmpty()) {
                continue;
            }
            row.add(buildTag(tags[i]));
            if (i < tags.length - 1) {
                row.add(Box.createHorizontalStrut(6));
            }
        }
        return row;
    }

    private JLabel buildTag(String text) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setForeground(Color.WHITE);
        label.setBackground(tagColor(text));
        label.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.5f));
        label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return label;
    }

    private Color tagColor(String text) {
        String lower = text.toLowerCase(Locale.UK);
        if (lower.contains("unsat")) {
            return WorkbenchTheme.ERROR;
        }
        if (lower.contains("sat")) {
            return WorkbenchTheme.SUCCESS;
        }
        if (lower.contains("saved") || lower.contains("custom")) {
            return WorkbenchTheme.ACCENT;
        }
        if (lower.contains("small") || lower.contains("medium") || lower.contains("large")) {
            return WorkbenchTheme.SOLVER_ACCENT;
        }
        return WorkbenchTheme.WORKFLOW_ACCENT;
    }

    private void wireCardSelection(Component root, Runnable action) {
        java.awt.event.MouseAdapter listener = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(event)) {
                    action.run();
                }
            }
        };
        attachCardSelection(root, listener);
    }

    private void attachCardSelection(Component component, java.awt.event.MouseAdapter listener) {
        if (component instanceof AbstractButton) {
            return;
        }
        component.addMouseListener(listener);
        component.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                attachCardSelection(child, listener);
            }
        }
    }

    /**
     * Result object for the workflow library picker.
     */
    public static final class WorkflowSelection {
        private final WorkflowScenario scenario;
        private final SavedWorkflowSummary savedWorkflow;

        private WorkflowSelection(WorkflowScenario scenario, SavedWorkflowSummary savedWorkflow) {
            this.scenario = scenario;
            this.savedWorkflow = savedWorkflow;
        }

        public static WorkflowSelection forScenario(WorkflowScenario scenario) {
            return new WorkflowSelection(scenario, null);
        }

        public static WorkflowSelection forSaved(SavedWorkflowSummary savedWorkflow) {
            return new WorkflowSelection(null, savedWorkflow);
        }

        public boolean isScenario() {
            return scenario != null;
        }

        public WorkflowScenario getScenario() {
            return scenario;
        }

        public SavedWorkflowSummary getSavedWorkflow() {
            return savedWorkflow;
        }
    }
}
