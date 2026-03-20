package com.course.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.platform.model.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    @Update("""
            UPDATE course
            SET sales_count = sales_count + 1,
                updated_at = #{updatedAt}
            WHERE id = #{courseId}
              AND deleted = 0
            """)
    int increaseSalesCount(@Param("courseId") Long courseId, @Param("updatedAt") LocalDateTime updatedAt);
}
