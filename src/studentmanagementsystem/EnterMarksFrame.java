/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studentmanagementsystem;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EnterMarksFrame extends JFrame {
    private JComboBox<String> cmbStudents;
    private JComboBox<String> cmbSubjects;
    private JTextField txtMarks;
    private JTextField txtRollNo, txtName, txtClass, txtSection;
    private JLabel lblGrade;
    
    public EnterMarksFrame() {
        setTitle("Enter Student Marks");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Header
        JLabel lblHeader = new JLabel("ENTER STUDENT MARKS", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 24));
        lblHeader.setForeground(new Color(0, 102, 204));
        
        // Student info panel - SIMPLIFIED
        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        
        // Create components
        infoPanel.add(new JLabel("Select Student:"));
        cmbStudents = new JComboBox<>();
        loadStudents();
        infoPanel.add(cmbStudents);
        
        infoPanel.add(new JLabel("Roll No:"));
        txtRollNo = new JTextField();
        txtRollNo.setEditable(false);
        infoPanel.add(txtRollNo);
        
        infoPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        txtName.setEditable(false);
        infoPanel.add(txtName);
        
        infoPanel.add(new JLabel("Class:"));
        txtClass = new JTextField();
        txtClass.setEditable(false);
        infoPanel.add(txtClass);
        
        infoPanel.add(new JLabel("Section:"));
        txtSection = new JTextField();
        txtSection.setEditable(false);
        infoPanel.add(txtSection);
        
        // Marks entry panel - SIMPLIFIED
        JPanel marksPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        marksPanel.setBorder(BorderFactory.createTitledBorder("Marks Entry (Out of 100)"));
        
        marksPanel.add(new JLabel("Subject:"));
        cmbSubjects = new JComboBox<>();
        marksPanel.add(cmbSubjects);
        
        marksPanel.add(new JLabel("Marks Obtained:"));
        txtMarks = new JTextField();
        txtMarks.setToolTipText("Enter marks between 0 and 100");
        marksPanel.add(txtMarks);
        
        marksPanel.add(new JLabel("Grade:"));
        lblGrade = new JLabel("-");
        lblGrade.setFont(new Font("Arial", Font.BOLD, 14));
        lblGrade.setForeground(Color.BLUE);
        marksPanel.add(lblGrade);
        
        // Add empty labels for spacing
        marksPanel.add(new JLabel());
        marksPanel.add(new JLabel());
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnSave = new JButton("Save Marks");
        btnSave.setBackground(new Color(0, 153, 51));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        btnSave.setPreferredSize(new Dimension(120, 35));
        
        JButton btnClear = new JButton("Clear");
        btnClear.setBackground(new Color(255, 102, 0));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        btnClear.setPreferredSize(new Dimension(100, 35));
        
        JButton btnClose = new JButton("Close");
        btnClose.setBackground(new Color(204, 0, 0));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Arial", Font.BOLD, 14));
        btnClose.setPreferredSize(new Dimension(100, 35));
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnClose);
        
        // Add student selection listener
        cmbStudents.addActionListener(e -> loadStudentDetails());
        
        // Add marks listener for auto grade calculation
        txtMarks.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                calculateGrade();
            }
        });
        
        // Button actions
        btnSave.addActionListener(e -> saveMarks());
        btnClear.addActionListener(e -> clearForm());
        btnClose.addActionListener(e -> dispose());
        
        // Center panel combining info and marks
        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.add(infoPanel, BorderLayout.NORTH);
        centerPanel.add(marksPanel, BorderLayout.CENTER);
        
        // Add all panels
        mainPanel.add(lblHeader, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Set initial focus
        cmbStudents.requestFocus();
    }
    
    private void loadStudents() {
        try {
            cmbStudents.removeAllItems();
            cmbStudents.addItem("-- Select Student --");
            
            ResultSet rs = DatabaseManager.getStudents();
            while (rs != null && rs.next()) {
                String displayText = String.format("%s - %s (Class %s-%s)",
                    rs.getString("roll_no"),
                    rs.getString("name"),
                    rs.getString("class"),
                    rs.getString("section"));
                cmbStudents.addItem(displayText);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading students: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadStudentDetails() {
        int index = cmbStudents.getSelectedIndex();
        if (index <= 0) {
            clearStudentDetails();
            cmbSubjects.removeAllItems();
            return;
        }
        
        try {
            String selected = cmbStudents.getSelectedItem().toString();
            String rollNo = selected.split(" - ")[0];
            
            Connection conn = DatabaseManager.getConnection();
            String query = "SELECT * FROM students WHERE roll_no = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, rollNo);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                txtRollNo.setText(rs.getString("roll_no"));
                txtName.setText(rs.getString("name"));
                txtClass.setText(rs.getString("class"));
                txtSection.setText(rs.getString("section") != null ? rs.getString("section") : "");
                
                // Load subjects for this class
                loadSubjects(rs.getString("class"));
                
                // Load existing marks for this student
                loadExistingMarks(rs.getInt("student_id"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading student details: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadSubjects(String className) {
        try {
            cmbSubjects.removeAllItems();
            cmbSubjects.addItem("-- Select Subject --");
            
            ResultSet rs = DatabaseManager.getSubjects(className);
            while (rs != null && rs.next()) {
                cmbSubjects.addItem(rs.getString("subject_name"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading subjects: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadExistingMarks(int studentId) {
        try {
            Connection conn = DatabaseManager.getConnection();
            String query = "SELECT s.subject_name, m.marks_obtained " +
                         "FROM marks m " +
                         "JOIN subjects s ON m.subject_id = s.subject_id " +
                         "WHERE m.student_id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, studentId);
            ResultSet rs = pst.executeQuery();
            
            // We'll show existing marks when subject is selected
            // For now, just clear the marks field
            txtMarks.setText("");
            lblGrade.setText("-");
            
        } catch (Exception e) {
            // Silent catch - it's okay if no marks exist
        }
    }
    
    private void calculateGrade() {
        try {
            String marksText = txtMarks.getText().trim();
            if (!marksText.isEmpty()) {
                double marks = Double.parseDouble(marksText);
                if (marks >= 0 && marks <= 100) {
                    String grade = getGrade(marks);
                    lblGrade.setText(grade);
                    
                    // Color code the grade
                    if (grade.startsWith("A")) {
                        lblGrade.setForeground(new Color(0, 150, 0)); // Green for A
                    } else if (grade.startsWith("B")) {
                        lblGrade.setForeground(new Color(255, 165, 0)); // Orange for B
                    } else if (grade.startsWith("C") || grade.startsWith("D")) {
                        lblGrade.setForeground(new Color(255, 0, 0)); // Red for C/D
                    } else if (grade.equals("F")) {
                        lblGrade.setForeground(Color.RED); // Red for F
                    }
                } else {
                    lblGrade.setText("Invalid");
                    lblGrade.setForeground(Color.RED);
                }
            } else {
                lblGrade.setText("-");
                lblGrade.setForeground(Color.BLUE);
            }
        } catch (NumberFormatException e) {
            lblGrade.setText("Invalid");
            lblGrade.setForeground(Color.RED);
        }
    }
    
    private String getGrade(double marks) {
        double percentage = marks;
        
        if (percentage >= 90) return "A+ (Excellent)";
        else if (percentage >= 80) return "A (Very Good)";
        else if (percentage >= 70) return "B+ (Good)";
        else if (percentage >= 60) return "B (Above Average)";
        else if (percentage >= 50) return "C (Average)";
        else if (percentage >= 40) return "D (Below Average)";
        else return "F (Fail)";
    }
    
    private void saveMarks() {
        // Validate student selection
        if (cmbStudents.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a student!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            cmbStudents.requestFocus();
            return;
        }
        
        // Validate subject selection
        if (cmbSubjects.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a subject!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            cmbSubjects.requestFocus();
            return;
        }
        
        // Validate marks
        String marksText = txtMarks.getText().trim();
        if (marksText.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter marks!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            txtMarks.requestFocus();
            return;
        }
        
        try {
            double marks = Double.parseDouble(marksText);
            if (marks < 0 || marks > 100) {
                JOptionPane.showMessageDialog(this, 
                    "Marks must be between 0 and 100!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                txtMarks.selectAll();
                txtMarks.requestFocus();
                return;
            }
            
            // Get selected student roll number
            String selectedStudent = cmbStudents.getSelectedItem().toString();
            String rollNo = selectedStudent.split(" - ")[0];
            
            // Get selected subject
            String subject = cmbSubjects.getSelectedItem().toString();
            
            // Save marks
            if (DatabaseManager.saveMarks(rollNo, subject, marks)) {
                JOptionPane.showMessageDialog(this, 
                    "Marks saved successfully!\n\n" +
                    "Student: " + txtName.getText() + "\n" +
                    "Subject: " + subject + "\n" +
                    "Marks: " + marks + "\n" +
                    "Grade: " + lblGrade.getText(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Clear form for next entry
                clearMarksEntry();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to save marks! Please try again.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid marks (numbers only)!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            txtMarks.selectAll();
            txtMarks.requestFocus();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        cmbStudents.setSelectedIndex(0);
        clearStudentDetails();
        cmbSubjects.removeAllItems();
        clearMarksEntry();
        cmbStudents.requestFocus();
    }
    
    private void clearStudentDetails() {
        txtRollNo.setText("");
        txtName.setText("");
        txtClass.setText("");
        txtSection.setText("");
    }
    
    private void clearMarksEntry() {
        txtMarks.setText("");
        lblGrade.setText("-");
        lblGrade.setForeground(Color.BLUE);
        if (cmbSubjects.getItemCount() > 0) {
            cmbSubjects.setSelectedIndex(0);
        }
    }
}