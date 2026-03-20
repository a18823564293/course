package com.course.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.platform.model.ServiceMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ServiceMessageMapper extends BaseMapper<ServiceMessage> {
}
