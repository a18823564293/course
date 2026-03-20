<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">COURSE MANAGEMENT</p>
        <h2>课程资料分开维护，编辑和查看互不打架。</h2>
        <p>先保存课程基础信息，再跳转到内容中心管理章节和资源。</p>
      </div>
      <div class="page-hero-actions">
        <span class="status-pill">课程数 {{ courses.length }}</span>
      </div>
    </section>

    <section class="content-grid">
      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">EDITOR</p>
            <h2>{{ form.id ? '编辑课程' : '新建课程' }}</h2>
          </div>
        </div>
        <el-form label-position="top">
          <el-form-item label="课程名称">
            <el-input v-model="form.name" placeholder="请输入课程名称" />
          </el-form-item>
          <div class="form-grid">
            <el-form-item label="所属分类">
              <el-select v-model="form.categoryId" placeholder="请选择分类">
                <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="课程状态">
              <el-select v-model="form.status">
                <el-option label="草稿" value="DRAFT" />
                <el-option label="上架" value="ONLINE" />
                <el-option label="下架" value="OFFLINE" />
              </el-select>
            </el-form-item>
          </div>
          <el-form-item label="课程价格">
            <el-input-number v-model="form.basePrice" :min="0.01" :step="1" :precision="2" />
          </el-form-item>
          <el-form-item label="课程简介">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入课程简介" />
          </el-form-item>
          <div class="inline-actions">
            <el-button type="primary" @click="saveCourse">{{ form.id ? '保存课程' : '创建课程' }}</el-button>
            <el-button @click="resetForm">重置</el-button>
          </div>
        </el-form>
      </article>

      <article class="glass-panel page-table">
        <div class="toolbar-row">
          <div>
            <p class="section-kicker">LIST</p>
            <h2>课程列表</h2>
          </div>
          <div class="inline-actions">
            <el-input v-model="keyword" placeholder="搜索课程名称" clearable style="width: 220px" />
            <el-button plain @click="loadData">刷新列表</el-button>
          </div>
        </div>
        <el-table :data="filteredCourses" border>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="课程名称" min-width="180" />
          <el-table-column prop="category" label="分类" width="120" />
          <el-table-column label="价格" width="110">
            <template #default="{ row }">￥{{ formatMoney(row.basePrice) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="130">
            <template #default="{ row }">
              <el-select :model-value="row.status" size="small" style="width: 100px" @change="(status) => updateStatus(row.id, status)">
                <el-option label="草稿" value="DRAFT" />
                <el-option label="上架" value="ONLINE" />
                <el-option label="下架" value="OFFLINE" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="230">
            <template #default="{ row }">
              <el-space>
                <el-button size="small" @click="editCourse(row)">编辑</el-button>
                <el-button size="small" type="primary" plain @click="goContent(row.id)">管理内容</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { platformApi } from '../../api/platform'
import { formatMoney } from '../../utils/format'

const router = useRouter()
const keyword = ref('')
const categories = ref([])
const courses = ref([])
const form = reactive({
  id: null,
  name: '',
  categoryId: null,
  basePrice: 99,
  description: '',
  status: 'ONLINE'
})

const filteredCourses = computed(() => {
  const search = keyword.value.trim().toLowerCase()
  if (!search) return courses.value
  return courses.value.filter((item) => String(item.name || '').toLowerCase().includes(search))
})

function resetForm() {
  Object.assign(form, {
    id: null,
    name: '',
    categoryId: categories.value[0]?.id || null,
    basePrice: 99,
    description: '',
    status: 'ONLINE'
  })
}

async function loadData() {
  try {
    const [categoryRows, courseRows] = await Promise.all([
      platformApi.admin.categories(),
      platformApi.admin.courses()
    ])
    categories.value = categoryRows || []
    courses.value = courseRows || []
    if (!form.categoryId) {
      form.categoryId = categories.value[0]?.id || null
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function editCourse(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    categoryId: row.categoryId,
    basePrice: Number(row.basePrice || 0),
    description: row.description || '',
    status: row.status
  })
}

async function saveCourse() {
  if (!form.name.trim()) return ElMessage.warning('请填写课程名称')
  if (!form.categoryId) return ElMessage.warning('请选择课程分类')
  if (!form.description.trim()) return ElMessage.warning('请填写课程简介')

  try {
    const payload = {
      name: form.name.trim(),
      categoryId: form.categoryId,
      basePrice: form.basePrice,
      description: form.description.trim(),
      status: form.status
    }
    if (form.id) {
      await platformApi.admin.updateCourse(form.id, payload)
      ElMessage.success('课程已更新')
    } else {
      await platformApi.admin.createCourse(payload)
      ElMessage.success('课程创建成功')
    }
    resetForm()
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function updateStatus(courseId, status) {
  try {
    await platformApi.admin.updateCourseStatus(courseId, status)
    ElMessage.success('课程状态已更新')
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function goContent(courseId) {
  router.push({ path: '/admin/content', query: { courseId } })
}

onMounted(async () => {
  await loadData()
  resetForm()
})
</script>
