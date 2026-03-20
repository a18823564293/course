<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">AGENT COURSES</p>
        <h2>把选品和我的货架分开看，操作更顺手。</h2>
        <p>先从可选课程里上架，再在下方查看已经挂到渠道里的课程。</p>
      </div>
    </section>

    <section v-if="canCourseManage" class="content-grid">
      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">PUBLISH</p>
            <h2>选择课程上架</h2>
          </div>
        </div>
        <el-form label-position="top">
          <el-form-item label="课程">
            <el-select v-model="shelfForm.courseId" placeholder="选择课程">
              <el-option
                v-for="item in availableCourses"
                :key="item.id"
                :label="`${item.name}（¥${item.basePrice}）`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="渠道售价">
            <el-input-number v-model="shelfForm.salePrice" :min="1" />
          </el-form-item>
          <el-form-item label="状态">
            <el-switch v-model="shelfForm.enabled" active-text="上架" inactive-text="下架" />
          </el-form-item>
          <el-button type="primary" @click="shelfCourse">保存货架</el-button>
        </el-form>
      </article>

      <article class="glass-panel page-table">
        <div class="toolbar-row">
          <div>
            <p class="section-kicker">SHELF</p>
            <h2>我的上架课程</h2>
          </div>
          <el-button plain @click="loadData">刷新列表</el-button>
        </div>
        <el-table :data="myCourses" border>
          <el-table-column prop="agentCourseId" label="渠道课程 ID" width="130" />
          <el-table-column prop="courseName" label="课程" min-width="180" />
          <el-table-column prop="salePrice" label="渠道售价" width="120" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">{{ row.enabled ? '上架' : '下架' }}</template>
          </el-table-column>
        </el-table>
      </article>
    </section>

    <section v-else class="glass-panel">
      <div class="placeholder-box">
        <h3>当前账号没有课程货架权限</h3>
        <p>请联系管理员授予 `AGENT_COURSE_MANAGE`。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { platformApi } from '../../api/platform'

const auth = useAuthStore()
const availableCourses = ref([])
const myCourses = ref([])
const shelfForm = reactive({
  courseId: null,
  salePrice: 99,
  enabled: true
})

const canCourseManage = computed(() => (auth.user?.permissions || []).includes('AGENT_COURSE_MANAGE'))

async function loadData() {
  if (!canCourseManage.value) return
  try {
    const [available, mine] = await Promise.all([
      platformApi.agent.availableCourses(),
      platformApi.agent.myCourses()
    ])
    availableCourses.value = available || []
    myCourses.value = mine || []
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function shelfCourse() {
  if (!shelfForm.courseId) {
    ElMessage.warning('请选择课程')
    return
  }
  try {
    await platformApi.agent.shelfCourse({ ...shelfForm })
    ElMessage.success('货架已更新')
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadData)
</script>
