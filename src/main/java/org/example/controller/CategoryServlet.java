package org.example.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.NoteType;
import org.example.service.NoteTypeService;
import org.example.util.AuthUtil;

import java.io.IOException;

@WebServlet(name = "CategoryServlet", urlPatterns = {"/admin/categories"})
public class CategoryServlet extends HttpServlet {
    private NoteTypeService noteTypeService;

    @Override
    public void init() throws ServletException {
        this.noteTypeService = new NoteTypeService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthUtil.getUserId(req);

        String action = req.getParameter("action");
        if (action == null) action = "list";

        if ("edit".equals(action)) {
            int id = parseIntParam(req.getParameter("id"));
            NoteType category = noteTypeService.getNoteTypeById(id, userId);
            if (category == null) {
                resp.sendRedirect("categories");
                return;
            }
            req.setAttribute("category", category);
        } else if ("delete".equals(action)) {
            int id = parseIntParam(req.getParameter("id"));
            boolean deleted = noteTypeService.deleteNoteTypeById(id, userId);

            if (!deleted) req.getSession().setAttribute("errorMsg", "Category's in use or not found!");
            resp.sendRedirect("categories");
            return;
        }
        req.setAttribute("categories", noteTypeService.getAllNoteTypes(userId));
        req.getRequestDispatcher("/WEB-INF/views/admin/categories/category-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthUtil.getUserId(req);

        req.setCharacterEncoding("UTF-8");
        String idStr = req.getParameter("id");
        String name = req.getParameter("name");
        String description = req.getParameter("description");

        if (idStr == null || idStr.isEmpty()) {
            noteTypeService.addNoteType(new NoteType(0, name, description), userId);
        } else {
            int id = parseIntParam(idStr);
            noteTypeService.updateNoteType(new NoteType(id, name, description), userId);
        }
        resp.sendRedirect("categories");
    }

    private int parseIntParam(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}