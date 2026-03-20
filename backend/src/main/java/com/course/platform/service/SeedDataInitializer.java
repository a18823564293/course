package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.enums.CourseStatus;
import com.course.platform.enums.PermissionCode;
import com.course.platform.enums.RoleType;
import com.course.platform.mapper.AgentCourseMapper;
import com.course.platform.mapper.AgentPermissionMapper;
import com.course.platform.mapper.CourseMapper;
import com.course.platform.mapper.PermissionMapper;
import com.course.platform.mapper.UserMapper;
import com.course.platform.model.AgentCourse;
import com.course.platform.model.AgentPermission;
import com.course.platform.model.Course;
import com.course.platform.model.Permission;
import com.course.platform.model.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Map;

@Component
public class SeedDataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;
    private final AgentPermissionMapper agentPermissionMapper;
    private final CourseMapper courseMapper;
    private final AgentCourseMapper agentCourseMapper;
    private final AuthService authService;

    public SeedDataInitializer(UserMapper userMapper,
                               PermissionMapper permissionMapper,
                               AgentPermissionMapper agentPermissionMapper,
                               CourseMapper courseMapper,
                               AgentCourseMapper agentCourseMapper,
                               AuthService authService) {
        this.userMapper = userMapper;
        this.permissionMapper = permissionMapper;
        this.agentPermissionMapper = agentPermissionMapper;
        this.courseMapper = courseMapper;
        this.agentCourseMapper = agentCourseMapper;
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        Long userCount = userMapper.selectCount(null);
        if (userCount != null && userCount > 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        seedUsers(now);
        seedPermissions(now);
        seedCourses(now);
    }

    private void seedUsers(LocalDateTime now) {
        insertUser(1L, "admin", "admin123", "超级管理员", RoleType.SUPER_ADMIN, now);
        insertUser(2L, "agent_a", "agent123", "代理商A", RoleType.AGENT, now);
        insertUser(3L, "agent_b", "agent123", "代理商B", RoleType.AGENT, now);
        insertUser(101L, "student_a", "stu123", "学员小王", RoleType.STUDENT, now);
        insertUser(102L, "student_b", "stu123", "学员小李", RoleType.STUDENT, now);

        insertAgentPermission(2L, EnumSet.of(
                PermissionCode.AGENT_COURSE_MANAGE,
                PermissionCode.AGENT_ORDER_MANAGE,
                PermissionCode.AGENT_DASHBOARD_VIEW,
                PermissionCode.AGENT_STUDENT_VIEW
        ), now);

        insertAgentPermission(3L, EnumSet.of(
                PermissionCode.AGENT_ORDER_MANAGE,
                PermissionCode.AGENT_DASHBOARD_VIEW
        ), now);
    }

    private void seedPermissions(LocalDateTime now) {
        Map<PermissionCode, String> names = Map.of(
                PermissionCode.AGENT_COURSE_MANAGE, "代理商课程管理",
                PermissionCode.AGENT_ORDER_MANAGE, "代理商订单管理",
                PermissionCode.AGENT_STUDENT_VIEW, "代理商学员查看",
                PermissionCode.AGENT_DASHBOARD_VIEW, "代理商看板查看"
        );

        for (PermissionCode code : PermissionCode.values()) {
            Permission item = new Permission();
            item.setPermCode(code.name());
            item.setPermName(names.getOrDefault(code, code.name()));
            item.setCreatedAt(now);
            item.setUpdatedAt(now);
            permissionMapper.insert(item);
        }
    }

    private void seedCourses(LocalDateTime now) {
        Course c1 = new Course();
        c1.setName("AI 提示词实战");
        c1.setCategory("职业技能");
        c1.setDescription("从零到一掌握提示词设计");
        c1.setBasePrice(new BigDecimal("199.00"));
        c1.setStatus(CourseStatus.ONLINE);
        c1.setSalesCount(0);
        c1.setDeleted(0);
        c1.setCreatedAt(now);
        c1.setUpdatedAt(now);
        courseMapper.insert(c1);

        Course c2 = new Course();
        c2.setName("短视频脚本写作");
        c2.setCategory("兴趣爱好");
        c2.setDescription("高转化脚本模板");
        c2.setBasePrice(new BigDecimal("99.00"));
        c2.setStatus(CourseStatus.ONLINE);
        c2.setSalesCount(0);
        c2.setDeleted(0);
        c2.setCreatedAt(now);
        c2.setUpdatedAt(now);
        courseMapper.insert(c2);

        Course c3 = new Course();
        c3.setName("Excel 自动化提效");
        c3.setCategory("职业技能");
        c3.setDescription("办公效率课程");
        c3.setBasePrice(new BigDecimal("159.00"));
        c3.setStatus(CourseStatus.DRAFT);
        c3.setSalesCount(0);
        c3.setDeleted(0);
        c3.setCreatedAt(now);
        c3.setUpdatedAt(now);
        courseMapper.insert(c3);

        insertAgentCourse(2L, c1.getId(), new BigDecimal("189.00"), now);
        insertAgentCourse(2L, c2.getId(), new BigDecimal("95.00"), now);
        insertAgentCourse(3L, c2.getId(), new BigDecimal("90.00"), now);
    }

    private void insertUser(Long id, String username, String rawPassword, String displayName, RoleType role, LocalDateTime now) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPasswordHash(authService.hashPassword(rawPassword));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setEnabled(true);
        user.setDeleted(0);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);
    }

    private void insertAgentPermission(Long agentId, EnumSet<PermissionCode> codes, LocalDateTime now) {
        for (PermissionCode code : codes) {
            AgentPermission relation = new AgentPermission();
            relation.setAgentId(agentId);
            relation.setPermCode(code.name());
            relation.setCreatedAt(now);
            agentPermissionMapper.insert(relation);
        }
    }

    private void insertAgentCourse(Long agentId, Long courseId, BigDecimal salePrice, LocalDateTime now) {
        AgentCourse relation = new AgentCourse();
        relation.setAgentId(agentId);
        relation.setCourseId(courseId);
        relation.setSalePrice(salePrice);
        relation.setEnabled(true);
        relation.setDeleted(0);
        relation.setCreatedAt(now);
        relation.setUpdatedAt(now);
        agentCourseMapper.insert(relation);
    }
}
