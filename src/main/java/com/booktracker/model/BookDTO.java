package com.booktracker.model;

public class BookDTO {
    private String isbn;
    private String title;
    private String authors;
    private String publisher;
    private int price;
    private int salePrice;
    private String thumbnail;
    private String contents;

    public BookDTO() {}

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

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

    public int getSavedAmount() {
        return (salePrice > 0 && price > salePrice) ? (price - salePrice) : 0;
    }
}
