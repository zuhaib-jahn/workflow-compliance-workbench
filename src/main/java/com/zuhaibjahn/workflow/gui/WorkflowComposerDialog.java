package com.zuhaibjahn.workflow.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.io.WorkflowInstanceLoader;

/**
 * Guided dialog for composing a workflow without hand-writing a `.wsp` file first.
 *
 * The composer is intentionally report/demo friendly: it lets a user build a new
 * workflow, validate it through the existing loader logic, and optionally save it
 * straight into the local library without leaving the GUI.
 */
public final class WorkflowComposerDialog extends JDialog {
    private final JTextField titleField = new JTextField();
    private final JTextArea descriptionArea = createArea(3);
    private final JTextArea stepsArea = createArea(3);
    private final JTextArea usersArea = createArea(3);
    private final JTextArea authorisationsArea = createArea(5);
    private final JTextArea separationArea = createArea(3);
    private final JTextArea bindingArea = createArea(3);
    private final JCheckBox saveCheckBox = new JCheckBox("Save this workflow into the local library", true);
    private final SavedWorkflowStore store;
    private ComposedWorkflowResult result;

    private WorkflowComposerDialog(Frame owner, SavedWorkflowStore store) {
        super(owner, "Compose Workflow", true);
        this.store = store;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(new Dimension(900, 760));
        setMinimumSize(new Dimension(860, 720));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(WorkbenchTheme.BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        add(buildContent(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        seedExample();
    }

    public static ComposedWorkflowResult showDialog(Frame owner, SavedWorkflowStore store) {
        WorkflowComposerDialog dialog = new WorkflowComposerDialog(owner, store);
        dialog.setVisible(true);
        return dialog.result;
    }

    private JPanel buildContent() {
        JPanel shell = new JPanel(new BorderLayout(12, 12));
        shell.setOpaque(false);
        shell.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));

        SurfacePanel intro = new SurfacePanel(WorkbenchTheme.DASHBOARD_WASH, WorkbenchTheme.ACCENT_DIM, 24);
        intro.setLayout(new BorderLayout(0, 8));
        intro.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Build A Workflow From Scratch");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.SECTION_FONT);

        JTextArea body = createReadOnlyArea(
                "Enter the workflow title, the steps, the users, the authorisations, and any SoD or BoD rules. "
                        + "Each list can be written one item per line, and the dialog will turn it into a reusable workflow instance for you."
        );
        body.setRows(3);

        intro.add(title, BorderLayout.NORTH);
        intro.add(body, BorderLayout.CENTER);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(buildTitleDescriptionRow());
        form.add(Box.createVerticalStrut(12));
        form.add(buildListRow());
        form.add(Box.createVerticalStrut(12));
        form.add(buildRuleRow());
        form.add(Box.createVerticalStrut(12));
        form.add(buildHelpCard());

        JScrollPane scrollPane = new JScrollPane(form);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(WorkbenchTheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        shell.add(intro, BorderLayout.NORTH);
        shell.add(scrollPane, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildTitleDescriptionRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.add(buildFieldCard("Workflow Title", "How this workflow should appear in the workbench.", titleField));
        row.add(buildFieldCard("Description", "A short analyst-facing summary of what this workflow represents.", new JScrollPane(descriptionArea)));
        return row;
    }

    private JPanel buildListRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        row.add(buildFieldCard("Steps", "One step per line.", new JScrollPane(stepsArea)));
        row.add(buildFieldCard("Users", "One user per line.", new JScrollPane(usersArea)));
        row.add(buildFieldCard("Authorisations", "One line per step using Step=User1,User2", new JScrollPane(authorisationsArea)));
        return row;
    }

    private JPanel buildRuleRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.add(buildFieldCard("Separation Of Duty", "One pair per line using StepA,StepB", new JScrollPane(separationArea)));
        row.add(buildFieldCard("Binding Of Duty", "One pair per line using StepA,StepB", new JScrollPane(bindingArea)));
        return row;
    }

    private SurfacePanel buildFieldCard(String title, String subtitle, java.awt.Component content) {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.PANEL_ALT, WorkbenchTheme.BORDER_SUBTLE, 20);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(WorkbenchTheme.TEXT);
        titleLabel.setFont(WorkbenchTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD, 14f));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(WorkbenchTheme.TEXT_FAINT);
        subtitleLabel.setFont(WorkbenchTheme.SMALL_LABEL_FONT);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitleLabel);

        if (content instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) content;
            scrollPane.setBorder(BorderFactory.createLineBorder(WorkbenchTheme.BORDER));
            scrollPane.getViewport().setBackground(WorkbenchTheme.INPUT);
            scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        }

        card.add(header, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /*
     * Form guidance and conversion
     * ----------------------------
     * The dialog collects free-form text first, then reuses the existing instance
     * loader pipeline to validate and normalise the composed workflow before it is
     * sent back into the main workbench.
     */

    private SurfacePanel buildHelpCard() {
        SurfacePanel card = new SurfacePanel(WorkbenchTheme.WORKFLOW_WASH, WorkbenchTheme.WORKFLOW_ACCENT, 20);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Quick Format Guide");
        title.setForeground(WorkbenchTheme.TEXT);
        title.setFont(WorkbenchTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD, 14f));

        JTextArea body = createReadOnlyArea(
                "Steps and users: one per line.\n\n"
                        + "Authorisations:\n"
                        + "EnterInvoice=Alice\n"
                        + "ApproveInvoice=Bob,Carol\n\n"
                        + "SoD and BoD rules: one pair per line such as EnterInvoice,ApproveInvoice"
        );
        body.setRows(7);

        saveCheckBox.setOpaque(false);
        saveCheckBox.setForeground(WorkbenchTheme.TEXT);
        saveCheckBox.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(java.awt.Font.BOLD, 11f));

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(saveCheckBox, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 14, 14, 14));

        WorkbenchButton cancelButton = new WorkbenchButton("Cancel", false);
        cancelButton.addActionListener(event -> dispose());

        WorkbenchButton loadButton = new WorkbenchButton("Load Workflow", true);
        loadButton.addActionListener(event -> handleLoad());

        JPanel right = new JPanel(new GridLayout(1, 2, 8, 0));
        right.setOpaque(false);
        right.add(cancelButton);
        right.add(loadButton);

        footer.add(new JLabel("The workbench will open the dashboard once the workflow is valid.", SwingConstants.LEFT), BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    private void handleLoad() {
        try {
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                throw new IllegalArgumentException("Please enter a workflow title.");
            }
            String description = descriptionArea.getText().trim().isEmpty()
                    ? "User-authored workflow loaded from the composer."
                    : descriptionArea.getText().trim();
            WorkflowInstance instance = new WorkflowInstanceLoader().parse(buildInstanceLines());
            Path savedPath = null;
            if (saveCheckBox.isSelected()) {
                savedPath = store.save(title, description, instance);
            }
            result = new ComposedWorkflowResult(title, description, instance, savedPath);
            dispose();
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Workflow Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<String> buildInstanceLines() {
        List<String> lines = new ArrayList<String>();
        lines.add("steps: " + commaJoin(stepsArea.getText()));
        lines.add("users: " + commaJoin(usersArea.getText()));
        for (String line : normalisedLines(authorisationsArea.getText())) {
            lines.add("auth: " + line);
        }
        for (String line : normalisedLines(separationArea.getText())) {
            lines.add("sod: " + line);
        }
        for (String line : normalisedLines(bindingArea.getText())) {
            lines.add("bod: " + line);
        }
        return lines;
    }

    private String commaJoin(String text) {
        return String.join(",", normalisedLines(text));
    }

    private List<String> normalisedLines(String text) {
        List<String> lines = new ArrayList<String>();
        for (String raw : text.split("\\R")) {
            String value = raw.trim();
            if (!value.isEmpty()) {
                lines.add(value);
            }
        }
        return lines;
    }

    private void seedExample() {
        titleField.setText("Custom Approval Workflow");
        descriptionArea.setText("A user-authored workflow loaded directly from the workbench composer.");
        stepsArea.setText("EnterRequest\nApproveRequest\nReleaseFunds");
        usersArea.setText("Alice\nBob\nCarol");
        authorisationsArea.setText("EnterRequest=Alice\nApproveRequest=Bob,Carol\nReleaseFunds=Bob,Carol");
        separationArea.setText("EnterRequest,ApproveRequest");
        bindingArea.setText("");
    }

    private static JTextArea createArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(WorkbenchTheme.TEXT);
        area.setBackground(WorkbenchTheme.INPUT);
        area.setCaretColor(WorkbenchTheme.TEXT);
        area.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11.5f));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return area;
    }

    private static JTextArea createReadOnlyArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(WorkbenchTheme.TEXT_MUTED);
        area.setFont(WorkbenchTheme.SMALL_LABEL_FONT.deriveFont(11.3f));
        area.setBorder(null);
        return area;
    }

    /**
     * Result of composing a workflow from the dialog.
     */
    public static final class ComposedWorkflowResult {
        private final String title;
        private final String description;
        private final WorkflowInstance instance;
        private final Path savedPath;

        private ComposedWorkflowResult(String title, String description, WorkflowInstance instance, Path savedPath) {
            this.title = title;
            this.description = description;
            this.instance = instance;
            this.savedPath = savedPath;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public WorkflowInstance getInstance() {
            return instance;
        }

        public Path getSavedPath() {
            return savedPath;
        }
    }
}
