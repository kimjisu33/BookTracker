package com.booktracker.controller;

import com.booktracker.dao.ReadingMemoDAO;
import com.booktracker.model.ReadingMemoDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/memo/*")
public class ReadingMemoServlet extends HttpServlet {

    private final ReadingMemoDAO memoDAO = new ReadingMemoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String pathInfo = request.getPathInfo();
        int shelfId = Integer.parseInt(request.getParameter("shelfId"));

        if ("/add".equals(pathInfo)) {
            ReadingMemoDTO memo = new ReadingMemoDTO();
            memo.setShelfId(shelfId);
            try {
                memo.setPageNum(Integer.parseInt(request.getParameter("pageNum")));
            } catch (Exception e) {
                memo.setPageNum(0);
            }
            memo.setQuoteText(request.getParameter("quoteText"));
            memo.setThoughtText(request.getParameter("thoughtText"));

            memoDAO.insertMemo(memo);
        } else if ("/delete".equals(pathInfo)) {
            int memoId = Integer.parseInt(request.getParameter("memoId"));
            memoDAO.deleteMemo(memoId);
        }

        response.sendRedirect(request.getContextPath() + "/bookshelf/detail?id=" + shelfId);
    }
}
