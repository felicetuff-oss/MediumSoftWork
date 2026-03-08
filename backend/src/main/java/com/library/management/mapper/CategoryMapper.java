package com.library.management.mapper;

import com.library.management.model.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CategoryMapper {

  @Select("""
      SELECT id, name, created_at, updated_at
      FROM category
      ORDER BY id ASC
      """)
  List<Category> findAll();

  @Select("""
      SELECT id, name, created_at, updated_at
      FROM category
      WHERE id = #{id}
      LIMIT 1
      """)
  Category findById(@Param("id") Long id);

  @Select("""
      SELECT id, name, created_at, updated_at
      FROM category
      WHERE name = #{name}
      LIMIT 1
      """)
  Category findByName(@Param("name") String name);

  @Insert("""
      INSERT INTO category(name)
      VALUES(#{name})
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(Category category);

  @Update("""
      UPDATE category
      SET name = #{name}
      WHERE id = #{id}
      """)
  int updateName(@Param("id") Long id, @Param("name") String name);

  @Delete("""
      DELETE FROM category
      WHERE id = #{id}
      """)
  int deleteById(@Param("id") Long id);
}

