package com.library.management.mapper;

import com.library.management.model.AppModels;
import com.library.management.model.BorrowRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface BorrowMapper {

  @Select("""
      <script>
      SELECT
        br.id,
        br.book_id,
        b.title AS book_name,
        br.reader_id,
        r.name AS reader_name,
        br.borrow_date,
        br.due_date,
        CASE
          WHEN br.status = 'RETURNED' THEN 'RETURNED'
          WHEN br.due_date &lt; NOW() THEN 'OVERDUE'
          ELSE br.status
        END AS status
      FROM borrow_record br
      LEFT JOIN book b ON br.book_id = b.id
      LEFT JOIN reader r ON br.reader_id = r.id
      <where>
        <if test="status != null and status != ''">
          <choose>
            <when test="status == 'OVERDUE'">
              AND br.status = 'BORROWED'
              AND br.due_date &lt; NOW()
            </when>
            <when test="status == 'BORROWED'">
              AND br.status = 'BORROWED'
              AND br.due_date &gt;= NOW()
            </when>
            <otherwise>
              AND br.status = #{status}
            </otherwise>
          </choose>
        </if>
        <if test="readerId != null">
          AND br.reader_id = #{readerId}
        </if>
      </where>
      ORDER BY br.borrow_date DESC, br.id DESC
      </script>
      """)
  List<AppModels.BorrowListItem> findAll(@Param("status") String status, @Param("readerId") Long readerId);

  @Select("""
      SELECT id, book_id, reader_id, borrow_date, due_date, return_date, status, created_at, updated_at
      FROM borrow_record
      WHERE id = #{id}
      LIMIT 1
      """)
  BorrowRecord findById(@Param("id") Long id);

  @Insert("""
      INSERT INTO borrow_record(book_id, reader_id, borrow_date, due_date, status)
      VALUES(#{bookId}, #{readerId}, #{borrowDate}, #{dueDate}, #{status})
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(BorrowRecord borrowRecord);

  @Update("""
      UPDATE borrow_record
      SET return_date = #{returnDate},
          status = 'RETURNED'
      WHERE id = #{id}
      """)
  int markReturned(@Param("id") Long id, @Param("returnDate") java.time.LocalDateTime returnDate);
}

