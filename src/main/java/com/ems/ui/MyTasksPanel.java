package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.TaskDAO;
import com.ems.model.Task;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * MyTasksPanel — shown to regular Employees.
 * They can see their assigned tasks, mark In Progress,
 * and submit completed work with notes.
 */
public class MyTasksPanel extends JPanel implements ModulePanel {

    private TaskDAO taskDAO;
    private JTable tblTasks;
    private DefaultTableModel tableModel;
    private List<Task> currentTasks = new ArrayList<>();
    private JButton btnInProgress, btnSubmit, btnRefresh;
    private JComboBox<String> cbFilter;

    public MyTasksPanel() {
        taskDAO = new TaskDAO();
        taskDAO.ensureTableExists();
        setLayout(new BorderLayout(0, 0));
        buildUI();
        refreshData();
    }

    private void buildUI() {
        // ── TOP BAR ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        topBar.setOpaque(false);

        JLabel lblTitle = new JLabel("My Tasks");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBar.setOpaque(false);

        cbFilter = new JComboBox<>(new String[]{
            "All", "PENDING", "IN_PROGRESS", "SUBMITTED", "COMPLETED", "REJECTED"
        });
        cbFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbFilter.addActionListener(e -> applyFilter());

        btnInProgress = makeBtn("Start Working", new Color(59, 130, 246));
        btnSubmit     = makeBtn("Submit Task",   new Color(79, 70, 229));
        btnRefresh    = makeBtn("Refresh",        new Color(100, 116, 139));

        btnInProgress.addActionListener(e -> markInProgress());
        btnSubmit.addActionListener(e -> submitTask());
        btnRefresh.addActionListener(e -> refreshData());

        rightBar.add(new JLabel("Show:"));
        rightBar.add(cbFilter);
        rightBar.add(btnInProgress);
        rightBar.add(btnSubmit);
        rightBar.add(btnRefresh);

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── TABLE ────────────────────────────────────────────
        String[] cols = {"#", "Task Title", "Assigned By", "Due Date", "Priority", "Status", "Review Feedback"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tblTasks = new JTable(tableModel);
        tblTasks.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblTasks.setRowHeight(30);
        tblTasks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTasks.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTasks.getTableHeader().setReorderingAllowed(false);

        tblTasks.getColumnModel().getColumn(0).setMaxWidth(45);
        tblTasks.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblTasks.getColumnModel().getColumn(4).setPreferredWidth(85);
        tblTasks.getColumnModel().getColumn(5).setPreferredWidth(110);

        // Status colour renderer
        tblTasks.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(CENTER);
                if (!sel && v != null) {
                    switch (v.toString()) {
                        case "PENDING":     setBackground(new Color(254,243,199)); setForeground(new Color(146,64,14)); break;
                        case "IN_PROGRESS": setBackground(new Color(219,234,254)); setForeground(new Color(29,78,216)); break;
                        case "SUBMITTED":   setBackground(new Color(237,233,254)); setForeground(new Color(109,40,217)); break;
                        case "COMPLETED":   setBackground(new Color(209,250,229)); setForeground(new Color(6,95,70));   break;
                        case "REJECTED":    setBackground(new Color(254,226,226)); setForeground(new Color(153,27,27)); break;
                        default:            setBackground(t.getBackground()); setForeground(t.getForeground());
                    }
                }
                return this;
            }
        });

        // Priority colour renderer
        tblTasks.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(CENTER);
                if (!sel && v != null) {
                    switch (v.toString()) {
                        case "URGENT": setForeground(new Color(239,68,68));  setFont(getFont().deriveFont(Font.BOLD));  break;
                        case "HIGH":   setForeground(new Color(245,158,11)); setFont(getFont().deriveFont(Font.BOLD));  break;
                        case "MEDIUM": setForeground(new Color(59,130,246)); setFont(getFont().deriveFont(Font.PLAIN)); break;
                        default:       setForeground(new Color(107,114,128)); setFont(getFont().deriveFont(Font.PLAIN));
                    }
                }
                return this;
            }
        });

        // Double-click to view detail & submit
        tblTasks.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tblTasks.getSelectedRow() != -1) showDetailDialog();
            }
        });

        JScrollPane scroll = new JScrollPane(tblTasks);
        scroll.setBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor")));
        add(scroll, BorderLayout.CENTER);

        // ── STATUS BAR ───────────────────────────────────────
        JPanel hint = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        hint.setOpaque(false);
        JLabel lh = new JLabel("💡 Double-click a task to view details and submit your work.");
        lh.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lh.setForeground(new Color(107, 114, 128));
        hint.add(lh);
        add(hint, BorderLayout.SOUTH);
    }

    // ── MARK IN PROGRESS ──────────────────────────────────────
    private void markInProgress() {
        int row = tblTasks.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Task task = currentTasks.get(row);
        if (!"PENDING".equals(task.getStatus())) {
            JOptionPane.showMessageDialog(this, "Only PENDING tasks can be started.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new SwingWorker<Boolean,Void>() {
            protected Boolean doInBackground() { return taskDAO.markInProgress(task.getId()); }
            protected void done() {
                try { if (get()) refreshData(); }
                catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }

    // ── SUBMIT ────────────────────────────────────────────────
    private void submitTask() {
        int row = tblTasks.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to submit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Task task = currentTasks.get(row);
        if (!("PENDING".equals(task.getStatus()) || "IN_PROGRESS".equals(task.getStatus()))) {
            JOptionPane.showMessageDialog(this, "Only PENDING or IN_PROGRESS tasks can be submitted.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        showSubmitDialog(task);
    }

    // ── DETAIL DIALOG ─────────────────────────────────────────
    private void showDetailDialog() {
        int row = tblTasks.getSelectedRow();
        if (row == -1) return;
        Task task = currentTasks.get(row);

        JDialog dlg = new JDialog(
                SwingUtilities.getWindowAncestor(this) instanceof Frame
                        ? (Frame) SwingUtilities.getWindowAncestor(this) : null,
                "Task Details", true);
        dlg.setSize(480, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 5, 6, 5);
        g.weightx = 1.0;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        addRow(content, g, 0, "Title:", task.getTitle());
        addRow(content, g, 1, "Assigned By:", task.getAssignedByUsername());
        addRow(content, g, 2, "Due Date:", task.getDueDate() != null ? task.getDueDate().format(fmt) : "-");
        addRow(content, g, 3, "Priority:", task.getPriority());
        addRow(content, g, 4, "Status:", task.getStatus());

        g.gridx=0; g.gridy=5; content.add(lbl("Description:"), g);
        JTextArea desc = new JTextArea(task.getDescription() != null ? task.getDescription() : "");
        desc.setEditable(false); desc.setLineWrap(true); desc.setWrapStyleWord(true);
        desc.setBackground(UIManager.getColor("TextField.disabledBackground"));
        g.gridx=1; content.add(new JScrollPane(desc) {{ setPreferredSize(new Dimension(230,70)); }}, g);

        g.gridx=0; g.gridy=6; content.add(lbl("Your Submission:"), g);
        JTextArea sub = new JTextArea(task.getSubmissionNotes() != null ? task.getSubmissionNotes() : "(not yet submitted)");
        sub.setEditable(false); sub.setLineWrap(true); sub.setWrapStyleWord(true);
        sub.setBackground(UIManager.getColor("TextField.disabledBackground"));
        g.gridx=1; content.add(new JScrollPane(sub) {{ setPreferredSize(new Dimension(230,60)); }}, g);

        if (task.getReviewNotes() != null && !task.getReviewNotes().isEmpty()) {
            g.gridx=0; g.gridy=7; content.add(lbl("Manager Feedback:"), g);
            JTextArea rev = new JTextArea(task.getReviewNotes());
            rev.setEditable(false); rev.setLineWrap(true); rev.setWrapStyleWord(true);
            Color feedbackBg = "REJECTED".equals(task.getStatus())
                    ? new Color(254,226,226) : new Color(209,250,229);
            rev.setBackground(feedbackBg);
            g.gridx=1; content.add(new JScrollPane(rev) {{ setPreferredSize(new Dimension(230,60)); }}, g);
        }

        dlg.add(content, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dlg.dispose());
        btnPanel.add(btnClose);

        boolean canSubmit = "PENDING".equals(task.getStatus()) || "IN_PROGRESS".equals(task.getStatus());
        if (canSubmit) {
            JButton btnSub = new JButton("Submit This Task");
            btnSub.putClientProperty(FlatClientProperties.STYLE, "background: #4f46e5; foreground: #ffffff; arc: 8; borderWidth: 0");
            btnSub.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btnSub.addActionListener(e -> { dlg.dispose(); showSubmitDialog(task); });
            btnPanel.add(btnSub);
        }

        // Re-submit if rejected
        if ("REJECTED".equals(task.getStatus())) {
            JButton btnReSub = new JButton("Re-Submit");
            btnReSub.putClientProperty(FlatClientProperties.STYLE, "background: #f59e0b; foreground: #ffffff; arc: 8; borderWidth: 0");
            btnReSub.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btnReSub.addActionListener(e -> { dlg.dispose(); showSubmitDialog(task); });
            btnPanel.add(btnReSub);
        }

        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── SUBMIT DIALOG ─────────────────────────────────────────
    private void showSubmitDialog(Task task) {
        JDialog dlg = new JDialog(
                SwingUtilities.getWindowAncestor(this) instanceof Frame
                        ? (Frame) SwingUtilities.getWindowAncestor(this) : null,
                "Submit: " + task.getTitle(), true);
        dlg.setSize(420, 280);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel info = new JLabel("<html><b>" + task.getTitle() + "</b><br>"
                + "<span style='color:gray;font-size:11px;'>Describe what you have done / attach any references</span></html>");
        content.add(info, BorderLayout.NORTH);

        JTextArea txtNotes = new JTextArea();
        txtNotes.setLineWrap(true); txtNotes.setWrapStyleWord(true);
        txtNotes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (task.getSubmissionNotes() != null) txtNotes.setText(task.getSubmissionNotes());
        JScrollPane sp = new JScrollPane(txtNotes);
        sp.setBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor")));
        content.add(sp, BorderLayout.CENTER);
        dlg.add(content, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSubmit = new JButton("Submit ✓");
        btnSubmit.putClientProperty(FlatClientProperties.STYLE, "background: #4f46e5; foreground: #ffffff; arc: 8; borderWidth: 0");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSubmit.addActionListener(e -> {
            String notes = txtNotes.getText().trim();
            btnSubmit.setEnabled(false);
            new SwingWorker<Boolean,Void>() {
                protected Boolean doInBackground() { return taskDAO.submitTask(task.getId(), notes); }
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(dlg,
                                    "Task submitted successfully!\nYour manager will review it.", "Submitted!", JOptionPane.INFORMATION_MESSAGE);
                            dlg.dispose();
                            refreshData();
                        } else {
                            JOptionPane.showMessageDialog(dlg, "Submission failed. Task may have already been reviewed.", "Error", JOptionPane.ERROR_MESSAGE);
                            btnSubmit.setEnabled(true);
                        }
                    } catch (Exception ex) { ex.printStackTrace(); btnSubmit.setEnabled(true); }
                }
            }.execute();
        });
        btnPanel.add(btnCancel);
        btnPanel.add(btnSubmit);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── FILTER + REFRESH ──────────────────────────────────────
    private List<Task> allTasks = new ArrayList<>();

    private void applyFilter() {
        String f = cbFilter.getSelectedItem().toString();
        tableModel.setRowCount(0);
        currentTasks.clear();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Task t : allTasks) {
            if ("All".equals(f) || f.equals(t.getStatus())) {
                currentTasks.add(t);
                tableModel.addRow(new Object[]{
                    currentTasks.size(),
                    t.getTitle(),
                    t.getAssignedByUsername(),
                    t.getDueDate() != null ? t.getDueDate().format(fmt) : "-",
                    t.getPriority(),
                    t.getStatus(),
                    t.getReviewNotes() != null ? t.getReviewNotes() : ""
                });
            }
        }
    }

    @Override
    public void refreshData() {
        Integer empId = EmployeeManagementSystem.getCurrentUser().getEmployeeId();
        if (empId == null) return;
        new SwingWorker<List<Task>,Void>() {
            protected List<Task> doInBackground() { return taskDAO.getByEmployee(empId); }
            protected void done() {
                try { allTasks = get(); applyFilter(); }
                catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }

    // ── Helpers ───────────────────────────────────────────────
    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #" + Integer.toHexString(bg.getRGB()).substring(2) +
                "; foreground: #ffffff; arc: 8; borderWidth: 0");
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.PLAIN, 13)); return l;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, String value) {
        g.gridx=0; g.gridy=row; p.add(lbl(label), g);
        JTextField tf = new JTextField(value != null ? value : "");
        tf.setEditable(false);
        tf.setBackground(UIManager.getColor("TextField.disabledBackground"));
        g.gridx=1; p.add(tf, g);
    }
}
