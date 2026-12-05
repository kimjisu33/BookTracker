package com.booktracker.controller;

import com.booktracker.dao.BookshelfDAO;
import com.booktracker.dao.ReadingMemoDAO;
import com.booktracker.model.BookDTO;
import com.booktracker.model.BookshelfDTO;
import com.booktracker.model.ReadingMemoDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/bookshelf/*")
public class BookshelfServlet extends HttpServlet {

    private final BookshelfDAO bookshelfDAO = new BookshelfDAO();
    private final ReadingMemoDAO memoDAO = new ReadingMemoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        if ("/detail".equals(pathInfo)) {
            int shelfId = Integer.parseInt(request.getParameter("id"));
            BookshelfDTO book = bookshelfDAO.getBookshelfById(shelfId);
            if (book == null) {
                response.sendRedirect(request.getContextPath() + "/dashboard");
                return;
            }
            List<ReadingMemoDTO> memos = memoDAO.getMemosByShelfId(shelfId);
            request.setAttribute("book", book);
            request.setAttribute("memos", memos);
            request.getRequestDispatcher("/WEB-INF/views/bookDetail.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String pathInfo = request.getPathInfo();

        if ("/add".equals(pathInfo)) {
            BookDTO book = new BookDTO();
            book.setIsbn(request.getParameter("isbn"));
            book.setTitle(request.getParameter("title"));
            book.setAuthors(request.getParameter("authors"));
            book.setPublisher(request.getParameter("publisher"));
            book.setPrice(parseIntSafe(request.getParameter("price"), 0));
            book.setSalePrice(parseIntSafe(request.getParameter("salePrice"), 0));
            book.setThumbnail(request.getParameter("thumbnail"));
            book.setContents(request.getParameter("contents"));

            String status = request.getParameter("status");
            int totalPages = parseIntSafe(request.getParameter("totalPages"), 300);
            String targetDate = request.getParameter("targetDate");

            bookshelfDAO.insertBookshelf(book, status, totalPages, targetDate);
            response.sendRedirect(request.getContextPath() + "/dashboard");

        } else if ("/update".equals(pathInfo)) {
            int shelfId = Integer.parseInt(request.getParameter("shelfId"));
            String status = request.getParameter("status");
            int totalPages = parseIntSafe(request.getParameter("totalPages"), 300);
            int currentPage = parseIntSafe(request.getParameter("currentPage"), 0);
            String targetDate = request.getParameter("targetDate");
            int rating = parseIntSafe(request.getParameter("rating"), 0);
            String review = request.getParameter("review");

            bookshelfDAO.updateBookshelf(shelfId, status, totalPages, currentPage, targetDate, rating, review);
            response.sendRedirect(request.getContextPath() + "/bookshelf/detail?id=" + shelfId + "&updated=true");

        } else if ("/delete".equals(pathInfo)) {
            int shelfId = Integer.parseInt(request.getParameter("shelfId"));
            bookshelfDAO.deleteBookshelf(shelfId);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    private int parseIntSafe(String val, int defaultVal) {
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
