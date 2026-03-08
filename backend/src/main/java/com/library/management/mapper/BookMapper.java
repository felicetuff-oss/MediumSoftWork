package com.library.management.mapper;

import com.library.management.model.Book;
import com.library.management.model.BookModels;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface BookMapper {

  @Select("""
      <script>
      SELECT COUNT(1)
      FROM book b
      LEFT JOIN category c ON b.category_id = c.id
      <where>
        <if test="keyword != null and keyword != ''">
          AND (
            b.title LIKE CONCAT('%', #{keyword}, '%')
            OR b.author LIKE CONCAT('%', #{keyword}, '%')
            OR b.isbn LIKE CONCAT('%', #{keyword}, '%')
          )
        </if>
        <if test="category != null and category != ''">
          AND (
            CAST(b.category_id AS CHAR) = #{category}
            OR c.name = #{category}
          )
        </if>
      </where>
      </script>
      """)
  long countBooks(@Param("keyword") String keyword, @Param("category") String category);

  @Select("""
      <script>
      SELECT
        b.id,
        b.title,
        b.author,
        c.name AS category_name,
        b.isbn,
        b.stock,
        b.status
      FROM book b
      LEFT JOIN category c ON b.category_id = c.id
      <where>
        <if test="keyword != null and keyword != ''">
          AND (
            b.title LIKE CONCAT('%', #{keyword}, '%')
            OR b.author LIKE CONCAT('%', #{keyword}, '%')
            OR b.isbn LIKE CONCAT('%', #{keyword}, '%')
          )
        </if>
        <if test="category != null and category != ''">
          AND (
            CAST(b.category_id AS CHAR) = #{category}
            OR c.name = #{category}
          )
        </if>
      </where>
      ORDER BY b.id DESC
      LIMIT #{limit} OFFSET #{offset}
      </script>
      """)
  List<BookModels.ListItem> findBooks(
    @Param("keyword") String keyword,
    @Param("category") String category,
    @Param("limit") int limit,
    @Param("offset") int offset
  );

  @Select("""
      SELECT id, title, author, publisher, isbn, category_id, stock, available_stock, status, description, created_at, updated_at
      FROM book
      WHERE isbn = #{isbn}
      LIMIT 1
      """)
  Book findByIsbn(@Param("isbn") String isbn);

  @Select("""
      SELECT id, title, author, publisher, isbn, category_id, stock, available_stock, status, description, created_at, updated_at
      FROM book
      WHERE id = #{id}
      LIMIT 1
      """)
  Book findById(@Param("id") Long id);

  @Insert("""
      INSERT INTO book(title, author, publisher, isbn, category_id, stock, available_stock, status, description)
      VALUES(#{title}, #{author}, #{publisher}, #{isbn}, #{categoryId}, #{stock}, #{availableStock}, #{status}, #{description})
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(Book book);

  @Update("""
      UPDATE book
      SET title = #{title},
          author = #{author},
          publisher = #{publisher},
          isbn = #{isbn},
          category_id = #{categoryId},
          stock = #{stock},
          available_stock = #{availableStock},
          status = #{status},
          description = #{description}
      WHERE id = #{id}
      """)
  int update(Book book);

  @Update("""
      UPDATE book
      SET status = #{status}
      WHERE id = #{id}
      """)
  int updateStatus(@Param("id") Long id, @Param("status") String status);

  @Update("""
      UPDATE book
      SET available_stock = available_stock - 1,
          status = CASE
            WHEN status = '\u4e0b\u67b6' THEN '\u4e0b\u67b6'
            WHEN available_stock - 1 > 0 THEN '\u5728\u5e93'
            ELSE '\u7f3a\u8d27'
          END
      WHERE id = #{id}
        AND available_stock > 0
      """)
  int decreaseAvailableStockIfPossible(@Param("id") Long id);

  @Update("""
      UPDATE book
      SET available_stock = LEAST(available_stock + 1, stock),
          status = CASE
            WHEN status = '\u4e0b\u67b6' THEN '\u4e0b\u67b6'
            WHEN LEAST(available_stock + 1, stock) > 0 THEN '\u5728\u5e93'
            ELSE '\u7f3a\u8d27'
          END
      WHERE id = #{id}
      """)
  int increaseAvailableStock(@Param("id") Long id);

  @Delete("""
      DELETE FROM book
      WHERE id = #{id}
      """)
  int deleteById(@Param("id") Long id);
}
