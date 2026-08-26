package com.zuhaibjahn.workflow.gui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Launches the Swing workbench.
 */
public final class WorkbenchApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // The GUI can still run with the default look and feel.
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new WorkbenchFrame().setVisible(true);
            }
        });
    }
}
