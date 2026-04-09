package com.salary.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — singleton JDBC connection manager.
 * Reads credentials from DBConfig and returns a live Connection object.
 */
public class DBConnection {

    // ── Configuration ─────────────────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "employee_salary_db";
    private static final String USER     = "root";
    private static final String PASSWORD = ""; 
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";
    private static final String URL      =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static Connection connection = null;
    private DBConnection() {}

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(DRIVER);
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connected to MySQL: " + DATABASE);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] MySQL JDBC Driver not found. Add mysql-connector-java to classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean testConnection() {
        return getConnection() != null;
    }
}
