<template>
  <div class="admin-console">
    <section class="panel">
      <div class="panel-title">管理员看板</div>
      <div class="grid">
        <div class="kpi"><div class="kpi-label">课程总数</div><div class="kpi-value">{{ dashboard.totalCourses || 0 }}</div></div>
        <div class="kpi"><div class="kpi-label">代理商数量</div><div class="kpi-value">{{ dashboard.totalAgents || 0 }}</div></div>
        <div class="kpi"><div class="kpi-label">学员数量</div><div class="kpi-value">{{ dashboard.totalStudents || 0 }}</div></div>
        <div class="kpi"><div class="kpi-label">累计销售额</div><div class="kpi-value">¥{{ formatMoney(dashboard.totalSales) }}</div></div>
      </div>
    </section>

    <section class="panel">
      <div class="toolbar">
        <div>
          <div class="panel-title">课程分类</div>
          <div class="muted">分类会同步到后台课程、代理选品和学员市场。</div>
        </div>
      </div>
      <div class="inline-form">
        <el-input v-model="categoryForm.name" placeholder="例如：AI 实战" />
        <el-input-number v-model="categoryForm.sortNo" :min="0" />
        <el-button type="primary" @click="saveCategory">{{ categoryForm.id ? '保存分类' : '新增分类' }}</el-button>
        <el-button v-if="categoryForm.id" @click="resetCategoryForm">取消</el-button>
      </div>
      <el-table :data="categories" border class="admin-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" min-width="180" />
        <el-table-column prop="sortNo" label="排序" width="80" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-space>
              <el-button size="small" @click="editCategory(row)">编辑</el-button>
              <el-button size="small" type="danger" plain @click="deleteCategory(row)">删除</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="admin-grid">
      <div class="panel">
        <div class="toolbar">
          <div>
            <div class="panel-title">课程资料</div>
            <div class="muted">新建课程或更新课程基础信息。</div>
          </div>
          <el-button plain @click="startCreateCourse">新建课程</el-button>
        </div>
        <el-form label-position="top">
          <el-form-item label="课程名称">
            <el-input v-model="courseForm.name" placeholder="请输入课程名称" />
          </el-form-item>
          <div class="split-2">
            <el-form-item label="课程分类">
              <el-select v-model="courseForm.categoryId" placeholder="请选择分类">
                <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="课程状态">
              <el-select v-model="courseForm.status">
                <el-option label="草稿" value="DRAFT" />
                <el-option label="上架" value="ONLINE" />
                <el-option label="下架" value="OFFLINE" />
              </el-select>
            </el-form-item>
          </div>
          <el-form-item label="课程价格">
            <el-input-number v-model="courseForm.basePrice" :min="0.01" :step="1" :precision="2" />
          </el-form-item>
          <el-form-item label="课程简介">
            <el-input v-model="courseForm.description" type="textarea" :rows="4" placeholder="请输入课程简介" />
          </el-form-item>
          <el-space>
            <el-button type="primary" @click="saveCourse">{{ courseForm.id ? '保存课程' : '创建课程' }}</el-button>
            <el-button @click="resetCourseForm">清空</el-button>
          </el-space>
        </el-form>
      </div>

      <div class="panel">
        <div class="panel-title">课程列表</div>
        <el-table :data="courses" border class="admin-table">
          <el-table-column prop="id" label="ID" width="72" />
          <el-table-column prop="name" label="课程" min-width="170" />
          <el-table-column prop="category" label="分类" width="110" />
          <el-table-column label="价格" width="90">
            <template #default="{ row }">¥{{ formatMoney(row.basePrice) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-select :model-value="row.status" size="small" style="width: 100px" @change="(status) => updateStatus(row.id, status)">
                <el-option label="草稿" value="DRAFT" />
                <el-option label="上架" value="ONLINE" />
                <el-option label="下架" value="OFFLINE" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-space>
                <el-button size="small" @click="editCourse(row)">编辑</el-button>
                <el-button size="small" type="primary" plain @click="selectCourse(row.id)">
                  {{ selectedCourseId === row.id ? '当前课程' : '管理内容' }}
                </el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </section>

    <section class="panel" v-if="selectedCourse">
      <div class="toolbar">
        <div>
          <div class="panel-title">内容工作台</div>
          <div class="muted">当前课程：{{ selectedCourse.name }}</div>
        </div>
        <el-space>
          <el-tag type="success">章节 {{ chapters.length }}</el-tag>
          <el-tag type="info">资源 {{ courseResources.length }}</el-tag>
          <el-button plain @click="refreshCourseWorkspace">刷新</el-button>
        </el-space>
      </div>

      <div class="workspace-grid">
        <div class="panel panel-inner">
          <div class="toolbar">
            <div>
              <div class="panel-title">章节拖拽排序</div>
              <div class="muted">拖动章节卡片，调整完成后统一保存。</div>
            </div>
            <el-space>
              <el-button plain :disabled="!chapterOrderDirty" @click="loadCourseChapters">撤销</el-button>
              <el-button type="primary" :disabled="!chapterOrderDirty" @click="saveChapterOrder">保存顺序</el-button>
            </el-space>
          </div>

          <el-form label-position="top">
            <div class="split-2">
              <el-form-item label="章节标题">
                <el-input v-model="chapterForm.title" placeholder="例如：第一章 导览" />
              </el-form-item>
              <el-form-item label="排序号">
                <el-input-number v-model="chapterForm.sortNo" :min="1" />
              </el-form-item>
            </div>
            <el-form-item label="章节说明">
              <el-input v-model="chapterForm.description" type="textarea" :rows="3" placeholder="请输入章节说明" />
            </el-form-item>
            <el-space>
              <el-button type="primary" @click="saveChapter">{{ chapterForm.id ? '保存章节' : '新增章节' }}</el-button>
              <el-button v-if="chapterForm.id" @click="resetChapterForm">取消</el-button>
            </el-space>
          </el-form>

          <div class="chapter-list" v-if="chapters.length">
            <div
              v-for="chapter in chapters"
              :key="chapter.id"
              class="chapter-item"
              :class="{ active: resourceForm.chapterId === chapter.id }"
              draggable="true"
              @dragstart="onChapterDragStart(chapter)"
              @dragover.prevent
              @drop.prevent="onChapterDrop(chapter)"
              @click="selectChapter(chapter.id)"
            >
              <div class="chapter-handle">⋮⋮</div>
              <div class="chapter-body">
                <div class="chapter-meta">
                  <span>#{{ chapter.sortNo }}</span>
                  <span>{{ chapterResourceCountMap[chapter.id] || 0 }} 个资源</span>
                </div>
                <div class="chapter-title">{{ chapter.title }}</div>
                <div class="chapter-desc">{{ chapter.description || '暂无章节说明' }}</div>
              </div>
              <div class="chapter-actions">
                <el-button text size="small" @click.stop="editChapter(chapter)">编辑</el-button>
                <el-button text type="danger" size="small" @click.stop="deleteChapter(chapter)">删除</el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="当前课程还没有章节" />
        </div>

        <div class="panel panel-inner">
          <div class="panel-title">资源发布</div>
          <el-form label-position="top">
            <div class="split-2">
              <el-form-item label="文件挂载章节">
                <el-select v-model="resourceForm.chapterId" placeholder="请选择章节">
                  <el-option v-for="item in chapters" :key="item.id" :label="item.title" :value="item.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="文件标题（可选）">
                <el-input v-model="resourceForm.title" placeholder="默认使用文件名" />
              </el-form-item>
            </div>
            <el-form-item label="上传文件">
              <el-upload ref="uploadRef" :auto-upload="false" :limit="1" :show-file-list="true" :on-change="handleFileChange">
                <el-button>选择文件</el-button>
              </el-upload>
            </el-form-item>
            <el-progress v-if="uploadPercent > 0" :percentage="uploadPercent" :stroke-width="10" />
            <el-form-item>
              <el-button type="primary" @click="uploadResource">上传文件资源</el-button>
            </el-form-item>

            <div class="divider"></div>

            <div class="split-3">
              <el-form-item label="富文本章节">
                <el-select v-model="textResourceForm.chapterId" placeholder="请选择章节">
                  <el-option v-for="item in chapters" :key="item.id" :label="item.title" :value="item.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="资源标题">
                <el-input v-model="textResourceForm.title" placeholder="例如：章节讲义" />
              </el-form-item>
              <el-form-item label="文件名（可选）">
                <el-input v-model="textResourceForm.fileName" placeholder="例如：chapter-01.html" />
              </el-form-item>
            </div>
            <el-form-item label="富文本内容">
              <QuillEditor v-model:content="textResourceForm.htmlContent" content-type="html" theme="snow" toolbar="full" class="rich-editor" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="createTextResource">发布富文本资源</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <div class="panel panel-inner">
        <div class="panel-title">课程资源列表</div>
        <el-table :data="courseResources" border class="admin-table">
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
      </div>
    </section>

    <section class="panel">
      <div class="toolbar">
        <div>
          <div class="panel-title">代理商权限</div>
          <div class="muted">一键授予完整分销权限。</div>
        </div>
      </div>
      <el-table :data="agents" border class="admin-table">
        <el-table-column prop="agentId" label="ID" width="80" />
        <el-table-column prop="displayName" label="名称" min-width="150" />
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column label="权限" min-width="300">
          <template #default="{ row }">{{ (row.permissions || []).join(', ') || '暂无权限' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="grantAll(row.agentId)">授予完整权限</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="panel">
      <div class="toolbar">
        <div>
          <div class="panel-title">平台订单</div>
          <div class="muted">支持导出订单 CSV。</div>
        </div>
        <el-button type="primary" plain @click="exportOrders">导出 CSV</el-button>
      </div>
      <el-table :data="orders" border class="admin-table">
        <el-table-column prop="orderNo" label="订单号" min-width="170" />
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="studentId" label="学员ID" width="90" />
        <el-table-column prop="agentId" label="代理ID" width="90" />
        <el-table-column label="金额" width="100">
          <template #default="{ row }">¥{{ formatMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" />
        <el-table-column prop="payChannel" label="支付渠道" width="130" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { QuillEditor } from '@vueup/vue-quill'
