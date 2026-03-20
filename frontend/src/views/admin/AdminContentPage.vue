<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">CONTENT CENTER</p>
        <h2>内容编辑从课程资料页独立出来，工作区终于清爽了。</h2>
        <p>先选择课程，再管理章节排序、文件资源和富文本内容。这样内容团队不用再在课程列表里反复横跳。</p>
      </div>
      <div class="page-hero-actions">
        <el-select v-model="selectedCourseId" placeholder="请选择课程" style="width: 260px">
          <el-option v-for="item in courses" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-button type="primary" :disabled="!selectedCourseId" @click="refreshWorkspace">刷新工作区</el-button>
      </div>
    </section>

    <section v-if="selectedCourse" class="stats-grid">
      <article class="stat-card">
        <p>当前课程</p>
        <strong>{{ selectedCourse.name }}</strong>
      </article>
      <article class="stat-card">
        <p>章节数</p>
        <strong>{{ chapters.length }}</strong>
      </article>
      <article class="stat-card">
        <p>资源数</p>
        <strong>{{ courseResources.length }}</strong>
      </article>
      <article class="stat-card">
        <p>课程状态</p>
        <strong>{{ selectedCourse.status }}</strong>
      </article>
    </section>

    <section v-if="selectedCourse" class="content-grid">
      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">CHAPTERS</p>
            <h2>{{ chapterForm.id ? '编辑章节' : '新增章节' }}</h2>
          </div>
          <div class="inline-actions">
            <el-button plain :disabled="!chapterOrderDirty" @click="loadCourseChapters">撤销排序</el-button>
            <el-button type="primary" :disabled="!chapterOrderDirty" @click="saveChapterOrder">保存顺序</el-button>
          </div>
        </div>
        <el-form label-position="top">
          <div class="form-grid">
            <el-form-item label="章节标题">
              <el-input v-model="chapterForm.title" placeholder="例如：第一章 课程导览" />
            </el-form-item>
            <el-form-item label="排序值">
              <el-input-number v-model="chapterForm.sortNo" :min="1" />
            </el-form-item>
          </div>
          <el-form-item label="章节说明">
            <el-input v-model="chapterForm.description" type="textarea" :rows="3" placeholder="填写本章简介" />
          </el-form-item>
          <div class="inline-actions">
            <el-button type="primary" @click="saveChapter">{{ chapterForm.id ? '保存章节' : '创建章节' }}</el-button>
            <el-button @click="resetChapterForm">重置</el-button>
          </div>
        </el-form>

        <div class="chapter-stack" v-if="chapters.length">
          <div
            v-for="chapter in chapters"
            :key="chapter.id"
            class="chapter-card"
            :class="{ 'chapter-card--active': resourceForm.chapterId === chapter.id }"
            draggable="true"
            @click="selectChapter(chapter.id)"
            @dragstart="onChapterDragStart(chapter)"
            @dragover.prevent
            @drop.prevent="onChapterDrop(chapter)"
          >
            <div class="chapter-card__meta">
              <span>#{{ chapter.sortNo }}</span>
              <span>{{ chapterResourceCountMap[chapter.id] || 0 }} 个资源</span>
            </div>
            <strong>{{ chapter.title }}</strong>
            <p>{{ chapter.description || '暂无章节说明' }}</p>
            <div class="chapter-card__actions">
              <el-button text size="small" @click.stop="editChapter(chapter)">编辑</el-button>
              <el-button text size="small" type="danger" @click.stop="deleteChapter(chapter)">删除</el-button>
            </div>
          </div>
        </div>
        <div v-else class="placeholder-box" style="min-height: 180px">
          <p>当前课程还没有章节，先创建一个吧。</p>
        </div>
      </article>

      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">RESOURCES</p>
            <h2>上传文件与富文本内容</h2>
          </div>
        </div>

        <el-form label-position="top">
          <div class="form-grid">
            <el-form-item label="挂载章节">
              <el-select v-model="resourceForm.chapterId" placeholder="请选择章节">
                <el-option v-for="item in chapters" :key="item.id" :label="item.title" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="资源标题">
              <el-input v-model="resourceForm.title" placeholder="不填则默认使用文件名" />
            </el-form-item>
          </div>
          <el-form-item label="上传文件">
            <el-upload
              ref="uploadRef"
              :auto-upload="false"
              :limit="1"
              :show-file-list="true"
              :on-change="handleFileChange"
            >
              <el-button>选择文件</el-button>
            </el-upload>
          </el-form-item>
          <el-progress v-if="uploadPercent > 0" :percentage="uploadPercent" :stroke-width="10" />
          <el-button type="primary" @click="uploadResource">上传文件资源</el-button>
        </el-form>

        <hr class="section-divider" />

        <el-form label-position="top">
          <div class="form-grid">
            <el-form-item label="富文本章节">
              <el-select v-model="textResourceForm.chapterId" placeholder="请选择章节">
                <el-option v-for="item in chapters" :key="item.id" :label="item.title" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="资源标题">
              <el-input v-model="textResourceForm.title" placeholder="例如：章节讲义" />
            </el-form-item>
          </div>
          <el-form-item label="文件名（可选）">
            <el-input v-model="textResourceForm.fileName" placeholder="例如 chapter-01.html" />
          </el-form-item>
          <el-form-item label="富文本内容">
            <QuillEditor
              v-model:content="textResourceForm.htmlContent"
              content-type="html"
              theme="snow"
              toolbar="full"
              class="editor-surface"
            />
          </el-form-item>
          <div class="inline-actions">
            <el-button type="primary" @click="createTextResource">发布富文本资源</el-button>
            <el-button @click="resetTextResourceForm">重置内容</el-button>
          </div>
        </el-form>
      </article>
    </section>

    <section v-if="selectedCourse" class="glass-panel page-table" style="margin-top: 18px">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">RESOURCE LIST</p>
          <h2>课程资源列表</h2>
        </div>
        <el-button plain @click="loadCourseResources">刷新资源</el-button>
      </div>
      <el-table :data="courseResources" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="chapterTitle" label="章节" min-width="140" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            {{ row.resourceType === 'TEXT' ? (row.contentFormat === 'HTML' ? '富文本' : '文本') : '文件' }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="fileName" label="文件名" min-width="220" />
        <el-table-column label="预览" min-width="220">
          <template #default="{ row }">{{ textPreview(row) }}</template>
        </el-table-column>
        <el-table-column label="大小" width="120">
          <template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="danger" plain size="small" @click="deleteResource(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section v-else class="glass-panel">
      <div class="placeholder-box">
        <h3>先选择一门课程</h3>
        <p>选中课程后，这里会显示对应的章节、资源和富文本内容编辑区。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { QuillEditor } from '@vueup/vue-quill'
import { platformApi } from '../../api/platform'

const route = useRoute()
const router = useRouter()

const courses = ref([])
const selectedCourseId = ref(null)
const chapters = ref([])
const courseResources = ref([])
const selectedFile = ref(null)
const uploadRef = ref()
const uploadPercent = ref(0)
const draggingChapterId = ref(null)
const chapterOrderDirty = ref(false)

const chapterForm = reactive({
  id: null,
  title: '',
  sortNo: 1,
  description: ''
})

const resourceForm = reactive({
  chapterId: null,
  title: ''
})

const textResourceForm = reactive({
  chapterId: null,
  title: '',
  fileName: '',
  htmlContent: ''
})

const selectedCourse = computed(() => courses.value.find((item) => item.id === selectedCourseId.value) || null)
const chapterResourceCountMap = computed(() =>
  courseResources.value.reduce((acc, item) => {
    acc[item.chapterId] = (acc[item.chapterId] || 0) + 1
    return acc
  }, {})
)

function formatFileSize(bytes) {
  const value = Number(bytes || 0)
  if (!value) return '0 B'
  if (value < 1024) return `${value} B`
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(1)} KB`
  return `${(value / 1024 / 1024).toFixed(1)} MB`
}

function stripHtml(html = '') {
  return html
    .replace(/<style[\s\S]*?<\/style>/gi, ' ')
    .replace(/<script[\s\S]*?<\/script>/gi, ' ')
    .replace(/<[^>]+>/g, ' ')
    .replace(/&nbsp;/gi, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}

function textPreview(row) {
  if (row.resourceType !== 'TEXT') return '-'
  const text = row.contentFormat === 'HTML' ? stripHtml(row.textContent || '') : String(row.textContent || '').trim()
  if (!text) return '空文本'
  return text.length > 70 ? `${text.slice(0, 70)}...` : text
}

function resetChapterForm() {
  Object.assign(chapterForm, {
    id: null,
    title: '',
    sortNo: chapters.value.length + 1 || 1,
    description: ''
  })
}

function resetTextResourceForm() {
  Object.assign(textResourceForm, {
    chapterId: resourceForm.chapterId,
    title: '',
    fileName: '',
    htmlContent: ''
  })
}

function applyChapterDefaults() {
  const firstChapterId = chapters.value[0]?.id || null
  if (!chapters.value.some((item) => item.id === resourceForm.chapterId)) {
    resourceForm.chapterId = firstChapterId
  }
  if (!chapters.value.some((item) => item.id === textResourceForm.chapterId)) {
    textResourceForm.chapterId = firstChapterId
  }
}

function resolveRouteCourseId() {
  const queryId = Number(route.query.courseId)
  if (!Number.isNaN(queryId) && courses.value.some((item) => item.id === queryId)) {
    return queryId
  }
  return courses.value[0]?.id || null
}

async function loadCourses() {
  try {
    courses.value = await platformApi.admin.courses()
    const nextCourseId = resolveRouteCourseId()
    if (nextCourseId !== selectedCourseId.value) {
      selectedCourseId.value = nextCourseId
    } else if (nextCourseId) {
      await refreshWorkspace()
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function loadCourseChapters() {
  if (!selectedCourseId.value) {
    chapters.value = []
    return
  }
  const data = await platformApi.admin.courseChapters(selectedCourseId.value)
  chapters.value = (data || []).slice().sort((a, b) => Number(a.sortNo || 0) - Number(b.sortNo || 0))
  chapterOrderDirty.value = false
  applyChapterDefaults()
  resetChapterForm()
}

async function loadCourseResources() {
  if (!selectedCourseId.value) {
    courseResources.value = []
    return
  }
  courseResources.value = await platformApi.admin.courseResources(selectedCourseId.value)
}

async function refreshWorkspace() {
  if (!selectedCourseId.value) return
  try {
    await Promise.all([loadCourseChapters(), loadCourseResources()])
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function selectChapter(chapterId) {
  resourceForm.chapterId = chapterId
  textResourceForm.chapterId = chapterId
}

function editChapter(row) {
  Object.assign(chapterForm, {
    id: row.id,
    title: row.title,
    sortNo: row.sortNo,
    description: row.description || ''
  })
}

async function saveChapter() {
  if (!selectedCourseId.value) return ElMessage.warning('请先选择课程')
  if (!chapterForm.title.trim()) return ElMessage.warning('请填写章节标题')

  const payload = {
    title: chapterForm.title.trim(),
    sortNo: chapterForm.sortNo,
    description: chapterForm.description?.trim() || ''
  }

  try {
    if (chapterForm.id) {
      await platformApi.admin.updateCourseChapter(selectedCourseId.value, chapterForm.id, payload)
      ElMessage.success('章节已更新')
    } else {
      await platformApi.admin.createCourseChapter(selectedCourseId.value, payload)
      ElMessage.success('章节创建成功')
    }
    await loadCourseChapters()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function deleteChapter(row) {
  try {
    await ElMessageBox.confirm(`确认删除章节“${row.title}”吗？`, '删除确认', { type: 'warning' })
    await platformApi.admin.deleteCourseChapter(selectedCourseId.value, row.id)
    ElMessage.success('章节已删除')
    await refreshWorkspace()
  } catch (err) {
    if (err?.message && err.message !== 'cancel') {
      ElMessage.error(err.message)
    }
  }
}

function onChapterDragStart(chapter) {
  draggingChapterId.value = chapter.id
}

function onChapterDrop(target) {
  if (!draggingChapterId.value || draggingChapterId.value === target.id) return
  const next = chapters.value.slice()
  const from = next.findIndex((item) => item.id === draggingChapterId.value)
  const to = next.findIndex((item) => item.id === target.id)
  if (from < 0 || to < 0) return
  const [moved] = next.splice(from, 1)
  next.splice(to, 0, moved)
  chapters.value = next.map((item, index) => ({ ...item, sortNo: index + 1 }))
  chapterOrderDirty.value = true
  draggingChapterId.value = null
}

async function saveChapterOrder() {
  if (!selectedCourseId.value || !chapterOrderDirty.value) return
  try {
    chapters.value = await platformApi.admin.reorderCourseChapters(selectedCourseId.value, {
      chapterIds: chapters.value.map((item) => item.id)
    })
    chapterOrderDirty.value = false
    applyChapterDefaults()
    ElMessage.success('章节顺序已保存')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function handleFileChange(file) {
  selectedFile.value = file.raw || null
  uploadPercent.value = 0
}

async function uploadResource() {
  if (!selectedCourseId.value) return ElMessage.warning('请先选择课程')
  if (!resourceForm.chapterId) return ElMessage.warning('请先选择章节')
  if (!selectedFile.value) return ElMessage.warning('请先选择文件')

  const formData = new FormData()
  formData.append('chapterId', String(resourceForm.chapterId))
  formData.append('file', selectedFile.value)
  if (resourceForm.title?.trim()) {
    formData.append('title', resourceForm.title.trim())
  }

  try {
    await platformApi.admin.uploadCourseResource(selectedCourseId.value, formData, {
      onUploadProgress: (event) => {
        if (!event.total) return
        uploadPercent.value = Math.min(100, Math.round((event.loaded / event.total) * 100))
      }
    })
    ElMessage.success('文件资源上传成功')
    resourceForm.title = ''
    selectedFile.value = null
    uploadPercent.value = 0
    uploadRef.value?.clearFiles()
    await loadCourseResources()
  } catch (err) {
    uploadPercent.value = 0
    ElMessage.error(err.message)
  }
}

async function createTextResource() {
  if (!selectedCourseId.value) return ElMessage.warning('请先选择课程')
  if (!textResourceForm.chapterId) return ElMessage.warning('请先选择章节')
  if (!textResourceForm.title.trim()) return ElMessage.warning('请填写资源标题')
  if (!stripHtml(textResourceForm.htmlContent).trim()) return ElMessage.warning('请填写富文本内容')

  try {
    await platformApi.admin.createTextResource(selectedCourseId.value, {
      chapterId: textResourceForm.chapterId,
      title: textResourceForm.title.trim(),
      fileName: textResourceForm.fileName?.trim() || null,
      textContent: textResourceForm.htmlContent,
      contentFormat: 'HTML'
    })
    ElMessage.success('富文本资源发布成功')
    resetTextResourceForm()
    await loadCourseResources()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function deleteResource(row) {
  try {
    await ElMessageBox.confirm(`确认删除资源“${row.title}”吗？`, '删除确认', { type: 'warning' })
    await platformApi.admin.deleteCourseResource(selectedCourseId.value, row.id)
    ElMessage.success('资源已删除')
    await loadCourseResources()
  } catch (err) {
    if (err?.message && err.message !== 'cancel') {
      ElMessage.error(err.message)
    }
  }
}

watch(
  () => route.query.courseId,
  (value) => {
    const queryId = Number(value)
    if (!Number.isNaN(queryId) && queryId !== selectedCourseId.value && courses.value.some((item) => item.id === queryId)) {
      selectedCourseId.value = queryId
    }
  }
)

watch(selectedCourseId, async (value, oldValue) => {
  if (value === oldValue) return
  if (!value) {
    chapters.value = []
    courseResources.value = []
    if (route.query.courseId) {
      router.replace({ path: '/admin/content' })
    }
    return
  }
  if (String(route.query.courseId || '') !== String(value)) {
    router.replace({ path: '/admin/content', query: { courseId: value } })
  }
  await refreshWorkspace()
})

onMounted(loadCourses)
</script>

<style scoped>
.chapter-stack {
  display: grid;
  gap: 12px;
  margin-top: 18px;
}

.chapter-card {
  padding: 16px;
  border-radius: 18px;
  border: 1px solid rgba(24, 49, 76, 0.1);
  background: rgba(255, 255, 255, 0.72);
  cursor: pointer;
}

.chapter-card--active {
  border-color: rgba(63, 111, 149, 0.34);
  background: rgba(231, 241, 249, 0.9);
}

.chapter-card__meta,
.chapter-card__actions {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: #617487;
  font-size: 13px;
}

.chapter-card strong {
  display: block;
  margin-top: 10px;
  color: #10263a;
}

.chapter-card p {
  margin: 8px 0 0;
  color: #5c7083;
  line-height: 1.6;
}

.chapter-card__actions {
  margin-top: 12px;
}

.section-divider {
  margin: 20px 0;
  border: 0;
  border-top: 1px solid rgba(24, 49, 76, 0.08);
}

.editor-surface {
  min-height: 260px;
}
</style>
