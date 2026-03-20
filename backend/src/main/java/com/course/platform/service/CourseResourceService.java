package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.dto.TextResourceCreateRequest;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.CourseChapterMapper;
import com.course.platform.mapper.CourseMapper;
import com.course.platform.mapper.CourseResourceMapper;
import com.course.platform.model.Course;
import com.course.platform.model.CourseChapter;
import com.course.platform.model.CourseResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CourseResourceService {

    private static final String RESOURCE_TYPE_FILE = "FILE";
    private static final String RESOURCE_TYPE_TEXT = "TEXT";
    private static final String CONTENT_FORMAT_PLAIN_TEXT = "PLAIN_TEXT";
    private static final String CONTENT_FORMAT_HTML = "HTML";

    private final CourseResourceMapper courseResourceMapper;
    private final CourseMapper courseMapper;
    private final CourseChapterMapper courseChapterMapper;
    private final OrderService orderService;

    @Value("${platform.storage.course-resource-dir:./data/course-resources}")
    private String courseResourceDir;

    @Value("${platform.storage.course-resource-max-size-mb:512}")
    private long courseResourceMaxSizeMb;

    public CourseResourceService(CourseResourceMapper courseResourceMapper,
                                 CourseMapper courseMapper,
                                 CourseChapterMapper courseChapterMapper,
                                 OrderService orderService) {
        this.courseResourceMapper = courseResourceMapper;
        this.courseMapper = courseMapper;
        this.courseChapterMapper = courseChapterMapper;
        this.orderService = orderService;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> uploadResource(Long courseId,
                                              Long operatorId,
                                              Long chapterId,
                                              MultipartFile file,
                                              String title) {
        Course course = mustGetCourse(courseId);
        CourseChapter chapter = mustGetChapterInCourse(courseId, chapterId);

        if (file == null || file.isEmpty()) {
            throw new BizException(4300, "上传文件不能为空");
        }
        validateFileSize(file.getSize());

        String originalFileName = normalizeFileName(file.getOriginalFilename());
        if (originalFileName.isBlank()) {
            originalFileName = "resource.bin";
        }

        Path savedPath = saveFile(courseId, file, originalFileName);

        CourseResource resource = new CourseResource();
        resource.setCourseId(courseId);
        resource.setChapterId(chapter.getId());
        resource.setTitle(resolveTitle(title, originalFileName));
        resource.setFileName(originalFileName);
        resource.setContentType(file.getContentType());
        resource.setFileSize(file.getSize());
        resource.setStoragePath(savedPath.toString());
        resource.setResourceType(RESOURCE_TYPE_FILE);
        resource.setTextContent(null);
        resource.setCreatedBy(operatorId);
        resource.setCreatedAt(LocalDateTime.now());
        resource.setDeleted(0);
        courseResourceMapper.insert(resource);

        return toView(resource, course.getName(), toChapterMeta(chapter), true);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createTextResource(Long courseId,
                                                  Long operatorId,
                                                  TextResourceCreateRequest request) {
        Course course = mustGetCourse(courseId);
        CourseChapter chapter = mustGetChapterInCourse(courseId, request.chapterId());

        String title = request.title().trim();
        String textContent = request.textContent().trim();
        String contentFormat = resolveContentFormat(request.contentFormat());
        String fileName = resolveTextFileName(request.fileName(), title, contentFormat);
        byte[] textBytes = textContent.getBytes(StandardCharsets.UTF_8);
        validateFileSize(textBytes.length);
        Path savedPath = saveBytes(courseId, fileName, textBytes);

        CourseResource resource = new CourseResource();
        resource.setCourseId(courseId);
        resource.setChapterId(chapter.getId());
        resource.setTitle(title);
        resource.setFileName(fileName);
        resource.setContentType(buildTextContentType(contentFormat));
        resource.setFileSize((long) textBytes.length);
        resource.setStoragePath(savedPath.toString());
        resource.setResourceType(RESOURCE_TYPE_TEXT);
        resource.setTextContent(textContent);
        resource.setCreatedBy(operatorId);
        resource.setCreatedAt(LocalDateTime.now());
        resource.setDeleted(0);
        courseResourceMapper.insert(resource);

        return toView(resource, course.getName(), toChapterMeta(chapter), true);
    }

    public List<Map<String, Object>> listCourseResourcesForAdmin(Long courseId) {
        Course course = mustGetCourse(courseId);
        List<CourseResource> resources = courseResourceMapper.selectList(new LambdaQueryWrapper<CourseResource>()
                .eq(CourseResource::getCourseId, courseId)
                .orderByAsc(CourseResource::getChapterId)
                .orderByAsc(CourseResource::getId));
        if (resources.isEmpty()) {
            return List.of();
        }

        Map<Long, ChapterMeta> chapterMap = buildChapterMetaMap(resources.stream()
                .map(CourseResource::getChapterId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));

        return resources.stream()
                .sorted(Comparator
                        .comparing((CourseResource item) -> chapterMap.getOrDefault(item.getChapterId(), ChapterMeta.empty()).sortNo)
                        .thenComparing(CourseResource::getId))
                .map(item -> toView(item, course.getName(), chapterMap.get(item.getChapterId()), true))
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCourseResource(Long courseId, Long resourceId) {
        CourseResource resource = mustGetResource(resourceId);
        if (!Objects.equals(resource.getCourseId(), courseId)) {
            throw new BizException(4301, "资源不属于当前课程");
        }
        courseResourceMapper.deleteById(resourceId);
        deleteFileQuietly(resource.getStoragePath());
    }

    public List<Map<String, Object>> listPurchasedResources(Long studentId) {
        Set<Long> paidCourseIds = orderService.listPaidCourseIds(studentId);
        if (paidCourseIds.isEmpty()) {
            return List.of();
        }

        List<CourseResource> resources = courseResourceMapper.selectList(new LambdaQueryWrapper<CourseResource>()
                .in(CourseResource::getCourseId, paidCourseIds)
                .orderByDesc(CourseResource::getId));
        if (resources.isEmpty()) {
            return List.of();
        }

        Map<Long, String> courseNameMap = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .in(Course::getId, paidCourseIds))
                .stream()
                .collect(Collectors.toMap(Course::getId, Course::getName, (a, b) -> a));

        Map<Long, ChapterMeta> chapterMap = buildChapterMetaMap(resources.stream()
                .map(CourseResource::getChapterId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));

        return resources.stream()
                .map(item -> toView(item,
                        courseNameMap.getOrDefault(item.getCourseId(), "Unknown course"),
                        chapterMap.get(item.getChapterId()),
                        false))
                .toList();
    }

    public StoredResource loadStudentResource(Long studentId, Long resourceId) {
        CourseResource resource = mustGetResource(resourceId);
        if (!orderService.hasPaidOrder(studentId, resource.getCourseId())) {
            throw new BizException(4302, "当前资源未获得课程购买权限");
        }

        Path path = Paths.get(resource.getStoragePath()).toAbsolutePath().normalize();
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new BizException(4303, "资源文件不存在或已损坏");
        }
        return new StoredResource(resource, path);
    }

    private Course mustGetCourse(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(4100, "课程不存在");
        }
        return course;
    }

    private CourseResource mustGetResource(Long resourceId) {
        CourseResource resource = courseResourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BizException(4304, "课程资源不存在");
        }
        return resource;
    }

    private CourseChapter mustGetChapterInCourse(Long courseId, Long chapterId) {
        if (chapterId == null) {
            throw new BizException(4309, "请先选择章节");
        }
        CourseChapter chapter = courseChapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(4310, "章节不存在");
        }
        if (!Objects.equals(chapter.getCourseId(), courseId)) {
            throw new BizException(4311, "章节不属于当前课程");
        }
        return chapter;
    }

    private Path saveFile(Long courseId, MultipartFile file, String originalFileName) {
        try {
            Path root = Paths.get(courseResourceDir).toAbsolutePath().normalize();
            Path courseDir = root.resolve(String.valueOf(courseId)).normalize();
            if (!courseDir.startsWith(root)) {
                throw new BizException(4305, "资源存储根路径非法");
            }
            Files.createDirectories(courseDir);

            String extension = getExtension(originalFileName);
            String savedFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            Path target = courseDir.resolve(savedFileName).normalize();
            if (!target.startsWith(courseDir)) {
                throw new BizException(4306, "上传文件路径非法");
            }

            file.transferTo(target);
            return target;
        } catch (IOException ex) {
            throw new BizException(4307, "文件保存失败: " + ex.getMessage());
        }
    }

    private Path saveBytes(Long courseId, String originalFileName, byte[] bytes) {
        try {
            Path root = Paths.get(courseResourceDir).toAbsolutePath().normalize();
            Path courseDir = root.resolve(String.valueOf(courseId)).normalize();
            if (!courseDir.startsWith(root)) {
                throw new BizException(4305, "资源存储根路径非法");
            }
            Files.createDirectories(courseDir);

            String extension = getExtension(originalFileName);
            String savedFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            Path target = courseDir.resolve(savedFileName).normalize();
            if (!target.startsWith(courseDir)) {
                throw new BizException(4306, "上传文件路径非法");
            }

            Files.write(target, bytes);
            return target;
        } catch (IOException ex) {
            throw new BizException(4307, "文件保存失败: " + ex.getMessage());
        }
    }

    private void deleteFileQuietly(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(storagePath));
        } catch (Exception ignored) {
            // Keep database state as source of truth; file cleanup can be retried offline.
        }
    }

    private String normalizeFileName(String fileName) {
        if (fileName == null) {
            return "";
        }
        String cleaned = fileName.replace("\\", "/");
        int slashIndex = cleaned.lastIndexOf('/');
        return slashIndex >= 0 ? cleaned.substring(slashIndex + 1) : cleaned;
    }

    private String resolveTitle(String title, String originalFileName) {
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        int dotIndex = originalFileName.lastIndexOf('.');
        return dotIndex > 0 ? originalFileName.substring(0, dotIndex) : originalFileName;
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex);
    }

    private String resolveTextFileName(String fileNameInput, String title, String contentFormat) {
        String defaultExtension = CONTENT_FORMAT_HTML.equals(contentFormat) ? ".html" : ".txt";
        String source = (fileNameInput == null || fileNameInput.isBlank()) ? title + defaultExtension : fileNameInput;
        String normalized = normalizeFileName(source);
        if (normalized.isBlank()) {
            normalized = "resource" + defaultExtension;
        }
        normalized = normalized.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (!normalized.contains(".")) {
            normalized = normalized + defaultExtension;
        }
        return normalized;
    }

    private Map<Long, ChapterMeta> buildChapterMetaMap(Set<Long> chapterIds) {
        if (chapterIds == null || chapterIds.isEmpty()) {
            return Map.of();
        }
        return courseChapterMapper.selectList(new LambdaQueryWrapper<CourseChapter>()
                        .in(CourseChapter::getId, chapterIds))
                .stream()
                .collect(Collectors.toMap(
                        CourseChapter::getId,
                        this::toChapterMeta,
                        (a, b) -> a,
                        HashMap::new
                ));
    }

    private ChapterMeta toChapterMeta(CourseChapter chapter) {
        if (chapter == null) {
            return ChapterMeta.empty();
        }
        return new ChapterMeta(
                chapter.getId(),
                chapter.getTitle(),
                chapter.getSortNo() == null ? 0 : chapter.getSortNo()
        );
    }

    private Map<String, Object> toView(CourseResource resource,
                                       String courseName,
                                       ChapterMeta chapterMeta,
                                       boolean includeTextContent) {
        ChapterMeta safeChapter = chapterMeta == null ? ChapterMeta.empty() : chapterMeta;

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", resource.getId());
        row.put("courseId", resource.getCourseId());
        row.put("courseName", courseName);
        row.put("chapterId", resource.getChapterId());
        row.put("chapterTitle", safeChapter.title);
        row.put("chapterSortNo", safeChapter.sortNo);
        row.put("title", resource.getTitle());
        row.put("fileName", resource.getFileName());
        row.put("contentType", resource.getContentType());
        row.put("contentFormat", guessContentFormat(resource.getContentType()));
        row.put("fileSize", resource.getFileSize());
        row.put("resourceType", normalizeResourceType(resource.getResourceType()));
        if (includeTextContent) {
            row.put("textContent", resource.getTextContent());
        }
        row.put("createdBy", resource.getCreatedBy());
        row.put("createdAt", resource.getCreatedAt());
        row.put("playUrl", "/api/student/resources/" + resource.getId() + "/play");
        row.put("downloadUrl", "/api/student/resources/" + resource.getId() + "/download");
        return row;
    }

    private String normalizeResourceType(String type) {
        if (type == null || type.isBlank()) {
            return RESOURCE_TYPE_FILE;
        }
        return type.trim().toUpperCase();
    }

    private String resolveContentFormat(String contentFormat) {
        if (contentFormat == null || contentFormat.isBlank()) {
            return CONTENT_FORMAT_PLAIN_TEXT;
        }
        String normalized = contentFormat.trim().toUpperCase();
        if (CONTENT_FORMAT_HTML.equals(normalized)) {
            return CONTENT_FORMAT_HTML;
        }
        return CONTENT_FORMAT_PLAIN_TEXT;
    }

    private String buildTextContentType(String contentFormat) {
        return CONTENT_FORMAT_HTML.equals(contentFormat)
                ? "text/html;charset=UTF-8"
                : "text/plain;charset=UTF-8";
    }

    private String guessContentFormat(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return CONTENT_FORMAT_PLAIN_TEXT;
        }
        return contentType.toLowerCase().contains("html") ? CONTENT_FORMAT_HTML : CONTENT_FORMAT_PLAIN_TEXT;
    }

    private void validateFileSize(long bytes) {
        long maxBytes = Math.max(courseResourceMaxSizeMb, 1) * 1024L * 1024L;
        if (bytes > maxBytes) {
            throw new BizException(4308, "文件超过上传大小限制，当前最大支持 " + courseResourceMaxSizeMb + " MB");
        }
    }

    private record ChapterMeta(Long id, String title, int sortNo) {
        private static ChapterMeta empty() {
            return new ChapterMeta(null, "", Integer.MAX_VALUE);
        }
    }

    public record StoredResource(CourseResource metadata, Path filePath) {
    }
}
