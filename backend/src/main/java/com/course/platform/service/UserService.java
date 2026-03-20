package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.enums.RoleType;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.UserMapper;
import com.course.platform.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User getById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(4005, "用户不存在");
        }
        return user;
    }

    public List<User> listAgents() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, RoleType.AGENT)
                .orderByAsc(User::getId));
    }

    public List<User> listStudents() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, RoleType.STUDENT)
                .orderByAsc(User::getId));
    }
}
