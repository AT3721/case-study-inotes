package org.example.service;

import org.example.dao.NoteDAO;
import org.example.dao.NoteTypeDAO;
import org.example.exception.ServiceException;
import org.example.model.Note;
import org.example.model.NoteType;

import java.util.List;

public class NoteService {
    private final NoteDAO noteDAO;
    private final NoteTypeDAO noteTypeDAO;

    public NoteService() {
        this.noteDAO = new NoteDAO();
        this.noteTypeDAO = new NoteTypeDAO();
    }

    public List<Note> searchNotes(String title, int typeId, int userId) {
        return noteDAO.searchNotes(title, typeId, userId);
    }

    public Note getNoteById(int id, int userId) {
        return noteDAO.getNoteById(id, userId);
    }

    public void addNote(Note note, int userId) {
        try {
            noteDAO.addNote(note, userId);
        } catch (Exception e) {
            throw new ServiceException("Failed to save note: " + e.getMessage(), e);
        }
    }

    public void updateNote(Note note, int userId) {
        noteDAO.updateNote(note, userId);
    }

    public void deleteNoteById(int id, int userId) {
        noteDAO.deleteNoteById(id, userId);
    }

    public List<NoteType> getAllNoteTypes(int userId) {
        return noteTypeDAO.getAllNoteTypes(userId);
    }
}