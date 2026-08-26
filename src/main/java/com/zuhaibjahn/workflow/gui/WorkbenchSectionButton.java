package com.zuhaibjahn.workflow.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.SwingConstants;

/**
 * Primary page-navigation button for the workbench content views.
 */
public final class WorkbenchSectionButton extends JButton {
    private final Color cueColor;
    private boolean active;

    public WorkbenchSectionButton(String text, Color cueColor) {
        super(text);
        this.cueColor = cueColor;
        setActionCommand(text);
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(WorkbenchTheme.TEXT_MUTED);
        setFont(WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 12f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, 48, 8, 14));
        setPreferredSize(new Dimension(126, 42));
        setHorizontalAlignment(SwingConstants.LEFT);
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = active ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.OUTLINE_BUTTON;
            Color border = active ? cueColor : WorkbenchTheme.BORDER;

            if (getModel().isRollover() && !active) {
                fill = WorkbenchTheme.PANEL_ALT;
            }
            if (getModel().isPressed()) {
                fill = active ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.CHROME;
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

            g2.setColor(active ? cueColor : WorkbenchTheme.NEUTRAL_ACCENT);
            g2.fillRoundRect(10, 11, 8, getHeight() - 22, 8, 8);
            paintIcon(g2);

            if (hasFocus()) {
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(WorkbenchTheme.WARNING);
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 16, 16);
            }
        } finally {
            g2.dispose();
        }
        setForeground(active ? Color.WHITE : WorkbenchTheme.TEXT_MUTED);
        super.paintComponent(graphics);
    }

    private void paintIcon(Graphics2D g2) {
        int x = 26;
        int y = getHeight() / 2;
        g2.setColor(active ? Color.WHITE : cueColor);
        g2.setStroke(new BasicStroke(1.8f));

        String text = getText().toLowerCase();
        if (text.contains("dashboard")) {
            g2.drawRoundRect(x, y - 7, 14, 14, 4, 4);
            g2.drawLine(x + 7, y - 7, x + 7, y + 7);
            g2.drawLine(x, y, x + 14, y);
        } else if (text.contains("workflow")) {
            g2.drawLine(x, y, x + 7, y - 8);
            g2.drawLine(x, y, x + 7, y + 8);
            g2.drawLine(x + 7, y - 8, x + 16, y - 8);
            g2.drawLine(x + 7, y + 8, x + 16, y + 8);
        } else if (text.contains("solver")) {
            g2.drawLine(x, y - 7, x + 15, y - 7);
            g2.drawLine(x + 3, y, x + 15, y);
            g2.drawLine(x + 6, y + 7, x + 15, y + 7);
        } else {
            g2.drawOval(x, y - 8, 14, 14);
            g2.drawLine(x + 7, y - 5, x + 7, y + 3);
            g2.fillOval(x + 6, y + 6, 3, 3);
        }
    }
}
