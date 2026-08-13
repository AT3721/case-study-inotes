package org.example.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exception.ServiceException;
import org.example.model.Note;
import org.example.util.AuthUtil;
import org.example.service.NoteService;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet(name = "NoteServlet", urlPatterns = {"/admin/notes"})
public class NoteServlet extends HttpServlet {
    private NoteService noteService;

    @Override
    public void init() throws ServletException {
        this.noteService = new NoteService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthUtil.getUserId(req);

        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "create":
                req.setAttribute("categories", noteService.getAllNoteTypes(userId));
                req.setAttribute("dueTimeValue", "");
                req.getRequestDispatcher("/WEB-INF/views/admin/notes/note-form.jsp").forward(req, resp);
                break;

            case "view":
                int idView = parseIntParam(req.getParameter("id"));
                Note noteView = noteService.getNoteById(idView, userId);

                if (noteView == null) {
                    resp.sendRedirect("notes");
                    return;
                }

                String dueTimeDisplay = "";
                if (noteView.getDueTime() != null) {
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                    dueTimeDisplay = noteView.getDueTime().toLocalDateTime().format(fmt);
                }

                req.setAttribute("note", noteView);
                req.setAttribute("dueTimeDisplay", dueTimeDisplay);
                req.getRequestDispatcher("/WEB-INF/views/admin/notes/note-view.jsp").forward(req, resp);
                break;

            case "edit":
                int idEdit = parseIntParam(req.getParameter("id"));
                Note noteEdit = noteService.getNoteById(idEdit, userId);

                if (noteEdit == null) {
                    resp.sendRedirect("notes");
                    return;
                }

                String dueTimeValue = "";
                if (noteEdit.getDueTime() != null) {
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                    dueTimeValue = noteEdit.getDueTime().toLocalDateTime().format(fmt);
                }

                req.setAttribute("note", noteEdit);
                req.setAttribute("categories", noteService.getAllNoteTypes(userId));
                req.setAttribute("dueTimeValue", dueTimeValue);
                req.getRequestDispatcher("/WEB-INF/views/admin/notes/note-form.jsp").forward(req, resp);
                break;

            case "delete":
                int idDel = parseIntParam(req.getParameter("id"));
                noteService.deleteNoteById(idDel, userId);
                resp.sendRedirect("notes");
                break;

            default:
                String title = req.getParameter("title");
                String typeStr = req.getParameter("typeId");
                int typeId = (typeStr != null && !typeStr.isEmpty()) ? parseIntParam(typeStr) : 0;

                req.setAttribute("notes", noteService.searchNotes(title, typeId, userId));
                req.setAttribute("categories", noteService.getAllNoteTypes(userId));
                req.setAttribute("selectedType", typeId);
                req.setAttribute("searchTitle", title);
                req.getRequestDispatcher("/WEB-INF/views/admin/notes/note-list.jsp").forward(req, resp);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthUtil.getUserId(req);

        req.setCharacterEncoding("UTF-8");
        String idStr = req.getParameter("id");
        String title = req.getParameter("title");
        String content = req.getParameter("content");
        int typeId = parseIntParam(req.getParameter("typeId"));
        String dueTimeStr = req.getParameter("dueTime");

        Timestamp dueTime = null;
        try {
            if (dueTimeStr != null && !dueTimeStr.isEmpty()) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                LocalDateTime ldt = LocalDateTime.parse(dueTimeStr, fmt);
                dueTime = Timestamp.valueOf(ldt);
            }
        } catch (Exception ignored) {
        }

        if (typeId <= 0) {
            resp.sendRedirect("notes");
            return;
        }

        try {
            if (idStr == null || idStr.isEmpty()) {
                noteService.addNote(new Note(0, typeId, title, content, dueTime), userId);
            } else {
                int id = parseIntParam(idStr);
                noteService.updateNote(new Note(id, typeId, title, content, dueTime), userId);
            }
        } catch (ServiceException e) {
            req.setAttribute("errorMsg", e.getMessage());
            req.setAttribute("categories", noteService.getAllNoteTypes(userId));
            req.setAttribute("dueTimeValue", dueTimeStr == null ? "" : dueTimeStr);
            // Giữ lại dữ liệu người dùng vừa nhập để form hiển thị lại
            int id = (idStr == null || idStr.isEmpty()) ? 0 : parseIntParam(idStr);
            req.setAttribute("note", new Note(id, typeId, title, content, dueTime));
            req.getRequestDispatcher("/WEB-INF/views/admin/notes/note-form.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect("notes");
    }

    private int parseIntParam(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}