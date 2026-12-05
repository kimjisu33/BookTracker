package com.booktracker.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookshelfDTO {
    private int shelfId;
    private String isbn;
    private String status;
    private int totalPages;
    private int currentPage;
    private String targetDate;
    private int rating;
    private String review;
    private String createdAt;

    private String title;
    private String authors;
    private String publisher;
    private int price;
    private int salePrice;
    private String thumbnail;
    private String contents;

    public BookshelfDTO() {}

    public int getShelfId() { return shelfId; }
    public void setShelfId(int shelfId) { this.shelfId = shelfId; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public String getTargetDate() { return targetDate; }
    public void setTargetDate(String targetDate) { this.targetDate = targetDate; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getReview() { return review; }
    public void setReview(String review) { this.review = review; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthors() { return authors; }
    public void setAuthors(String authors) { this.authors = authors; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public int getSalePrice() { return salePrice; }
    public void setSalePrice(int salePrice) { this.salePrice = salePrice; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public String getContents() { return contents; }
    public void setContents(String contents) { this.contents = contents; }

    public int getProgressPercent() {
        if ("COMPLETED".equals(status)) return 100;
        if (totalPages <= 0) return 0;
        int pct = (int) Math.round((currentPage * 100.0) / totalPages);
        return Math.min(100, Math.max(0, pct));
    }

    public String getDDayLabel() {
        if (targetDate == null || targetDate.isEmpty()) return "목표일 미설정";
        try {
            LocalDate target = LocalDate.parse(targetDate);
            long diff = ChronoUnit.DAYS.between(LocalDate.now(), target);
            if (diff > 0) return "D-" + diff;
            if (diff == 0) return "D-Day";
            return "D+" + Math.abs(diff);
        } catch (Exception e) {
            return targetDate;
        }
    }

    public String getStatusLabel() {
        if ("COMPLETED".equals(status)) return "완독";
        if ("READING".equals(status)) return "독서 중";
        return "읽기 전";
    }
}