import { platformApi } from '../api/platform'

const dashboard = reactive({})
const agents = ref([])
const categories = ref([])
const courses = ref([])
const orders = ref([])
const chapters = ref([])
const courseResources = ref([])

const selectedCourseId = ref(null)
const selectedFile = ref(null)
const uploadRef = ref()
const uploadPercent = ref(0)
const chapterOrderDirty = ref(false)
const draggingChapterId = ref(null)

const categoryForm = reactive({ id: null, name: '', sortNo: 100 })
const courseForm = reactive({ id: null, name: '', categoryId: null, description: '', basePrice: 99, status: 'ONLINE' })
const chapterForm = reactive({ id: null, title: '', sortNo: 1, description: '' })
const resourceForm = reactive({ chapterId: null, title: '' })
const textResourceForm = reactive({ chapterId: null, title: '', fileName: '', htmlContent: '' })

const FULL_PERMISSIONS = ['AGENT_COURSE_MANAGE', 'AGENT_ORDER_MANAGE', 'AGENT_STUDENT_VIEW', 'AGENT_DASHBOARD_VIEW']

const selectedCourse = computed(() => courses.value.find((item) => item.id === selectedCourseId.value) || null)
const chapterResourceCountMap = computed(() =>
  courseResources.value.reduce((acc, item) => {
    acc[item.chapterId] = (acc[item.chapterId] || 0) + 1
    return acc
  }, {})
)

