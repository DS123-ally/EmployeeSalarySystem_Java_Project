package com.salary;

import com.salary.auth.LoginFrame;
import com.salary.db.DBConnection;
import com.salary.utils.UITheme;

import javax.swing.*;

/**
 * Main — application entry point.
 *
 * Run this class to launch the Employee Salary Management System.
 *
 * Prerequisites:
 *  1. MySQL running on localhost:3306
 *  2. Database created: run database/schema.sql
 *  3. mysql-connector-java-8.x.x.jar in classpath (or /lib folder)
 *  4. Update DBConnection.java credentials if needed (default: root / "")
 */
public class Main {

    public static void main(String[] args) {
        // Apply theme
        UITheme.applyLookAndFeel();

        // Test DB connectivity before launching
        SwingUtilities.invokeLater(() -> {
            JDialog splash = showSplash();

            // Run DB check in background
            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override protected Boolean doInBackground() {
                    return DBConnection.testConnection();
                }
                @Override protected void done() {
                    splash.dispose();
                    try {
                        boolean connected = get();
                        if (!connected) {
                            JOptionPane.showMessageDialog(null,
                                "❌  Cannot connect to MySQL database.\n\n" +
                                "Please check:\n" +
                                "  • MySQL server is running\n" +
                                "  • Database 'employee_salary_db' exists\n" +
                                "  • Credentials in DBConnection.java are correct\n" +
                                "  • mysql-connector-java JAR is in the classpath",
                                "Database Connection Failed",
                                JOptionPane.ERROR_MESSAGE);
                            System.exit(1);
                        } else {
                            new LoginFrame();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        System.exit(1);
                    }
                }
            };
            worker.execute();
        });
    }

    /** Simple splash screen shown during DB connection test */
    private static JDialog showSplash() {
        JDialog d = new JDialog();
        d.setUndecorated(true);
        d.setSize(340, 160);
        d.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new java.awt.BorderLayout());
        panel.setBackground(UITheme.PRIMARY_DARK);
        panel.setBorder(BorderFactory.createLineBorder(UITheme.PRIMARY, 2));

        JLabel ico = new JLabel("💼", SwingConstants.CENTER);
        ico.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 40));
        ico.setBorder(BorderFactory.createEmptyBorder(16, 0, 8, 0));

        JLabel lbl = new JLabel("Salary Manager Pro", SwingConstants.CENTER);
        lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        lbl.setForeground(java.awt.Color.WHITE);

        JLabel sub = new JLabel("Connecting to database...", SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new java.awt.Color(148, 163, 184));
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 16, 0));

        panel.add(ico, java.awt.BorderLayout.NORTH);
        panel.add(lbl, java.awt.BorderLayout.CENTER);
        panel.add(sub, java.awt.BorderLayout.SOUTH);

        d.setContentPane(panel);
        d.setVisible(true);
        return d;
    }
}
