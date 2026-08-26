package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.JTextArea;

/**
 * Displays analyst-facing signals, recommendations, and interpretation in a
 * responsive, scroll-safe layout.
 */
public final class InsightBoardPanel extends JPanel {
    private final JPanel content = new JPanel();
    private final JScrollPane scrollPane = new JScrollPane(content);

    public InsightBoardPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());

        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(WorkbenchTheme.PANEL);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void showInsights(SolverComparisonSummary summary, String interpretationText) {
        content.removeAll();

        RiskBadgeStripPanel badgeStrip = new RiskBadgeStripPanel();
        badgeStrip.showBadges(summary.getRiskBadgeLabels());
        badgeStrip.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel topStats = new JPanel(new GridLayout(isCompact() ? 2 : 1, isCompact() ? 2 : 4, 12, 12));
        topStats.setOpaque(false);
        topStats.setAlignmentX(Component.LEFT_ALIGNMENT);
        topStats.add(new SummaryStatCard("Signals", String.valueOf(summary.getRiskFlags().size()), "Structural warnings"));
        topStats.add(new SummaryStatCard("Posture", posture(summary), "Current workflow risk tone"));
        topStats.add(new SummaryStatCard("Tightest Step", tightestStep(summary), tightestStepNote(summary)));
        topStats.add(new SummaryStatCard("Coverage Leader", coverageLeader(summary), coverageLeaderNote(summary)));

        JPanel signalList = buildLineList(summary.getRiskFlags(), "Analyst Signal");
        JPanel recommendationList = buildLineList(buildRecommendations(summary), "Recommended Action");

        JPanel middleRow = new JPanel(new GridLayout(isCompact() ? 2 : 1, isCompact() ? 1 : 2, 12, 12));
        middleRow.setOpaque(false);
        middleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        middleRow.add(buildSectionCard("Signals", "Structural risks or noteworthy control signals.", signalList));
        middleRow.add(buildSectionCard("Actions", "Practical follow-up questions or next actions.", recommendationList));

        content.add(buildDiagnosisCard(summary));
        content.add(Box.createVerticalStrut(10));
        content.add(badgeStrip);
        content.add(Box.createVerticalStrut(12));
        content.add(topStats);
        content.add(Box.createVerticalStrut(12));
        content.add(middleRow);
        content.add(Box.createVerticalStrut(12));
        content.add(buildInterpretationCard(interpretationText));

        revalidate();
        repaint();
        scrollToTop();
    }

    private boolean isCompact() {
        return getWidth() > 0 && getWidth() <= 860;
    }

    public void scrollToTop() {
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private JPanel buildLineList(List<String> lines, String pillText) {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (lines.isEmpty()) {
            list.add(buildEmptyCard("No items to review", "This workflow currently has no noteworthy items in this section."));
            return list;
        }

        for (int i = 0; i < lines.size(); i++) {
            list.add(buildLineCard(pillText, lines.get(i)));
            if (i < lines.size() - 1) {
                list.add(Box.createVerticalStrut(8));
            }
        }
        return list;
    }

    private JPanel buildSectionCard(String title, String subtitle, JPanel body) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitleLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(titleLabel);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitleLabel);

        card.add(top, BorderLayout.NORTH);
        if (isCompact()) {
            JScrollPane bodyScroll = new JScrollPane(body);
            bodyScroll.setBorder(null);
            bodyScroll.setOpaque(false);
            bodyScroll.getViewport().setOpaque(false);
            bodyScroll.getViewport().setBackground(WorkbenchTheme.PANEL_ALT);
            bodyScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            bodyScroll.getVerticalScrollBar().setUnitIncrement(16);
            bodyScroll.setPreferredSize(new java.awt.Dimension(0, 184));
            SwingUtilities.invokeLater(() -> bodyScroll.getVerticalScrollBar().setValue(0));
            card.add(bodyScroll, BorderLayout.CENTER);
        } else {
            card.add(body, BorderLayout.CENTER);
        }
        return card;
    }

    private JPanel buildInterpretationCard(String interpretationText) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Interpretation");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JTextArea interpretationArea = buildTextArea();
        interpretationArea.setText(interpretationText);
        interpretationArea.setRows(5);

        card.add(title, BorderLayout.NORTH);
        card.add(interpretationArea, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDiagnosisCard(SolverComparisonSummary summary) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(summary.getDiagnosisTitle());
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        JTextArea diagnosisArea = buildTextArea();
        diagnosisArea.setText(summary.getDiagnosisText());
        diagnosisArea.setRows(isCompact() ? 5 : 4);

        card.add(title, BorderLayout.NORTH);
        card.add(diagnosisArea, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLineCard(String pillText, String text) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pill = new JLabel(pillText);
        pill.setForeground(java.awt.Color.WHITE);
        pill.setOpaque(true);
        pill.setBackground(WorkbenchTheme.ACCENT);
        pill.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        pill.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JTextArea body = buildTextArea();
        body.setText(text);
        body.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11.5f));
        body.setRows(isCompact() ? 3 : 2);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(pill, BorderLayout.WEST);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEmptyCard(String title, String text) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.CHROME, WorkbenchTheme.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel heading = new JLabel(title);
        heading.setForeground(WorkbenchTheme.TEXT);
        heading.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 12f));

        JTextArea body = buildTextArea();
        body.setText(text);
        body.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11f));

        card.add(heading, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JTextArea buildTextArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setOpaque(false);
        area.setForeground(WorkbenchTheme.TEXT_MUTED);
        area.setFont(WorkbenchTheme.BODY_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    private List<String> buildRecommendations(SolverComparisonSummary summary) {
        List<String> recommendations = new ArrayList<String>();
        if ("UNSAT".equals(summary.getOverallStatus())) {
            recommendations.add("Review the tightest step and expand authorised coverage before citing this workflow as feasible.");
        }
        if (summary.getSeparationOfDutyCount() > 0 && summary.getBindingOfDutyCount() > 0) {
            recommendations.add("Double-check that the mixed SoD and BoD rules reflect deliberate control intent rather than accidental policy overlap.");
        }
        if (summary.getAuthorisationCount() <= summary.getStepCount() * 2) {
            recommendations.add("Add backup assignees to critical steps so small policy changes do not make the workflow infeasible.");
        }
        recommendations.add("Use the Workflow matrix to review whether authority is concentrated on a small number of users.");
        recommendations.add("Use the Assignments tab on the Solvers page to compare whether the three solvers return the same operational assignment pattern.");
        return recommendations;
    }

    private String posture(SolverComparisonSummary summary) {
        if ("UNSAT".equals(summary.getOverallStatus())) {
            return "Fragile";
        }
        if (summary.getRiskFlags().size() >= 3) {
            return "Guarded";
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
        return best == null ? "No step data" : best.getAuthorisedUsers().size() + " authorised users";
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
        return best == null ? "No user data" : best.getReachableSteps().size() + " reachable steps";
    }
}
