package com.zuhaibjahn.workflow.gui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

/**
 * Small geometric brand mark used to make the workbench feel more like a
 * deliberate product surface than a plain Swing form.
 */
public final class WorkbenchMark extends JComponent {

    public WorkbenchMark() {
        setOpaque(false);
        setPreferredSize(new Dimension(44, 44));
        setMinimumSize(new Dimension(44, 44));
        setMaximumSize(new Dimension(44, 44));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(WorkbenchTheme.ICON_WASH);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(WorkbenchTheme.BORDER_SUBTLE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

            g2.setStroke(new BasicStroke(2.4f));
            g2.setColor(WorkbenchTheme.WORKFLOW_ACCENT);
            g2.drawLine(11, 22, 21, 12);
            g2.drawLine(11, 22, 21, 32);
            g2.setColor(WorkbenchTheme.ACCENT);
            g2.drawLine(21, 12, 33, 12);
            g2.setColor(WorkbenchTheme.SOLVER_ACCENT);
            g2.drawLine(21, 32, 33, 32);

            fillNode(g2, 9, 20, WorkbenchTheme.ACCENT);
            fillNode(g2, 19, 10, WorkbenchTheme.WORKFLOW_ACCENT);
            fillNode(g2, 19, 30, WorkbenchTheme.SOLVER_ACCENT);
            fillNode(g2, 31, 10, WorkbenchTheme.INFO);
            fillNode(g2, 31, 30, WorkbenchTheme.ANALYSIS_ACCENT);
        } finally {
            g2.dispose();
        }
    }

    private void fillNode(Graphics2D g2, int x, int y, java.awt.Color color) {
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Float(x, y, 6, 6, 6, 6));
    }
}
