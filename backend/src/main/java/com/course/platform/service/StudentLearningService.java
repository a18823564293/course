package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.dto.LearningProgressUpdateRequest;
import com.course.platform.enums.CourseStatus;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.CourseMapper;
import com.course.platform.mapper.CourseResourceMapper;
import com.course.platform.mapper.StudentLearningProgressMapper;
import com.course.platform.mapper.UserMapper;
import com.course.platform.model.Course;
import com.course.platform.model.CourseResource;
import com.course.platform.model.StudentLearningProgress;
import com.course.platform.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudentLearningService {

    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final CourseResourceMapper courseResourceMapper;
    private final StudentLearningProgressMapper learningProgressMapper;
    private final OrderService orderService;

    @Value("${platform.storage.course-resource-dir:./data/course-resources}")
    private String courseResourceDir;

    public StudentLearningService(UserMapper userMapper,
                                  CourseMapper courseMapper,
                                  CourseResourceMapper courseResourceMapper,
                                  StudentLearningProgressMapper learningProgressMapper,
                                  OrderService orderService) {
        this.userMapper = userMapper;
        this.courseMapper = courseMapper;
        this.courseResourceMapper = courseResourceMapper;
        this.learningProgressMapper = learningProgressMapper;
        this.orderService = orderService;
    }

    public Map<String, Object> getVipStatus(Long studentId) {
        User user = mustGetUser(studentId);
        return toVipStatus(user);
    }

    public List<Map<String, Object>> listAccessibleResources(Long studentId) {
        User student = mustGetUser(studentId);
        Set<Long> paidCourseIds = orderService.listPaidCourseIds(studentId);
        Set<Long> accessibleCourseIds = buildAccessibleCourseIds(student, paidCourseIds);
        if (accessibleCourseIds.isEmpty()) {
            return List.of();
        }

        List<CourseResource> resources = courseResourceMapper.selectList(new LambdaQueryWrapper<CourseResource>()
                .in(CourseResource::getCourseId, accessibleCourseIds)
                .orderByDesc(CourseResource::getId));
        if (resources.isEmpty()) {
            return List.of();
        }

        Map<Long, String> courseNameMap = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .in(Course::getId, accessibleCourseIds))
                .stream()
                .collect(Collectors.toMap(Course::getId, Course::getName, (a, b) -> a));

        Set<Long> resourceIds = resources.stream().map(CourseResource::getId).collect(Collectors.toSet());
        Map<Long, StudentLearningProgress> progressMap = learningProgressMapper.selectList(new LambdaQueryWrapper<StudentLearningProgress>()
                        .eq(StudentLearningProgress::getStudentId, studentId)
                        .in(StudentLearningProgress::getResourceId, resourceIds))
                .stream()
                .collect(Collectors.toMap(StudentLearningProgress::getResourceId, item -> item, (a, b) -> a));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (CourseResource resource : resources) {
            StudentLearningProgress progress = progressMap.get(resource.getId());
            boolean canDownload = paidCourseIds.contains(resource.getCourseId());

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", resource.getId());
            row.put("courseId", resource.getCourseId());
            row.put("courseName", courseNameMap.getOrDefault(resource.getCourseId(), "未知课程"));
            row.put("title", resource.getTitle());
            row.put("fileName", resource.getFileName());
            row.put("contentType", resource.getContentType());
            row.put("fileSize", resource.getFileSize());
            row.put("createdBy", resource.getCreatedBy());
            row.put("createdAt", resource.getCreatedAt());
            row.put("canPlay", true);
            row.put("canDownload", canDownload);
            row.put("accessType", canDownload ? "PURCHASE" : "VIP");
            row.put("playUrl", "/api/student/resources/" + resource.getId() + "/play");
            row.put("downloadUrl", "/api/student/resources/" + resource.getId() + "/download");
            row.put("watchedSeconds", progress == null ? 0L : safeLong(progress.getWatchedSeconds()));
            row.put("durationSeconds", progress == null ? 0L : safeLong(progress.getDurationSeconds()));
            row.put("progressPercent", progress == null ? new BigDecimal("0.00") : safeDecimal(progress.getProgressPercent()));
            row.put("completed", progress != null && Boolean.TRUE.equals(progress.getCompleted()));
            row.put("lastWatchedAt", progress == null ? null : progress.getLastWatchedAt());
            rows.add(row);
        }
        return rows;
    }

    public List<Map<String, Object>> listLearningProgress(Long studentId) {
        List<StudentLearningProgress> progressList = learningProgressMapper.selectList(new LambdaQueryWrapper<StudentLearningProgress>()
                .eq(StudentLearningProgress::getStudentId, studentId)
                .orderByDesc(StudentLearningProgress::getLastWatchedAt));
        if (progressList.isEmpty()) {
            return List.of();
        }

        Set<Long> resourceIds = progressList.stream().map(StudentLearningProgress::getResourceId).collect(Collectors.toSet());
        Map<Long, CourseResource> resourceMap = courseResourceMapper.selectList(new LambdaQueryWrapper<CourseResource>()
                        .in(CourseResource::getId, resourceIds))
                .stream()
                .collect(Collectors.toMap(CourseResource::getId, item -> item, (a, b) -> a));

        Set<Long> courseIds = progressList.stream().map(StudentLearningProgress::getCourseId).collect(Collectors.toSet());
        Map<Long, String> courseNameMap = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .in(Course::getId, courseIds))
                .stream()
                .collect(Collectors.toMap(Course::getId, Course::getName, (a, b) -> a));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (StudentLearningProgress progress : progressList) {
            CourseResource resource = resourceMap.get(progress.getResourceId());
            if (resource == null) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("resourceId", progress.getResourceId());
            row.put("courseId", progress.getCourseId());
            row.put("courseName", courseNameMap.getOrDefault(progress.getCourseId(), "未知课程"));
            row.put("title", resource.getTitle());
            row.put("fileName", resource.getFileName());
            row.put("watchedSeconds", safeLong(progress.getWatchedSeconds()));
            row.put("durationSeconds", safeLong(progress.getDurationSeconds()));
            row.put("progressPercent", safeDecimal(progress.getProgressPercent()));
            row.put("completed", Boolean.TRUE.equals(progress.getCompleted()));
            row.put("lastWatchedAt", progress.getLastWatchedAt());
            rows.add(row);
        }
        return rows;
    }

    public List<Map<String, Object>> listCourseProgressSummary(Long studentId) {
        User student = mustGetUser(studentId);
        Set<Long> paidCourseIds = orderService.listPaidCourseIds(studentId);
        Set<Long> accessibleCourseIds = buildAccessibleCourseIds(student, paidCourseIds);
        if (accessibleCourseIds.isEmpty()) {
            return List.of();
        }

        List<CourseResource> resources = courseResourceMapper.selectList(new LambdaQueryWrapper<CourseResource>()
                .in(CourseResource::getCourseId, accessibleCourseIds)
                .orderByDesc(CourseResource::getId));
        if (resources.isEmpty()) {
            return List.of();
        }

        Map<Long, String> courseNameMap = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .in(Course::getId, accessibleCourseIds))
                .stream()
                .collect(Collectors.toMap(Course::getId, Course::getName, (a, b) -> a));

        Set<Long> resourceIds = resources.stream().map(CourseResource::getId).collect(Collectors.toSet());
        Map<Long, StudentLearningProgress> progressMap = learningProgressMapper.selectList(new LambdaQueryWrapper<StudentLearningProgress>()
                        .eq(StudentLearningProgress::getStudentId, studentId)
                        .in(StudentLearningProgress::getResourceId, resourceIds))
                .stream()
                .collect(Collectors.toMap(StudentLearningProgress::getResourceId, item -> item, (a, b) -> a));

        Map<Long, List<CourseResource>> resourcesByCourse = resources.stream()
                .collect(Collectors.groupingBy(CourseResource::getCourseId));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map.Entry<Long, List<CourseResource>> entry : resourcesByCourse.entrySet()) {
            Long courseId = entry.getKey();
            List<CourseResource> courseResources = entry.getValue();
            int totalResources = courseResources.size();

            int learnedResources = 0;
            int completedResources = 0;
            long totalWatchedSeconds = 0L;
            BigDecimal totalProgress = BigDecimal.ZERO;
            LocalDateTime lastWatchedAt = null;

            for (CourseResource resource : courseResources) {
                StudentLearningProgress progress = progressMap.get(resource.getId());
                if (progress == null) {
                    continue;
                }

                long watched = safeLong(progress.getWatchedSeconds());
                BigDecimal percent = safeDecimal(progress.getProgressPercent());
                if (watched > 0 || percent.compareTo(BigDecimal.ZERO) > 0) {
                    learnedResources++;
                }
                if (Boolean.TRUE.equals(progress.getCompleted())) {
                    completedResources++;
                }
                totalWatchedSeconds += watched;
                totalProgress = totalProgress.add(percent);
                if (progress.getLastWatchedAt() != null
                        && (lastWatchedAt == null || progress.getLastWatchedAt().isAfter(lastWatchedAt))) {
                    lastWatchedAt = progress.getLastWatchedAt();
                }
            }

            BigDecimal avgProgressPercent = totalResources == 0
                    ? BigDecimal.ZERO
                    : totalProgress.divide(BigDecimal.valueOf(totalResources), 2, RoundingMode.HALF_UP);

            BigDecimal completionPercent = totalResources == 0
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(completedResources)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalResources), 2, RoundingMode.HALF_UP);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("courseId", courseId);
            row.put("courseName", courseNameMap.getOrDefault(courseId, "未知课程"));
            row.put("accessType", paidCourseIds.contains(courseId) ? "PURCHASE" : "VIP");
            row.put("totalResources", totalResources);
            row.put("learnedResources", learnedResources);
            row.put("completedResources", completedResources);
            row.put("totalWatchedSeconds", totalWatchedSeconds);
            row.put("averageProgressPercent", avgProgressPercent);
            row.put("completionPercent", completionPercent);
            row.put("lastWatchedAt", lastWatchedAt);
            rows.add(row);
        }

        rows.sort(Comparator.comparing(
                item -> (LocalDateTime) item.get("lastWatchedAt"),
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return rows;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateLearningProgress(Long studentId,
                                                      Long resourceId,
                                                      LearningProgressUpdateRequest request) {
        CourseResource resource = mustGetResource(resourceId);
        ensurePlayPermission(studentId, resource.getCourseId());

        long watchedSecondsInput = Math.max(0L, request.watchedSeconds() == null ? 0L : request.watchedSeconds());
        long durationSecondsInput = Math.max(0L, request.durationSeconds() == null ? 0L : request.durationSeconds());

        StudentLearningProgress existing = learningProgressMapper.selectOne(new LambdaQueryWrapper<StudentLearningProgress>()
                .eq(StudentLearningProgress::getStudentId, studentId)
                .eq(StudentLearningProgress::getResourceId, resourceId)
                .last("LIMIT 1"));

        LocalDateTime now = LocalDateTime.now();
        long previousWatched = existing == null ? 0L : safeLong(existing.getWatchedSeconds());
        long previousDuration = existing == null ? 0L : safeLong(existing.getDurationSeconds());
        long watchedSeconds = Math.max(previousWatched, watchedSecondsInput);
        long durationSeconds = durationSecondsInput > 0 ? durationSecondsInput : previousDuration;

        if (durationSeconds > 0 && watchedSeconds > durationSeconds) {
            watchedSeconds = durationSeconds;
        }

        BigDecimal progressPercent = durationSeconds <= 0
                ? (existing == null ? new BigDecimal("0.00") : safeDecimal(existing.getProgressPercent()))
                : BigDecimal.valueOf(watchedSeconds)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(durationSeconds), 2, RoundingMode.HALF_UP);

        if (progressPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            progressPercent = BigDecimal.valueOf(100);
        }
        boolean completed = progressPercent.compareTo(BigDecimal.valueOf(100)) >= 0;

        if (existing == null) {
            StudentLearningProgress created = new StudentLearningProgress();
            created.setStudentId(studentId);
            created.setCourseId(resource.getCourseId());
            created.setResourceId(resourceId);
            created.setWatchedSeconds(watchedSeconds);
            created.setDurationSeconds(durationSeconds);
            created.setProgressPercent(progressPercent);
            created.setCompleted(completed);
            created.setLastWatchedAt(now);
            created.setCreatedAt(now);
            created.setUpdatedAt(now);
            learningProgressMapper.insert(created);
        } else {
            existing.setCourseId(resource.getCourseId());
            existing.setWatchedSeconds(watchedSeconds);
            existing.setDurationSeconds(durationSeconds);
            existing.setProgressPercent(progressPercent);
            existing.setCompleted(completed);
            existing.setLastWatchedAt(now);
            existing.setUpdatedAt(now);
            learningProgressMapper.updateById(existing);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("resourceId", resourceId);
        result.put("watchedSeconds", watchedSeconds);
        result.put("durationSeconds", durationSeconds);
        result.put("progressPercent", progressPercent);
        result.put("completed", completed);
        result.put("lastWatchedAt", now);
        return result;
    }

    public CourseResourceService.StoredResource loadResourceForPlay(Long studentId, Long resourceId) {
        CourseResource resource = mustGetResource(resourceId);
        ensurePlayPermission(studentId, resource.getCourseId());
        return buildStoredResource(resource);
    }

    public CourseResourceService.StoredResource loadResourceForDownload(Long studentId, Long resourceId) {
        CourseResource resource = mustGetResource(resourceId);
        if (!orderService.hasPaidOrder(studentId, resource.getCourseId())) {
            throw new BizException(4302, "仅已购买课程允许下载资源");
        }
        return buildStoredResource(resource);
    }

    private void ensurePlayPermission(Long studentId, Long courseId) {
        if (orderService.hasPaidOrder(studentId, courseId)) {
            return;
        }

        User user = mustGetUser(studentId);
        if (!isVipActive(user)) {
            throw new BizException(4308, "请先购买课程或开通VIP后观看");
        }

        Course course = courseMapper.selectById(courseId);
        if (course == null || course.getStatus() != CourseStatus.ONLINE) {
            throw new BizException(4309, "该课程当前不支持VIP观看");
        }
    }

    private Set<Long> buildAccessibleCourseIds(User student, Set<Long> paidCourseIds) {
        Set<Long> result = new HashSet<>(paidCourseIds);
        if (isVipActive(student)) {
            Set<Long> onlineCourseIds = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                            .eq(Course::getStatus, CourseStatus.ONLINE)
                            .select(Course::getId))
                    .stream()
                    .map(Course::getId)
                    .collect(Collectors.toSet());
            result.addAll(onlineCourseIds);
        }
        return result;
    }

    private User mustGetUser(Long studentId) {
        User user = userMapper.selectById(studentId);
        if (user == null) {
            throw new BizException(4005, "用户不存在");
        }
        return user;
    }

    private CourseResource mustGetResource(Long resourceId) {
        CourseResource resource = courseResourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BizException(4304, "课程资源不存在");
        }
        return resource;
    }

    private CourseResourceService.StoredResource buildStoredResource(CourseResource resource) {
        Path path = resolveStoragePath(resource.getStoragePath());
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new BizException(4303, "资源文件不存在");
        }
        return new CourseResourceService.StoredResource(resource, path);
    }

    private Path resolveStoragePath(String storagePath) {
        Path root = Paths.get(courseResourceDir).toAbsolutePath().normalize();
        Path path = Paths.get(storagePath).toAbsolutePath().normalize();
        if (!path.startsWith(root)) {
            throw new BizException(4310, "资源路径非法");
        }
        return path;
    }

    private boolean isVipActive(User user) {
        return user.getVipExpireAt() != null
                && user.getVipExpireAt().isAfter(LocalDateTime.now())
                && user.getVipType() != null
                && !user.getVipType().isBlank()
                && !"NONE".equalsIgnoreCase(user.getVipType());
    }

    private Map<String, Object> toVipStatus(User user) {
        boolean active = isVipActive(user);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("active", active);
        result.put("vipType", active ? user.getVipType() : "NONE");
        result.put("vipExpireAt", user.getVipExpireAt());
        return result;
    }

    private long safeLong(Long value) {
        return value == null ? 0L : Math.max(0L, value);
    }

    private BigDecimal safeDecimal(BigDecimal value) {
        if (value == null) {
            return new BigDecimal("0.00");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
