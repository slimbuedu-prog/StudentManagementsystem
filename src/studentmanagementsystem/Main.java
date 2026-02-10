
package studentmanagementsystem;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Error setting look and feel: " + e.getMessage());
        }
        
        // Show welcome message
        SwingUtilities.invokeLater(() -> {
            int option = JOptionPane.showConfirmDialog(null,
                "Welcome to School Report Card System\n\n" +
                "Please make sure:\n" +
                "1. MySQL is running\n" +
                "2. Database is set up\n" +
                "3. MySQL Connector is in classpath\n\n" +
                "Continue to start the application?",
                "School Report Card System",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);
            
            if (option == JOptionPane.YES_OPTION) {
                // Initialize database connection
                if (testDatabaseConnection()) {
                    // Start with login screen
                    new LoginFrame().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Cannot connect to database!\n\n" +
                        "Troubleshooting steps:\n" +
                        "1. Start MySQL service\n" +
                        "2. Check database credentials in DatabaseManager.java\n" +
                        "3. Run database_setup.sql in MySQL\n" +
                        "4. Make sure port 3306 is accessible\n\n" +
                        "Application will now exit.",
                        "Database Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            } else {
                System.exit(0);
            }
        });
    }
    
    private static boolean testDatabaseConnection() {
        try {
            // Try to get connection
            if (DatabaseManager.getConnection() != null) {
                System.out.println("Database connection successful!");
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
}
