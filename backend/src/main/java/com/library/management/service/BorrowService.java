package com.library.management.service;

import com.library.management.BusinessException;
import com.library.management.mapper.BookMapper;
import com.library.management.mapper.BorrowMapper;
import com.library.management.mapper.ReaderMapper;
import com.library.management.model.AppModels;
import com.library.management.model.Book;
import com.library.management.model.BorrowRecord;
import com.library.management.model.Reader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BorrowService {

  private static final String READER_DISABLED = "\u5df2\u7981\u7528";
  private static final String BOOK_DISABLED = "\u4e0b\u67b6";

  private final BorrowMapper borrowMapper;
  private final BookMapper bookMapper;
  private final ReaderMapper readerMapper;

  public BorrowService(BorrowMapper borrowMapper, BookMapper bookMapper, ReaderMapper readerMapper) {
    this.borrowMapper = borrowMapper;
    this.bookMapper = bookMapper;
    this.readerMapper = readerMapper;
  }

  public List<AppModels.BorrowListItem> listBorrows(String status, Long readerId) {
    return borrowMapper.findAll(normalizeNullableText(status), readerId);
  }

  @Transactional
  public void addBorrow(AppModels.BorrowCreateRequest request) {
    Reader reader = requireReader(request.getReaderId());
    if (READER_DISABLED.equals(reader.getStatus())) {
      throw new BusinessException("\u8be5\u8bfb\u8005\u5df2\u88ab\u7981\u7528\uff0c\u4e0d\u80fd\u501f\u4e66\u3002");
    }

    Book book = requireBook(request.getBookId());
    if (BOOK_DISABLED.equals(book.getStatus())) {
      throw new BusinessException("\u8be5\u56fe\u4e66\u5df2\u4e0b\u67b6\uff0c\u4e0d\u80fd\u501f\u9605\u3002");
    }
    if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
      throw new BusinessException("\u8be5\u56fe\u4e66\u5f53\u524d\u65e0\u53ef\u501f\u5e93\u5b58\u3002");
    }

    BorrowRecord record = new BorrowRecord();
    record.setBookId(book.getId());
    record.setReaderId(reader.getId());
    record.setBorrowDate(LocalDateTime.now());
    record.setDueDate(record.getBorrowDate().plusDays(30));
    record.setStatus("BORROWED");
    borrowMapper.insert(record);

    if (bookMapper.decreaseAvailableStockIfPossible(book.getId()) == 0) {
      throw new BusinessException("\u8be5\u56fe\u4e66\u5f53\u524d\u65e0\u53ef\u501f\u5e93\u5b58\u3002");
    }
  }

  @Transactional
  public void returnBook(Long id) {
    BorrowRecord record = requireBorrow(id);
    if (!"BORROWED".equals(record.getStatus())) {
      throw new BusinessException("\u8be5\u501f\u9605\u8bb0\u5f55\u5df2\u7ecf\u5f52\u8fd8\u3002");
    }

    requireBook(record.getBookId());
    borrowMapper.markReturned(id, LocalDateTime.now());

    if (bookMapper.increaseAvailableStock(record.getBookId()) == 0) {
      throw new BusinessException("\u56fe\u4e66\u5e93\u5b58\u6062\u590d\u5931\u8d25\u3002");
    }
  }

  private String normalizeNullableText(String value) {
    if (value == null) {
      return null;
    }

    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  private Reader requireReader(Long id) {
    Reader reader = readerMapper.findById(id);
    if (reader == null) {
      throw new BusinessException("\u8bfb\u8005\u4e0d\u5b58\u5728\u3002");
    }
    return reader;
  }

  private Book requireBook(Long id) {
    Book book = bookMapper.findById(id);
    if (book == null) {
      throw new BusinessException("\u56fe\u4e66\u4e0d\u5b58\u5728\u3002");
    }
    return book;
  }

  private BorrowRecord requireBorrow(Long id) {
    BorrowRecord record = borrowMapper.findById(id);
    if (record == null) {
      throw new BusinessException("\u501f\u9605\u8bb0\u5f55\u4e0d\u5b58\u5728\u3002");
    }
    return record;
  }
}
