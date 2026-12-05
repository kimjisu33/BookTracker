package com.booktracker.dao;

import com.booktracker.model.ReadingMemoDTO;
import com.booktracker.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReadingMemoDAO {

    public void insertMemo(ReadingMemoDTO memo) {
        String sql = "INSERT INTO reading_memo (shelf_id, page_num, quote_text, thought_text) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memo.getShelfId());
            pstmt.setInt(2, memo.getPageNum());
            pstmt.setString(3, memo.getQuoteText());
            pstmt.setString(4, memo.getThoughtText());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("독서 메모 등록 실패: " + e.getMessage(), e);
        }
    }

    public List<ReadingMemoDTO> getMemosByShelfId(int shelfId) {
        List<ReadingMemoDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM reading_memo WHERE shelf_id = ? ORDER BY page_num ASC, created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, shelfId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ReadingMemoDTO dto = new ReadingMemoDTO();
                    dto.setMemoId(rs.getInt("memo_id"));
                    dto.setShelfId(rs.getInt("shelf_id"));
                    dto.setPageNum(rs.getInt("page_num"));
                    dto.setQuoteText(rs.getString("quote_text"));
                    dto.setThoughtText(rs.getString("thought_text"));
                    dto.setCreatedAt(rs.getString("created_at"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("독서 메모 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    public void deleteMemo(int memoId) {
        String sql = "DELETE FROM reading_memo WHERE memo_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memoId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("독서 메모 삭제 실패: " + e.getMessage(), e);
        }
    }
}
