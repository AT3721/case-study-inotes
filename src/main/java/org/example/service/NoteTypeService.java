package org.example.service;

import org.example.dao.NoteTypeDAO;
import org.example.model.NoteType;

import java.util.List;

public class NoteTypeService {
    private final NoteTypeDAO noteTypeDAO;

    public NoteTypeService() {
        this.noteTypeDAO = new NoteTypeDAO();
    }

    public List<NoteType> getAllNoteTypes(int userId) {
        return noteTypeDAO.getAllNoteTypes(userId);
    }

    public NoteType getNoteTypeById(int id, int userId) {
        return noteTypeDAO.getNoteTypeById(id, userId);
    }

    public void addNoteType(NoteType type, int userId) {
        noteTypeDAO.addNoteType(type, userId);
    }

    public void updateNoteType(NoteType type, int userId) {
        noteTypeDAO.updateNoteType(type, userId);
    }

    public boolean deleteNoteTypeById(int id, int userId) {
        return noteTypeDAO.deleteNoteTypeById(id, userId);
    }
}