function formatMoney(value) {
  const num = Number(value || 0)
  return Number.isNaN(num) ? '0.00' : num.toFixed(2)
}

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

function resetCategoryForm() {
  Object.assign(categoryForm, { id: null, name: '', sortNo: 100 })
}

function resetCourseForm() {
  Object.assign(courseForm, {
    id: null,
    name: '',
    categoryId: categories.value[0]?.id || null,
    description: '',
    basePrice: 99,
    status: 'ONLINE'
  })
}

function resetChapterForm() {
  Object.assign(chapterForm, { id: null, title: '', sortNo: chapters.value.length + 1 || 1, description: '' })
}

function resetTextResourceForm() {
  Object.assign(textResourceForm, { chapterId: resourceForm.chapterId, title: '', fileName: '', htmlContent: '' })
}

function startCreateCourse() {
  resetCourseForm()
}

function editCourse(row) {
  Object.assign(courseForm, {
    id: row.id,
    name: row.name,
    categoryId: row.categoryId,
    description: row.description,
    basePrice: Number(row.basePrice || 0),
    status: row.status
  })
  selectCourse(row.id)
}

function editCategory(row) {
  Object.assign(categoryForm, { id: row.id, name: row.name, sortNo: row.sortNo })
}

function editChapter(row) {
  Object.assign(chapterForm, {
    id: row.id,
    title: row.title,
    sortNo: row.sortNo,
    description: row.description || ''
  })
}

