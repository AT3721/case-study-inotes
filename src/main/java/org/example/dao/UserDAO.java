package org.example.dao;

import org.example.exception.ServiceException;
import org.example.model.User;
import org.example.util.DBconnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM user WHERE username = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String stored = rs.getString("password");
                    User user = new User(rs.getInt("id"), rs.getString("username"), stored);
                    // BCrypt hash format: starts with "$2a$", "$2b$" or "$2y$"
                    if (stored != null && stored.startsWith("$2")) {
                        if (BCrypt.checkpw(password, stored)) {
                            return user;
                        }
                    } else {
                        // Fallback for legacy plain-text passwords: auto-upgrade to BCrypt
                        if (stored != null && stored.equals(password)) {
                            upgradePasswordToBcrypt(user.getId(), password);
                            return user;
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new ServiceException("Cannot authenticate user", e);
        }
        return null;
    }

    public User getByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
                }
            }
        } catch (Exception e) {
            throw new ServiceException("Cannot load user", e);
        }
        return null;
    }

    public boolean createUser(User user) {
        if (getByUsername(user.getUsername()) != null) {
            return false;
        }
        String sql = "INSERT INTO user (username, password) VALUES (?, ?)";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        user.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (Exception e) {
            throw new ServiceException("Cannot create user", e);
        }
        return false;
    }

    private void upgradePasswordToBcrypt(int userId, String plainPassword) {
        String sql = "UPDATE user SET password = ? WHERE id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, BCrypt.hashpw(plainPassword, BCrypt.gensalt()));
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new ServiceException("Cannot upgrade password", e);
        }
    }
}