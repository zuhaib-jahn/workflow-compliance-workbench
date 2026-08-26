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
 * Compact comparison grid for the solver page and dashboard snapshot.
 */
public final class SolverComparisonTablePanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    public SolverComparisonTablePanel(String title, String subtitle) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        JLabel heading = new JLabel(title);
        heading.setForeground(WorkbenchTheme.TEXT);
        heading.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 16f));

        JLabel subheading = new JLabel(subtitle);
        subheading.setForeground(WorkbenchTheme.TEXT_FAINT);
        subheading.setFont(WorkbenchTheme.LABEL_FONT);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(heading);
        top.add(Box.createVerticalStrut(4));
        top.add(subheading);

        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(WorkbenchTheme.BORDER_SUBTLE);
        table.setBackground(WorkbenchTheme.PANEL_ALT);
        table.setForeground(WorkbenchTheme.TEXT);
        table.setFont(WorkbenchTheme.BODY_FONT.deriveFont(12f));
        table.setSelectionBackground(WorkbenchTheme.PANEL_ALT);
        table.setSelectionForeground(WorkbenchTheme.TEXT);
        table.setEnabled(false);
        table.setDefaultRenderer(Object.class, new ComparisonCellRenderer());

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(WorkbenchTheme.CHROME);
        header.setForeground(WorkbenchTheme.TEXT);
        header.setFont(WorkbenchTheme.LABEL_FONT.deriveFont(Font.BOLD, 11f));
        header.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(WorkbenchTheme.BORDER_SUBTLE));
        scrollPane.getViewport().setBackground(WorkbenchTheme.PANEL_ALT);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void showRows(List<SolverDisplayRow> rows) {
        String[] columns = new String[] {"Solver", "Profile", "Status", "Runtime", "Nodes", "Backtracks", "Assignment"};
        Object[][] data = new Object[rows.size()][columns.length];
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            SolverDisplayRow row = rows.get(rowIndex);
            data[rowIndex][0] = row.getSolverName();
            data[rowIndex][1] = profileFor(row.getSolverName());
            data[rowIndex][2] = row.getStatus();
            data[rowIndex][3] = row.getRuntimeMillis() + " ms";
            data[rowIndex][4] = row.getNodesDisplay();
            data[rowIndex][5] = row.getBacktracksDisplay();
            data[rowIndex][6] = row.getAssignmentText().startsWith("No assignment") ? "No" : "Yes";
        }

        model.setDataVector(data, columns);
        if (table.getColumnCount() >= 7) {
            table.getColumnModel().getColumn(0).setPreferredWidth(120);
            table.getColumnModel().getColumn(1).setPreferredWidth(220);
            table.getColumnModel().getColumn(2).setPreferredWidth(90);
            table.getColumnModel().getColumn(3).setPreferredWidth(90);
            table.getColumnModel().getColumn(4).setPreferredWidth(80);
            table.getColumnModel().getColumn(5).setPreferredWidth(96);
            table.getColumnModel().getColumn(6).setPreferredWidth(90);
        }
    }

    private String profileFor(String solverName) {
        if ("Backtracking".equals(solverName)) {
            return "Direct search";
        }
        if ("Pattern-Based".equals(solverName)) {
            return "Pattern-guided";
        }
        if ("SAT-Based".equals(solverName)) {
            return "SAT encoding";
        }
        return "Unknown";
    }

    private static final class ComparisonCellRenderer extends DefaultTableCellRenderer {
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
            label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            label.setForeground(WorkbenchTheme.TEXT_MUTED);
            label.setBackground(row % 2 == 0 ? WorkbenchTheme.PANEL_ALT : WorkbenchTheme.PANEL);
            label.setFont(WorkbenchTheme.BODY_FONT.deriveFont(column == 0 ? Font.BOLD : Font.PLAIN, 12f));
            label.setHorizontalAlignment(column >= 2 ? SwingConstants.CENTER : SwingConstants.LEFT);

            if (column == 0) {
                label.setForeground(WorkbenchTheme.TEXT);
            }
            if (column == 2) {
                if ("SAT".equals(value)) {
                    label.setBackground(WorkbenchTheme.SUCCESS);
                    label.setForeground(Color.WHITE);
                } else if ("UNSAT".equals(value)) {
                    label.setBackground(WorkbenchTheme.ERROR);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(WorkbenchTheme.WARNING);
                    label.setForeground(Color.WHITE);
                }
            }
            if (column == 6) {
                label.setForeground("Yes".equals(value) ? WorkbenchTheme.TEXT : WorkbenchTheme.TEXT_FAINT);
            }
            return label;
        }
    }
}
