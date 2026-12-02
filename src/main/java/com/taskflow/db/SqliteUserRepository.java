package com.taskflow.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.taskflow.model.User;

public class SqliteUserRepository implements UserRepository {

    private final DatabaseManager dbManager;

    public SqliteUserRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password, role, created_at FROM users WHERE username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Die Suche nach Benutzern anhand des Benutzernamens ist fehlgeschlagen.: " + e.getMessage(), e);
        }
    }

    @Override
    public User createUser(String username, String password, String role) {
        String id = UUID.randomUUID().toString();
        String effectiveRole = (role == null || role.isBlank()) ? "USER" : role;
        LocalDateTime now = LocalDateTime.now();
        String passwordHash = DatabaseManager.hashPassword(password);

        String sql = """
                INSERT INTO users (id, username, password, role, created_at)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.setString(2, username);
            stmt.setString(3, passwordHash);
            stmt.setString(4, effectiveRole);
            stmt.setString(5, now.toString());
            stmt.executeUpdate();
            return new User(id, username, passwordHash, effectiveRole, now);
        } catch (SQLException e) {
            throw new RuntimeException("Benutzererstellung fehlgeschlagen: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updatePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        String passwordHash = DatabaseManager.hashPassword(newPassword);
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, passwordHash);
            stmt.setString(2, username);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Benutzerpasswort konnte nicht geändert werden: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAllUsers() {
        String sql = "SELECT id, username, password, role, created_at FROM users ORDER BY created_at ASC";
        List<User> users = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("Benutzerlistenabfrage fehlgeschlagen: " + e.getMessage(), e);
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getString("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role"),
                LocalDateTime.parse(rs.getString("created_at"))
        );
    }
}