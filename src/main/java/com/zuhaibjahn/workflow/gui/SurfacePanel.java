package com.zuhaibjahn.workflow.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

/**
 * Small rounded panel used to make the Swing GUI look more deliberate and less
 * like a default form.
 */
public class SurfacePanel extends JPanel {
    private final Color fillColor;
    private final Color borderColor;
    private final int cornerRadius;

    public SurfacePanel(Color fillColor, Color borderColor, int cornerRadius) {
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        this.cornerRadius = cornerRadius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            }
        } finally {
            g2.dispose();
        }

        super.paintComponent(graphics);
    }
}
