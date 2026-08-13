package org.example.dao;

import org.example.exception.ServiceException;
import org.example.model.NoteType;
import org.example.util.DBconnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NoteTypeDAO {
    // Get categories for a specific user
    public List<NoteType> getAllNoteTypes(int userId) {
        List<NoteType> list = new ArrayList<>();
        String sql = "SELECT * FROM note_type WHERE user_id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new NoteType(rs.getInt("id"), rs.getString("name"), rs.getString("description")));
                }
            }
        } catch (SQLException e) {
            throw new ServiceException("Cannot load categories", e);
        }
        return list;
    }

    public void addNoteType(NoteType type, int userId) {
        String sql = "INSERT INTO note_type (name, description, user_id) VALUES (?, ?, ?)";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type.getName());
            ps.setString(2, type.getDescription());
            ps.setInt(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServiceException("Cannot add category", e);
        }
    }

    public void updateNoteType(NoteType type, int userId) {
        String sql = "UPDATE note_type SET name = ?, description = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type.getName());
            ps.setString(2, type.getDescription());
            ps.setInt(3, type.getId());
            ps.setInt(4, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServiceException("Cannot update category", e);
        }
    }

    public NoteType getNoteTypeById(int id, int userId) {
        String sql = "SELECT * FROM note_type WHERE id = ? AND user_id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new NoteType(rs.getInt("id"), rs.getString("name"), rs.getString("description"));
                }
            }
        } catch (SQLException e) {
            throw new ServiceException("Cannot load category", e);
        }
        return null;
    }

    public boolean deleteNoteTypeById(int id, int userId) {
        String sql = "DELETE FROM note_type WHERE id = ? AND user_id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            // Category is in use by notes -> cannot delete per FK constraint
            return false;
        } catch (SQLException e) {
            throw new ServiceException("Cannot delete category", e);
        }
    }
}