
package studentmanagementsystem;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.regex.*;

public class RegistrationFrame extends JFrame {
    private JTextField txtUsername, txtFullName, txtEmail, txtPhone;
    private JPasswordField txtPassword, txtConfirmPassword;
    
    public RegistrationFrame() {
        setTitle("Teacher Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel lblHeader = new JLabel("TEACHER REGISTRATION", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 24));
        lblHeader.setForeground(new Color(0, 102, 204));
        
        // Form panel - SIMPLIFIED (removed complex TitledBorder)
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Registration Details"));
        
        // Username
        formPanel.add(new JLabel("Username*:"));
        txtUsername = new JTextField();
        formPanel.add(txtUsername);
        
        // Password
        formPanel.add(new JLabel("Password*:"));
        txtPassword = new JPasswordField();
        formPanel.add(txtPassword);
        
        // Confirm Password
        formPanel.add(new JLabel("Confirm Password*:"));
        txtConfirmPassword = new JPasswordField();
        formPanel.add(txtConfirmPassword);
        
        // Full Name
        formPanel.add(new JLabel("Full Name*:"));
        txtFullName = new JTextField();
        formPanel.add(txtFullName);
        
        // Email
        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);
        
        // Phone
        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);
        
        // Add empty labels for spacing
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));
        
        // Add form panel to center
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.NORTH);
        
        // Validation labels panel
        JPanel validationPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        validationPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        
        JLabel lblRules = new JLabel("<html><b>Registration Rules:</b>");
        lblRules.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JLabel lblRule1 = new JLabel("• Username: 3-20 characters (letters, numbers, _)");
        lblRule1.setFont(new Font("Arial", Font.PLAIN, 11));
        lblRule1.setForeground(Color.DARK_GRAY);
        
        JLabel lblRule2 = new JLabel("• Password: Minimum 6 characters");
        lblRule2.setFont(new Font("Arial", Font.PLAIN, 11));
        lblRule2.setForeground(Color.DARK_GRAY);
        
        JLabel lblRule3 = new JLabel("• Email: Must be valid format (optional)");
        lblRule3.setFont(new Font("Arial", Font.PLAIN, 11));
        lblRule3.setForeground(Color.DARK_GRAY);
        
        JLabel lblRule4 = new JLabel("• Fields marked * are required");
        lblRule4.setFont(new Font("Arial", Font.PLAIN, 11));
        lblRule4.setForeground(Color.RED);
        
        validationPanel.add(lblRules);
        validationPanel.add(lblRule1);
        validationPanel.add(lblRule2);
        validationPanel.add(lblRule3);
        validationPanel.add(lblRule4);
        
        centerPanel.add(validationPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnRegister = new JButton("Register");
        btnRegister.setBackground(new Color(0, 153, 51));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Arial", Font.BOLD, 14));
        btnRegister.setPreferredSize(new Dimension(120, 35));
        
        JButton btnClear = new JButton("Clear");
        btnClear.setBackground(new Color(255, 102, 0));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        btnClear.setPreferredSize(new Dimension(120, 35));
        
        JButton btnBack = new JButton("Back to Login");
        btnBack.setBackground(new Color(0, 102, 204));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(new Font("Arial", Font.BOLD, 14));
        btnBack.setPreferredSize(new Dimension(150, 35));
        
        buttonPanel.add(btnRegister);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnBack);
        
        // Add action listeners
        btnRegister.addActionListener(e -> registerTeacher());
        btnClear.addActionListener(e -> clearForm());
        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        
        // Add components to main panel
        mainPanel.add(lblHeader, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add Enter key listener
        txtPhone.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    registerTeacher();
                }
            }
        });
        
        add(mainPanel);
    }
    
    private boolean validateInput() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        
        // Check required fields
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please fill all required fields!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validate username (3-20 chars, alphanumeric and underscore)
        if (!username.matches("^[a-zA-Z0-9_]{3,20}$")) {
            JOptionPane.showMessageDialog(this, 
                "Username must be 3-20 characters and can only contain letters, numbers, and underscore!",
                "Invalid Username", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Check if username exists
        if (DatabaseManager.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, 
                "Username already exists! Please choose a different username.",
                "Username Exists", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validate password (minimum 6 characters)
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, 
                "Password must be at least 6 characters long!",
                "Weak Password", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Check password match
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, 
                "Passwords do not match!",
                "Password Mismatch", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validate email if provided
        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid email address!",
                "Invalid Email", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validate phone if provided
        if (!phone.isEmpty() && !phone.matches("^[0-9]{10}$")) {
            JOptionPane.showMessageDialog(this, 
                "Phone number must be 10 digits!",
                "Invalid Phone", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    private void registerTeacher() {
        if (!validateInput()) {
            return;
        }
        
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        
        // Register teacher
        if (DatabaseManager.registerTeacher(username, password, fullName, email, phone)) {
            JOptionPane.showMessageDialog(this, 
                "Registration successful!\n\nUsername: " + username + "\nFull Name: " + fullName + 
                "\n\nYou can now login with your credentials.",
                "Registration Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Clear form and go back to login
            clearForm();
            new LoginFrame().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Registration failed! Please try again.",
                "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtConfirmPassword.setText("");
        txtFullName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtUsername.requestFocus();
    }
}