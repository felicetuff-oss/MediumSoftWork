package com.library.management.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public final class AppModels {

  private AppModels() {
  }

  public static class LoginRequest {

    @NotBlank(message = "\u8d26\u53f7\u4e0d\u80fd\u4e3a\u7a7a")
    private String username;

    @NotBlank(message = "\u5bc6\u7801\u4e0d\u80fd\u4e3a\u7a7a")
    private String password;

    public String getUsername() {
      return username;
    }

    public void setUsername(String username) {
      this.username = username;
    }

    public String getPassword() {
      return password;
    }

    public void setPassword(String password) {
      this.password = password;
    }
  }

  public static class LoginResponse {

    private String token;

    public LoginResponse() {
    }

    public LoginResponse(String token) {
      this.token = token;
    }

    public String getToken() {
      return token;
    }

    public void setToken(String token) {
      this.token = token;
    }
  }

  public static class CategoryRequest {

    @NotBlank(message = "\u5206\u7c7b\u540d\u79f0\u4e0d\u80fd\u4e3a\u7a7a")
    private String name;

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }

  public static class ReaderRequest {

    @NotBlank(message = "\u8bfb\u8005\u59d3\u540d\u4e0d\u80fd\u4e3a\u7a7a")
    private String name;

    @NotBlank(message = "\u8054\u7cfb\u7535\u8bdd\u4e0d\u80fd\u4e3a\u7a7a")
    private String phone;

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }

    public String getPhone() {
      return phone;
    }

    public void setPhone(String phone) {
      this.phone = phone;
    }
  }

  public static class DashboardSummary {

    private long totalBooks;
    private long inStock;
    private long borrowed;
    private long readers;

    public long getTotalBooks() {
      return totalBooks;
    }

    public void setTotalBooks(long totalBooks) {
      this.totalBooks = totalBooks;
    }

    public long getInStock() {
      return inStock;
    }

    public void setInStock(long inStock) {
      this.inStock = inStock;
    }

    public long getBorrowed() {
      return borrowed;
    }

    public void setBorrowed(long borrowed) {
      this.borrowed = borrowed;
    }

    public long getReaders() {
      return readers;
    }

    public void setReaders(long readers) {
      this.readers = readers;
    }
  }

  public static class DashboardRecentBorrow {

    private Long id;
    private String bookName;
    private String readerName;
    private LocalDateTime borrowDate;
    private String status;

    public Long getId() {
      return id;
    }

    public void setId(Long id) {
      this.id = id;
    }

    public String getBookName() {
      return bookName;
    }

    public void setBookName(String bookName) {
      this.bookName = bookName;
    }

    public String getReaderName() {
      return readerName;
    }

    public void setReaderName(String readerName) {
      this.readerName = readerName;
    }

    public LocalDateTime getBorrowDate() {
      return borrowDate;
    }

    public void setBorrowDate(LocalDateTime borrowDate) {
      this.borrowDate = borrowDate;
    }

    public String getStatus() {
      return status;
    }

    public void setStatus(String status) {
      this.status = status;
    }
  }

  public static class BorrowCreateRequest {

    @NotNull(message = "\u8bfb\u8005 ID \u4e0d\u80fd\u4e3a\u7a7a")
    private Long readerId;

    @NotNull(message = "\u56fe\u4e66 ID \u4e0d\u80fd\u4e3a\u7a7a")
    private Long bookId;

    public Long getReaderId() {
      return readerId;
    }

    public void setReaderId(Long readerId) {
      this.readerId = readerId;
    }

    public Long getBookId() {
      return bookId;
    }

    public void setBookId(Long bookId) {
      this.bookId = bookId;
    }
  }

  public static class BorrowListItem {

    private Long id;
    private Long bookId;
    private String bookName;
    private Long readerId;
    private String readerName;
    private LocalDateTime borrowDate;
    private LocalDateTime dueDate;
    private String status;

    public Long getId() {
      return id;
    }

    public void setId(Long id) {
      this.id = id;
    }

    public Long getBookId() {
      return bookId;
    }

    public void setBookId(Long bookId) {
      this.bookId = bookId;
    }

    public String getBookName() {
      return bookName;
    }

    public void setBookName(String bookName) {
      this.bookName = bookName;
    }

    public Long getReaderId() {
      return readerId;
    }

    public void setReaderId(Long readerId) {
      this.readerId = readerId;
    }

    public String getReaderName() {
      return readerName;
    }

    public void setReaderName(String readerName) {
      this.readerName = readerName;
    }

    public LocalDateTime getBorrowDate() {
      return borrowDate;
    }

    public void setBorrowDate(LocalDateTime borrowDate) {
      this.borrowDate = borrowDate;
    }

    public LocalDateTime getDueDate() {
      return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
      this.dueDate = dueDate;
    }

    public String getStatus() {
      return status;
    }

    public void setStatus(String status) {
      this.status = status;
    }
  }
}
