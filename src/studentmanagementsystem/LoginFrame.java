/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studentmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    
    public LoginFrame() {
        setTitle("Teacher Login - Report Card System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 400); // Increased height for registration button
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel lblHeader = new JLabel("TEACHER LOGIN", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 24));
        lblHeader.setForeground(new Color(0, 102, 204));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Arial", Font.PLAIN, 14));
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JButton btnLogin = new JButton("Login");
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBackground(new Color(204, 0, 0));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFont(new Font("Arial", Font.BOLD, 14));
        
        formPanel.add(lblUser);
        formPanel.add(txtUsername);
        formPanel.add(lblPass);
        formPanel.add(txtPassword);
        formPanel.add(btnLogin);
        formPanel.add(btnCancel);
        
        // Registration panel
        JPanel regPanel = new JPanel(new BorderLayout());
        regPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        
        JLabel lblNewUser = new JLabel("New Teacher?", SwingConstants.CENTER);
        lblNewUser.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JButton btnRegister = new JButton("Create New Account");
        btnRegister.setBackground(new Color(0, 153, 51));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Arial", Font.BOLD, 14));
        btnRegister.setFocusPainted(false);
        
        regPanel.add(lblNewUser, BorderLayout.NORTH);
        regPanel.add(btnRegister, BorderLayout.CENTER);
        
        // Footer
        JLabel lblFooter = new JLabel("Default: teacher / teacher123", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Arial", Font.ITALIC, 12));
        lblFooter.setForeground(Color.GRAY);
        
        // Center panel for form and registration
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(regPanel, BorderLayout.SOUTH);
        
        // Add components
        mainPanel.add(lblHeader, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(lblFooter, BorderLayout.SOUTH);
        
        // Events
        btnLogin.addActionListener(e -> login());
        btnCancel.addActionListener(e -> System.exit(0));
        btnRegister.addActionListener(e -> {
            new RegistrationFrame().setVisible(true);
            dispose();
        });
        
        // Enter key for login
        txtPassword.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    login();
                }
            }
        });
        
        add(mainPanel);
    }
    
    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter both username and password!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (DatabaseManager.validateTeacher(username, password)) {
            JOptionPane.showMessageDialog(this, 
                "Login successful! Welcome " + username, 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            new DashboardFrame().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Invalid username or password!", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}