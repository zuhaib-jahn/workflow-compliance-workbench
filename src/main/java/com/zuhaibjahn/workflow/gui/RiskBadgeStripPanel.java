package com.zuhaibjahn.workflow.gui;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Compact wrapping strip for high-value workflow signal badges.
 */
public final class RiskBadgeStripPanel extends JPanel {

    public RiskBadgeStripPanel() {
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
    }

    public void showBadges(List<String> badges) {
        removeAll();
        if (badges == null || badges.isEmpty()) {
            add(buildBadge("No active signals", WorkbenchTheme.OUTLINE_BUTTON, WorkbenchTheme.TEXT_MUTED));
        } else {
            for (String badge : badges) {
                add(buildBadge(badge, backgroundFor(badge), foregroundFor(badge)));
            }
        }
        revalidate();
        repaint();
    }

    private Component buildBadge(String text, java.awt.Color background, java.awt.Color foreground) {
        JLabel badge = new JLabel(text);
        badge.setOpaque(true);
        badge.setBackground(background);
        badge.setForeground(foreground);
        badge.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 11f));
        badge.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return badge;
    }

    private java.awt.Color backgroundFor(String badge) {
        String lower = badge.toLowerCase();
        if (lower.contains("unsat") || lower.contains("bottleneck") || lower.contains("conflict")) {
            return WorkbenchTheme.ERROR;
        }
        if (lower.contains("single-user") || lower.contains("centralised") || lower.contains("thin")) {
            return WorkbenchTheme.WARNING;
        }
        if (lower.contains("solver agreement") || lower.contains("balanced")) {
            return WorkbenchTheme.INFO;
        }
        return WorkbenchTheme.PANEL_RAISED;
    }

    private java.awt.Color foregroundFor(String badge) {
        return java.awt.Color.WHITE;
    }
}
