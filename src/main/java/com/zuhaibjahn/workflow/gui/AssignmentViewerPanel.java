package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Assignment viewer that uses the space for comparison, summary, and a
 * structured assignment drill-down rather than a sparse text dump.
 */
public final class AssignmentViewerPanel extends JPanel {
    private final JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel summaryGrid = new JPanel(new java.awt.GridLayout(1, 4, 12, 0));
    private final DefaultTableModel comparisonModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable comparisonTable = new JTable(comparisonModel);
    private final List<JButton> selectorButtons = new ArrayList<JButton>();
    private final List<SolverDisplayRow> currentRows = new ArrayList<SolverDisplayRow>();
    private final Map<String, Map<String, String>> assignmentsBySolver = new LinkedHashMap<String, Map<String, String>>();
    private final List<String> orderedSteps = new ArrayList<String>();

    private final JLabel detailTitle = new JLabel("Assignment Detail");
    private final JPanel detailMetricRow = new JPanel(new java.awt.GridLayout(1, 3, 8, 0));
    private final JPanel assignmentLinesPanel = new JPanel();
    private final JTextArea detailSummaryArea = buildDetailArea();

    public AssignmentViewerPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        selectorRow.setOpaque(false);
        summaryGrid.setOpaque(false);
        detailMetricRow.setOpaque(false);
        assignmentLinesPanel.setOpaque(false);
        assignmentLinesPanel.setLayout(new BoxLayout(assignmentLinesPanel, BoxLayout.Y_AXIS));

        comparisonTable.setRowHeight(34);
        comparisonTable.setFillsViewportHeight(true);
        comparisonTable.setShowHorizontalLines(true);
        comparisonTable.setShowVerticalLines(false);
        comparisonTable.setGridColor(WorkbenchTheme.BORDER_SUBTLE);
        comparisonTable.setBackground(WorkbenchTheme.PANEL_ALT);
        comparisonTable.setForeground(WorkbenchTheme.TEXT);
        comparisonTable.setFont(WorkbenchTheme.BODY_FONT.deriveFont(12f));
        comparisonTable.setEnabled(false);
        comparisonTable.setDefaultRenderer(Object.class, new AssignmentCellRenderer());

