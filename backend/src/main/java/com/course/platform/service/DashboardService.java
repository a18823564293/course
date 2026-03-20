package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.enums.OrderStatus;
import com.course.platform.enums.RoleType;
import com.course.platform.mapper.AgentCourseMapper;
import com.course.platform.mapper.CourseMapper;
import com.course.platform.mapper.OrderInfoMapper;
import com.course.platform.mapper.UserMapper;
import com.course.platform.model.OrderInfo;
import com.course.platform.model.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final AgentCourseMapper agentCourseMapper;

    public DashboardService(CourseMapper courseMapper,
                            UserMapper userMapper,
                            OrderInfoMapper orderInfoMapper,
                            AgentCourseMapper agentCourseMapper) {
        this.courseMapper = courseMapper;
        this.userMapper = userMapper;
        this.orderInfoMapper = orderInfoMapper;
        this.agentCourseMapper = agentCourseMapper;
    }

    public Map<String, Object> adminSummary() {
        long totalCourses = courseMapper.selectCount(null);
        long totalAgents = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, RoleType.AGENT));
        long totalStudents = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, RoleType.STUDENT));
        long orderCount = orderInfoMapper.selectCount(null);

        BigDecimal totalSales = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getStatus, OrderStatus.PAID))
                .stream()
                .map(OrderInfo::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new HashMap<>();
        result.put("totalCourses", totalCourses);
        result.put("totalAgents", totalAgents);
        result.put("totalStudents", totalStudents);
        result.put("orderCount", orderCount);
        result.put("totalSales", totalSales);
        return result;
    }

    public Map<String, Object> agentSummary(Long agentId) {
        long shelfCount = agentCourseMapper.selectCount(new LambdaQueryWrapper<com.course.platform.model.AgentCourse>()
                .eq(com.course.platform.model.AgentCourse::getAgentId, agentId));
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getAgentId, agentId));

        long orderCount = orders.size();
        BigDecimal totalSales = orders.stream()
                .filter(item -> item.getStatus() == OrderStatus.PAID)
                .map(OrderInfo::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long studentCount = orders.stream().map(OrderInfo::getStudentId).collect(Collectors.toSet()).size();

        Map<String, Object> result = new HashMap<>();
        result.put("shelfCourseCount", shelfCount);
        result.put("orderCount", orderCount);
        result.put("totalSales", totalSales);
        result.put("studentCount", studentCount);
        return result;
    }

    public Set<Map<String, Object>> agentStudents(Long agentId) {
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getAgentId, agentId));

        Set<Long> studentIds = orders.stream().map(OrderInfo::getStudentId).collect(Collectors.toSet());
        if (studentIds.isEmpty()) {
            return Set.of();
        }

        Map<Long, User> userMap = userMapper.selectList(new LambdaQueryWrapper<User>()
                        .in(User::getId, studentIds))
                .stream()
                .collect(Collectors.toMap(User::getId, item -> item, (a, b) -> a));

        Set<Map<String, Object>> result = new LinkedHashSet<>();
        for (Long studentId : studentIds) {
            User user = userMap.get(studentId);
            Map<String, Object> item = new HashMap<>();
            item.put("studentId", studentId);
            item.put("studentName", user == null ? "未知学员" : user.getDisplayName());
            item.put("username", user == null ? "" : user.getUsername());
            result.add(item);
        }
        return result;
    }
}