function selectCourse(courseId) {
  selectedCourseId.value = courseId
}

function selectChapter(chapterId) {
  resourceForm.chapterId = chapterId
  textResourceForm.chapterId = chapterId
}

function applyDefaultSelections() {
  if (!categories.value.some((item) => item.id === courseForm.categoryId)) {
    courseForm.categoryId = categories.value[0]?.id || null
  }
  if (!courses.value.some((item) => item.id === selectedCourseId.value)) {
    selectedCourseId.value = courses.value[0]?.id || null
  }
  if (!chapters.value.length) {
    resourceForm.chapterId = null
    textResourceForm.chapterId = null
    return
  }
  if (!chapters.value.some((item) => item.id === resourceForm.chapterId)) {
    resourceForm.chapterId = chapters.value[0].id
  }
  if (!chapters.value.some((item) => item.id === textResourceForm.chapterId)) {
    textResourceForm.chapterId = chapters.value[0].id
  }
}

async function loadBasicData() {
  const [summary, agentRows, courseRows, orderRows, categoryRows] = await Promise.all([
    platformApi.admin.dashboard(),
    platformApi.admin.agents(),
    platformApi.admin.courses(),
    platformApi.admin.orders(),
    platformApi.admin.categories()
  ])
  Object.assign(dashboard, summary || {})
  agents.value = agentRows || []
  courses.value = courseRows || []
  orders.value = orderRows || []
  categories.value = categoryRows || []
  applyDefaultSelections()
  if (!courseForm.id) resetCourseForm()
}

async function loadCourseChapters() {
  if (!selectedCourseId.value) {
    chapters.value = []
    courseResources.value = []
    return
  }
  const data = await platformApi.admin.courseChapters(selectedCourseId.value)
  chapters.value = (data || []).slice().sort((a, b) => Number(a.sortNo || 0) - Number(b.sortNo || 0))
  chapterOrderDirty.value = false
  applyDefaultSelections()
  resetChapterForm()
}

async function loadCourseResources() {
  if (!selectedCourseId.value) {
    courseResources.value = []
    return
  }
  courseResources.value = await platformApi.admin.courseResources(selectedCourseId.value)
}

async function refreshCourseWorkspace() {
  if (!selectedCourseId.value) return
  await Promise.all([loadCourseChapters(), loadCourseResources()])
}

