package com.taskflow.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;
import java.util.stream.Collectors;

public class DatabaseManager {

    private static final String DEFAULT_DB_URL = "jdbc:sqlite:taskflow.db";
    private final String dbUrl;

    public DatabaseManager() {
        this(DEFAULT_DB_URL);
    }

    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
        initDatabase();
    }

    /**
     * Obtain a database connection and enforce foreign key support.
     */
    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA journal_mode = WAL;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        }
        return conn;
    }

    /**
     * Read schema.sql and execute initialization.
     */
    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {

            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("schema.sql");
            if (inputStream == null) {
                throw new IllegalStateException("schema.sql not found in resources directory!");
            }

            String sql = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));

            // Split by semicolons and execute each DDL statement.
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }

            ensureDefaultAdmin(conn);

            System.out.println("SQLite database and indexes initialized successfully (" + dbUrl + ")");
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize SQLite database: " + e.getMessage(), e);
        }
    }

    private void ensureDefaultAdmin(Connection conn) throws SQLException {
        try (PreparedStatement insertAdmin = conn.prepareStatement(
                "INSERT OR IGNORE INTO users (id, username, password, role, created_at) VALUES (?, ?, ?, ?, ?)")) {
            insertAdmin.setString(1, UUID.randomUUID().toString());
            insertAdmin.setString(2, "admin");
            insertAdmin.setString(3, hashPassword("taskflow"));
            insertAdmin.setString(4, "ADMIN");
            insertAdmin.setString(5, LocalDateTime.now().toString());
            insertAdmin.executeUpdate();
        }
    }

    static String hashPassword(String password) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
