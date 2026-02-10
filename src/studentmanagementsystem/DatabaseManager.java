
package studentmanagementsystem;

import java.sql.*;
import javax.swing.JOptionPane;

public class DatabaseManager {
    private static Connection conn = null;
    
    public static Connection getConnection() {
        if (conn == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/school_report_system",
                    "root",  // Change to your MySQL username
                    ""       // Change to your MySQL password
                );
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, 
                    "Database Connection Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return conn;
    }
    
    // Teacher Registration
    public static boolean registerTeacher(String username, String password, 
                                         String fullName, String email, String phone) {
        try {
            Connection con = getConnection();
            
            // Check if username already exists
            String checkQuery = "SELECT * FROM teachers WHERE username = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                return false; // Username already exists
            }
            
            // Insert new teacher
            String insertQuery = "INSERT INTO teachers (username, password, full_name, email, phone) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(insertQuery);
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, fullName);
            pst.setString(4, email);
            pst.setString(5, phone);
            
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Teacher Login Validation
    public static boolean validateTeacher(String username, String password) {
        try {
            Connection con = getConnection();
            String query = "SELECT * FROM teachers WHERE username = ? AND password = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Check if username exists
    public static boolean usernameExists(String username) {
        try {
            Connection con = getConnection();
            String query = "SELECT * FROM teachers WHERE username = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all teachers (for admin)
    public static ResultSet getAllTeachers() {
        try {
            Connection con = getConnection();
            Statement stmt = con.createStatement();
            return stmt.executeQuery("SELECT teacher_id, username, full_name, email, phone, created_at FROM teachers ORDER BY created_at DESC");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Delete teacher (for admin)
    public static boolean deleteTeacher(int teacherId) {
        try {
            Connection con = getConnection();
            String query = "DELETE FROM teachers WHERE teacher_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, teacherId);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get teacher by username
    public static ResultSet getTeacherByUsername(String username) {
        try {
            Connection con = getConnection();
            String query = "SELECT * FROM teachers WHERE username = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            return pst.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Get students
    public static ResultSet getStudents() {
        try {
            Connection con = getConnection();
            Statement stmt = con.createStatement();
            return stmt.executeQuery("SELECT * FROM students ORDER BY class, roll_no");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Get subjects by class
    public static ResultSet getSubjects(String className) {
        try {
            Connection con = getConnection();
            String query = "SELECT * FROM subjects WHERE class = ? AND is_active = TRUE";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, className);
            return pst.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Save marks
    public static boolean saveMarks(String rollNo, String subject, double marks) {
        try {
            Connection con = getConnection();
            
            // Get student_id
            String studentQuery = "SELECT student_id FROM students WHERE roll_no = ?";
            PreparedStatement pst1 = con.prepareStatement(studentQuery);
            pst1.setString(1, rollNo);
            ResultSet rs1 = pst1.executeQuery();
            
            if (!rs1.next()) return false;
            int studentId = rs1.getInt("student_id");
            
            // Get subject_id
            String subjectQuery = "SELECT subject_id FROM subjects WHERE subject_name = ?";
            PreparedStatement pst2 = con.prepareStatement(subjectQuery);
            pst2.setString(1, subject);
            ResultSet rs2 = pst2.executeQuery();
            
            if (!rs2.next()) return false;
            int subjectId = rs2.getInt("subject_id");
            
            // Check if marks already exist
            String checkQuery = "SELECT * FROM marks WHERE student_id = ? AND subject_id = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, studentId);
            checkStmt.setInt(2, subjectId);
            ResultSet checkRs = checkStmt.executeQuery();
            
            if (checkRs.next()) {
                // Update existing marks
                String updateQuery = "UPDATE marks SET marks_obtained = ? WHERE student_id = ? AND subject_id = ?";
                PreparedStatement updateStmt = con.prepareStatement(updateQuery);
                updateStmt.setDouble(1, marks);
                updateStmt.setInt(2, studentId);
                updateStmt.setInt(3, subjectId);
                return updateStmt.executeUpdate() > 0;
            } else {
                // Insert new marks
                String insertQuery = "INSERT INTO marks (student_id, subject_id, marks_obtained) VALUES (?, ?, ?)";
                PreparedStatement pst3 = con.prepareStatement(insertQuery);
                pst3.setInt(1, studentId);
                pst3.setInt(2, subjectId);
                pst3.setDouble(3, marks);
                return pst3.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get student report
    public static ResultSet getStudentReport(String rollNo) {
        try {
            Connection con = getConnection();
            String query = "SELECT * FROM student_report_view WHERE roll_no = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, rollNo);
            return pst.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Close connection
    public static void closeConnection() {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}