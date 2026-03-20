package com.course.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.platform.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("""
            SELECT *
            FROM `user`
            WHERE id = #{userId}
              AND deleted = 0
            FOR UPDATE
            """)
    User selectByIdForUpdate(Long userId);
}
