package com.course.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.platform.model.CourseCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CourseCategoryMapper extends BaseMapper<CourseCategory> {
}
