package com.zuhaibjahn.workflow.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Lightweight interactive graph for step relationships under workflow
 * constraints.
 */
public final class ConstraintGraphPanel extends JPanel {
    private static final int NODE_WIDTH = 150;
    private static final int NODE_HEIGHT = 42;

    private final GraphCanvas canvas = new GraphCanvas();
    private final JTextArea detailArea = new JTextArea();
    private final JPanel legend = new JPanel(new GridLayout(1, 3, 8, 0));

    private final List<String> steps = new ArrayList<String>();
    private final List<WorkflowConstraintDetail> constraints = new ArrayList<WorkflowConstraintDetail>();
    private final Map<String, NodeBox> nodeLayout = new LinkedHashMap<String, NodeBox>();
    private String selectedStepId;

    public ConstraintGraphPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("Constraint Graph");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 17f));

        JLabel subtitle = new JLabel("Click a step node to inspect its connected control relationships.");
        subtitle.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitle.setFont(WorkbenchTheme.LABEL_FONT);

        JLabel cue = new JLabel("Interpretation cue: blue links separate responsibility; teal links bind handoffs together.");
        cue.setForeground(WorkbenchTheme.ANALYSIS_ACCENT);
        cue.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.5f));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(subtitle);
        top.add(Box.createVerticalStrut(8));
        top.add(cue);

        canvas.setOpaque(false);
        canvas.setPreferredSize(new Dimension(0, 290));

        SurfacePanel graphCard = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        graphCard.setLayout(new BorderLayout());
        graphCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        graphCard.add(canvas, BorderLayout.CENTER);

        legend.setOpaque(false);
        legend.add(buildLegendBadge("Node", WorkbenchTheme.ACCENT_DIM));
        legend.add(buildLegendBadge("SoD Edge", WorkbenchTheme.SOLVER_ACCENT));
        legend.add(buildLegendBadge("BoD Edge", WorkbenchTheme.WORKFLOW_ACCENT));

        detailArea.setEditable(false);
        detailArea.setOpaque(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setForeground(WorkbenchTheme.TEXT_MUTED);
        detailArea.setFont(WorkbenchTheme.BODY_FONT.deriveFont(12f));
        detailArea.setBorder(null);

        SurfacePanel detailCard = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        detailCard.setLayout(new BorderLayout(0, 10));
        detailCard.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel detailTitle = new JLabel("Relationship Detail");
        detailTitle.setForeground(WorkbenchTheme.TEXT);
        detailTitle.setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 15f));

        detailCard.add(detailTitle, BorderLayout.NORTH);
        detailCard.add(detailArea, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(graphCard, BorderLayout.CENTER);
        add(legend, BorderLayout.SOUTH);
        add(detailCard, BorderLayout.EAST);

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                String hit = findHit(event.getX(), event.getY());
                if (hit != null) {
                    highlightStep(hit);
                }
            }
        });
        canvas.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void showGraph(List<WorkflowStepDetail> stepDetails, List<WorkflowConstraintDetail> constraintDetails) {
        steps.clear();
        constraints.clear();
        for (WorkflowStepDetail detail : stepDetails) {
            steps.add(detail.getStepId());
        }
        constraints.addAll(constraintDetails);
        selectedStepId = steps.isEmpty() ? null : steps.get(0);
        rebuildDetail();
        repaint();
    }

    public void highlightStep(String stepId) {
        selectedStepId = stepId;
        rebuildDetail();
        repaint();
    }

    private JPanel buildLegendBadge(String text, Color color) {
        SurfacePanel badge = new SurfacePanel(color, color, 14);
        badge.setLayout(new BorderLayout());
        badge.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        badge.add(label, BorderLayout.CENTER);
        return badge;
    }

    private String findHit(int x, int y) {
        for (Map.Entry<String, NodeBox> entry : nodeLayout.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void rebuildDetail() {
        if (selectedStepId == null) {
            detailArea.setText("No step is currently selected.");
            return;
        }

        StringBuilder builder = new StringBuilder();
        builder.append(selectedStepId).append(System.lineSeparator()).append(System.lineSeparator());
        int linkCount = 0;
        List<String> neighbours = new ArrayList<String>();
        for (WorkflowConstraintDetail detail : constraints) {
            if (selectedStepId.equals(detail.getFirstStepId()) || selectedStepId.equals(detail.getSecondStepId())) {
                builder.append("- ").append(detail.getKind()).append(": ").append(detail.getDescription()).append(System.lineSeparator());
                linkCount++;
                String other = selectedStepId.equals(detail.getFirstStepId()) ? detail.getSecondStepId() : detail.getFirstStepId();
                if (!neighbours.contains(other)) {
                    neighbours.add(other);
                }
            }
        }
        builder.append(System.lineSeparator());
        builder.append("Connected rules: ").append(linkCount).append(System.lineSeparator());
        builder.append("Connected steps: ").append(neighbours.isEmpty() ? "none" : String.join(", ", neighbours)).append(System.lineSeparator());
        if (linkCount == 0) {
            builder.append("This step has no explicit SoD or BoD relationships.");
        }
        detailArea.setText(builder.toString());
        detailArea.setCaretPosition(0);
    }

    private final class GraphCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                nodeLayout.clear();
                layoutNodes();
                paintEdges(g2);
                paintNodes(g2);
            } finally {
                g2.dispose();
            }
        }

        private void layoutNodes() {
            int availableWidth = Math.max(520, getWidth() - 24);
            int columns = Math.max(2, availableWidth / 190);
            int xStart = 10;
            int yStart = 16;
            int hGap = 22;
            int vGap = 34;
            for (int i = 0; i < steps.size(); i++) {
                int row = i / columns;
                int col = i % columns;
                int x = xStart + col * (NODE_WIDTH + hGap);
                int y = yStart + row * (NODE_HEIGHT + vGap);
                nodeLayout.put(steps.get(i), new NodeBox(x, y, NODE_WIDTH, NODE_HEIGHT));
            }
        }

        private void paintEdges(Graphics2D g2) {
            g2.setStroke(new BasicStroke(2.2f));
            for (WorkflowConstraintDetail detail : constraints) {
                NodeBox first = nodeLayout.get(detail.getFirstStepId());
                NodeBox second = nodeLayout.get(detail.getSecondStepId());
                if (first == null || second == null) {
                    continue;
                }
                boolean highlighted = selectedStepId == null
                        || selectedStepId.equals(detail.getFirstStepId())
                        || selectedStepId.equals(detail.getSecondStepId());
                g2.setColor(highlighted
                        ? ("Separation of Duty".equals(detail.getKind()) ? WorkbenchTheme.SOLVER_ACCENT : WorkbenchTheme.WORKFLOW_ACCENT)
                        : WorkbenchTheme.BORDER_SUBTLE);
                g2.draw(new Line2D.Float(first.centerX(), first.centerY(), second.centerX(), second.centerY()));
            }
        }

        private void paintNodes(Graphics2D g2) {
            for (Map.Entry<String, NodeBox> entry : nodeLayout.entrySet()) {
                String stepId = entry.getKey();
                NodeBox box = entry.getValue();
                boolean active = stepId.equals(selectedStepId);
                boolean related = isLinkedToSelected(stepId);

                g2.setColor(active ? WorkbenchTheme.ACCENT : (related ? WorkbenchTheme.ACCENT_DIM : WorkbenchTheme.CHROME));
                g2.fill(new RoundRectangle2D.Float(box.x, box.y, box.width, box.height, 18, 18));
                g2.setColor(active ? WorkbenchTheme.WARNING : (related ? WorkbenchTheme.ACCENT : WorkbenchTheme.BORDER_SUBTLE));
                g2.setStroke(new BasicStroke(active ? 2.4f : 1.2f));
                g2.draw(new RoundRectangle2D.Float(box.x, box.y, box.width, box.height, 18, 18));

                g2.setColor(Color.WHITE);
                g2.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11.5f));
                java.awt.FontMetrics metrics = g2.getFontMetrics();
                int textX = box.x + 10;
                int textY = box.y + (box.height + metrics.getAscent() - metrics.getDescent()) / 2 - 2;
                g2.drawString(trim(stepId, metrics, box.width - 20), textX, textY);
            }
        }

        private boolean isLinkedToSelected(String stepId) {
            if (selectedStepId == null || selectedStepId.equals(stepId)) {
                return false;
            }
            for (WorkflowConstraintDetail detail : constraints) {
                boolean matches = selectedStepId.equals(detail.getFirstStepId()) && stepId.equals(detail.getSecondStepId());
                boolean reverse = selectedStepId.equals(detail.getSecondStepId()) && stepId.equals(detail.getFirstStepId());
                if (matches || reverse) {
                    return true;
                }
            }
            return false;
        }

        private String trim(String text, java.awt.FontMetrics metrics, int maxWidth) {
            if (metrics.stringWidth(text) <= maxWidth) {
                return text;
            }
            String ellipsis = "...";
            String value = text;
            while (!value.isEmpty() && metrics.stringWidth(value + ellipsis) > maxWidth) {
                value = value.substring(0, value.length() - 1);
            }
            return value + ellipsis;
        }
    }

    private static final class NodeBox {
        private final int x;
        private final int y;
        private final int width;
        private final int height;

        private NodeBox(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        private boolean contains(int px, int py) {
            return px >= x && px <= x + width && py >= y && py <= y + height;
        }

        private int centerX() {
            return x + width / 2;
        }

        private int centerY() {
            return y + height / 2;
        }
    }
}
