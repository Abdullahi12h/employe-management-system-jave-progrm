package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.DepartmentDAO;
import com.ems.dao.PositionDAO;
import com.ems.model.Department;
import com.ems.model.Position;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DeptPosPanel extends JPanel implements ModulePanel {

    private JTable tblDepts;
    private DefaultTableModel deptModel;
    private JTable tblPositions;
    private DefaultTableModel posModel;

    private JButton btnAddDept, btnEditDept, btnDeleteDept;
    private JButton btnAddPos, btnEditPos, btnDeletePos;

    private DepartmentDAO departmentDAO;
    private PositionDAO positionDAO;

    private List<Department> currentDeptList;
    private List<Position> currentPosList;

    public DeptPosPanel() {
        departmentDAO = new DepartmentDAO();
        positionDAO = new PositionDAO();
        currentDeptList = new ArrayList<>();
        currentPosList = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        initComponents();
        refreshData();
    }

    private void initComponents() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);
        splitPane.setResizeWeight(0.5);

        boolean canManage = EmployeeManagementSystem.hasPermission("MANAGE_DEPARTMENTS");

        // 1. Left Panel (Departments)
        JPanel deptPanel = new JPanel(new BorderLayout(5, 5));
        deptPanel.setBorder(BorderFactory.createTitledBorder("Departments"));

        String[] deptCols = {"ID", "Name", "Description"};
        deptModel = new DefaultTableModel(deptCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblDepts = new JTable(deptModel);
        tblDepts.setRowHeight(25);
        tblDepts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deptPanel.add(new JScrollPane(tblDepts), BorderLayout.CENTER);

        JPanel deptActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        btnAddDept = new JButton("Add"); btnAddDept.setEnabled(canManage);
        btnEditDept = new JButton("Edit"); btnEditDept.setEnabled(canManage);
        btnDeleteDept = new JButton("Delete"); btnDeleteDept.setEnabled(canManage);
        deptActions.add(btnAddDept); deptActions.add(btnEditDept); deptActions.add(btnDeleteDept);
        deptPanel.add(deptActions, BorderLayout.SOUTH);

        // 2. Right Panel (Positions)
        JPanel posPanel = new JPanel(new BorderLayout(5, 5));
        posPanel.setBorder(BorderFactory.createTitledBorder("Job Positions"));

        String[] posCols = {"ID", "Title", "Department", "Salary ($)"};
        posModel = new DefaultTableModel(posCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPositions = new JTable(posModel);
        tblPositions.setRowHeight(25);
        tblPositions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        posPanel.add(new JScrollPane(tblPositions), BorderLayout.CENTER);

        JPanel posActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        btnAddPos = new JButton("Add"); btnAddPos.setEnabled(canManage);
        btnEditPos = new JButton("Edit"); btnEditPos.setEnabled(canManage);
        btnDeletePos = new JButton("Delete"); btnDeletePos.setEnabled(canManage);
        posActions.add(btnAddPos); posActions.add(btnEditPos); posActions.add(btnDeletePos);
        posPanel.add(posActions, BorderLayout.SOUTH);

        splitPane.setLeftComponent(deptPanel);
        splitPane.setRightComponent(posPanel);

        add(splitPane, BorderLayout.CENTER);

        // Action Listeners
        btnAddDept.addActionListener(e -> addDepartment());
        btnEditDept.addActionListener(e -> editDepartment());
        btnDeleteDept.addActionListener(e -> deleteDepartment());

        btnAddPos.addActionListener(e -> addPosition());
        btnEditPos.addActionListener(e -> editPosition());
        btnDeletePos.addActionListener(e -> deletePosition());
    }

    @Override
    public void refreshData() {
        loadDepartments();
        loadPositions();
    }

    private void loadDepartments() {
        SwingWorker<List<Department>, Void> worker = new SwingWorker<List<Department>, Void>() {
            @Override
            protected List<Department> doInBackground() throws Exception {
                return departmentDAO.getAll();
            }

            @Override
            protected void done() {
                try {
                    currentDeptList = get();
                    deptModel.setRowCount(0);
                    for (Department d : currentDeptList) {
                        deptModel.addRow(new Object[]{d.getId(), d.getName(), d.getDescription()});
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadPositions() {
        SwingWorker<List<Position>, Void> worker = new SwingWorker<List<Position>, Void>() {
            @Override
            protected List<Position> doInBackground() throws Exception {
                return positionDAO.getAll();
            }

            @Override
            protected void done() {
                try {
                    currentPosList = get();
                    posModel.setRowCount(0);
                    for (Position p : currentPosList) {
                        posModel.addRow(new Object[]{
                            p.getId(),
                            p.getTitle(),
                            p.getDepartmentName() != null ? p.getDepartmentName() : "",
                            String.format("%.2f", p.getBasicSalary())
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void addDepartment() {
        showDepartmentForm(null);
    }

    private void editDepartment() {
        int row = tblDepts.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a department to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showDepartmentForm(currentDeptList.get(row));
    }

    private void showDepartmentForm(Department dept) {
        JTextField nameField = new JTextField(dept != null ? dept.getName() : "");
        JTextField descField = new JTextField(dept != null ? dept.getDescription() : "");

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Department Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);

        int result = JOptionPane.showConfirmDialog(this, panel, dept == null ? "Add Department" : "Edit Department",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name is required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Department d = dept != null ? dept : new Department();
            d.setName(name);
            d.setDescription(desc);

            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    if (d.getId() > 0) return departmentDAO.update(d);
                    else return departmentDAO.insert(d);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            loadDepartments();
                        } else {
                            JOptionPane.showMessageDialog(DeptPosPanel.this, "Failed to save department. Duplicates not allowed.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void deleteDepartment() {
        int row = tblDepts.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a department to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Department d = currentDeptList.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete department: " + d.getName() + "?\nAssociated positions will lose their department linkage.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return departmentDAO.delete(d.getId());
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            refreshData();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void addPosition() {
        showPositionForm(null);
    }

    private void editPosition() {
        int row = tblPositions.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a position to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showPositionForm(currentPosList.get(row));
    }

    private void showPositionForm(Position pos) {
        JTextField titleField = new JTextField(pos != null ? pos.getTitle() : "");
        JTextField salaryField = new JTextField(pos != null ? String.valueOf(pos.getBasicSalary()) : "");
        JComboBox<Department> deptBox = new JComboBox<>();

        for (Department d : departmentDAO.getAll()) {
            deptBox.addItem(d);
            if (pos != null && pos.getDepartmentId() == d.getId()) {
                deptBox.setSelectedItem(d);
            }
        }

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Position Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Department:"));
        panel.add(deptBox);
        panel.add(new JLabel("Basic Salary ($):"));
        panel.add(salaryField);

        int result = JOptionPane.showConfirmDialog(this, panel, pos == null ? "Add Position" : "Edit Position",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText().trim();
            String salStr = salaryField.getText().trim();
            Department dept = (Department) deptBox.getSelectedItem();

            if (title.isEmpty() || salStr.isEmpty() || dept == null) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double salary;
            try {
                salary = Double.parseDouble(salStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Salary must be a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Position p = pos != null ? pos : new Position();
            p.setTitle(title);
            p.setBasicSalary(salary);
            p.setDepartmentId(dept.getId());

            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    if (p.getId() > 0) return positionDAO.update(p);
                    else return positionDAO.insert(p);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            loadPositions();
                        } else {
                            JOptionPane.showMessageDialog(DeptPosPanel.this, "Failed to save position. Duplicate title not allowed.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void deletePosition() {
        int row = tblPositions.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a position to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Position p = currentPosList.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete position: " + p.getTitle() + "?\nAssociated employees will lose their position linkage.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return positionDAO.delete(p.getId());
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            loadPositions();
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
