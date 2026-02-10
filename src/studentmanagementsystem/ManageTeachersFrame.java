/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studentmanagementsystem;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManageTeachersFrame extends JFrame {
    private JTable teacherTable;
    private DefaultTableModel tableModel;
    
    public ManageTeachersFrame() {
        setTitle("Manage Teachers");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Header
        JLabel lblHeader = new JLabel("MANAGE TEACHERS", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 24));
        lblHeader.setForeground(new Color(0, 102, 204));
        
        // Create table model
        String[] columns = {"ID", "Username", "Full Name", "Email", "Phone", "Registered Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        // Create table
        teacherTable = new JTable(tableModel);
        teacherTable.setFont(new Font("Arial", Font.PLAIN, 12));
        teacherTable.setRowHeight(25);
        teacherTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        teacherTable.getTableHeader().setBackground(new Color(0, 102, 204));
        teacherTable.getTableHeader().setForeground(Color.WHITE);
        
        // Center align ID column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        teacherTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        
        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(teacherTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registered Teachers"));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnRefresh = new JButton("Refresh List");
        btnRefresh.setBackground(new Color(0, 102, 204));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 14));
        btnRefresh.setIcon(new ImageIcon("refresh.png")); // Add icon if available
        
        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.setBackground(new Color(204, 0, 0));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton btnClose = new JButton("Close");
        btnClose.setBackground(new Color(102, 102, 102));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Add buttons to panel
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClose);
        
        // Add action listeners
        btnRefresh.addActionListener(e -> loadTeachers());
        btnDelete.addActionListener(e -> deleteTeacher());
        btnClose.addActionListener(e -> dispose());
        
        // Add components to main panel
        mainPanel.add(lblHeader, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Load teachers on startup
        loadTeachers();
    }
    
    private void loadTeachers() {
        try {
            // Clear existing data
            tableModel.setRowCount(0);
            
            // Get teachers from database
            ResultSet rs = DatabaseManager.getAllTeachers();
            int count = 0;
            
            while (rs != null && rs.next()) {
                count++;
                Object[] row = {
                    rs.getInt("teacher_id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("email") != null ? rs.getString("email") : "N/A",
                    rs.getString("phone") != null ? rs.getString("phone") : "N/A",
                    rs.getString("created_at")
                };
                tableModel.addRow(row);
            }
            
            // Show count in header
            teacherTable.getParent().getParent().setBorder(
                BorderFactory.createTitledBorder("Registered Teachers (" + count + " teachers)"));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading teachers: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteTeacher() {
        int selectedRow = teacherTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a teacher to delete!",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get teacher details
        int teacherId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        
        // Confirm deletion
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete teacher:\n" +
            "Username: " + username + "\n" +
            "ID: " + teacherId + "\n\n" +
            "This action cannot be undone!",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Prevent deleting default teacher
            if (username.equals("teacher")) {
                JOptionPane.showMessageDialog(this,
                    "Cannot delete the default teacher account!",
                    "Delete Restricted", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Delete teacher
            if (DatabaseManager.deleteTeacher(teacherId)) {
                JOptionPane.showMessageDialog(this,
                    "Teacher deleted successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh list
                loadTeachers();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to delete teacher!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}