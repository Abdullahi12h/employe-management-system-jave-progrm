package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.DepartmentDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.dao.PositionDAO;
import com.ems.model.Department;
import com.ems.model.Employee;
import com.ems.model.Position;
import com.ems.util.ExcelExportUtil;
import com.ems.util.PDFExportUtil;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class EmployeePanel extends JPanel implements ModulePanel {

    private JTable tblEmployees;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> cbDeptFilter;
    private JComboBox<String> cbPosFilter;
    private JComboBox<String> cbStatusFilter;
    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnExportExcel;
    private JButton btnExportPDF;
    
    private EmployeeDAO employeeDAO;
    private DepartmentDAO departmentDAO;
    private PositionDAO positionDAO;
    private List<Employee> currentEmployeeList;

    public EmployeePanel() {
        employeeDAO = new EmployeeDAO();
        departmentDAO = new DepartmentDAO();
        positionDAO = new PositionDAO();
        currentEmployeeList = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        initComponents();
        refreshFilters();
        refreshData();
    }

    private void initComponents() {
        // 1. Top Controls Bar
        JPanel topBar = new JPanel(new GridBagLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Search Field
        txtSearch = new JTextField(15);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search employees...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        txtSearch.setFont(new Font("Inter", Font.PLAIN, 13));
        txtSearch.addActionListener(e -> performSearch());

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        topBar.add(txtSearch, gbc);

        // Filters Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        cbDeptFilter = new JComboBox<>(new String[]{"All Departments"});
        cbDeptFilter.addActionListener(e -> performSearch());
        filterPanel.add(cbDeptFilter);

        cbPosFilter = new JComboBox<>(new String[]{"All Positions"});
        cbPosFilter.addActionListener(e -> performSearch());
        filterPanel.add(cbPosFilter);

        cbStatusFilter = new JComboBox<>(new String[]{"All Statuses", "ACTIVE", "INACTIVE", "SUSPENDED", "TERMINATED"});
        cbStatusFilter.addActionListener(e -> performSearch());
        filterPanel.add(cbStatusFilter);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        topBar.add(filterPanel, gbc);

        // CRUD & Export Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        
        boolean canManage = EmployeeManagementSystem.hasPermission("MANAGE_EMPLOYEES");

        btnAdd = new JButton("Add New");
        btnAdd.setFont(new Font("Inter", Font.BOLD, 12));
        btnAdd.setEnabled(canManage);
        btnAdd.putClientProperty(FlatClientProperties.STYLE, "background: #003366; foreground: #ffffff; arc: 5; borderWidth: 0");
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.addActionListener(e -> showEmployeeDialog(null));
        actionPanel.add(btnAdd);

        btnEdit = new JButton("Edit");
        btnEdit.setFont(new Font("Inter", Font.PLAIN, 12));
        btnEdit.setEnabled(canManage);
        btnEdit.addActionListener(e -> editSelectedEmployee());
        actionPanel.add(btnEdit);

        btnDelete = new JButton("Delete");
        btnDelete.setFont(new Font("Inter", Font.PLAIN, 12));
        btnDelete.setEnabled(canManage);
        btnDelete.addActionListener(e -> deleteSelectedEmployee());
        actionPanel.add(btnDelete);

        btnExportExcel = new JButton("Export Excel");
        btnExportExcel.setFont(new Font("Inter", Font.PLAIN, 12));
        btnExportExcel.addActionListener(e -> exportToExcel());
        actionPanel.add(btnExportExcel);

        btnExportPDF = new JButton("Print Directory");
        btnExportPDF.setFont(new Font("Inter", Font.PLAIN, 12));
        btnExportPDF.addActionListener(e -> exportToPDF());
        actionPanel.add(btnExportPDF);

        gbc.gridx = 2;
        topBar.add(actionPanel, gbc);

        add(topBar, BorderLayout.NORTH);

        // 2. Center Table
        String[] columns = {"Code", "Full Name", "Email", "Phone", "Department", "Position", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblEmployees = new JTable(tableModel);
        tblEmployees.setFont(new Font("Inter", Font.PLAIN, 13));
        tblEmployees.setRowHeight(30);
        tblEmployees.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblEmployees.getTableHeader().setReorderingAllowed(false);
        
        // Status Column Custom Renderer
        tblEmployees.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String status = value.toString();
                    setHorizontalAlignment(SwingConstants.CENTER);
                    
                    if (isSelected) {
                        setBackground(table.getSelectionBackground());
                        setForeground(table.getSelectionForeground());
                    } else {
                        setForeground(Color.BLACK);
                        switch (status) {
                            case "ACTIVE":
                                setBackground(new Color(220, 245, 220)); // Soft Green
                                break;
                            case "INACTIVE":
                                setBackground(new Color(245, 245, 220)); // Soft Yellow
                                break;
                            case "SUSPENDED":
                                setBackground(new Color(255, 230, 200)); // Soft Orange
                                break;
                            case "TERMINATED":
                                setBackground(new Color(255, 220, 220)); // Soft Red
                                break;
                            default:
                                setBackground(table.getBackground());
                                setForeground(table.getForeground());
                        }
                    }
                }
                return c;
            }
        });

        // Double click to edit listener
        tblEmployees.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblEmployees.getSelectedRow() != -1 && canManage) {
                    editSelectedEmployee();
                }
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblEmployees);
        scrollTable.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIManager.getColor("Component.borderColor")));
        add(scrollTable, BorderLayout.CENTER);
    }

    private void refreshFilters() {
        cbDeptFilter.removeAllItems();
        cbDeptFilter.addItem("All Departments");
        for (Department dept : departmentDAO.getAll()) {
            cbDeptFilter.addItem(dept.getName());
        }

        cbPosFilter.removeAllItems();
        cbPosFilter.addItem("All Positions");
        for (Position pos : positionDAO.getAll()) {
            cbPosFilter.addItem(pos.getTitle());
        }
    }

    @Override
    public void refreshData() {
        txtSearch.setText("");
        cbDeptFilter.setSelectedIndex(0);
        cbPosFilter.setSelectedIndex(0);
        cbStatusFilter.setSelectedIndex(0);
        performSearch();
    }

    private void performSearch() {
        String query = txtSearch.getText().trim();
        String dept = cbDeptFilter.getSelectedItem() != null ? cbDeptFilter.getSelectedItem().toString() : "All Departments";
        String pos = cbPosFilter.getSelectedItem() != null ? cbPosFilter.getSelectedItem().toString() : "All Positions";
        String status = cbStatusFilter.getSelectedItem() != null ? cbStatusFilter.getSelectedItem().toString() : "All Statuses";

        SwingWorker<List<Employee>, Void> worker = new SwingWorker<List<Employee>, Void>() {
            @Override
            protected List<Employee> doInBackground() throws Exception {
                return employeeDAO.search(query, dept, pos, status);
            }

            @Override
            protected void done() {
                try {
                    currentEmployeeList = get();
                    tableModel.setRowCount(0);
                    for (Employee emp : currentEmployeeList) {
                        tableModel.addRow(new Object[]{
                            emp.getEmployeeCode(),
                            emp.getFullName(),
                            emp.getEmail(),
                            emp.getPhone() != null ? emp.getPhone() : "",
                            emp.getDepartmentName() != null ? emp.getDepartmentName() : "",
                            emp.getPositionTitle() != null ? emp.getPositionTitle() : "",
                            emp.getStatus()
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void editSelectedEmployee() {
        int selectedRow = tblEmployees.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = currentEmployeeList.get(selectedRow);
        showEmployeeDialog(emp);
    }

    private void deleteSelectedEmployee() {
        int selectedRow = tblEmployees.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = currentEmployeeList.get(selectedRow);
        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete employee: " + emp.getFullName() + "?\nThis will also delete their attendance, payroll, and user credentials.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return employeeDAO.delete(emp.getId());
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(EmployeePanel.this, "Employee deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                            refreshData();
                        } else {
                            JOptionPane.showMessageDialog(EmployeePanel.this, "Failed to delete employee.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void showEmployeeDialog(Employee emp) {
        EmployeeDialog dialog = new EmployeeDialog((JFrame) SwingUtilities.getWindowAncestor(this), emp);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export to Excel");
        fileChooser.setSelectedFile(new File("employees_export.xlsx"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".xlsx");
            }
            
            File finalFile = fileToSave;
            String[] headers = {"Employee Code", "First Name", "Last Name", "Email", "Phone", "Hire Date", "Department", "Position", "Status"};
            
            List<Object[]> dataList = new ArrayList<>();
            for (Employee emp : currentEmployeeList) {
                dataList.add(new Object[]{
                    emp.getEmployeeCode(),
                    emp.getFirstName(),
                    emp.getLastName(),
                    emp.getEmail(),
                    emp.getPhone() != null ? emp.getPhone() : "",
                    emp.getHireDate().toString(),
                    emp.getDepartmentName() != null ? emp.getDepartmentName() : "",
                    emp.getPositionTitle() != null ? emp.getPositionTitle() : "",
                    emp.getStatus()
                });
            }

            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    ExcelExportUtil.exportToExcel(finalFile, "Employees", headers, dataList);
                    return true;
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(EmployeePanel.this, "Data exported successfully to " + finalFile.getName(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(EmployeePanel.this, "Export failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void exportToPDF() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Directory PDF");
        fileChooser.setSelectedFile(new File("employee_directory.pdf"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".pdf")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".pdf");
            }
            
            File finalFile = fileToSave;
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    PDFExportUtil.exportEmployeeList(finalFile, currentEmployeeList);
                    return true;
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(EmployeePanel.this, "Directory printed successfully to " + finalFile.getName(), "PDF Successful", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(EmployeePanel.this, "PDF print failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
}
