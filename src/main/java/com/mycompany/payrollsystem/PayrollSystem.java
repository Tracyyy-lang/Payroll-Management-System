package com.mycompany.payrollsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class PayrollSystem
{
    private static final String DB_URL =
        "jdbc:sqlserver://localhost;"
        + "databaseName=PayrollDB;"
        + "encrypt=true;"
       ;
    private static final String DB_USER     = "YOUR_USERNAME";
    private static final String DB_PASSWORD = "YOUR_PASSWORD";

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new PayrollSystem().createAndShowGUI());
    }

    private void createAndShowGUI()
    {
        JFrame frame = new JFrame("Payroll Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 600);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField empIDField       = new JTextField();
        JTextField empNameField     = new JTextField();
        JTextField basicSalaryField = new JTextField();
        JTextField allowancesField  = new JTextField();
        JTextField deductionsField  = new JTextField();

        JButton saveButton = new JButton("Save Payroll");
        JButton viewButton = new JButton("View Payroll");

        formPanel.add(new JLabel("Employee ID:"));
        formPanel.add(empIDField);
        formPanel.add(new JLabel("Employee Name:"));
        formPanel.add(empNameField);
        formPanel.add(new JLabel("Basic Salary:"));
        formPanel.add(basicSalaryField);
        formPanel.add(new JLabel("Allowances:"));
        formPanel.add(allowancesField);
        formPanel.add(new JLabel("Deductions:"));
        formPanel.add(deductionsField);
        formPanel.add(saveButton);
        formPanel.add(viewButton);

        frame.add(formPanel, BorderLayout.NORTH);

        DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Employee ID", "Name",
                         "Basic Salary", "Allowances", "Deductions", "Net Pay"}, 0);
        JTable table = new JTable(tableModel);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        saveButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                String empID   = empIDField.getText().trim();
                String empName = empNameField.getText().trim();
                String salaryText     = basicSalaryField.getText().trim();
                String allowancesText = allowancesField.getText().trim();
                String deductionsText = deductionsField.getText().trim();

                if (empID.isEmpty() || empName.isEmpty()
                    || salaryText.isEmpty() || allowancesText.isEmpty()
                    || deductionsText.isEmpty())
                {
                    JOptionPane.showMessageDialog(frame,
                        "All fields must be filled in.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double basicSalary, allowances, deductions;
                try
                {
                    basicSalary = Double.parseDouble(salaryText);
                    allowances  = Double.parseDouble(allowancesText);
                    deductions  = Double.parseDouble(deductionsText);
                }
                catch (NumberFormatException ex)
                {
                    JOptionPane.showMessageDialog(frame,
                        "Salary, Allowances, and Deductions must be valid numbers.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double netPay = basicSalary + allowances - deductions;

                Connection conn = connectToDatabase();
                if (conn == null) return;

                String sql = "INSERT INTO Payroll "
                           + "(employee_id, employee_name, basic_salary, "
                           + "allowances, deductions, net_pay) "
                           + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql))
                {
                    ps.setString(1, empID);
                    ps.setString(2, empName);
                    ps.setDouble(3, basicSalary);
                    ps.setDouble(4, allowances);
                    ps.setDouble(5, deductions);
                    ps.setDouble(6, netPay);
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(frame,
                        "Payroll saved successfully!\nNet Pay: " + netPay,
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                    empIDField.setText("");
                    empNameField.setText("");
                    basicSalaryField.setText("");
                    allowancesField.setText("");
                    deductionsField.setText("");
                }
                catch (SQLException ex)
                {
                    JOptionPane.showMessageDialog(frame,
                        "Failed to save record: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                }
                finally
                {
                    try { conn.close(); } catch (SQLException ignored) {}
                }
            }
        });

        viewButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                tableModel.setRowCount(0);

                Connection conn = connectToDatabase();
                if (conn == null) return;

                String sql = "SELECT id, employee_id, employee_name, "
                           + "basic_salary, allowances, deductions, net_pay "
                           + "FROM Payroll";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs   = stmt.executeQuery(sql))
                {
                    while (rs.next())
                    {
                        tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("employee_id"),
                            rs.getString("employee_name"),
                            rs.getDouble("basic_salary"),
                            rs.getDouble("allowances"),
                            rs.getDouble("deductions"),
                            rs.getDouble("net_pay")
                        });
                    }
                }
                catch (SQLException ex)
                {
                    JOptionPane.showMessageDialog(frame,
                        "Failed to load records: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                }
                finally
                {
                    try { conn.close(); } catch (SQLException ignored) {}
                }
            }
        });
    }

    private Connection connectToDatabase() {
        try {
           Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
           return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e){
            JOptionPane.showMessageDialog(null,
                    "SQL Server JDBC driver not found.",
                    "Driver Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Database connection failed: "+ e.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
