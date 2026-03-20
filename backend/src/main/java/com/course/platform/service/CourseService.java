package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.dto.AgentShelfRequest;
import com.course.platform.dto.AgentShelfUpdateRequest;
import com.course.platform.dto.CourseCategoryUpsertRequest;
import com.course.platform.dto.CourseChapterUpsertRequest;
import com.course.platform.dto.CourseUpsertRequest;
import com.course.platform.enums.CourseStatus;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.AgentCourseMapper;
import com.course.platform.mapper.CourseCategoryMapper;
import com.course.platform.mapper.CourseChapterMapper;
import com.course.platform.mapper.CourseMapper;
import com.course.platform.mapper.CourseResourceMapper;
import com.course.platform.model.AgentCourse;
import com.course.platform.model.Course;
import com.course.platform.model.CourseCategory;
import com.course.platform.model.CourseChapter;
import com.course.platform.model.CourseResource;
import com.course.platform.util.RedisKeys;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final AgentCourseMapper agentCourseMapper;
    private final CourseCategoryMapper courseCategoryMapper;
    private final CourseChapterMapper courseChapterMapper;
    private final CourseResourceMapper courseResourceMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public CourseService(CourseMapper courseMapper,
                         AgentCourseMapper agentCourseMapper,
                         CourseCategoryMapper courseCategoryMapper,
                         CourseChapterMapper courseChapterMapper,
                         CourseResourceMapper courseResourceMapper,
                         StringRedisTemplate stringRedisTemplate,
                         ObjectMapper objectMapper) {
        this.courseMapper = courseMapper;
        this.agentCourseMapper = agentCourseMapper;
        this.courseCategoryMapper = courseCategoryMapper;
        this.courseChapterMapper = courseChapterMapper;
        this.courseResourceMapper = courseResourceMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    public List<Course> listAdminCourses() {
        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .orderByAsc(Course::getId));
        hydrateCategoryName(courses);
        return courses;
    }

    public List<Map<String, Object>> listCategories() {
        return courseCategoryMapper.selectList(new LambdaQueryWrapper<CourseCategory>()
                        .orderByAsc(CourseCategory::getSortNo)
                        .orderByAsc(CourseCategory::getId))
                .stream()
                .map(this::toCategoryView)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createCategory(CourseCategoryUpsertRequest request) {
        String name = request.name().trim();
        ensureCategoryNameUnique(name, null);

        LocalDateTime now = LocalDateTime.now();
        CourseCategory category = new CourseCategory();
        category.setName(name);
        category.setSortNo(normalizeSortNo(request.sortNo()));
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        category.setDeleted(0);
        courseCategoryMapper.insert(category);

        return toCategoryView(category);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateCategory(Long categoryId, CourseCategoryUpsertRequest request) {
        CourseCategory category = mustGetCategory(categoryId);
        String name = request.name().trim();
        ensureCategoryNameUnique(name, categoryId);

        category.setName(name);
        category.setSortNo(normalizeSortNo(request.sortNo()));
        category.setUpdatedAt(LocalDateTime.now());
        courseCategoryMapper.updateById(category);
        return toCategoryView(category);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long categoryId) {
        mustGetCategory(categoryId);

        Long courseCount = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getCategoryId, categoryId));
        if (courseCount != null && courseCount > 0) {
            throw new BizException(4110, "该分类下仍有关联课程，暂时不能删除");
        }
        courseCategoryMapper.deleteById(categoryId);
    }

    public List<Map<String, Object>> listCourseChapters(Long courseId) {
        mustGetCourse(courseId);
        return courseChapterMapper.selectList(new LambdaQueryWrapper<CourseChapter>()
                        .eq(CourseChapter::getCourseId, courseId)
                        .orderByAsc(CourseChapter::getSortNo)
                        .orderByAsc(CourseChapter::getId))
                .stream()
                .map(this::toChapterView)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createCourseChapter(Long courseId, CourseChapterUpsertRequest request) {
        mustGetCourse(courseId);

        LocalDateTime now = LocalDateTime.now();
        CourseChapter chapter = new CourseChapter();
        chapter.setCourseId(courseId);
        chapter.setTitle(request.title().trim());
        chapter.setSortNo(normalizeSortNo(request.sortNo()));
        chapter.setDescription(normalizeBlankToNull(request.description()));
        chapter.setCreatedAt(now);
        chapter.setUpdatedAt(now);
        chapter.setDeleted(0);
        courseChapterMapper.insert(chapter);

        return toChapterView(chapter);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateCourseChapter(Long courseId, Long chapterId, CourseChapterUpsertRequest request) {
        CourseChapter chapter = mustGetChapter(chapterId);
        ensureChapterBelongsCourse(chapter, courseId);

        chapter.setTitle(request.title().trim());
        chapter.setSortNo(normalizeSortNo(request.sortNo()));
        chapter.setDescription(normalizeBlankToNull(request.description()));
        chapter.setUpdatedAt(LocalDateTime.now());
        courseChapterMapper.updateById(chapter);
        return toChapterView(chapter);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<Map<String, Object>> reorderCourseChapters(Long courseId, List<Long> chapterIds) {
        mustGetCourse(courseId);
        if (chapterIds == null || chapterIds.isEmpty()) {
            throw new BizException(4114, "章节排序列表不能为空");
        }

        List<CourseChapter> chapters = courseChapterMapper.selectList(new LambdaQueryWrapper<CourseChapter>()
                .eq(CourseChapter::getCourseId, courseId)
                .orderByAsc(CourseChapter::getSortNo)
                .orderByAsc(CourseChapter::getId));
        if (chapters.size() != chapterIds.size()) {
            throw new BizException(4115, "提交的章节数量与当前课程章节数量不一致");
        }
        if (chapterIds.stream().distinct().count() != chapterIds.size()) {
            throw new BizException(4116, "章节排序列表中包含重复ID");
        }

        Map<Long, CourseChapter> chapterMap = chapters.stream()
                .collect(Collectors.toMap(CourseChapter::getId, item -> item, (a, b) -> a, LinkedHashMap::new));
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < chapterIds.size(); i++) {
            Long chapterId = chapterIds.get(i);
            CourseChapter chapter = chapterMap.get(chapterId);
            if (chapter == null) {
                throw new BizException(4117, "存在不属于当前课程的章节，无法排序");
            }
            chapter.setSortNo(i + 1);
            chapter.setUpdatedAt(now);
            courseChapterMapper.updateById(chapter);
        }
        return listCourseChapters(courseId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCourseChapter(Long courseId, Long chapterId) {
        CourseChapter chapter = mustGetChapter(chapterId);
        ensureChapterBelongsCourse(chapter, courseId);

        Long resourceCount = courseResourceMapper.selectCount(new LambdaQueryWrapper<CourseResource>()
                .eq(CourseResource::getChapterId, chapterId));
        if (resourceCount != null && resourceCount > 0) {
            throw new BizException(4111, "该章节下仍有关联资源，暂时不能删除");
        }

        courseChapterMapper.deleteById(chapterId);
    }

    public Course createCourse(CourseUpsertRequest request) {
        CourseCategory category = resolveCategory(request.categoryId(), request.category());
        LocalDateTime now = LocalDateTime.now();

        Course course = new Course();
        course.setName(request.name().trim());
        course.setCategoryId(category.getId());
        course.setCategory(category.getName());
        course.setDescription(request.description().trim());
        course.setBasePrice(request.basePrice());
        course.setStatus(request.status() == null ? CourseStatus.DRAFT : request.status());
        course.setSalesCount(0L);
        course.setDeleted(0);
        course.setCreatedAt(now);
        course.setUpdatedAt(now);
        courseMapper.insert(course);
        evictHotCourseCache();
        return course;
    }

    public Course updateCourse(Long courseId, CourseUpsertRequest request) {
        Course course = mustGetCourse(courseId);
        CourseCategory category = resolveCategory(request.categoryId(), request.category());

        course.setName(request.name().trim());
        course.setCategoryId(category.getId());
        course.setCategory(category.getName());
        course.setDescription(request.description().trim());
        course.setBasePrice(request.basePrice());
        if (request.status() != null) {
            course.setStatus(request.status());
        }
        course.setUpdatedAt(LocalDateTime.now());
        courseMapper.updateById(course);

        evictCourseCache(courseId);
        evictHotCourseCache();
        return course;
    }

    public Course updateCourseStatus(Long courseId, CourseStatus status) {
        Course course = mustGetCourse(courseId);
        course.setStatus(status);
        course.setUpdatedAt(LocalDateTime.now());
        courseMapper.updateById(course);

        evictCourseCache(courseId);
        evictHotCourseCache();
        return course;
    }

    public void deleteCourse(Long courseId) {
        Course course = mustGetCourse(courseId);
        courseMapper.deleteById(course.getId());
        evictCourseCache(courseId);
        evictHotCourseCache();
    }

    public List<Course> listAvailableForAgent() {
        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, CourseStatus.ONLINE)
                .orderByAsc(Course::getId));
        hydrateCategoryName(courses);
        return courses;
    }

    public AgentCourse upsertAgentCourse(Long agentId, AgentShelfRequest request) {
        Course course = mustGetCourse(request.courseId());
        if (course.getStatus() != CourseStatus.ONLINE) {
            throw new BizException(4101, "课程未上架，代理商不能分销");
        }

        AgentCourse existing = agentCourseMapper.selectOne(new LambdaQueryWrapper<AgentCourse>()
                .eq(AgentCourse::getAgentId, agentId)
                .eq(AgentCourse::getCourseId, request.courseId())
                .last("LIMIT 1"));

        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            AgentCourse item = new AgentCourse();
            item.setAgentId(agentId);
            item.setCourseId(request.courseId());
            item.setSalePrice(request.salePrice());
            item.setEnabled(request.enabled());
            item.setDeleted(0);
            item.setCreatedAt(now);
            item.setUpdatedAt(now);
            agentCourseMapper.insert(item);
            evictHotCourseCache();
            return item;
        }

        existing.setSalePrice(request.salePrice());
        existing.setEnabled(request.enabled());
        existing.setUpdatedAt(now);
        agentCourseMapper.updateById(existing);
        evictHotCourseCache();
        return existing;
    }

    public AgentCourse updateAgentCourse(Long agentId, Long agentCourseId, AgentShelfUpdateRequest request) {
        AgentCourse agentCourse = mustGetAgentCourse(agentCourseId);
        if (!Objects.equals(agentCourse.getAgentId(), agentId)) {
            throw new BizException(4032, "只能修改自己名下的渠道课程");
        }
        agentCourse.setSalePrice(request.salePrice());
        agentCourse.setEnabled(request.enabled());
        agentCourse.setUpdatedAt(LocalDateTime.now());
        agentCourseMapper.updateById(agentCourse);
        evictHotCourseCache();
        return agentCourse;
    }

    public List<Map<String, Object>> listAgentCourses(Long agentId) {
        List<AgentCourse> agentCourses = agentCourseMapper.selectList(new LambdaQueryWrapper<AgentCourse>()
                .eq(AgentCourse::getAgentId, agentId)
                .orderByAsc(AgentCourse::getId));

        if (agentCourses.isEmpty()) {
            return List.of();
        }

        Set<Long> courseIds = agentCourses.stream().map(AgentCourse::getCourseId).collect(Collectors.toSet());
        Map<Long, Course> courseMap = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .in(Course::getId, courseIds))
                .stream()
                .collect(Collectors.toMap(Course::getId, item -> item, (a, b) -> a));
        hydrateCategoryName(courseMap.values().stream().toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (AgentCourse item : agentCourses) {
            Course course = courseMap.get(item.getCourseId());
            Map<String, Object> view = new LinkedHashMap<>();
            view.put("agentCourseId", item.getId());
            view.put("courseId", item.getCourseId());
            view.put("courseName", course == null ? "课程已删除" : course.getName());
            view.put("category", course == null ? "" : course.getCategory());
            view.put("basePrice", course == null ? BigDecimal.ZERO : course.getBasePrice());
            view.put("salePrice", item.getSalePrice());
            view.put("enabled", item.isEnabled());
            view.put("courseStatus", course == null ? CourseStatus.OFFLINE : course.getStatus());
            result.add(view);
        }
        return result;
    }

    public List<Map<String, Object>> listStudentMarketCourses() {
        String cached = stringRedisTemplate.opsForValue().get(RedisKeys.hotCourseList());
        if (cached != null && !cached.isBlank()) {
            try {
                return objectMapper.readValue(cached, new TypeReference<List<Map<String, Object>>>() {
                });
            } catch (Exception ignored) {
                // fallback to db
            }
        }

        List<AgentCourse> agentCourses = agentCourseMapper.selectList(new LambdaQueryWrapper<AgentCourse>()
                .eq(AgentCourse::isEnabled, true));

        if (agentCourses.isEmpty()) {
            return List.of();
        }

        Set<Long> courseIds = agentCourses.stream().map(AgentCourse::getCourseId).collect(Collectors.toSet());
        Map<Long, Course> courseMap = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .in(Course::getId, courseIds)
                        .eq(Course::getStatus, CourseStatus.ONLINE))
                .stream()
                .collect(Collectors.toMap(Course::getId, item -> item, (a, b) -> a));
        hydrateCategoryName(courseMap.values().stream().toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (AgentCourse agentCourse : agentCourses) {
            Course course = courseMap.get(agentCourse.getCourseId());
            if (course == null) {
                continue;
            }
            Map<String, Object> row = new HashMap<>();
            row.put("agentCourseId", agentCourse.getId());
            row.put("courseId", course.getId());
            row.put("courseName", course.getName());
            row.put("description", course.getDescription());
            row.put("category", course.getCategory());
            row.put("price", agentCourse.getSalePrice());
            row.put("agentId", agentCourse.getAgentId());
            row.put("salesCount", course.getSalesCount());
            result.add(row);
        }

        result.sort(Comparator.comparing(item -> Long.parseLong(String.valueOf(item.get("salesCount")))));
        java.util.Collections.reverse(result);

        try {
            stringRedisTemplate.opsForValue().set(
                    RedisKeys.hotCourseList(),
                    objectMapper.writeValueAsString(result),
                    Duration.ofMinutes(10)
            );
        } catch (Exception ignored) {
            // ignore cache write failure
        }
        return result;
    }

    public AgentCourse mustGetAgentCourse(Long agentCourseId) {
        AgentCourse item = agentCourseMapper.selectById(agentCourseId);
        if (item == null) {
            throw new BizException(4102, "渠道课程不存在");
        }
        return item;
    }

    public Course mustGetCourse(Long courseId) {
        String key = RedisKeys.courseDetail(courseId);
        String cached = stringRedisTemplate.opsForValue().get(key);
        if (cached != null && !cached.isBlank()) {
            try {
                return objectMapper.readValue(cached, Course.class);
            } catch (Exception ignored) {
                // fallback to db
            }
        }

        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(4100, "课程不存在");
        }
        hydrateCategoryName(List.of(course));

        try {
            stringRedisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(course), Duration.ofMinutes(30));
        } catch (Exception ignored) {
            // ignore cache write failure
        }
        return course;
    }

    public CourseChapter mustGetChapter(Long chapterId) {
        CourseChapter chapter = courseChapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(4112, "章节不存在");
        }
        return chapter;
    }

    public void ensureChapterBelongsCourse(CourseChapter chapter, Long courseId) {
        if (!Objects.equals(chapter.getCourseId(), courseId)) {
            throw new BizException(4113, "该章节不属于当前课程");
        }
    }

    private Map<String, Object> toCategoryView(CourseCategory category) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", category.getId());
        view.put("name", category.getName());
        view.put("sortNo", category.getSortNo());
        view.put("createdAt", category.getCreatedAt());
        view.put("updatedAt", category.getUpdatedAt());
        return view;
    }

    private Map<String, Object> toChapterView(CourseChapter chapter) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", chapter.getId());
        view.put("courseId", chapter.getCourseId());
        view.put("title", chapter.getTitle());
        view.put("sortNo", chapter.getSortNo());
        view.put("description", chapter.getDescription());
        view.put("createdAt", chapter.getCreatedAt());
        view.put("updatedAt", chapter.getUpdatedAt());
        return view;
    }

    private void ensureCategoryNameUnique(String name, Long excludeId) {
        CourseCategory exists = courseCategoryMapper.selectOne(new LambdaQueryWrapper<CourseCategory>()
                .eq(CourseCategory::getName, name)
                .ne(excludeId != null, CourseCategory::getId, excludeId)
                .last("LIMIT 1"));
        if (exists != null) {
            throw new BizException(4107, "分类名称已存在");
        }
    }

    private int normalizeSortNo(Integer sortNo) {
        if (sortNo == null) {
            return 100;
        }
        return Math.max(0, sortNo);
    }

    private String normalizeBlankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private CourseCategory resolveCategory(Long categoryId, String categoryNameFallback) {
        if (categoryId != null) {
            return mustGetCategory(categoryId);
        }
        if (categoryNameFallback != null && !categoryNameFallback.isBlank()) {
            String name = categoryNameFallback.trim();
            CourseCategory exists = courseCategoryMapper.selectOne(new LambdaQueryWrapper<CourseCategory>()
                    .eq(CourseCategory::getName, name)
                    .last("LIMIT 1"));
            if (exists != null) {
                return exists;
            }

            LocalDateTime now = LocalDateTime.now();
            CourseCategory created = new CourseCategory();
            created.setName(name);
            created.setSortNo(999);
            created.setCreatedAt(now);
            created.setUpdatedAt(now);
            created.setDeleted(0);
            courseCategoryMapper.insert(created);
            return created;
        }
        throw new BizException(4108, "请先选择课程分类");
    }

    private CourseCategory mustGetCategory(Long categoryId) {
        CourseCategory category = courseCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(4109, "课程分类不存在");
        }
        return category;
    }

    private void hydrateCategoryName(List<Course> courses) {
        if (courses == null || courses.isEmpty()) {
            return;
        }
        Set<Long> categoryIds = courses.stream()
                .map(Course::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (categoryIds.isEmpty()) {
            return;
        }
        Map<Long, String> categoryNameMap = courseCategoryMapper.selectList(new LambdaQueryWrapper<CourseCategory>()
                        .in(CourseCategory::getId, categoryIds))
                .stream()
                .collect(Collectors.toMap(CourseCategory::getId, CourseCategory::getName, (a, b) -> a));
        for (Course course : courses) {
            if (course.getCategoryId() == null) {
                continue;
            }
            String name = categoryNameMap.get(course.getCategoryId());
            if (name != null && !name.isBlank()) {
                course.setCategory(name);
            }
        }
    }

    private void evictCourseCache(Long courseId) {
        stringRedisTemplate.delete(RedisKeys.courseDetail(courseId));
    }

    private void evictHotCourseCache() {
        stringRedisTemplate.delete(RedisKeys.hotCourseList());
    }
}
