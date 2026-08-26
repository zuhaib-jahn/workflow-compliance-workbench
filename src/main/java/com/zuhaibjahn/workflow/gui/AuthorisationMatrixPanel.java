package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Dense matrix view of which users are authorised for which steps.
 */
public final class AuthorisationMatrixPanel extends JPanel {
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel();
    private final JPanel legendRow = new JPanel();
    private String highlightedStepId;
    private String highlightedUserId;
    private List<String> currentStepHeaders;
    private List<String> currentUserHeaders;

    public AuthorisationMatrixPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        JLabel heading = new JLabel("Authorisation Matrix");
        heading.setForeground(WorkbenchTheme.TEXT);
        heading.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 17f));

        JLabel subheading = new JLabel("Rows are workflow steps. Columns are users. Highlighted cells indicate authorisation.");
        subheading.setForeground(WorkbenchTheme.TEXT_FAINT);
        subheading.setFont(WorkbenchTheme.LABEL_FONT);

        JLabel cue = new JLabel("Interpretation cue: dense columns suggest concentrated authority; sparse rows suggest bottleneck steps.");
        cue.setForeground(WorkbenchTheme.WORKFLOW_ACCENT);
        cue.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.5f));

        legendRow.setOpaque(false);
        legendRow.setLayout(new BoxLayout(legendRow, BoxLayout.X_AXIS));
        legendRow.add(buildLegendBadge("Authorised", WorkbenchTheme.WORKFLOW_ACCENT));
        legendRow.add(Box.createHorizontalStrut(8));
        legendRow.add(buildLegendBadge("Highlighted Focus", WorkbenchTheme.ACCENT));
        legendRow.add(Box.createHorizontalStrut(8));
        legendRow.add(buildLegendBadge("Unavailable", WorkbenchTheme.PANEL_ALT));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new javax.swing.BoxLayout(top, javax.swing.BoxLayout.Y_AXIS));
        top.add(heading);
        top.add(javax.swing.Box.createVerticalStrut(4));
        top.add(subheading);
        top.add(javax.swing.Box.createVerticalStrut(8));
        top.add(cue);
        top.add(javax.swing.Box.createVerticalStrut(8));
        top.add(legendRow);

        table.setModel(model);
        table.setEnabled(false);
        table.setRowHeight(32);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setGridColor(WorkbenchTheme.BORDER_SUBTLE);
        table.setBackground(WorkbenchTheme.PANEL_ALT);
        table.setForeground(WorkbenchTheme.TEXT);
        table.setSelectionBackground(WorkbenchTheme.PANEL_ALT);
        table.setSelectionForeground(WorkbenchTheme.TEXT);
        table.setFillsViewportHeight(true);
        table.setFont(WorkbenchTheme.BODY_FONT.deriveFont(13f));
        table.setDefaultRenderer(Object.class, new MatrixCellRenderer());

        JTableHeader header = table.getTableHeader();
        header.setBackground(WorkbenchTheme.CHROME);
        header.setForeground(WorkbenchTheme.TEXT);
        header.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 12f));
        header.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(WorkbenchTheme.BORDER_SUBTLE));
        scrollPane.getViewport().setBackground(WorkbenchTheme.PANEL_ALT);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void showMatrix(List<String> stepHeaders, List<String> userHeaders, boolean[][] matrix) {
        currentStepHeaders = stepHeaders;
        currentUserHeaders = userHeaders;
        String[] columns = new String[userHeaders.size() + 1];
        columns[0] = "Step";
        for (int i = 0; i < userHeaders.size(); i++) {
            columns[i + 1] = userHeaders.get(i);
        }

        Object[][] rows = new Object[stepHeaders.size()][columns.length];
        for (int row = 0; row < stepHeaders.size(); row++) {
            rows[row][0] = stepHeaders.get(row);
            for (int col = 0; col < userHeaders.size(); col++) {
                rows[row][col + 1] = matrix[row][col] ? "Yes" : "";
            }
        }

        model.setDataVector(rows, columns);
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        for (int i = 1; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(92);
        }
        repaint();
    }

    public void highlightStep(String stepId) {
        highlightedStepId = stepId;
        repaint();
    }

    public void highlightUser(String userId) {
        highlightedUserId = userId;
        repaint();
    }

    public void clearHighlights() {
        highlightedStepId = null;
        highlightedUserId = null;
        repaint();
    }

    private JPanel buildLegendBadge(String text, Color color) {
        SurfacePanel badge = new SurfacePanel(color, WorkbenchTheme.BORDER_SUBTLE, 12);
        badge.setLayout(new BorderLayout());
        badge.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(color.equals(WorkbenchTheme.PANEL_ALT) ? WorkbenchTheme.TEXT : Color.WHITE);
        label.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(Font.BOLD, 10.5f));
        badge.add(label, BorderLayout.CENTER);
        return badge;
    }

    private final class MatrixCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
            label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            label.setForeground(WorkbenchTheme.TEXT);
            label.setFont(column == 0
                    ? WorkbenchTheme.BODY_FONT.deriveFont(Font.BOLD, 13f)
                    : WorkbenchTheme.BODY_FONT.deriveFont(Font.PLAIN, 12f));

            if (column == 0) {
                boolean rowHighlighted = currentStepHeaders != null && row < currentStepHeaders.size()
                        && currentStepHeaders.get(row).equals(highlightedStepId);
                label.setBackground(rowHighlighted ? WorkbenchTheme.ACCENT_DIM : WorkbenchTheme.CHROME);
                return label;
            }

            boolean authorised = "Yes".equals(value);
            boolean rowHighlighted = currentStepHeaders != null && row < currentStepHeaders.size()
                    && currentStepHeaders.get(row).equals(highlightedStepId);
            boolean columnHighlighted = currentUserHeaders != null && column - 1 >= 0 && column - 1 < currentUserHeaders.size()
                    && currentUserHeaders.get(column - 1).equals(highlightedUserId);
            if (authorised) {
                label.setBackground(rowHighlighted || columnHighlighted ? WorkbenchTheme.ACCENT : WorkbenchTheme.WORKFLOW_ACCENT);
                label.setForeground(Color.WHITE);
            } else {
                label.setBackground(rowHighlighted || columnHighlighted ? WorkbenchTheme.PANEL_RAISED : WorkbenchTheme.PANEL_ALT);
                label.setForeground(rowHighlighted || columnHighlighted ? WorkbenchTheme.TEXT : WorkbenchTheme.TEXT_FAINT);
            }
            return label;
        }
    }
}
