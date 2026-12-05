package com.booktracker.dao;

import com.booktracker.model.BookDTO;
import com.booktracker.model.BookshelfDTO;
import com.booktracker.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookshelfDAO {

    public void upsertBookInfo(BookDTO book) {
        String sql = """
            INSERT INTO book_api_info (isbn, title, authors, publisher, price, sale_price, thumbnail, contents)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                title = VALUES(title),
                authors = VALUES(authors),
                publisher = VALUES(publisher),
                price = VALUES(price),
                sale_price = VALUES(sale_price),
                thumbnail = VALUES(thumbnail),
                contents = VALUES(contents)
            """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthors());
            pstmt.setString(4, book.getPublisher());
            pstmt.setInt(5, book.getPrice());
            pstmt.setInt(6, book.getSalePrice());
            pstmt.setString(7, book.getThumbnail());
            pstmt.setString(8, book.getContents());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("도서 마스터 캐싱 실패: " + e.getMessage(), e);
        }
    }

	public void insertBookshelf(BookDTO book, String status, int totalPages, String targetDate) {
        upsertBookInfo(book);

        int initialCurrentPage = "COMPLETED".equals(status) ? totalPages : 0;
        String sql = """
            INSERT INTO user_bookshelf (isbn, status, total_pages, current_page, target_date)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, status);
            pstmt.setInt(3, totalPages > 0 ? totalPages : 300);
            pstmt.setInt(4, initialCurrentPage);
            if (targetDate != null && !targetDate.trim().isEmpty()) {
                pstmt.setDate(5, Date.valueOf(targetDate));
            } else {
                pstmt.setNull(5, Types.DATE);
            }
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("내 서재 등록 실패: " + e.getMessage(), e);
        }
    }

    public List<BookshelfDTO> getBookshelfList(String statusFilter, String keyword, String sortBy) {
        List<BookshelfDTO> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT s.shelf_id, s.isbn, s.status, s.total_pages, s.current_page,
                   s.target_date, s.rating, s.review, s.created_at,
                   b.title, b.authors, b.publisher, b.price, b.sale_price, b.thumbnail, b.contents
            FROM user_bookshelf s
            JOIN book_api_info b ON s.isbn = b.isbn
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (statusFilter != null && !statusFilter.isEmpty() && !"ALL".equals(statusFilter)) {
            sql.append(" AND s.status = ? ");
            params.add(statusFilter);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (b.title LIKE ? OR b.authors LIKE ?) ");
            String likePattern = "%" + keyword.trim() + "%";
            params.add(likePattern);
            params.add(likePattern);
        }

        if ("rating".equals(sortBy)) {
            sql.append(" ORDER BY s.rating DESC, s.created_at DESC ");
        } else if ("progress".equals(sortBy)) {
            sql.append(" ORDER BY (s.current_page / NULLIF(s.total_pages, 0)) DESC, s.created_at DESC ");
        } else {
            sql.append(" ORDER BY s.created_at DESC ");
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("서재 목록 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    public BookshelfDTO getBookshelfById(int shelfId) {
        String sql = """
            SELECT s.shelf_id, s.isbn, s.status, s.total_pages, s.current_page,
                   s.target_date, s.rating, s.review, s.created_at,
                   b.title, b.authors, b.publisher, b.price, b.sale_price, b.thumbnail, b.contents
            FROM user_bookshelf s
            JOIN book_api_info b ON s.isbn = b.isbn
            WHERE s.shelf_id = ?
            """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, shelfId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("도서 상세 조회 실패: " + e.getMessage(), e);
        }
        return null;
    }

    public void updateBookshelf(int shelfId, String status, int totalPages, int currentPage,
                                String targetDate, int rating, String review) {
        if (totalPages > 0 && currentPage >= totalPages) {
            currentPage = totalPages;
            status = "COMPLETED";
        } else if ("COMPLETED".equals(status) && totalPages > 0) {
            currentPage = totalPages;
        }

        String sql = """
            UPDATE user_bookshelf
            SET status = ?, total_pages = ?, current_page = ?, target_date = ?, rating = ?, review = ?
            WHERE shelf_id = ?
            """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, totalPages);
            pstmt.setInt(3, currentPage);
            if (targetDate != null && !targetDate.trim().isEmpty()) {
                pstmt.setDate(4, Date.valueOf(targetDate));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            pstmt.setInt(5, rating);
            pstmt.setString(6, review);
            pstmt.setInt(7, shelfId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("서재 정보 수정 실패: " + e.getMessage(), e);
        }
    }

    public void deleteBookshelf(int shelfId) {
        String sql = "DELETE FROM user_bookshelf WHERE shelf_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, shelfId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("서재 도서 삭제 실패: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        String sql = """
            SELECT
                COUNT(*) AS total_books,
                COALESCE(SUM(CASE WHEN s.status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completed_books,
                COALESCE(SUM(CASE WHEN s.status = 'READING' THEN 1 ELSE 0 END), 0) AS reading_books,
                COALESCE(AVG(NULLIF(s.rating, 0)), 0.0) AS avg_rating,
                COALESCE(SUM(CASE WHEN b.sale_price > 0 AND b.price > b.sale_price THEN (b.price - b.sale_price) ELSE 0 END), 0) AS total_saved
            FROM user_bookshelf s
            JOIN book_api_info b ON s.isbn = b.isbn
            """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                stats.put("totalBooks", rs.getInt("total_books"));
                stats.put("completedBooks", rs.getInt("completed_books"));
                stats.put("readingBooks", rs.getInt("reading_books"));
                stats.put("avgRating", Math.round(rs.getDouble("avg_rating") * 10.0) / 10.0);
                stats.put("totalSaved", rs.getInt("total_saved"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("대시보드 통계 조회 실패: " + e.getMessage(), e);
        }
        return stats;
    }

    private BookshelfDTO mapRow(ResultSet rs) throws SQLException {
        BookshelfDTO dto = new BookshelfDTO();
        dto.setShelfId(rs.getInt("shelf_id"));
        dto.setIsbn(rs.getString("isbn"));
        dto.setStatus(rs.getString("status"));
        dto.setTotalPages(rs.getInt("total_pages"));
        dto.setCurrentPage(rs.getInt("current_page"));
        Date td = rs.getDate("target_date");
        dto.setTargetDate(td != null ? td.toString() : "");
        dto.setRating(rs.getInt("rating"));
        dto.setReview(rs.getString("review"));
        dto.setCreatedAt(rs.getString("created_at"));

        dto.setTitle(rs.getString("title"));
        dto.setAuthors(rs.getString("authors"));
        dto.setPublisher(rs.getString("publisher"));
        dto.setPrice(rs.getInt("price"));
        dto.setSalePrice(rs.getInt("sale_price"));
        dto.setThumbnail(rs.getString("thumbnail"));
        dto.setContents(rs.getString("contents"));
        return dto;
    }
}
