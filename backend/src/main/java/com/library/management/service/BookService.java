package com.library.management.service;

import com.library.management.BusinessException;
import com.library.management.mapper.BookMapper;
import com.library.management.mapper.CategoryMapper;
import com.library.management.model.Book;
import com.library.management.model.BookModels;
import com.library.management.model.Category;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

  private static final String BOOK_DISABLED = "\u4e0b\u67b6";

  private final BookMapper bookMapper;
  private final CategoryMapper categoryMapper;

  public BookService(BookMapper bookMapper, CategoryMapper categoryMapper) {
    this.bookMapper = bookMapper;
    this.categoryMapper = categoryMapper;
  }

  public BookModels.PageResponse listBooks(String keyword, String category, Integer page, Integer pageSize) {
    int safePage = page == null || page < 1 ? 1 : page;
    int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 50);
    int offset = (safePage - 1) * safePageSize;

    long total = bookMapper.countBooks(keyword, category);
    List<BookModels.ListItem> items = bookMapper.findBooks(keyword, category, safePageSize, offset);
    int totalPages = total == 0 ? 1 : (int) Math.ceil((double) total / safePageSize);

    BookModels.PageResponse response = new BookModels.PageResponse();
    response.setTotal(total);
    response.setPage(safePage);
    response.setPageSize(safePageSize);
    response.setPages(totalPages);
    response.setItems(items);
    return response;
  }

  public BookModels.CreateResponse addBook(BookModels.CreateRequest request) {
    Book book = buildBookForCreate(request);
    bookMapper.insert(book);
    return new BookModels.CreateResponse(book.getId());
  }

  public BookModels.DetailResponse getBook(Long id) {
    Book book = requireBook(id);

    BookModels.DetailResponse response = new BookModels.DetailResponse();
    response.setId(book.getId());
    response.setTitle(book.getTitle());
    response.setAuthor(book.getAuthor());
    response.setPublisher(book.getPublisher());
    response.setIsbn(book.getIsbn());
    response.setCategoryId(book.getCategoryId());
    response.setStock(book.getStock());
    response.setAvailableStock(book.getAvailableStock());
    response.setStatus(book.getStatus());
    response.setDescription(book.getDescription());
    return response;
  }

  public void updateBook(Long id, BookModels.UpdateRequest request) {
    Book existing = requireBook(id);
    validateCategory(request.getCategoryId());

    String isbn = normalizeNullableText(request.getIsbn());
    Book duplicate = isbn == null ? null : bookMapper.findByIsbn(isbn);
    if (duplicate != null && !duplicate.getId().equals(id)) {
      throw new BusinessException("ISBN \u5df2\u5b58\u5728\u3002");
    }

    int stock = request.getStock() == null ? 0 : request.getStock();
    int borrowedCount = Math.max(0, existing.getStock() - existing.getAvailableStock());
    if (stock < borrowedCount) {
      throw new BusinessException("\u5e93\u5b58\u4e0d\u80fd\u5c0f\u4e8e\u5f53\u524d\u5df2\u501f\u51fa\u6570\u91cf\u3002");
    }

    int nextAvailableStock = stock - borrowedCount;

    Book book = new Book();
    book.setId(id);
    book.setTitle(request.getTitle().trim());
    book.setAuthor(request.getAuthor().trim());
    book.setPublisher(normalizeNullableText(request.getPublisher()));
    book.setIsbn(isbn);
    book.setCategoryId(request.getCategoryId());
    book.setStock(stock);
    book.setAvailableStock(nextAvailableStock);
    book.setStatus(resolveStatus(request.getStatus(), nextAvailableStock));
    book.setDescription(normalizeNullableText(request.getDescription()));
    bookMapper.update(book);
  }

  public void disableBook(Long id) {
    requireBook(id);
    bookMapper.updateStatus(id, BOOK_DISABLED);
  }

  public void deleteBook(Long id) {
    requireBook(id);

    try {
      bookMapper.deleteById(id);
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException("\u8be5\u56fe\u4e66\u5df2\u6709\u501f\u9605\u8bb0\u5f55\uff0c\u4e0d\u80fd\u76f4\u63a5\u5220\u9664\u3002");
    }
  }

  private Book buildBookForCreate(BookModels.CreateRequest request) {
    validateCategory(request.getCategoryId());

    String isbn = normalizeNullableText(request.getIsbn());
    if (isbn != null && bookMapper.findByIsbn(isbn) != null) {
      throw new BusinessException("ISBN \u5df2\u5b58\u5728\u3002");
    }

    int stock = request.getStock() == null ? 0 : request.getStock();

    Book book = new Book();
    book.setTitle(request.getTitle().trim());
    book.setAuthor(request.getAuthor().trim());
    book.setPublisher(normalizeNullableText(request.getPublisher()));
    book.setIsbn(isbn);
    book.setCategoryId(request.getCategoryId());
    book.setStock(stock);
    book.setAvailableStock(stock);
    book.setStatus(resolveStatus(null, stock));
    book.setDescription(normalizeNullableText(request.getDescription()));
    return book;
  }

  private void validateCategory(Long categoryId) {
    if (categoryId != null) {
      Category category = categoryMapper.findById(categoryId);
      if (category == null) {
        throw new BusinessException("\u6240\u9009\u5206\u7c7b\u4e0d\u5b58\u5728\u3002");
      }
    }
  }

  private Book requireBook(Long id) {
    Book book = bookMapper.findById(id);
    if (book == null) {
      throw new BusinessException("\u56fe\u4e66\u4e0d\u5b58\u5728\u3002");
    }
    return book;
  }

  private String resolveStatus(String requestStatus, int availableStock) {
    String normalized = normalizeNullableText(requestStatus);
    if (BOOK_DISABLED.equals(normalized)) {
      return normalized;
    }
    return availableStock > 0 ? "\u5728\u5e93" : "\u7f3a\u8d27";
  }

  private String normalizeNullableText(String value) {
    if (value == null) {
      return null;
    }

    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
