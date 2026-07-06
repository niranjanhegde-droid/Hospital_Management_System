package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles the SQLite database connection and one-time schema creation.
 * Uses a single shared connection for the lifetime of the application.
 */
public class DBConnection {

    private static final String DB_URL = "jdbc:sqlite:hospital.db";
    private static Connection connection;

    private DBConnection() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
                initializeSchema(connection);
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found on classpath. "
                    + "Add sqlite-jdbc-*.jar to the lib folder and classpath.", e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database: " + e.getMessage(), e);
        }
        return connection;
    }

    /**
     * Creates required tables if they do not already exist.
     * Called automatically the first time a connection is obtained.
     */
    private static void initializeSchema(Connection conn) throws SQLException {
        String patientTable = "CREATE TABLE IF NOT EXISTS patients ("
                + "patient_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "age INTEGER NOT NULL,"
                + "gender TEXT NOT NULL,"
                + "phone TEXT NOT NULL,"
                + "address TEXT,"
                + "password TEXT NOT NULL DEFAULT ''"
                + ")";

        String doctorTable = "CREATE TABLE IF NOT EXISTS doctors ("
                + "doctor_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "specialization TEXT NOT NULL,"
                + "phone TEXT NOT NULL,"
                + "available_from TEXT NOT NULL," // HH:MM
                + "available_to TEXT NOT NULL,"   // HH:MM
                + "password TEXT NOT NULL DEFAULT ''"
                + ")";

        String appointmentTable = "CREATE TABLE IF NOT EXISTS appointments ("
                + "appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "patient_id INTEGER NOT NULL,"
                + "doctor_id INTEGER NOT NULL,"
                + "appointment_date TEXT NOT NULL," // YYYY-MM-DD
                + "appointment_time TEXT NOT NULL," // HH:MM
                + "status TEXT NOT NULL DEFAULT 'SCHEDULED',"
                + "FOREIGN KEY(patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,"
                + "FOREIGN KEY(doctor_id) REFERENCES doctors(doctor_id) ON DELETE CASCADE"
                + ")";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(patientTable);
            stmt.execute(doctorTable);
            stmt.execute(appointmentTable);
        }

        // Migration: if this is an EXISTING database created before the
        // password feature was added, the CREATE TABLE IF NOT EXISTS calls
        // above are no-ops, so add the missing column manually.
        addColumnIfMissing(conn, "patients", "password", "TEXT NOT NULL DEFAULT ''");
        addColumnIfMissing(conn, "doctors", "password", "TEXT NOT NULL DEFAULT ''");
    }

    private static void addColumnIfMissing(Connection conn, String table, String column, String definition)
            throws SQLException {
        boolean exists = false;
        try (Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                if (column.equalsIgnoreCase(rs.getString("name"))) {
                    exists = true;
                    break;
                }
            }
        }
        if (!exists) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
