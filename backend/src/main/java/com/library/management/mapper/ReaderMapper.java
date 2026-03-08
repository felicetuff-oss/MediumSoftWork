package com.library.management.mapper;

import com.library.management.model.Reader;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ReaderMapper {

  @Select("""
      <script>
      SELECT id, name, phone, status, created_at, updated_at
      FROM reader
      <where>
        <if test="keyword != null and keyword != ''">
          AND (
            name LIKE CONCAT('%', #{keyword}, '%')
            OR phone LIKE CONCAT('%', #{keyword}, '%')
          )
        </if>
      </where>
      ORDER BY id DESC
      </script>
      """)
  List<Reader> findAll(@Param("keyword") String keyword);

  @Select("""
      SELECT id, name, phone, status, created_at, updated_at
      FROM reader
      WHERE id = #{id}
      LIMIT 1
      """)
  Reader findById(@Param("id") Long id);

  @Select("""
      SELECT id, name, phone, status, created_at, updated_at
      FROM reader
      WHERE phone = #{phone}
      LIMIT 1
      """)
  Reader findByPhone(@Param("phone") String phone);

  @Insert("""
      INSERT INTO reader(name, phone, status)
      VALUES(#{name}, #{phone}, #{status})
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(Reader reader);

  @Update("""
      UPDATE reader
      SET name = #{name},
          phone = #{phone}
      WHERE id = #{id}
      """)
  int update(Reader reader);

  @Update("""
      UPDATE reader
      SET status = #{status}
      WHERE id = #{id}
      """)
  int updateStatus(@Param("id") Long id, @Param("status") String status);

  @Delete("""
      DELETE FROM reader
      WHERE id = #{id}
      """)
  int deleteById(@Param("id") Long id);
}

