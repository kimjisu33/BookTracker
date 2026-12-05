package com.booktracker.model;

public class ReadingMemoDTO {
    private int memoId;
    private int shelfId;
    private int pageNum;
    private String quoteText;
    private String thoughtText;
    private String createdAt;

    public ReadingMemoDTO() {}

    public int getMemoId() { return memoId; }
    public void setMemoId(int memoId) { this.memoId = memoId; }

    public int getShelfId() { return shelfId; }
    public void setShelfId(int shelfId) { this.shelfId = shelfId; }

    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }

    public String getQuoteText() { return quoteText; }
    public void setQuoteText(String quoteText) { this.quoteText = quoteText; }

    public String getThoughtText() { return thoughtText; }
    public void setThoughtText(String thoughtText) { this.thoughtText = thoughtText; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
