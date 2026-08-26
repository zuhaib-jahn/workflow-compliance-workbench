package com.zuhaibjahn.workflow.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Rounded button used to keep the workbench controls visually consistent.
 */
public final class WorkbenchButton extends JButton {
    private final boolean primary;

    public WorkbenchButton(String text, boolean primary) {
        super(text);
        this.primary = primary;
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(primary ? Color.WHITE : WorkbenchTheme.TEXT);
        setFont(WorkbenchTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD, 13f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        setPreferredSize(new Dimension(220, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = primary ? WorkbenchTheme.ACCENT : WorkbenchTheme.OUTLINE_BUTTON;
            Color border = primary ? WorkbenchTheme.ACCENT : WorkbenchTheme.BORDER;

            if (getModel().isPressed()) {
                fill = primary ? WorkbenchTheme.ACCENT_DIM : WorkbenchTheme.PANEL_ALT;
            } else if (getModel().isRollover()) {
                fill = primary ? WorkbenchTheme.WARNING : WorkbenchTheme.PANEL_RAISED;
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

            if (hasFocus()) {
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(WorkbenchTheme.WARNING);
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 16, 16);
            }
        } finally {
            g2.dispose();
        }

        super.paintComponent(graphics);
    }
}
