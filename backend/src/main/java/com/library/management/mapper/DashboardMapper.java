package com.library.management.mapper;

import com.library.management.model.AppModels;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DashboardMapper {

  @Select("""
      SELECT COUNT(1)
      FROM book
      """)
  long countBooks();

  @Select("""
      SELECT COALESCE(SUM(available_stock), 0)
      FROM book
      """)
  long sumAvailableStock();

  @Select("""
      SELECT COUNT(1)
      FROM borrow_record
      WHERE status = 'BORROWED'
      """)
  long countBorrowedRecords();

  @Select("""
      SELECT COUNT(1)
      FROM reader
      """)
  long countReaders();

  @Select("""
      SELECT
        br.id,
        b.title AS book_name,
        r.name AS reader_name,
        br.borrow_date,
        CASE
          WHEN br.status = 'RETURNED' THEN 'RETURNED'
          WHEN br.due_date < NOW() THEN 'OVERDUE'
          ELSE br.status
        END AS status
      FROM borrow_record br
      LEFT JOIN book b ON br.book_id = b.id
      LEFT JOIN reader r ON br.reader_id = r.id
      ORDER BY br.borrow_date DESC, br.id DESC
      LIMIT 10
      """)
  List<AppModels.DashboardRecentBorrow> findRecentBorrows();
}

