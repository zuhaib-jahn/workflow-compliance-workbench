package com.zuhaibjahn.workflow.gui;

import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Compact summary card for workflow metadata.
 */
public final class SummaryStatCard extends SurfacePanel {
    public SummaryStatCard(String label, String value, String note) {
        super(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER, 22);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel labelView = new JLabel(label, SwingConstants.LEFT);
        labelView.setForeground(WorkbenchTheme.TEXT_FAINT);
        labelView.setFont(WorkbenchTheme.LABEL_FONT);
        labelView.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea valueView = buildText(value, WorkbenchTheme.TEXT, WorkbenchTheme.METRIC_FONT.deriveFont(Font.BOLD, 12.5f));
        JTextArea noteView = buildText(note, WorkbenchTheme.TEXT_MUTED, WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(10.5f));

        add(labelView);
        add(Box.createVerticalStrut(6));
        add(valueView);
        add(Box.createVerticalStrut(6));
        add(noteView);
    }

    private JTextArea buildText(String text, java.awt.Color color, Font font) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(color);
        area.setFont(font);
        area.setBorder(null);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }
}