async function saveCategory() {
  if (!categoryForm.name.trim()) return ElMessage.warning('请填写分类名称')
  try {
    const payload = { name: categoryForm.name.trim(), sortNo: categoryForm.sortNo }
    if (categoryForm.id) {
      await platformApi.admin.updateCategory(categoryForm.id, payload)
      ElMessage.success('分类已更新')
    } else {
      await platformApi.admin.createCategory(payload)
      ElMessage.success('分类创建成功')
    }
    resetCategoryForm()
    await loadBasicData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function deleteCategory(row) {
  try {
    await ElMessageBox.confirm(`确认删除分类【${row.name}】吗？`, '删除确认', { type: 'warning' })
    await platformApi.admin.deleteCategory(row.id)
    ElMessage.success('分类已删除')
    await loadBasicData()
  } catch (err) {
    if (err?.message && err.message !== 'cancel') ElMessage.error(err.message)
  }
}

async function saveCourse() {
  if (!courseForm.name.trim()) return ElMessage.warning('请填写课程名称')
  if (!courseForm.categoryId) return ElMessage.warning('请先选择课程分类')
  if (!courseForm.description.trim()) return ElMessage.warning('请填写课程简介')

  try {
    const payload = {
      name: courseForm.name.trim(),
      categoryId: courseForm.categoryId,
      description: courseForm.description.trim(),
      basePrice: courseForm.basePrice,
      status: courseForm.status
    }
    const result = courseForm.id
      ? await platformApi.admin.updateCourse(courseForm.id, payload)
      : await platformApi.admin.createCourse(payload)
    ElMessage.success(courseForm.id ? '课程已更新' : '课程创建成功')
    await loadBasicData()
    if (result?.id) selectCourse(result.id)
    editCourse(result || payload)
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function updateStatus(courseId, status) {
  try {
    await platformApi.admin.updateCourseStatus(courseId, status)
    ElMessage.success('课程状态已更新')
    await loadBasicData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function saveChapter() {
  if (!selectedCourseId.value) return ElMessage.warning('请先选择课程')
  if (!chapterForm.title.trim()) return ElMessage.warning('请填写章节标题')
  const payload = { title: chapterForm.title.trim(), sortNo: chapterForm.sortNo, description: chapterForm.description?.trim() || '' }
  try {
    if (chapterForm.id) {
      await platformApi.admin.updateCourseChapter(selectedCourseId.value, chapterForm.id, payload)
      ElMessage.success('章节已更新')
    } else {
      await platformApi.admin.createCourseChapter(selectedCourseId.value, payload)
      ElMessage.success('章节创建成功')
    }
    await refreshCourseWorkspace()
    resetChapterForm()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function deleteChapter(row) {
  try {
    await ElMessageBox.confirm(`确认删除章节【${row.title}】吗？`, '删除确认', { type: 'warning' })
    await platformApi.admin.deleteCourseChapter(selectedCourseId.value, row.id)
    ElMessage.success('章节已删除')
    await refreshCourseWorkspace()
  } catch (err) {
    if (err?.message && err.message !== 'cancel') ElMessage.error(err.message)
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
    applyDefaultSelections()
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
  if (resourceForm.title?.trim()) formData.append('title', resourceForm.title.trim())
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
    await ElMessageBox.confirm(`确认删除资源【${row.title}】吗？`, '删除确认', { type: 'warning' })
    await platformApi.admin.deleteCourseResource(selectedCourseId.value, row.id)
    ElMessage.success('资源已删除')
    await loadCourseResources()
  } catch (err) {
    if (err?.message && err.message !== 'cancel') ElMessage.error(err.message)
  }
}

async function grantAll(agentId) {
  try {
    await platformApi.admin.assignPermissions(agentId, { permissionCodes: FULL_PERMISSIONS })
    ElMessage.success('代理商权限已更新')
    await loadBasicData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function extractFileName(disposition = '') {
  const utf8Match = disposition.match(/filename\*=UTF-8''([^;]+)/i)
  if (utf8Match?.[1]) {
    try { return decodeURIComponent(utf8Match[1]) } catch { return utf8Match[1] }
  }
  const plainMatch = disposition.match(/filename="?([^";]+)"?/i)
  return plainMatch?.[1] || ''
}

async function exportOrders() {
  try {
    const response = await platformApi.admin.exportOrdersBlob()
    const fileName = extractFileName(response.headers['content-disposition'] || '') || 'admin-orders.csv'
    const blobUrl = URL.createObjectURL(response.data)
    const anchor = document.createElement('a')
    anchor.href = blobUrl
    anchor.download = fileName
    document.body.appendChild(anchor)
    anchor.click()
    document.body.removeChild(anchor)
    URL.revokeObjectURL(blobUrl)
    ElMessage.success('订单导出成功')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

watch(selectedCourseId, async (value) => {
  if (!value) {
    chapters.value = []
    courseResources.value = []
    return
  }
  await refreshCourseWorkspace()
  const course = courses.value.find((item) => item.id === value)
  if (course) editCourse(course)
})

onMounted(async () => {
  try {
    await loadBasicData()
    if (selectedCourseId.value) await refreshCourseWorkspace()
  } catch (err) {
    ElMessage.error(err.message)
  }
})
</script>

<style scoped>
.admin-console { display: grid; gap: 16px; }
.toolbar { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; margin-bottom: 12px; }
.muted { color: #8ca4bf; font-size: 13px; line-height: 1.6; }
.admin-grid, .workspace-grid { display: grid; grid-template-columns: minmax(320px, 420px) minmax(0, 1fr); gap: 16px; }
.panel-inner { margin-bottom: 0; background: rgba(8, 15, 25, 0.72); }
.inline-form { display: grid; grid-template-columns: minmax(220px, 1fr) 130px auto auto; gap: 12px; margin-bottom: 14px; }
.split-2 { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; }
.split-3 { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; }
.chapter-list { display: grid; gap: 10px; margin-top: 12px; }
.chapter-item { display: grid; grid-template-columns: 28px minmax(0, 1fr) auto; gap: 12px; align-items: center; padding: 14px; border-radius: 14px; border: 1px solid rgba(123, 155, 189, 0.22); background: linear-gradient(150deg, rgba(13, 22, 35, 0.95), rgba(9, 17, 28, 0.86)); cursor: move; }
.chapter-item.active { border-color: rgba(120, 183, 255, 0.62); }
.chapter-handle { color: #83a6cb; text-align: center; font-size: 18px; }
.chapter-meta { display: flex; justify-content: space-between; gap: 12px; color: #89a8c8; font-size: 12px; }
.chapter-title { margin-top: 4px; color: #e3effb; font-weight: 700; }
.chapter-desc { margin-top: 6px; color: #8ca4bf; font-size: 13px; line-height: 1.6; }
.chapter-actions { display: flex; flex-direction: column; align-items: flex-end; }
.divider { height: 1px; margin: 10px 0 16px; background: rgba(123, 155, 189, 0.18); }
.rich-editor { width: 100%; }
.admin-table { --el-table-bg-color: rgba(12, 20, 32, 0.82); --el-table-tr-bg-color: rgba(12, 20, 32, 0.82); --el-table-row-hover-bg-color: rgba(108, 148, 192, 0.16); --el-table-header-bg-color: rgba(17, 27, 42, 0.95); --el-table-text-color: #d8e7f6; --el-table-header-text-color: #93b1cf; --el-table-border-color: rgba(123, 155, 189, 0.28); border-radius: 12px; overflow: hidden; }
.admin-console :deep(.el-input__wrapper), .admin-console :deep(.el-textarea__inner), .admin-console :deep(.el-select__wrapper), .admin-console :deep(.el-input-number__wrapper) { background: rgba(9, 16, 28, 0.86); box-shadow: 0 0 0 1px rgba(123, 155, 189, 0.28) inset; }
.admin-console :deep(.el-form-item__label) { color: #9ab4cf; }
.admin-console :deep(.el-button) { transition: transform 0.2s ease, box-shadow 0.2s ease; }
.admin-console :deep(.el-button:hover) { transform: translateY(-1px); }
:deep(.rich-editor .ql-toolbar.ql-snow), :deep(.rich-editor .ql-container.ql-snow) { border-color: rgba(123, 155, 189, 0.28); }
:deep(.rich-editor .ql-toolbar.ql-snow) { background: rgba(11, 18, 28, 0.88); border-top-left-radius: 12px; border-top-right-radius: 12px; }
:deep(.rich-editor .ql-container.ql-snow) { min-height: 260px; background: rgba(8, 15, 24, 0.92); border-bottom-left-radius: 12px; border-bottom-right-radius: 12px; }
:deep(.rich-editor .ql-editor) { color: #d7e7f7; }
:deep(.rich-editor .ql-editor.ql-blank::before) { color: #67819e; }
@media (max-width: 1180px) { .admin-grid, .workspace-grid { grid-template-columns: 1fr; } }
@media (max-width: 860px) { .inline-form, .split-2, .split-3 { grid-template-columns: 1fr; } }
</style>
