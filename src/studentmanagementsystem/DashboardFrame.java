/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studentmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DashboardFrame extends JFrame {
    
    public DashboardFrame() {
        setTitle("Teacher Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650); // Increased size
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel lblTitle = new JLabel("SCHOOL REPORT CARD SYSTEM");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        
        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogout.setBackground(Color.RED);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setPreferredSize(new Dimension(100, 35));
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        
        // Menu Panel
        JPanel menuPanel = new JPanel(new GridLayout(3, 2, 20, 20)); // Changed to 3x2
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        menuPanel.setBackground(Color.WHITE);
        
        // Menu buttons (6 options now)
        JButton btnManageStudents = createMenuButton("Manage Students", new Color(0, 102, 204));
        JButton btnEnterMarks = createMenuButton("Enter Marks", new Color(0, 153, 51));
        JButton btnGenerateReports = createMenuButton("Generate Reports", new Color(255, 102, 0));
        JButton btnViewReports = createMenuButton("View All Reports", new Color(153, 0, 204));
        JButton btnManageTeachers = createMenuButton("Manage Teachers", new Color(255, 153, 0));
        JButton btnSystemSettings = createMenuButton("System Settings", new Color(102, 102, 102));
        
        // Add actions
        btnManageStudents.addActionListener(e -> 
            JOptionPane.showMessageDialog(this, 
                "Student Management Feature\n\nAdd/Edit/Delete Students\nView Student Details\nManage Student Records",
                "Manage Students", JOptionPane.INFORMATION_MESSAGE));
        
        btnEnterMarks.addActionListener(e -> new EnterMarksFrame().setVisible(true));
        
        btnGenerateReports.addActionListener(e -> new GenerateReportFrame().setVisible(true));
        
        btnViewReports.addActionListener(e -> 
            JOptionPane.showMessageDialog(this, 
                "View All Reports Feature\n\nView reports by class/section\nFilter by term/exam type\nExport reports to PDF/Excel",
                "View Reports", JOptionPane.INFORMATION_MESSAGE));
        
        btnManageTeachers.addActionListener(e -> new ManageTeachersFrame().setVisible(true));
        
        btnSystemSettings.addActionListener(e -> 
            JOptionPane.showMessageDialog(this, 
                "System Settings\n\nConfigure academic year\nManage subjects\nBackup database\nSystem preferences",
                "System Settings", JOptionPane.INFORMATION_MESSAGE));
        
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        
        // Add buttons to menu
        menuPanel.add(btnManageStudents);
        menuPanel.add(btnEnterMarks);
        menuPanel.add(btnGenerateReports);
        menuPanel.add(btnViewReports);
        menuPanel.add(btnManageTeachers);
        menuPanel.add(btnSystemSettings);
        
        // Welcome panel
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(new Color(240, 245, 255));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel lblWelcome = new JLabel("Welcome to School Report Card System");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 16));
        lblWelcome.setForeground(new Color(0, 102, 204));
        
        JLabel lblInstructions = new JLabel("<html><div style='text-align: center;'>"
            + "Select an option from the menu to get started.<br>"
            + "Use 'Enter Marks' to add student marks and 'Generate Reports' to create report cards.</div></html>");
        lblInstructions.setFont(new Font("Arial", Font.PLAIN, 12));
        lblInstructions.setForeground(Color.DARK_GRAY);
        
        welcomePanel.add(lblWelcome, BorderLayout.NORTH);
        welcomePanel.add(lblInstructions, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(240, 240, 240));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel lblFooter = new JLabel("© 2024 School Report Card System v2.0 - Now with Teacher Registration");
        lblFooter.setFont(new Font("Arial", Font.PLAIN, 12));
        lblFooter.setForeground(Color.GRAY);
        footerPanel.add(lblFooter);
        
        // Add all to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(welcomePanel, BorderLayout.CENTER);
        mainPanel.add(menuPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        // Create a split layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setTopComponent(welcomePanel);
        splitPane.setBottomComponent(menuPanel);
        splitPane.setDividerLocation(100);
        splitPane.setEnabled(false);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JButton createMenuButton(String text, Color color) {
        JButton button = new JButton("<html><center>" + text + "</center></html>");
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
                button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
                button.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));
            }
        });
        
        return button;
    }
}