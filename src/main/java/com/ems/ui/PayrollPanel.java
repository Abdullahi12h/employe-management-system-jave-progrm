package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.PayrollDAO;
import com.ems.model.Payroll;
import com.ems.model.User;
import com.ems.util.PDFExportUtil;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PayrollPanel extends JPanel implements ModulePanel {

    private JTable tblPayroll;
    private DefaultTableModel tableModel;
    private JTextField txtStartPeriod;
    private JTextField txtEndPeriod;
    private JButton btnCalculate;
    private JButton btnMarkPaid;
    private JButton btnPrintPayslip;
    private JPanel controlsPanel;

    private PayrollDAO payrollDAO;
    private User currentUser;
    private List<Payroll> currentPayrollList;

    public PayrollPanel() {
        currentUser = EmployeeManagementSystem.getCurrentUser();
        payrollDAO = new PayrollDAO();
        currentPayrollList = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        initComponents();
        refreshData();
    }

    private void initComponents() {
        controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        boolean canManage = EmployeeManagementSystem.hasPermission("MANAGE_PAYROLL");
        boolean canView = EmployeeManagementSystem.hasPermission("VIEW_PAYROLL");

        if (canManage) {
            controlsPanel.add(new JLabel("Start Date (yyyy-MM-dd):"));
            txtStartPeriod = new JTextField(8);
            // Default to start of current month
            txtStartPeriod.setText(LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            controlsPanel.add(txtStartPeriod);

            controlsPanel.add(new JLabel("End Date (yyyy-MM-dd):"));
            txtEndPeriod = new JTextField(8);
            txtEndPeriod.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            controlsPanel.add(txtEndPeriod);

            btnCalculate = new JButton("Calculate Payroll");
            btnCalculate.putClientProperty(FlatClientProperties.STYLE, "background: #003366; foreground: #ffffff; arc: 5; borderWidth: 0");
            btnCalculate.addActionListener(e -> calculatePayroll());
            controlsPanel.add(btnCalculate);

            btnMarkPaid = new JButton("Mark As Paid");
            btnMarkPaid.addActionListener(e -> markAsPaid());
            controlsPanel.add(btnMarkPaid);
        } else {
            JLabel lblHeader = new JLabel("Your Payslips History");
            lblHeader.setFont(new Font("Inter", Font.BOLD, 15));
            controlsPanel.add(lblHeader);
        }

        // Print Payslip button (available to all who can view their own payroll or manage it)
        btnPrintPayslip = new JButton("Print Payslip (PDF)");
        btnPrintPayslip.addActionListener(e -> printPayslipPDF());
        controlsPanel.add(btnPrintPayslip);

        add(controlsPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Code", "Employee Name", "Start Period", "End Period", "Basic Salary", "Allowance", "Bonus", "Deductions", "Tax", "Net Salary", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblPayroll = new JTable(tableModel);
        tblPayroll.setRowHeight(25);
        tblPayroll.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblPayroll), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        if (EmployeeManagementSystem.hasPermission("VIEW_PAYROLL") || EmployeeManagementSystem.hasPermission("MANAGE_PAYROLL")) {
            loadAllPayroll();
        } else if (currentUser.getEmployeeId() != null) {
            loadEmployeePayroll();
        }
    }

    private void loadAllPayroll() {
        SwingWorker<List<Payroll>, Void> worker = new SwingWorker<List<Payroll>, Void>() {
            @Override
            protected List<Payroll> doInBackground() throws Exception {
                return payrollDAO.getAll();
            }

            @Override
            protected void done() {
                try {
                    currentPayrollList = get();
                    populateTable();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadEmployeePayroll() {
        SwingWorker<List<Payroll>, Void> worker = new SwingWorker<List<Payroll>, Void>() {
            @Override
            protected List<Payroll> doInBackground() throws Exception {
                return payrollDAO.getByEmployee(currentUser.getEmployeeId());
            }

            @Override
            protected void done() {
                try {
                    currentPayrollList = get();
                    populateTable();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void populateTable() {
        tableModel.setRowCount(0);
        for (Payroll p : currentPayrollList) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getEmployeeCode(),
                p.getEmployeeName(),
                p.getPayPeriodStart().toString(),
                p.getPayPeriodEnd().toString(),
                String.format("%.2f", p.getBasicSalary()),
                String.format("%.2f", p.getAllowance()),
                String.format("%.2f", p.getBonus()),
                String.format("%.2f", p.getDeduction()),
                String.format("%.2f", p.getTax()),
                String.format("%.2f", p.getNetSalary()),
                p.getStatus()
            });
        }
    }

    private void calculatePayroll() {
        String startStr = txtStartPeriod.getText().trim();
        String endStr = txtEndPeriod.getText().trim();

        if (startStr.isEmpty() || endStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both start and end date periods.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate start, end;
        try {
            start = LocalDate.parse(startStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            end = LocalDate.parse(endStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dates must be in yyyy-MM-dd format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (end.isBefore(start)) {
            JOptionPane.showMessageDialog(this, "End date cannot be before start date.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnCalculate.setEnabled(false);
        btnCalculate.setText("Processing...");

        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return payrollDAO.processBulkPayroll(start, end);
            }

            @Override
            protected void done() {
                try {
                    int count = get();
                    JOptionPane.showMessageDialog(PayrollPanel.this, 
                        "Payroll calculation completed!\nProcessed " + count + " new employee payroll records.", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadAllPayroll();
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(PayrollPanel.this, "Error processing payroll: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnCalculate.setEnabled(true);
                    btnCalculate.setText("Calculate Payroll");
                }
            }
        };
        worker.execute();
    }

    private void markAsPaid() {
        int row = tblPayroll.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a payroll record from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int payrollId = (int) tblPayroll.getValueAt(row, 0);
        String status = tblPayroll.getValueAt(row, 11).toString();

        if ("PAID".equals(status)) {
            JOptionPane.showMessageDialog(this, "This payroll is already marked as PAID.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return payrollDAO.updateStatus(payrollId, "PAID");
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(PayrollPanel.this, "Payroll marked as PAID successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadAllPayroll();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void printPayslipPDF() {
        int row = tblPayroll.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a payroll record from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int payrollId = (int) tblPayroll.getValueAt(row, 0);
        Payroll selectedPayroll = null;
        for (Payroll p : currentPayrollList) {
            if (p.getId() == payrollId) {
                selectedPayroll = p;
                break;
            }
        }

        if (selectedPayroll == null) return;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Payslip PDF");
        fileChooser.setSelectedFile(new File("payslip_EMP_" + selectedPayroll.getEmployeeCode() + "_" + selectedPayroll.getPayPeriodEnd() + ".pdf"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".pdf")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".pdf");
            }

            File finalFile = fileToSave;
            final Payroll payrollToPrint = selectedPayroll;
            
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    PDFExportUtil.exportPayslip(finalFile, payrollToPrint);
                    return true;
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(PayrollPanel.this, "Payslip saved successfully to " + finalFile.getName(), "Payslip Saved", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(PayrollPanel.this, "Failed to print payslip PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
}
