package com.booktracker.controller;

import com.booktracker.model.BookDTO;
import com.booktracker.service.KakaoBookApiService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/search")
public class BookSearchServlet extends HttpServlet {

    private final KakaoBookApiService apiService = new KakaoBookApiService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String query = request.getParameter("query");
        String target = request.getParameter("target");

        if (query != null && !query.trim().isEmpty()) {
            try {
                List<BookDTO> books = apiService.searchBooks(query, target);
                request.setAttribute("books", books);
            } catch (Exception e) {
                request.setAttribute("errorMessage", e.getMessage());
            }
        }

        request.setAttribute("query", query != null ? query : "");
        request.setAttribute("target", target != null ? target : "all");
        request.getRequestDispatcher("/WEB-INF/views/bookSearch.jsp").forward(request, response);
    }
}
