package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.EmployeeDAO;
import com.ems.dao.TaskDAO;
import com.ems.model.Employee;
import com.ems.model.Task;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * TaskPanel — shown to Managers, HR, and Admins.
 * Allows creating tasks, assigning to employees,
 * and reviewing submitted work.
 */
public class TaskPanel extends JPanel implements ModulePanel {

    private TaskDAO taskDAO;
    private EmployeeDAO employeeDAO;

    private JTable tblTasks;
    private DefaultTableModel tableModel;
    private List<Task> currentTasks = new ArrayList<>();

    private JComboBox<String> cbStatusFilter;
    private JButton btnAssign, btnReview, btnDelete, btnRefresh;

    public TaskPanel() {
        taskDAO = new TaskDAO();
        taskDAO.ensureTableExists();
        employeeDAO = new EmployeeDAO();

        setLayout(new BorderLayout(0, 0));
        buildUI();
        refreshData();
    }

    private void buildUI() {
        // ── TOP BAR ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        topBar.setOpaque(false);

        JLabel lblTitle = new JLabel("Task Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBar.setOpaque(false);

        cbStatusFilter = new JComboBox<>(new String[]{
            "All Statuses", "PENDING", "IN_PROGRESS", "SUBMITTED", "COMPLETED", "REJECTED"
        });
        cbStatusFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbStatusFilter.addActionListener(e -> filterTable());

        btnAssign = makeBtn("Assign New Task", new Color(79, 70, 229), true);
        btnReview = makeBtn("Review Submission", new Color(16, 185, 129), true);
        btnDelete = makeBtn("Delete Task", new Color(239, 68, 68), true);
        btnRefresh = makeBtn("Refresh", new Color(100, 116, 139), true);

        btnAssign.addActionListener(e -> showAssignDialog());
        btnReview.addActionListener(e -> reviewSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> refreshData());

        rightBar.add(new JLabel("Filter:"));
        rightBar.add(cbStatusFilter);
        rightBar.add(btnAssign);
        rightBar.add(btnReview);
        rightBar.add(btnDelete);
        rightBar.add(btnRefresh);

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── TABLE ────────────────────────────────────────────
        String[] cols = {"#", "Title", "Assigned To", "Due Date", "Priority", "Status", "Submitted Notes"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tblTasks = new JTable(tableModel);
        tblTasks.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblTasks.setRowHeight(30);
        tblTasks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTasks.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTasks.getTableHeader().setReorderingAllowed(false);

        // Column widths
        tblTasks.getColumnModel().getColumn(0).setMaxWidth(45);
        tblTasks.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblTasks.getColumnModel().getColumn(4).setPreferredWidth(90);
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
                        case "URGENT": setForeground(new Color(239,68,68)); setFont(getFont().deriveFont(Font.BOLD)); break;
                        case "HIGH":   setForeground(new Color(245,158,11)); setFont(getFont().deriveFont(Font.BOLD)); break;
                        case "MEDIUM": setForeground(new Color(59,130,246)); setFont(getFont().deriveFont(Font.PLAIN)); break;
                        default:       setForeground(new Color(107,114,128)); setFont(getFont().deriveFont(Font.PLAIN));
                    }
                }
                return this;
            }
        });

        // Double-click to review
        tblTasks.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tblTasks.getSelectedRow() != -1) reviewSelected();
            }
        });

        JScrollPane scroll = new JScrollPane(tblTasks);
        scroll.setBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor")));
        add(scroll, BorderLayout.CENTER);
    }

    // ── ASSIGN DIALOG ─────────────────────────────────────────
    private void showAssignDialog() {
        List<Employee> employees = employeeDAO.getAll();
        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No employees found in the system.", "No Employees", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this) instanceof Frame
                ? (Frame) SwingUtilities.getWindowAncestor(this) : null,
                "Assign New Task", true);
        dlg.setSize(480, 420);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(7, 5, 7, 5);
        g.weightx = 1.0;

        // Title
        g.gridx=0; g.gridy=0; form.add(fieldLabel("Task Title:"), g);
        JTextField txtTitle = new JTextField(); g.gridx=1; form.add(txtTitle, g);

        // Description
        g.gridx=0; g.gridy=1; form.add(fieldLabel("Description:"), g);
        JTextArea txtDesc = new JTextArea(3, 20);
        txtDesc.setLineWrap(true); txtDesc.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(txtDesc);
        descScroll.setPreferredSize(new Dimension(200, 70));
        g.gridx=1; form.add(descScroll, g);

        // Assign To
        g.gridx=0; g.gridy=2; form.add(fieldLabel("Assign To:"), g);
        JComboBox<Employee> cbEmp = new JComboBox<>(employees.toArray(new Employee[0]));
        cbEmp.setRenderer((list, value, idx, sel, foc) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.getFullName() + " (" + value.getEmployeeCode() + ")");
            lbl.setBorder(BorderFactory.createEmptyBorder(3,6,3,6));
            return lbl;
        });
        g.gridx=1; form.add(cbEmp, g);

        // Due Date
        g.gridx=0; g.gridy=3; form.add(fieldLabel("Due Date:"), g);
        JTextField txtDue = new JTextField(LocalDate.now().plusDays(7).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        txtDue.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "yyyy-MM-dd");
        g.gridx=1; form.add(txtDue, g);

        // Priority
        g.gridx=0; g.gridy=4; form.add(fieldLabel("Priority:"), g);
        JComboBox<String> cbPriority = new JComboBox<>(new String[]{"LOW","MEDIUM","HIGH","URGENT"});
        cbPriority.setSelectedItem("MEDIUM");
        g.gridx=1; form.add(cbPriority, g);

        dlg.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton("Assign Task");
        btnSave.putClientProperty(FlatClientProperties.STYLE, "background: #4f46e5; foreground: #ffffff; arc: 8; borderWidth: 0");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            String title = txtTitle.getText().trim();
            String desc = txtDesc.getText().trim();
            Employee emp = (Employee) cbEmp.getSelectedItem();
            String dueStr = txtDue.getText().trim();
            String priority = cbPriority.getSelectedItem().toString();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Task title is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate due;
            try { due = LocalDate.parse(dueStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")); }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Due date must be yyyy-MM-dd.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Task task = new Task();
            task.setTitle(title);
            task.setDescription(desc);
            task.setAssignedToEmployeeId(emp.getId());
            task.setAssignedByUserId(EmployeeManagementSystem.getCurrentUser().getId());
            task.setDueDate(due);
            task.setPriority(priority);

            btnSave.setEnabled(false);
            new SwingWorker<Boolean,Void>() {
                protected Boolean doInBackground() { return taskDAO.insert(task); }
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(dlg,
                                "Task assigned to " + emp.getFullName() + " successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            dlg.dispose();
                            refreshData();
                        } else {
                            JOptionPane.showMessageDialog(dlg, "Failed to assign task.", "Error", JOptionPane.ERROR_MESSAGE);
                            btnSave.setEnabled(true);
                        }
                    } catch (Exception ex) { ex.printStackTrace(); btnSave.setEnabled(true); }
                }
            }.execute();
        });
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── REVIEW DIALOG ──────────────────────────────────────────
    private void reviewSelected() {
        int row = tblTasks.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Task task = currentTasks.get(row);

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this) instanceof Frame
                ? (Frame) SwingUtilities.getWindowAncestor(this) : null,
                "Task Details & Review", true);
        dlg.setSize(520, 500);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 5, 6, 5);
        g.weightx = 1.0;

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        addReadonlyRow(content, g, 0, "Title:", task.getTitle());
        addReadonlyRow(content, g, 1, "Assigned To:", task.getAssignedToName() + " (" + task.getEmployeeCode() + ")");
        addReadonlyRow(content, g, 2, "Assigned By:", task.getAssignedByUsername());
        addReadonlyRow(content, g, 3, "Due Date:", task.getDueDate() != null ? task.getDueDate().format(fmt) : "-");
        addReadonlyRow(content, g, 4, "Priority:", task.getPriority());
        addReadonlyRow(content, g, 5, "Status:", task.getStatus());

        // Description
        g.gridx=0; g.gridy=6; content.add(fieldLabel("Description:"), g);
        JTextArea txtDesc = new JTextArea(task.getDescription() != null ? task.getDescription() : "");
        txtDesc.setEditable(false); txtDesc.setLineWrap(true); txtDesc.setWrapStyleWord(true);
        txtDesc.setBackground(UIManager.getColor("TextField.disabledBackground"));
        g.gridx=1; content.add(new JScrollPane(txtDesc) {{ setPreferredSize(new Dimension(250,60)); }}, g);

        // Submission notes (from employee)
        g.gridx=0; g.gridy=7; content.add(fieldLabel("Submission Notes:"), g);
        JTextArea txtSub = new JTextArea(task.getSubmissionNotes() != null ? task.getSubmissionNotes() : "(not yet submitted)");
        txtSub.setEditable(false); txtSub.setLineWrap(true); txtSub.setWrapStyleWord(true);
        txtSub.setBackground(UIManager.getColor("TextField.disabledBackground"));
        g.gridx=1; content.add(new JScrollPane(txtSub) {{ setPreferredSize(new Dimension(250,60)); }}, g);

        // Review notes (manager feedback)
        g.gridx=0; g.gridy=8; content.add(fieldLabel("Review Feedback:"), g);
        JTextArea txtReview = new JTextArea(task.getReviewNotes() != null ? task.getReviewNotes() : "");
        txtReview.setLineWrap(true); txtReview.setWrapStyleWord(true);
        boolean canReview = "SUBMITTED".equals(task.getStatus());
        txtReview.setEnabled(canReview);
        g.gridx=1; content.add(new JScrollPane(txtReview) {{ setPreferredSize(new Dimension(250,60)); }}, g);

        dlg.add(content, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dlg.dispose());
        btnPanel.add(btnClose);

        if (canReview) {
            JButton btnApprove = new JButton("Mark Completed ✓");
            btnApprove.putClientProperty(FlatClientProperties.STYLE, "background: #10b981; foreground: #ffffff; arc: 8; borderWidth: 0");
            btnApprove.setFont(new Font("Segoe UI", Font.BOLD, 13));

            JButton btnReject = new JButton("Reject ✕");
            btnReject.putClientProperty(FlatClientProperties.STYLE, "background: #ef4444; foreground: #ffffff; arc: 8; borderWidth: 0");
            btnReject.setFont(new Font("Segoe UI", Font.BOLD, 13));

            btnApprove.addActionListener(e -> doReview(task, "COMPLETED", txtReview.getText().trim(), dlg));
            btnReject.addActionListener(e -> doReview(task, "REJECTED", txtReview.getText().trim(), dlg));

            btnPanel.add(btnReject);
            btnPanel.add(btnApprove);
        }
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void doReview(Task task, String status, String notes, JDialog dlg) {
        new SwingWorker<Boolean,Void>() {
            protected Boolean doInBackground() { return taskDAO.reviewTask(task.getId(), status, notes); }
            protected void done() {
                try {
                    if (get()) {
                        String msg = "COMPLETED".equals(status)
                                ? "Task marked as Completed!" : "Task has been Rejected.";
                        JOptionPane.showMessageDialog(dlg, msg, status, JOptionPane.INFORMATION_MESSAGE);
                        dlg.dispose();
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(dlg, "Update failed (task may no longer be in SUBMITTED state).", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }

    // ── DELETE ────────────────────────────────────────────────
    private void deleteSelected() {
        int row = tblTasks.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Task task = currentTasks.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete task: \"" + task.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Boolean,Void>() {
            protected Boolean doInBackground() { return taskDAO.delete(task.getId()); }
            protected void done() {
                try {
                    if (get()) refreshData();
                    else JOptionPane.showMessageDialog(TaskPanel.this, "Delete failed.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }

    // ── FILTER ────────────────────────────────────────────────
    private String lastStatusFilter = "All Statuses";
    private List<Task> allTasks = new ArrayList<>();

    private void filterTable() {
        lastStatusFilter = cbStatusFilter.getSelectedItem().toString();
        tableModel.setRowCount(0);
        currentTasks.clear();
        for (Task t : allTasks) {
            if ("All Statuses".equals(lastStatusFilter) || lastStatusFilter.equals(t.getStatus())) {
                currentTasks.add(t);
                tableModel.addRow(new Object[]{
                    currentTasks.size(),
                    t.getTitle(),
                    t.getAssignedToName(),
                    t.getDueDate() != null ? t.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "-",
                    t.getPriority(),
                    t.getStatus(),
                    t.getSubmissionNotes() != null ? t.getSubmissionNotes() : ""
                });
            }
        }
    }

    // ── REFRESH ───────────────────────────────────────────────
    @Override
    public void refreshData() {
        new SwingWorker<List<Task>,Void>() {
            protected List<Task> doInBackground() { return taskDAO.getAll(); }
            protected void done() {
                try {
                    allTasks = get();
                    filterTable();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }

    // ── Helpers ───────────────────────────────────────────────
    private JButton makeBtn(String text, Color bg, boolean bold) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, 12));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #" + Integer.toHexString(bg.getRGB()).substring(2) +
                "; foreground: #ffffff; arc: 8; borderWidth: 0");
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private void addReadonlyRow(JPanel panel, GridBagConstraints g, int row, String label, String value) {
        g.gridx=0; g.gridy=row; panel.add(fieldLabel(label), g);
        JTextField tf = new JTextField(value != null ? value : "");
        tf.setEditable(false);
        tf.setBackground(UIManager.getColor("TextField.disabledBackground"));
        g.gridx=1; panel.add(tf, g);
    }
}
