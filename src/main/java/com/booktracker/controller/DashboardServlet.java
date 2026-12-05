package com.booktracker.controller;

import com.booktracker.dao.BookshelfDAO;
import com.booktracker.model.BookshelfDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final BookshelfDAO bookshelfDAO = new BookshelfDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String status = request.getParameter("status");
        String keyword = request.getParameter("keyword");
        String sortBy = request.getParameter("sortBy");

        if (status == null || status.isEmpty()) status = "ALL";
        if (sortBy == null || sortBy.isEmpty()) sortBy = "recent";

        try {
            Map<String, Object> stats = bookshelfDAO.getDashboardStats();
            List<BookshelfDTO> readingBooks = bookshelfDAO.getBookshelfList("READING", null, "progress");
            List<BookshelfDTO> shelfList = bookshelfDAO.getBookshelfList(status, keyword, sortBy);

            request.setAttribute("stats", stats);
            request.setAttribute("readingBooks", readingBooks);
            request.setAttribute("shelfList", shelfList);
            request.setAttribute("currentStatus", status);
            request.setAttribute("currentKeyword", keyword != null ? keyword : "");
            request.setAttribute("currentSortBy", sortBy);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "DB 연결 또는 데이터 조회 오류: " + e.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
