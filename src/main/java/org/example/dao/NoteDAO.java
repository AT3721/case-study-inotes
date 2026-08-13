package org.example.dao;

import org.example.exception.ServiceException;
import org.example.model.Note;
import org.example.util.DBconnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NoteDAO {
    // Add note belonging to a specific user
    public void addNote(Note note, int userId) throws SQLException {
        String sql = "INSERT INTO note (title, content, type_id, due_time, user_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, note.getTitle());
            ps.setString(2, note.getContent());
            ps.setInt(3, note.getTypeId());
            if (note.getDueTime() != null) {
                ps.setTimestamp(4, note.getDueTime());
            } else {
                ps.setTimestamp(4, null);
            }
            ps.setInt(5, userId);
            ps.executeUpdate();
        }
    }

    // Delete note only if it belongs to the user
    public void deleteNoteById(int id, int userId) {
        String sql = "DELETE FROM note WHERE id = ? AND user_id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServiceException("Cannot delete note", e);
        }
    }

    // Update note only if it belongs to the user
    public void updateNote(Note note, int userId) {
        String sql = "UPDATE note SET title = ?, content = ?, type_id = ?, due_time = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, note.getTitle());
            ps.setString(2, note.getContent());
            ps.setInt(3, note.getTypeId());
            if (note.getDueTime() != null) {
                ps.setTimestamp(4, note.getDueTime());
            } else {
                ps.setTimestamp(4, null);
            }
            ps.setInt(5, note.getId());
            ps.setInt(6, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServiceException("Cannot update note", e);
        }
    }

    // Search notes for a specific user
    public List<Note> searchNotes(String title, int typeId, int userId) {
        List<Note> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT n.*, t.name AS type_name FROM note n LEFT JOIN note_type t ON n.type_id = t.id WHERE n.user_id = ?");

        if (title != null && !title.trim().isEmpty()) {
            sql.append(" AND n.title LIKE ?");
        }
        if (typeId > 0) {
            sql.append(" AND n.type_id = ?");
        }

        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            ps.setInt(paramIndex++, userId);
            if (title != null && !title.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + title.trim() + "%");
            }
            if (typeId > 0) {
                ps.setInt(paramIndex, typeId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Note(rs.getInt("id"), rs.getInt("type_id"), rs.getString("type_name"), rs.getString("title"), rs.getString("content"), rs.getTimestamp("due_time")));
                }
            }
        } catch (SQLException e) {
            throw new ServiceException("Cannot search notes", e);
        }
        return list;
    }

    // Get a note by id only if it belongs to the user
    public Note getNoteById(int id, int userId) {
        String sql = "SELECT n.*, t.name AS type_name FROM note n LEFT JOIN note_type t ON n.type_id = t.id WHERE n.id = ? AND n.user_id = ?";
        try (Connection conn = DBconnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Note(rs.getInt("id"), rs.getInt("type_id"), rs.getString("type_name"), rs.getString("title"), rs.getString("content"), rs.getTimestamp("due_time"));
                }
            }
        } catch (SQLException e) {
            throw new ServiceException("Cannot load note", e);
        }
        return null;
    }
}