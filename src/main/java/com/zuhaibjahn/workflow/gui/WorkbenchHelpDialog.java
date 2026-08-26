package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Toolkit;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Small themed help dialog used to explain the current page without cluttering
 * the main workbench layout.
 */
public final class WorkbenchHelpDialog {

    private WorkbenchHelpDialog() {
    }

    public static void show(Frame owner, String title, String subtitle, String bodyText) {
        JDialog dialog = new JDialog(owner, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.getContentPane().setBackground(WorkbenchTheme.BACKGROUND);
        dialog.setLayout(new BorderLayout());

        SurfacePanel root = new SurfacePanel(WorkbenchTheme.PANEL, WorkbenchTheme.BORDER, 26);
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.SECTION_FONT.deriveFont(Font.BOLD, 18f));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitleLabel.setFont(WorkbenchTheme.LABEL_FONT);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(new WorkbenchMark(), BorderLayout.WEST);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(titleLabel);
        textStack.add(Box.createVerticalStrut(5));
        textStack.add(subtitleLabel);
        top.add(textStack, BorderLayout.CENTER);

        JTextArea body = new JTextArea(bodyText);
        body.setEditable(false);
        body.setOpaque(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setForeground(WorkbenchTheme.TEXT_MUTED);
        body.setFont(WorkbenchTheme.BODY_FONT.deriveFont(13f));
        body.setBorder(null);

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(null);
        bodyScroll.setOpaque(false);
        bodyScroll.getViewport().setOpaque(false);
        bodyScroll.getViewport().setBackground(WorkbenchTheme.PANEL);
        bodyScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);

        WorkbenchButton closeButton = new WorkbenchButton("Close Guide", false);
        closeButton.setPreferredSize(new Dimension(144, 40));
        closeButton.setMaximumSize(new Dimension(144, 40));
        closeButton.setHorizontalAlignment(SwingConstants.CENTER);
        closeButton.addActionListener(event -> dialog.dispose());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(closeButton, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);
        root.add(bodyScroll, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        wrapper.add(root, BorderLayout.CENTER);

        dialog.setContentPane(wrapper);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        dialog.setSize(new Dimension(Math.min(760, screen.width - 80), Math.min(580, screen.height - 80)));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
