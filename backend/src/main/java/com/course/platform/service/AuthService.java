package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.dto.LoginResponse;
import com.course.platform.enums.PermissionCode;
import com.course.platform.enums.RoleType;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.AgentPermissionMapper;
import com.course.platform.mapper.UserMapper;
import com.course.platform.model.AgentPermission;
import com.course.platform.model.User;
import com.course.platform.util.RedisKeys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final AgentPermissionMapper agentPermissionMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${platform.token-expire-minutes:240}")
    private long tokenExpireMinutes;

    @Value("${platform.redis.token-prefix:auth:token:}")
    private String tokenPrefix;

    @Value("${platform.redis.permission-prefix:auth:perm:}")
    private String permissionPrefix;

    public AuthService(UserMapper userMapper,
                       AgentPermissionMapper agentPermissionMapper,
                       StringRedisTemplate stringRedisTemplate) {
        this.userMapper = userMapper;
        this.agentPermissionMapper = agentPermissionMapper;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public String hashPassword(String plain) {
        return passwordEncoder.encode(plain);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> registerStudent(String username, String password, String displayName) {
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("LIMIT 1"));
        if (existing != null) {
            throw new BizException(4006, "用户名已存在，请更换后重试");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setDisplayName(displayName);
        user.setRole(RoleType.STUDENT);
        user.setEnabled(true);
        user.setVipType("NONE");
        user.setVipExpireAt(null);
        user.setDeleted(0);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("displayName", user.getDisplayName());
        result.put("role", user.getRole());
        result.put("createdAt", user.getCreatedAt());
        return result;
    }

    public LoginResponse login(String username, String password) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("LIMIT 1"));

        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BizException(4002, "用户名或密码错误");
        }
        if (!user.isEnabled()) {
            throw new BizException(4003, "账号已被禁用");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        String tokenKey = RedisKeys.token(tokenPrefix, token);
        stringRedisTemplate.opsForValue().set(tokenKey, String.valueOf(user.getId()), Duration.ofMinutes(tokenExpireMinutes));

        Set<String> permissions = getPermissionNames(user.getId());
        return new LoginResponse(
                token,
                user.getId(),
                user.getDisplayName(),
                user.getRole(),
                permissions,
                user.getVipType(),
                user.getVipExpireAt()
        );
    }

    public void logout(String token) {
        stringRedisTemplate.delete(RedisKeys.token(tokenPrefix, token));
    }

    public User getUserByToken(String token) {
        String tokenKey = RedisKeys.token(tokenPrefix, token);
        String userIdText = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdText == null || userIdText.isBlank()) {
            return null;
        }

        Long userId;
        try {
            userId = Long.valueOf(userIdText);
        } catch (NumberFormatException ex) {
            stringRedisTemplate.delete(tokenKey);
            return null;
        }

        User user = userMapper.selectById(userId);
        if (user == null || !user.isEnabled()) {
            stringRedisTemplate.delete(tokenKey);
            return null;
        }

        stringRedisTemplate.expire(tokenKey, Duration.ofMinutes(tokenExpireMinutes));
        return user;
    }

    public boolean hasPermission(Long userId, PermissionCode permissionCode) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        if (user.getRole() == RoleType.SUPER_ADMIN) {
            return true;
        }
        if (user.getRole() != RoleType.AGENT) {
            return false;
        }
        Set<String> permissions = loadAgentPermissionNames(userId);
        return permissions.contains(permissionCode.name());
    }

    public Set<String> getPermissionNames(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Set.of();
        }
        if (user.getRole() == RoleType.SUPER_ADMIN) {
            return Arrays.stream(PermissionCode.values())
                    .map(Enum::name)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }
        if (user.getRole() != RoleType.AGENT) {
            return Set.of();
        }
        return loadAgentPermissionNames(userId);
    }

    public Set<PermissionCode> getAgentPermissions(Long agentId) {
        return loadAgentPermissionNames(agentId).stream()
                .map(PermissionCode::valueOf)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @Transactional(rollbackFor = Exception.class)
    public void assignAgentPermissions(Long agentId, Set<PermissionCode> permissionCodes) {
        User agent = userMapper.selectById(agentId);
        if (agent == null || agent.getRole() != RoleType.AGENT) {
            throw new BizException(4004, "代理商不存在");
        }

        agentPermissionMapper.delete(new LambdaQueryWrapper<AgentPermission>()
                .eq(AgentPermission::getAgentId, agentId));

        LocalDateTime now = LocalDateTime.now();
        for (PermissionCode permissionCode : permissionCodes) {
            AgentPermission relation = new AgentPermission();
            relation.setAgentId(agentId);
            relation.setPermCode(permissionCode.name());
            relation.setCreatedAt(now);
            agentPermissionMapper.insert(relation);
        }

        clearPermissionCache(agentId);
    }

    public void clearPermissionCache(Long agentId) {
        stringRedisTemplate.delete(RedisKeys.permission(permissionPrefix, agentId));
    }

    private Set<String> loadAgentPermissionNames(Long agentId) {
        String key = RedisKeys.permission(permissionPrefix, agentId);
        String cached = stringRedisTemplate.opsForValue().get(key);
        if (cached != null) {
            if (cached.isBlank()) {
                return Set.of();
            }
            return Arrays.stream(cached.split(","))
                    .filter(item -> !item.isBlank())
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }

        List<AgentPermission> relations = agentPermissionMapper.selectList(new LambdaQueryWrapper<AgentPermission>()
                .eq(AgentPermission::getAgentId, agentId));
        Set<String> result = relations.stream()
                .map(AgentPermission::getPermCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        String value = String.join(",", result);
        stringRedisTemplate.opsForValue().set(key, value, Duration.ofHours(4));
        return result;
    }
}
