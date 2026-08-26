package com.zuhaibjahn.workflow.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;

import com.zuhaibjahn.workflow.demo.WorkflowScenario;

/**
 * Card-like button for selecting one built-in scenario without relying on a
 * fragile drop-down control.
 */
public final class ScenarioSelectionButton extends JButton {
    private final WorkflowScenario scenario;
    private boolean selectedState;

    public ScenarioSelectionButton(WorkflowScenario scenario) {
        super("");
        this.scenario = scenario;
        setActionCommand(scenario.getName());
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        setMargin(new Insets(12, 16, 12, 16));
        setAlignmentX(LEFT_ALIGNMENT);
        setForeground(WorkbenchTheme.TEXT);
        setToolTipText(buildToolTip(scenario));
        setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 108));
        setPreferredSize(new java.awt.Dimension(0, 108));
    }

    public WorkflowScenario getScenario() {
        return scenario;
    }

    public void setSelectedState(boolean selectedState) {
        this.selectedState = selectedState;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = selectedState ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.INPUT;
            Color border = selectedState ? WorkbenchTheme.ACCENT : WorkbenchTheme.BORDER;
            if (getModel().isRollover() && !selectedState) {
                fill = WorkbenchTheme.PANEL_ALT;
            }
            if (getModel().isPressed()) {
                fill = selectedState ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.CHROME;
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

            g2.setColor(selectedState ? WorkbenchTheme.ACCENT : WorkbenchTheme.NEUTRAL_ACCENT);
            g2.fillRoundRect(12, 14, 5, getHeight() - 28, 5, 5);

            if (hasFocus()) {
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(WorkbenchTheme.WARNING);
                g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 14, 14);
            }

            paintCue(g2);

            paintContent(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintCue(Graphics2D g2) {
        int right = getWidth() - 22;
        g2.setColor(selectedState ? WorkbenchTheme.ACCENT : WorkbenchTheme.BORDER);
        g2.setStroke(new BasicStroke(1.6f));
        g2.drawLine(right - 8, 18, right, 26);
        g2.drawLine(right - 8, 34, right, 26);
    }

    private void paintContent(Graphics2D g2) {
        int left = 26;
        int width = Math.max(70, getWidth() - 72);

        g2.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10f));
        g2.setColor(selectedState ? WorkbenchTheme.ACCENT : WorkbenchTheme.TEXT_FAINT);
        g2.drawString("Teaching case", left, 18);

        int chipBaseline = 22;
        int chipSpacing = 6;
        int sizeChipWidth = chipWidth(g2, scenario.getSizeLabel());
        int outcomeChipWidth = chipWidth(g2, outcomeLabel());
        int arrowPadding = 44;
        int chipX = Math.max(left + 96,
                getWidth() - arrowPadding - sizeChipWidth - chipSpacing - outcomeChipWidth);
        paintChip(g2, chipX, chipBaseline, outcomeLabel(), outcomeColor());
        paintChip(g2, chipX + outcomeChipWidth + chipSpacing, chipBaseline, scenario.getSizeLabel(), WorkbenchTheme.SOLVER_ACCENT);

        Font titleFont = WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 12.4f);
        List<String> titleLines = wrapLines(g2, scenario.getName(), titleFont, width, 2);
        g2.setFont(titleFont);
        g2.setColor(WorkbenchTheme.TEXT);
        FontMetrics titleMetrics = g2.getFontMetrics();

        int y = 42;
        for (String line : titleLines) {
            g2.drawString(line, left, y);
            y += titleMetrics.getHeight();
        }

        Font noteFont = WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(10.8f);
        g2.setFont(noteFont);
        g2.setColor(WorkbenchTheme.TEXT_FAINT);
        FontMetrics noteMetrics = g2.getFontMetrics();
        String note = trimLine(noteMetrics, scenario.getConcept(), width);
        int noteBaseline = getHeight() - 18;
        if (noteBaseline - noteMetrics.getAscent() > y) {
            g2.drawString(note, left, noteBaseline);
        }
    }

    private int paintChip(Graphics2D g2, int x, int baselineY, String text, Color color) {
        Font font = WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 9.6f);
        g2.setFont(font);
        FontMetrics metrics = g2.getFontMetrics();
        int chipWidth = chipWidth(g2, text);
        int chipHeight = 17;
        int y = baselineY - 13;

        g2.setColor(color);
        g2.fillRoundRect(x, y, chipWidth, chipHeight, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x + 8, baselineY);
        return x + chipWidth + 6;
    }

    private int chipWidth(Graphics2D g2, String text) {
        Font font = WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 9.6f);
        g2.setFont(font);
        FontMetrics metrics = g2.getFontMetrics();
        return metrics.stringWidth(text) + 16;
    }

    private String outcomeLabel() {
        return scenario.getExpectedOutcome().replace("Expected ", "");
    }

    private Color outcomeColor() {
        String outcome = outcomeLabel().toUpperCase();
        if (outcome.contains("UNSAT")) {
            return WorkbenchTheme.ERROR;
        }
        if (outcome.contains("SAT")) {
            return WorkbenchTheme.SUCCESS;
        }
        return WorkbenchTheme.ACCENT_DIM;
    }

    private List<String> wrapLines(Graphics2D g2, String text, Font font, int maxWidth, int maxLines) {
        g2.setFont(font);
        FontMetrics metrics = g2.getFontMetrics();
        List<String> lines = new ArrayList<String>();
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (metrics.stringWidth(candidate) <= maxWidth || current.length() == 0) {
                current.setLength(0);
                current.append(candidate);
            } else {
                lines.add(current.toString());
                current.setLength(0);
                current.append(word);
                if (lines.size() == maxLines - 1) {
                    break;
                }
            }
        }
        if (lines.size() < maxLines && current.length() > 0) {
            lines.add(current.toString());
        }
        if (lines.size() == maxLines) {
            lines.set(maxLines - 1, trimLine(metrics, lines.get(maxLines - 1), maxWidth));
        }
        return lines;
    }

    private String trimLine(FontMetrics metrics, String text, int maxWidth) {
        if (metrics.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        String value = text;
        while (value.length() > 3 && metrics.stringWidth(value + ellipsis) > maxWidth) {
            value = value.substring(0, value.length() - 1);
        }
        return value + ellipsis;
    }

    private String buildToolTip(WorkflowScenario item) {
        return "<html><div style='width:280px'><b>" + escape(item.getName()) + "</b><br/><br/>"
                + escape(item.getDescription()) + "<br/><br/><b>Concept:</b> " + escape(item.getConcept())
                + "<br/><b>Expected:</b> " + escape(item.getExpectedOutcome())
                + "<br/><b>Library group:</b> " + escape(item.getGroup())
                + "<br/><b>Teaching note:</b> " + escape(item.getTeachingNote()) + "</div></html>";
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
