package com.ems.dao;

import com.ems.model.Payroll;
import com.ems.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    public List<Payroll> getAll() {
        List<Payroll> list = new ArrayList<>();
        String sql = "SELECT p.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, " +
                     "d.name AS department_name, pos.title AS position_title FROM payroll p " +
                     "JOIN employees e ON p.employee_id = e.id " +
                     "LEFT JOIN positions pos ON e.position_id = pos.id " +
                     "LEFT JOIN departments d ON pos.department_id = d.id " +
                     "ORDER BY p.pay_period_end DESC, e.employee_code ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToPayroll(rs));
            }
        } catch (SQLException e) {
            System.err.println("PayrollDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public List<Payroll> getByEmployee(int employeeId) {
        List<Payroll> list = new ArrayList<>();
        String sql = "SELECT p.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, " +
                     "d.name AS department_name, pos.title AS position_title FROM payroll p " +
                     "JOIN employees e ON p.employee_id = e.id " +
                     "LEFT JOIN positions pos ON e.position_id = pos.id " +
                     "LEFT JOIN departments d ON pos.department_id = d.id " +
                     "WHERE p.employee_id = ? " +
                     "ORDER BY p.pay_period_end DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPayroll(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("PayrollDAO.getByEmployee error: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(Payroll p) {
        String sql = "INSERT INTO payroll (employee_id, pay_period_start, pay_period_end, basic_salary, allowance, bonus, deduction, tax, net_salary, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, p.getEmployeeId());
            pstmt.setDate(2, Date.valueOf(p.getPayPeriodStart()));
            pstmt.setDate(3, Date.valueOf(p.getPayPeriodEnd()));
            pstmt.setDouble(4, p.getBasicSalary());
            pstmt.setDouble(5, p.getAllowance());
            pstmt.setDouble(6, p.getBonus());
            pstmt.setDouble(7, p.getDeduction());
            pstmt.setDouble(8, p.getTax());
            pstmt.setDouble(9, p.getNetSalary());
            pstmt.setString(10, p.getStatus());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        p.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("PayrollDAO.insert error: " + e.getMessage());
        }
        return false;
    }

    public boolean updateStatus(int payrollId, String status) {
        String sql;
        if ("PAID".equals(status)) {
            sql = "UPDATE payroll SET status = ?, paid_date = CURRENT_TIMESTAMP WHERE id = ?";
        } else {
            sql = "UPDATE payroll SET status = ?, paid_date = NULL WHERE id = ?";
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, payrollId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("PayrollDAO.updateStatus error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM payroll WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("PayrollDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Process payroll in bulk for all active employees for a given date range.
     * Checks if payroll already exists for the employee in that range.
     */
    public int processBulkPayroll(LocalDate start, LocalDate end) {
        // Fetch all active employees
        String fetchEmpSql = "SELECT e.id, pos.basic_salary FROM employees e " +
                             "LEFT JOIN positions pos ON e.position_id = pos.id " +
                             "WHERE e.status = 'ACTIVE'";
        
        String checkExistSql = "SELECT COUNT(*) FROM payroll WHERE employee_id = ? " +
                               "AND ((pay_period_start <= ? AND pay_period_end >= ?) " +
                               "OR (pay_period_start <= ? AND pay_period_end >= ?))";

        int count = 0;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement checkStmt = conn.prepareStatement(checkExistSql);
                 PreparedStatement fetchStmt = conn.prepareStatement(fetchEmpSql);
                 ResultSet rs = fetchStmt.executeQuery()) {
                
                while (rs.next()) {
                    int empId = rs.getInt("id");
                    double basicSalary = rs.getDouble("basic_salary");
                    if (rs.wasNull()) {
                        basicSalary = 0.0;
                    }

                    // Check if payroll already exists overlapping the period
                    checkStmt.setInt(1, empId);
                    checkStmt.setDate(2, Date.valueOf(end));
                    checkStmt.setDate(3, Date.valueOf(start));
                    checkStmt.setDate(4, Date.valueOf(start));
                    checkStmt.setDate(5, Date.valueOf(end));
                    
                    boolean exists = false;
                    try (ResultSet existRs = checkStmt.executeQuery()) {
                        if (existRs.next() && existRs.getInt(1) > 0) {
                            exists = true;
                        }
                    }

                    if (!exists) {
                        // Calculate allowances & deductions based on attendance
                        // Fetch attendance summary
                        double allowance = 0.0;
                        double bonus = 0.0;
                        double deduction = 0.0;
                        
                        // Let's count absences for deduction
                        String attSql = "SELECT status, COUNT(*) FROM attendance WHERE employee_id = ? AND date BETWEEN ? AND ? GROUP BY status";
                        try (PreparedStatement attStmt = conn.prepareStatement(attSql)) {
                            attStmt.setInt(1, empId);
                            attStmt.setDate(2, Date.valueOf(start));
                            attStmt.setDate(3, Date.valueOf(end));
                            try (ResultSet attRs = attStmt.executeQuery()) {
                                while (attRs.next()) {
                                    String attStatus = attRs.getString("status");
                                    int attCount = attRs.getInt(2);
                                    if ("ABSENT".equals(attStatus)) {
                                        deduction += attCount * (basicSalary / 22.0); // deduct daily wage (assume 22 working days/month)
                                    } else if ("LATE".equals(attStatus)) {
                                        deduction += attCount * 10.0; // flat $10 deduction per late arrival
                                    }
                                }
                            }
                        }

                        // Let's add standard allowances
                        if (basicSalary > 0) {
                            allowance = basicSalary * 0.10; // 10% travel/medical allowance
                        }

                        // Calculate tax: Progressive scale
                        double taxableIncome = basicSalary + allowance + bonus - deduction;
                        if (taxableIncome < 0) taxableIncome = 0;
                        
                        double tax = 0;
                        if (taxableIncome > 5000) {
                            tax = (taxableIncome - 5000) * 0.15 + (3000 * 0.10);
                        } else if (taxableIncome > 2000) {
                            tax = (taxableIncome - 2000) * 0.10;
                        }

                        double netSalary = taxableIncome - tax;
                        if (netSalary < 0) netSalary = 0;

                        Payroll p = new Payroll();
                        p.setEmployeeId(empId);
                        p.setPayPeriodStart(start);
                        p.setPayPeriodEnd(end);
                        p.setBasicSalary(basicSalary);
                        p.setAllowance(allowance);
                        p.setBonus(bonus);
                        p.setDeduction(deduction);
                        p.setTax(tax);
                        p.setNetSalary(netSalary);
                        p.setStatus("PENDING");

                        insertPayrollWithConnection(conn, p);
                        count++;
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("PayrollDAO.processBulkPayroll error: " + e.getMessage());
        }

        return count;
    }

    private void insertPayrollWithConnection(Connection conn, Payroll p) throws SQLException {
        String sql = "INSERT INTO payroll (employee_id, pay_period_start, pay_period_end, basic_salary, allowance, bonus, deduction, tax, net_salary, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, p.getEmployeeId());
            pstmt.setDate(2, Date.valueOf(p.getPayPeriodStart()));
            pstmt.setDate(3, Date.valueOf(p.getPayPeriodEnd()));
            pstmt.setDouble(4, p.getBasicSalary());
            pstmt.setDouble(5, p.getAllowance());
            pstmt.setDouble(6, p.getBonus());
            pstmt.setDouble(7, p.getDeduction());
            pstmt.setDouble(8, p.getTax());
            pstmt.setDouble(9, p.getNetSalary());
            pstmt.setString(10, p.getStatus());
            pstmt.executeUpdate();
        }
    }

    private Payroll mapResultSetToPayroll(ResultSet rs) throws SQLException {
        Payroll p = new Payroll();
        p.setId(rs.getInt("id"));
        p.setEmployeeId(rs.getInt("employee_id"));
        
        Date start = rs.getDate("pay_period_start");
        if (start != null) p.setPayPeriodStart(start.toLocalDate());
        
        Date end = rs.getDate("pay_period_end");
        if (end != null) p.setPayPeriodEnd(end.toLocalDate());
        
        p.setBasicSalary(rs.getDouble("basic_salary"));
        p.setAllowance(rs.getDouble("allowance"));
        p.setBonus(rs.getDouble("bonus"));
        p.setDeduction(rs.getDouble("deduction"));
        p.setTax(rs.getDouble("tax"));
        p.setNetSalary(rs.getDouble("net_salary"));
        p.setStatus(rs.getString("status"));
        
        Timestamp pd = rs.getTimestamp("paid_date");
        if (pd != null) p.setPaidDate(pd.toLocalDateTime());
        
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) p.setCreatedAt(ca.toLocalDateTime());
        
        p.setEmployeeCode(rs.getString("employee_code"));
        p.setEmployeeName(rs.getString("employee_name"));
        p.setDepartmentName(rs.getString("department_name"));
        p.setPositionTitle(rs.getString("position_title"));
        
        return p;
    }
}
