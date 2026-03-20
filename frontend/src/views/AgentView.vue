<template>
  <div class="agent-console">
    <div class="panel" v-if="canDashboard">
      <div class="panel-title">代理商数据</div>
      <div class="grid">
        <div class="kpi">
          <div class="kpi-label">上架课程数</div>
          <div class="kpi-value">{{ dashboard.shelfCourseCount || 0 }}</div>
        </div>
        <div class="kpi">
          <div class="kpi-label">订单数</div>
          <div class="kpi-value">{{ dashboard.orderCount || 0 }}</div>
        </div>
        <div class="kpi">
          <div class="kpi-label">销售额</div>
          <div class="kpi-value">¥{{ dashboard.totalSales || 0 }}</div>
        </div>
        <div class="kpi">
          <div class="kpi-label">学员数</div>
          <div class="kpi-value">{{ dashboard.studentCount || 0 }}</div>
        </div>
      </div>
    </div>

    <div class="panel" v-if="canCourseManage">
      <div class="panel-title">选择课程上架</div>
      <el-form inline>
        <el-form-item label="课程">
          <el-select v-model="shelfForm.courseId" placeholder="选择课程" style="width: 220px">
            <el-option
              v-for="item in availableCourses"
              :key="item.id"
              :label="`${item.name} (¥${item.basePrice})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="渠道售价">
          <el-input-number v-model="shelfForm.salePrice" :min="1" />
        </el-form-item>
        <el-form-item>
          <el-switch v-model="shelfForm.enabled" active-text="上架" inactive-text="下架" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="shelfCourse">保存</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="panel" v-if="canCourseManage">
      <div class="panel-title">我的上架课程</div>
      <el-table :data="myCourses" border>
        <el-table-column prop="agentCourseId" label="渠道课程ID" width="130" />
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="salePrice" label="渠道售价" width="120" />
        <el-table-column prop="enabled" label="状态" width="100">
          <template #default="scope">
            {{ scope.row.enabled ? '上架' : '下架' }}
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="panel" v-if="canOrderManage">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px">
        <div class="panel-title" style="margin-bottom: 0">渠道订单</div>
        <el-button type="primary" plain @click="exportOrders">导出CSV</el-button>
      </div>
      <el-table :data="orders" border>
        <el-table-column prop="orderNo" label="订单号" min-width="170" />
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="studentId" label="学员ID" width="100" />
        <el-table-column prop="amount" label="金额" width="90" />
        <el-table-column prop="status" label="状态" width="90" />
      </el-table>
    </div>

    <div class="panel" v-if="canStudentView">
      <div class="panel-title">渠道学员</div>
      <el-table :data="students" border>
        <el-table-column prop="studentId" label="学员ID" width="100" />
        <el-table-column prop="studentName" label="学员姓名" min-width="140" />
        <el-table-column prop="username" label="账号" min-width="120" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { platformApi } from '../api/platform'

const auth = useAuthStore()
const perms = computed(() => new Set(auth.user?.permissions || []))

const canCourseManage = computed(() => perms.value.has('AGENT_COURSE_MANAGE'))
const canOrderManage = computed(() => perms.value.has('AGENT_ORDER_MANAGE'))
const canDashboard = computed(() => perms.value.has('AGENT_DASHBOARD_VIEW'))
const canStudentView = computed(() => perms.value.has('AGENT_STUDENT_VIEW'))

const dashboard = reactive({})
const availableCourses = ref([])
const myCourses = ref([])
const orders = ref([])
const students = ref([])

const shelfForm = reactive({
  courseId: null,
  salePrice: 99,
  enabled: true
})

async function loadData() {
  const tasks = []
  if (canDashboard.value) {
    tasks.push(platformApi.agent.dashboard().then((res) => Object.assign(dashboard, res)))
  }
  if (canCourseManage.value) {
    tasks.push(platformApi.agent.availableCourses().then((res) => (availableCourses.value = res)))
    tasks.push(platformApi.agent.myCourses().then((res) => (myCourses.value = res)))
  }
  if (canOrderManage.value) {
    tasks.push(platformApi.agent.orders().then((res) => (orders.value = res)))
  }
  if (canStudentView.value) {
    tasks.push(platformApi.agent.students().then((res) => (students.value = res)))
  }
  await Promise.all(tasks)
}

async function shelfCourse() {
  if (!shelfForm.courseId) {
    ElMessage.warning('请选择课程')
    return
  }
  try {
    await platformApi.agent.shelfCourse(shelfForm)
    ElMessage.success('已保存渠道课程')
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function extractFileName(disposition = '') {
  const utf8Match = disposition.match(/filename\*=UTF-8''([^;]+)/i)
  if (utf8Match?.[1]) {
    try {
      return decodeURIComponent(utf8Match[1])
    } catch {
      return utf8Match[1]
    }
  }
  const plainMatch = disposition.match(/filename="?([^";]+)"?/i)
  return plainMatch?.[1] || ''
}

async function exportOrders() {
  try {
    const response = await platformApi.agent.exportOrdersBlob()
    const disposition = response.headers['content-disposition'] || ''
    const fileName = extractFileName(disposition) || 'agent-orders.csv'
    const blobUrl = URL.createObjectURL(response.data)
    const anchor = document.createElement('a')
    anchor.href = blobUrl
    anchor.download = fileName
    document.body.appendChild(anchor)
    anchor.click()
    document.body.removeChild(anchor)
    URL.revokeObjectURL(blobUrl)
    ElMessage.success('导出成功')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(async () => {
  try {
    await auth.refreshMe()
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
})
</script>

<style scoped>
.agent-console {
  position: relative;
}

.agent-console :deep(.el-form--inline .el-form-item) {
  margin-right: 10px;
  margin-bottom: 10px;
}

.agent-console :deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
  --el-table-bg-color: rgba(12, 20, 32, 0.82);
  --el-table-tr-bg-color: rgba(12, 20, 32, 0.82);
  --el-table-row-hover-bg-color: rgba(108, 148, 192, 0.16);
  --el-table-header-bg-color: rgba(17, 27, 42, 0.95);
  --el-table-text-color: #d8e7f6;
  --el-table-header-text-color: #93b1cf;
  --el-table-border-color: rgba(123, 155, 189, 0.28);
}

.agent-console :deep(.el-button) {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.agent-console :deep(.el-button:hover) {
  transform: translateY(-1px);
}
</style>