        JTableHeader header = comparisonTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(WorkbenchTheme.CHROME);
        header.setForeground(WorkbenchTheme.TEXT);
        header.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 11f));
        header.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        add(selectorRow, BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    public void showAssignments(List<SolverDisplayRow> rows) {
        currentRows.clear();
        currentRows.addAll(rows);
        selectorRow.removeAll();
        summaryGrid.removeAll();
        detailMetricRow.removeAll();
        assignmentLinesPanel.removeAll();
        selectorButtons.clear();
        assignmentsBySolver.clear();
        orderedSteps.clear();

        buildAssignmentMaps(rows);
        rebuildComparisonTable();

        for (SolverDisplayRow row : rows) {
            final String key = row.getSolverName();
            JButton button = buildSelectorButton(key);
            button.addActionListener(event -> selectSolver(key));
            selectorButtons.add(button);
            selectorRow.add(button);
        }

        if (!rows.isEmpty()) {
            selectSolver(rows.get(0).getSolverName());
        }

        revalidate();
        repaint();
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(summaryGrid, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridBagLayout());
        lower.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.58;
        gbc.insets = new java.awt.Insets(0, 0, 0, 14);
        lower.add(buildComparisonCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new java.awt.Insets(0, 0, 0, 0);
        lower.add(buildDetailCard(), gbc);

        body.add(lower, BorderLayout.CENTER);
        return body;
    }

    private JPanel buildComparisonCard() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Step Comparison");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JLabel subtitle = new JLabel("Compare which user each solver assigns to each workflow step.");
        subtitle.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitle.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitle);

        JScrollPane scrollPane = new JScrollPane(comparisonTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(WorkbenchTheme.PANEL_ALT);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        card.add(top, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDetailCard() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        detailTitle.setForeground(WorkbenchTheme.TEXT);
        detailTitle.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JLabel subtitle = new JLabel("Focused reading view with solver metrics and per-step assignments.");
        subtitle.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitle.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(detailTitle);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitle);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(detailMetricRow, BorderLayout.NORTH);

        JScrollPane assignmentsScroll = new JScrollPane(assignmentLinesPanel);
        assignmentsScroll.setBorder(null);
        assignmentsScroll.setOpaque(false);
        assignmentsScroll.getViewport().setOpaque(false);
        assignmentsScroll.getViewport().setBackground(WorkbenchTheme.PANEL_ALT);
        assignmentsScroll.getVerticalScrollBar().setUnitIncrement(16);
        body.add(assignmentsScroll, BorderLayout.CENTER);

        SurfacePanel noteCard = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        noteCard.setLayout(new BorderLayout());
        noteCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        noteCard.add(detailSummaryArea, BorderLayout.CENTER);
        body.add(noteCard, BorderLayout.SOUTH);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JTextArea buildDetailArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setOpaque(false);
        area.setForeground(WorkbenchTheme.TEXT_MUTED);
        area.setFont(WorkbenchTheme.BODY_FONT.deriveFont(11.5f));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        return area;
    }

    private JButton buildSelectorButton(String label) {
        JButton button = new JButton(label);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        button.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 12f));
        button.setForeground(WorkbenchTheme.TEXT_MUTED);
        button.setBackground(WorkbenchTheme.OUTLINE_BUTTON);
        button.setAlignmentY(Component.CENTER_ALIGNMENT);
        return button;
    }

    private void selectSolver(String key) {
        for (JButton button : selectorButtons) {
            boolean active = key.equals(button.getText());
            button.setBackground(active ? WorkbenchTheme.ACCENT : WorkbenchTheme.OUTLINE_BUTTON);
            button.setForeground(active ? java.awt.Color.WHITE : WorkbenchTheme.TEXT_MUTED);
        }

        SolverDisplayRow selectedRow = findRow(key);
        if (selectedRow == null) {
            return;
        }

        Map<String, String> assignment = assignmentsBySolver.get(key);
        int assignedSteps = assignment == null ? 0 : assignment.size();
        Set<String> assignees = assignment == null ? new LinkedHashSet<String>() : new LinkedHashSet<String>(assignment.values());

        summaryGrid.removeAll();
        summaryGrid.add(new SummaryStatCard("Assigned Steps", String.valueOf(assignedSteps), "Steps with returned assignees"));
        summaryGrid.add(new SummaryStatCard("Distinct Assignees", String.valueOf(assignees.size()), "Users used in this assignment"));
        summaryGrid.add(new SummaryStatCard("Handoffs", String.valueOf(countHandoffs(assignment)), "Changes of assignee across steps"));
        summaryGrid.add(new SummaryStatCard("Cross-Solver Match", assignmentMatchLabel(key), "How this assignment compares"));

        detailTitle.setText(key + " Assignment");
        rebuildDetail(selectedRow, assignment);
        summaryGrid.revalidate();
        summaryGrid.repaint();
    }

    private void rebuildDetail(SolverDisplayRow row, Map<String, String> assignment) {
        detailMetricRow.removeAll();
        detailMetricRow.add(buildMetricTile("Runtime", row.getRuntimeMillis() + " ms"));
        detailMetricRow.add(buildMetricTile("Nodes", row.getNodesDisplay()));
        detailMetricRow.add(buildMetricTile("Backtracks", row.getBacktracksDisplay()));

        assignmentLinesPanel.removeAll();
        if (assignment == null || assignment.isEmpty()) {
            assignmentLinesPanel.add(buildEmptyCard(
                    "No returned assignment",
                    "This solver did not return a feasible assignment for the current workflow."
            ));
        } else {
            for (String step : orderedSteps) {
                String user = assignment.get(step);
                if (user != null) {
                    assignmentLinesPanel.add(buildAssignmentLine(step, user));
                    assignmentLinesPanel.add(Box.createVerticalStrut(8));
                }
            }
        }

        detailSummaryArea.setText(buildDetailSummary(row, assignment));
        detailMetricRow.revalidate();
        detailMetricRow.repaint();
        assignmentLinesPanel.revalidate();
        assignmentLinesPanel.repaint();
    }

    private SurfacePanel buildMetricTile(String label, String value) {
        SurfacePanel panel = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel labelView = new JLabel(label);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.LABEL_FONT);
        labelView.setAlignmentX(LEFT_ALIGNMENT);

        JLabel valueView = new JLabel(value);
        valueView.setForeground(WorkbenchTheme.TEXT);
        valueView.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));
        valueView.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(labelView);
        panel.add(Box.createVerticalStrut(4));
        panel.add(valueView);
        return panel;
    }

    private SurfacePanel buildAssignmentLine(String step, String user) {
        SurfacePanel line = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        line.setLayout(new BorderLayout(10, 0));
        line.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel stepLabel = new JLabel(step);
        stepLabel.setForeground(WorkbenchTheme.TEXT);
        stepLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 12.5f));

        JLabel userLabel = new JLabel(user, SwingConstants.RIGHT);
        userLabel.setForeground(WorkbenchTheme.TEXT_MUTED);
        userLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.PLAIN, 12f));

        line.add(stepLabel, BorderLayout.WEST);
        line.add(userLabel, BorderLayout.EAST);
        return line;
    }

    private SurfacePanel buildEmptyCard(String title, String bodyText) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 13f));

        JTextArea body = new JTextArea(bodyText);
        body.setEditable(false);
        body.setOpaque(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setForeground(WorkbenchTheme.TEXT_MUTED);
        body.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11f));
        body.setBorder(null);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void buildAssignmentMaps(List<SolverDisplayRow> rows) {
        for (SolverDisplayRow row : rows) {
            Map<String, String> assignment = parseAssignment(row.getAssignmentText());
            assignmentsBySolver.put(row.getSolverName(), assignment);
            for (String step : assignment.keySet()) {
                if (!orderedSteps.contains(step)) {
                    orderedSteps.add(step);
                }
            }
        }
    }

    private void rebuildComparisonTable() {
        List<String> columns = new ArrayList<String>();
        columns.add("Step");
        for (SolverDisplayRow row : currentRows) {
            columns.add(row.getSolverName());
        }

        Object[][] data = new Object[orderedSteps.size()][columns.size()];
        for (int i = 0; i < orderedSteps.size(); i++) {
            String step = orderedSteps.get(i);
            data[i][0] = step;
            for (int solverIndex = 0; solverIndex < currentRows.size(); solverIndex++) {
                String solverName = currentRows.get(solverIndex).getSolverName();
                Map<String, String> assignment = assignmentsBySolver.get(solverName);
                data[i][solverIndex + 1] = assignment.containsKey(step) ? assignment.get(step) : "-";
            }
        }

        comparisonModel.setDataVector(data, columns.toArray(new String[0]));
        if (comparisonTable.getColumnCount() > 0) {
            comparisonTable.getColumnModel().getColumn(0).setPreferredWidth(150);
            for (int i = 1; i < comparisonTable.getColumnCount(); i++) {
                comparisonTable.getColumnModel().getColumn(i).setPreferredWidth(120);
            }
        }
    }

    private Map<String, String> parseAssignment(String text) {
        Map<String, String> assignment = new LinkedHashMap<String, String>();
        if (text == null || text.startsWith("No assignment")) {
            return assignment;
        }

        String[] lines = text.split("\\R");
        for (String line : lines) {
            int arrow = line.indexOf("->");
            if (arrow < 0) {
                continue;
            }
            String step = line.substring(0, arrow).trim();
            String user = line.substring(arrow + 2).trim();
            assignment.put(step, simplifyUser(user));
        }
        return assignment;
    }

    private String simplifyUser(String raw) {
        if (raw.startsWith("User{") && raw.endsWith("}")) {
            return raw.substring(5, raw.length() - 1);
        }
        return raw;
    }

    private int countHandoffs(Map<String, String> assignment) {
        String previous = null;
        int handoffs = 0;
        for (String step : orderedSteps) {
            String current = assignment.get(step);
            if (current == null) {
                continue;
            }
            if (previous != null && !previous.equals(current)) {
                handoffs++;
            }
            previous = current;
        }
        return handoffs;
    }

    private String assignmentMatchLabel(String solverName) {
        Map<String, String> selected = assignmentsBySolver.get(solverName);
        if (selected == null || selected.isEmpty()) {
            return "Unavailable";
        }
        for (Map.Entry<String, Map<String, String>> entry : assignmentsBySolver.entrySet()) {
            if (entry.getKey().equals(solverName)) {
                continue;
            }
            if (!selected.equals(entry.getValue())) {
                return "Divergent";
            }
        }
        return "Aligned";
    }

    private String buildDetailSummary(SolverDisplayRow row, Map<String, String> assignment) {
        if (assignment == null || assignment.isEmpty()) {
            return "This solver found no feasible assignment. Review the workflow controls, authorisations, and constraint mix for the blocking condition.";
        }

        return "This assignment covers " + assignment.size() + " workflow steps using "
                + new LinkedHashSet<String>(assignment.values()).size() + " distinct users. "
                + (row.hasExplicitSearchMetrics()
                ? "Search effort was measured at " + row.getNodes() + " explored nodes and "
                        + row.getBacktracks() + " backtracks."
                : "The SAT-based route does not expose comparable workflow-level node or backtrack counts, so only runtime is shown above.");
    }

    private SolverDisplayRow findRow(String key) {
        for (SolverDisplayRow row : currentRows) {
            if (key.equals(row.getSolverName())) {
                return row;
            }
        }
        return null;
    }

    private static final class AssignmentCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            label.setBackground(row % 2 == 0 ? WorkbenchTheme.PANEL_ALT : WorkbenchTheme.PANEL);
            label.setForeground(column == 0 ? WorkbenchTheme.TEXT : WorkbenchTheme.TEXT_MUTED);
            label.setFont(WorkbenchTheme.BODY_FONT.deriveFont(column == 0 ? Font.BOLD : Font.PLAIN, 12f));
            label.setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
            if ("-".equals(value)) {
                label.setForeground(WorkbenchTheme.TEXT_FAINT);
            }
            return label;
        }
    }
}
