/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studentmanagementsystem;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class GenerateReportFrame extends JFrame {
    private JComboBox<String> cmbStudents;
    private JTextArea txtReport;
    private JButton btnPrint;
    
    public GenerateReportFrame() {
        setTitle("Generate Report Card");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Header
        JLabel lblHeader = new JLabel("GENERATE REPORT CARD", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 24));
        lblHeader.setForeground(new Color(0, 102, 204));
        
        // Control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        controlPanel.add(new JLabel("Select Student:"));
        cmbStudents = new JComboBox<>();
        loadStudents();
        cmbStudents.setPreferredSize(new Dimension(300, 30));
        controlPanel.add(cmbStudents);
        
        JButton btnGenerate = new JButton("Generate Report");
        btnGenerate.setBackground(new Color(0, 102, 204));
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFont(new Font("Arial", Font.BOLD, 14));
        btnGenerate.setPreferredSize(new Dimension(150, 35));
        
        btnPrint = new JButton("Print Report");
        btnPrint.setBackground(new Color(0, 153, 51));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFont(new Font("Arial", Font.BOLD, 14));
        btnPrint.setPreferredSize(new Dimension(150, 35));
        btnPrint.setEnabled(false);
        
        JButton btnClose = new JButton("Close");
        btnClose.setBackground(new Color(204, 0, 0));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Arial", Font.BOLD, 14));
        btnClose.setPreferredSize(new Dimension(100, 35));
        
        controlPanel.add(btnGenerate);
        controlPanel.add(btnPrint);
        controlPanel.add(btnClose);
        
        // Report display area - SIMPLIFIED
        txtReport = new JTextArea();
        txtReport.setFont(new Font("Courier New", Font.PLAIN, 14));
        txtReport.setEditable(false);
        txtReport.setLineWrap(true);
        txtReport.setWrapStyleWord(true);
        txtReport.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        JScrollPane scrollPane = new JScrollPane(txtReport);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Report Card Preview"));
        
        // Button actions
        btnGenerate.addActionListener(e -> generateReport());
        btnPrint.addActionListener(e -> printReport());
        btnClose.addActionListener(e -> dispose());
        
        // Add Enter key listener for generate button
        cmbStudents.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    generateReport();
                }
            }
        });
        
        // Add components
        mainPanel.add(lblHeader, BorderLayout.NORTH);
        mainPanel.add(controlPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(mainPanel);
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
    
    private void generateReport() {
        if (cmbStudents.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a student!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            cmbStudents.requestFocus();
            return;
        }
        
        try {
            // Get selected student roll number
            String selected = cmbStudents.getSelectedItem().toString();
            String rollNo = selected.split(" - ")[0];
            
            // Get student details
            Connection conn = DatabaseManager.getConnection();
            String studentQuery = "SELECT * FROM students WHERE roll_no = ?";
            PreparedStatement pstStudent = conn.prepareStatement(studentQuery);
            pstStudent.setString(1, rollNo);
            ResultSet rsStudent = pstStudent.executeQuery();
            
            if (!rsStudent.next()) {
                JOptionPane.showMessageDialog(this, 
                    "Student not found in database!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Get marks for this student
            ResultSet rsMarks = DatabaseManager.getStudentReport(rollNo);
            
            // Build report
            StringBuilder report = new StringBuilder();
            String line = "=".repeat(70) + "\n";
            
            // Header
            report.append("\n");
            report.append(" ".repeat(25)).append("SCHOOL REPORT CARD\n");
            report.append(" ".repeat(27)).append("ACADEMIC YEAR 2024-2025\n");
            report.append(line);
            
            // Student Information
            report.append("STUDENT INFORMATION:\n");
            report.append("-".repeat(70)).append("\n");
            report.append(String.format("Roll No.     : %s\n", rsStudent.getString("roll_no")));
            report.append(String.format("Name         : %s\n", rsStudent.getString("name")));
            report.append(String.format("Class        : %s\n", rsStudent.getString("class")));
            report.append(String.format("Section      : %s\n", 
                rsStudent.getString("section") != null ? rsStudent.getString("section") : "N/A"));
            
            if (rsStudent.getDate("dob") != null) {
                report.append(String.format("Date of Birth: %s\n", 
                    new SimpleDateFormat("dd-MMM-yyyy").format(rsStudent.getDate("dob"))));
            }
            
            report.append("\n");
            
            // Marks Header
            report.append("ACADEMIC PERFORMANCE:\n");
            report.append("-".repeat(70)).append("\n");
            report.append(String.format("%-25s %-12s %-12s %-10s %-10s\n", 
                "SUBJECT", "OBTAINED", "MAX MARKS", "PERCENT", "GRADE"));
            report.append("-".repeat(70)).append("\n");
            
            double totalObtained = 0;
            double totalMarks = 0;
            int subjectCount = 0;
            boolean hasMarks = false;
            
            // Marks Data
            if (rsMarks != null) {
                while (rsMarks.next()) {
                    hasMarks = true;
                    double obtained = rsMarks.getDouble("marks_obtained");
                    double total = rsMarks.getDouble("total_marks");
                    double percent = rsMarks.getDouble("percentage");
                    String grade = rsMarks.getString("grade");
                    String subject = rsMarks.getString("subject_name");
                    
                    report.append(String.format("%-25s %-12.2f %-12.2f %-10.2f %-10s\n", 
                        subject, obtained, total, percent, grade));
                    
                    totalObtained += obtained;
                    totalMarks += total;
                    subjectCount++;
                }
            }
            
            if (!hasMarks) {
                report.append("No marks recorded for this student.\n");
            }
            
            report.append("\n");
            
            // Summary Section
            report.append("SUMMARY:\n");
            report.append("-".repeat(70)).append("\n");
            
            if (hasMarks) {
                double overallPercent = (totalObtained / totalMarks) * 100;
                String overallGrade = getOverallGrade(overallPercent);
                String result = overallPercent >= 40 ? "PASS" : "FAIL";
                
                report.append(String.format("Total Subjects  : %d\n", subjectCount));
                report.append(String.format("Total Marks     : %.2f / %.2f\n", totalObtained, totalMarks));
                report.append(String.format("Overall Percent : %.2f%%\n", overallPercent));
                report.append(String.format("Overall Grade   : %s\n", overallGrade));
                report.append(String.format("Result          : %s\n", result));
                
                // Remarks based on performance
                report.append("\nREMARKS: ");
                if (overallPercent >= 80) {
                    report.append("OUTSTANDING PERFORMANCE! Keep up the excellent work.");
                } else if (overallPercent >= 60) {
                    report.append("GOOD PERFORMANCE. Continue to work hard.");
                } else if (overallPercent >= 40) {
                    report.append("SATISFACTORY. Needs improvement in some areas.");
                } else {
                    report.append("NEEDS SIGNIFICANT IMPROVEMENT. Please work harder.");
                }
            } else {
                report.append("No summary available - marks not entered.\n");
            }
            
            report.append("\n\n");
            
            // Signature Section
            report.append(" ".repeat(40)).append("Class Teacher\n");
            report.append(" ".repeat(42)).append("_______________\n\n");
            
            report.append(" ".repeat(40)).append("Principal\n");
            report.append(" ".repeat(42)).append("_______________\n\n");
            
            report.append(String.format("Date of Issue: %s\n", 
                new SimpleDateFormat("dd-MMM-yyyy").format(new Date())));
            
            report.append(line);
            report.append("NOTE: This is an official document. Any alteration is prohibited.\n");
            
            // Display report
            txtReport.setText(report.toString());
            btnPrint.setEnabled(hasMarks);
            
            // Auto-scroll to top
            txtReport.setCaretPosition(0);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error generating report: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private String getOverallGrade(double percentage) {
        if (percentage >= 90) return "A+ (Outstanding)";
        else if (percentage >= 80) return "A (Excellent)";
        else if (percentage >= 70) return "B+ (Very Good)";
        else if (percentage >= 60) return "B (Good)";
        else if (percentage >= 50) return "C (Average)";
        else if (percentage >= 40) return "D (Below Average)";
        else return "F (Fail)";
    }
    
    private void printReport() {
        String reportText = txtReport.getText();
        if (reportText.isEmpty() || reportText.contains("No marks recorded")) {
            JOptionPane.showMessageDialog(this, 
                "No report to print! Please generate a report first.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Student Report Card");
            
            // Set up page format
            PageFormat pf = job.defaultPage();
            Paper paper = pf.getPaper();
            
            // Set paper size (A4)
            double width = 8.27 * 72; // 8.27 inches in points
            double height = 11.69 * 72; // 11.69 inches in points
            paper.setSize(width, height);
            
            // Set margins (0.5 inch margins)
            double margin = 0.5 * 72;
            paper.setImageableArea(margin, margin, width - 2 * margin, height - 2 * margin);
            pf.setPaper(paper);
            
            job.setPrintable(new Printable() {
                public int print(Graphics g, PageFormat pf, int pageIndex) {
                    if (pageIndex > 0) {
                        return NO_SUCH_PAGE;
                    }
                    
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.translate(pf.getImageableX(), pf.getImageableY());
                    
                    // Set font for printing
                    Font printFont = new Font("Monospaced", Font.PLAIN, 10);
                    g2d.setFont(printFont);
                    FontMetrics fm = g2d.getFontMetrics();
                    
                    // Split text into lines
                    String[] lines = reportText.split("\n");
                    int y = fm.getHeight();
                    int maxWidth = (int) pf.getImageableWidth() - 20;
                    
                    // Print each line
                    for (String line : lines) {
                        // Handle long lines by splitting them
                        if (fm.stringWidth(line) > maxWidth) {
                            String[] words = line.split(" ");
                            StringBuilder currentLine = new StringBuilder();
                            
                            for (String word : words) {
                                String testLine = currentLine.toString() + word + " ";
                                if (fm.stringWidth(testLine) > maxWidth) {
                                    g2d.drawString(currentLine.toString(), 10, y);
                                    y += fm.getHeight();
                                    currentLine = new StringBuilder(word + " ");
                                } else {
                                    currentLine.append(word).append(" ");
                                }
                            }
                            
                            if (currentLine.length() > 0) {
                                g2d.drawString(currentLine.toString(), 10, y);
                                y += fm.getHeight();
                            }
                        } else {
                            g2d.drawString(line, 10, y);
                            y += fm.getHeight();
                        }
                        
                        // Check if we've reached the bottom of the page
                        if (y > pf.getImageableHeight() - fm.getHeight()) {
                            return PAGE_EXISTS; // Would need to handle multiple pages
                        }
                    }
                    
                    return PAGE_EXISTS;
                }
            }, pf);
            
            // Show print dialog
            if (job.printDialog()) {
                job.print();
                JOptionPane.showMessageDialog(this, 
                    "Report sent to printer successfully!\n\n" +
                    "You can now distribute the printed report cards to students.",
                    "Print Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, 
                "Printing error: " + e.getMessage() + 
                "\n\nMake sure:\n1. Printer is connected\n2. Printer has paper\n3. Printer is online",
                "Print Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}