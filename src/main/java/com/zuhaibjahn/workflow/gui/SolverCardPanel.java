package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.JTextArea;

/**
 * Dense visual card for one solver result.
 *
 * The earlier version stretched metric rows vertically to fill the page. This
 * version keeps the card compact and adds more genuinely useful content.
 */
public final class SolverCardPanel extends SurfacePanel {
    public SolverCardPanel(SolverDisplayRow row) {
        super(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER, 22);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel solverName = new JLabel(row.getSolverName());
        solverName.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 16f));
        solverName.setForeground(WorkbenchTheme.TEXT);

        JLabel badge = buildBadge(row.getStatus());

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(solverName, BorderLayout.WEST);
        headerRow.add(badge, BorderLayout.EAST);

        JTextArea profileLabel = buildBodyText(profileFor(row.getSolverName()), WorkbenchTheme.TEXT_FAINT, 10.5f);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 10, 0));
        metrics.setOpaque(false);
        metrics.add(buildMetricTile("Runtime", row.getRuntimeMillis() + " ms"));
        metrics.add(buildMetricTile("Nodes", row.getNodesDisplay()));
        metrics.add(buildMetricTile("Backtracks", row.getBacktracksDisplay()));

        JPanel signalRow = new JPanel(new GridLayout(1, 2, 8, 0));
        signalRow.setOpaque(false);
        signalRow.add(buildSignalPill("Assign.", hasAssignment(row) ? "Yes" : "No", true));
        signalRow.add(buildSignalPill("Effort", effortLabel(row), false));

        JTextArea footer = buildBodyText(buildFooterText(row), WorkbenchTheme.TEXT_MUTED, 10.5f);

        content.add(headerRow);
        content.add(Box.createVerticalStrut(4));
        content.add(profileLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(metrics);
        content.add(Box.createVerticalStrut(8));
        content.add(signalRow);
        content.add(Box.createVerticalStrut(8));
        content.add(footer);

        add(content, BorderLayout.NORTH);
    }

    private JLabel buildBadge(String status) {
        JLabel badge = new JLabel(status, SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 12f));
        badge.setForeground(Color.WHITE);
        badge.setBackground(statusColor(status));
        badge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return badge;
    }

    private JPanel buildMetricTile(String label, String value) {
        SurfacePanel panel = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel labelView = new JLabel(label, SwingConstants.LEFT);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.LABEL_FONT);
        labelView.setAlignmentX(LEFT_ALIGNMENT);

        JLabel valueView = new JLabel(value, SwingConstants.LEFT);
        valueView.setForeground(WorkbenchTheme.TEXT);
        valueView.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));
        valueView.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(labelView);
        panel.add(Box.createVerticalStrut(4));
        panel.add(valueView);
        return panel;
    }

    private JTextArea buildBodyText(String text, Color color, float size) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(color);
        area.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(size));
        area.setBorder(null);
        area.setAlignmentX(LEFT_ALIGNMENT);
        return area;
    }

    private JPanel buildSignalPill(String label, String value, boolean accent) {
        SurfacePanel pill = new SurfacePanel(accent ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.CHROME,
                accent ? WorkbenchTheme.BORDER : WorkbenchTheme.BORDER_SUBTLE, 16);
        pill.setLayout(new BorderLayout(8, 0));
        pill.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JLabel labelView = new JLabel(label);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JLabel valueView = new JLabel(value, SwingConstants.RIGHT);
        valueView.setForeground(accent ? WorkbenchTheme.TEXT : WorkbenchTheme.TEXT_MUTED);
        valueView.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));

        pill.add(labelView, BorderLayout.WEST);
        pill.add(valueView, BorderLayout.EAST);
        return pill;
    }

    private boolean hasAssignment(SolverDisplayRow row) {
        return !row.getAssignmentText().startsWith("No assignment");
    }

    private String effortLabel(SolverDisplayRow row) {
        if (!row.hasExplicitSearchMetrics()) {
            return "N/A";
        }
        long effort = row.getNodes() + row.getBacktracks();
        if (effort <= 2) {
            return "Low";
        }
        if (effort <= 10) {
            return "Medium";
        }
        return "High";
    }

    private String buildFooterText(SolverDisplayRow row) {
        if (!hasAssignment(row)) {
            return "No feasible assignment was found for this solver run.";
        }
        return "See the Assignments tab for the returned assignment.";
    }

    private String profileFor(String solverName) {
        if ("Backtracking".equals(solverName)) {
            return "Direct assignment search baseline";
        }
        if ("Pattern-Based".equals(solverName)) {
            return "Pattern-guided WSP solving";
        }
        if ("SAT-Based".equals(solverName)) {
            return "General SAT encoding baseline";
        }
        return "Solver profile unavailable";
    }

    private Color statusColor(String status) {
        if ("SAT".equals(status)) {
            return WorkbenchTheme.SUCCESS;
        }
        if ("UNSAT".equals(status)) {
            return WorkbenchTheme.ERROR;
        }
        return WorkbenchTheme.WARNING;
    }
}
