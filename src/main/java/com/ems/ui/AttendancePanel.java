package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.AttendanceDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.model.Attendance;
import com.ems.model.Employee;
import com.ems.model.User;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AttendancePanel extends JPanel implements ModulePanel {

    private JTable tblAttendance;
    private DefaultTableModel tableModel;
    private JTextField txtDate; // yyyy-MM-dd
    private JButton btnLoadDate;
    private JComboBox<String> cbStatusFilter;
    private JButton btnEditLog;
    private JPanel controlsPanel;

    private AttendanceDAO attendanceDAO;
    private EmployeeDAO employeeDAO;
    private User currentUser;
    private List<Attendance> currentAttendanceList;

    public AttendancePanel() {
        currentUser = EmployeeManagementSystem.getCurrentUser();
        attendanceDAO = new AttendanceDAO();
        employeeDAO = new EmployeeDAO();
        currentAttendanceList = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        initComponents();
        refreshData();
    }

    private void initComponents() {
        // 1. Controls Bar
        controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        boolean isManager = EmployeeManagementSystem.hasPermission("MANAGE_ATTENDANCE");

        if (isManager) {
            controlsPanel.add(new JLabel("Date (yyyy-MM-dd):"));
            txtDate = new JTextField(10);
            txtDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            controlsPanel.add(txtDate);

            btnLoadDate = new JButton("Load Sheet");
            btnLoadDate.addActionListener(e -> loadDailySheet());
            controlsPanel.add(btnLoadDate);

            cbStatusFilter = new JComboBox<>(new String[]{"All Statuses", "PRESENT", "LATE", "ABSENT", "HALFDAY"});
            cbStatusFilter.addActionListener(e -> filterLogs());
            controlsPanel.add(cbStatusFilter);

            btnEditLog = new JButton("Edit Selected Record");
            btnEditLog.putClientProperty(FlatClientProperties.STYLE, "background: #003366; foreground: #ffffff; arc: 5; borderWidth: 0");
            btnEditLog.addActionListener(e -> editAttendanceRecord());
            controlsPanel.add(btnEditLog);
        } else {
            JLabel lblEmpHeader = new JLabel("Your Personal Attendance History");
            lblEmpHeader.setFont(new Font("Inter", Font.BOLD, 15));
            controlsPanel.add(lblEmpHeader);
        }

        add(controlsPanel, BorderLayout.NORTH);

        // 2. Table
        String[] columns = {"Date", "Employee Code", "Name", "Clock In", "Clock Out", "Status", "Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblAttendance = new JTable(tableModel);
        tblAttendance.setRowHeight(25);
        tblAttendance.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblAttendance), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        if (EmployeeManagementSystem.hasPermission("MANAGE_ATTENDANCE")) {
            txtDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            loadDailySheet();
        } else if (currentUser.getEmployeeId() != null) {
            loadEmployeeHistory();
        }
    }

    private void loadDailySheet() {
        String dateStr = txtDate.getText().trim();
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Date must be in yyyy-MM-dd format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingWorker<List<Attendance>, Void> worker = new SwingWorker<List<Attendance>, Void>() {
            @Override
            protected List<Attendance> doInBackground() throws Exception {
                // Return attendance list for that date.
                // We should also make sure employees who haven't clocked in show up as ABSENT or are auto-added as empty.
                List<Attendance> logged = attendanceDAO.getByDate(date);
                List<Employee> allEmployees = employeeDAO.getAll();
                
                // For any employee who doesn't have an attendance record on this day, we create a temporary local record showing "No Log" or "ABSENT"
                List<Attendance> completeList = new ArrayList<>();
                for (Employee emp : allEmployees) {
                    Attendance found = null;
                    for (Attendance a : logged) {
                        if (a.getEmployeeId() == emp.getId()) {
                            found = a;
                            break;
                        }
                    }
                    
                    if (found != null) {
                        completeList.add(found);
                    } else {
                        // Create virtual attendance
                        Attendance virt = new Attendance();
                        virt.setEmployeeId(emp.getId());
                        virt.setEmployeeCode(emp.getEmployeeCode());
                        virt.setEmployeeName(emp.getFullName());
                        virt.setDate(date);
                        virt.setStatus("ABSENT");
                        virt.setNotes("Auto-calculated");
                        completeList.add(virt);
                    }
                }
                return completeList;
            }

            @Override
            protected void done() {
                try {
                    currentAttendanceList = get();
                    filterLogs();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadEmployeeHistory() {
        SwingWorker<List<Attendance>, Void> worker = new SwingWorker<List<Attendance>, Void>() {
            @Override
            protected List<Attendance> doInBackground() throws Exception {
                return attendanceDAO.getByEmployee(currentUser.getEmployeeId());
            }

            @Override
            protected void done() {
                try {
                    currentAttendanceList = get();
                    tableModel.setRowCount(0);
                    for (Attendance a : currentAttendanceList) {
                        tableModel.addRow(new Object[]{
                            a.getDate().toString(),
                            a.getEmployeeCode() != null ? a.getEmployeeCode() : "",
                            a.getEmployeeName() != null ? a.getEmployeeName() : "",
                            a.getCheckIn() != null ? a.getCheckIn().format(DateTimeFormatter.ofPattern("hh:mm a")) : "",
                            a.getCheckOut() != null ? a.getCheckOut().format(DateTimeFormatter.ofPattern("hh:mm a")) : "",
                            a.getStatus(),
                            a.getNotes() != null ? a.getNotes() : ""
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void filterLogs() {
        if (!EmployeeManagementSystem.hasPermission("MANAGE_ATTENDANCE")) return;
        
        String filter = cbStatusFilter.getSelectedItem() != null ? cbStatusFilter.getSelectedItem().toString() : "All Statuses";
        
        tableModel.setRowCount(0);
        for (Attendance a : currentAttendanceList) {
            if (filter.equals("All Statuses") || a.getStatus().equals(filter)) {
                tableModel.addRow(new Object[]{
                    a.getDate().toString(),
                    a.getEmployeeCode(),
                    a.getEmployeeName(),
                    a.getCheckIn() != null ? a.getCheckIn().format(DateTimeFormatter.ofPattern("hh:mm a")) : "",
                    a.getCheckOut() != null ? a.getCheckOut().format(DateTimeFormatter.ofPattern("hh:mm a")) : "",
                    a.getStatus(),
                    a.getNotes() != null ? a.getNotes() : ""
                });
            }
        }
    }

    private void editAttendanceRecord() {
        int row = tblAttendance.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record from the table to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Match table row back to currentAttendanceList
        String empCode = tblAttendance.getValueAt(row, 1).toString();
        Attendance record = null;
        for (Attendance a : currentAttendanceList) {
            if (a.getEmployeeCode().equals(empCode)) {
                record = a;
                break;
            }
        }

        if (record == null) return;

        // Open Dialog
        JTextField inField = new JTextField(record.getCheckIn() != null ? record.getCheckIn().toString() : "");
        JTextField outField = new JTextField(record.getCheckOut() != null ? record.getCheckOut().toString() : "");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"PRESENT", "LATE", "ABSENT", "HALFDAY"});
        statusBox.setSelectedItem(record.getStatus());
        JTextField notesField = new JTextField(record.getNotes() != null ? record.getNotes() : "");

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Clock In Time (HH:mm:ss):"));
        panel.add(inField);
        panel.add(new JLabel("Clock Out Time (HH:mm:ss):"));
        panel.add(outField);
        panel.add(new JLabel("Attendance Status:"));
        panel.add(statusBox);
        panel.add(new JLabel("Notes:"));
        panel.add(notesField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Attendance - " + record.getEmployeeName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            LocalTime checkIn = null;
            LocalTime checkOut = null;
            try {
                String inStr = inField.getText().trim();
                if (!inStr.isEmpty()) {
                    checkIn = LocalTime.parse(inStr);
                }
                String outStr = outField.getText().trim();
                if (!outStr.isEmpty()) {
                    checkOut = LocalTime.parse(outStr);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Time must be in HH:mm:ss or HH:mm format.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Attendance attToSave = record;
            attToSave.setCheckIn(checkIn);
            attToSave.setCheckOut(checkOut);
            attToSave.setStatus(statusBox.getSelectedItem().toString());
            attToSave.setNotes(notesField.getText().trim());

            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return attendanceDAO.saveOrUpdate(attToSave);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            loadDailySheet();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }
}
