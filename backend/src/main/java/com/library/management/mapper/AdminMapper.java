package com.library.management.mapper;

import com.library.management.model.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminMapper {

  @Select("""
      SELECT id, username, password, display_name, enabled, created_at, updated_at
      FROM admin
      WHERE username = #{username}
        AND password = #{password}
        AND enabled = 1
      LIMIT 1
      """)
  Admin findByUsernameAndPassword(@Param("username") String username, @Param("password") String password);
}

