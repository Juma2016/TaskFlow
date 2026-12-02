package com.taskflow;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.taskflow.db.DatabaseManager;

class DatabaseManagerTest {

    @Test
    void testDatabaseInitialization(@TempDir Path tempDir) throws Exception {
        // Use an in-memory database for testing; no temporary files are created.
        String testDbUrl = "jdbc:sqlite:" + tempDir.resolve("test_taskflow.db").toString();
        DatabaseManager dbManager = new DatabaseManager(testDbUrl);
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Verify that the tasks table exists
            ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='tasks';");
            assertTrue(rs.next(), "tasks table should have been created successfully");

            // Verify that the task_status_history table exists
            rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='task_status_history';");
            assertTrue(rs.next(), "task_status_history table should have been created successfully");
        }
    }
}