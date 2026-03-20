<template>
  <div class="page-stack">
    <section class="dashboard-hero dashboard-hero--student">
      <div>
        <p class="section-kicker">STUDENT</p>
        <h2>{{ auth.user?.displayName || '学员' }}</h2>
        <p>从这里进入选课、订单、学习和进度页面。</p>
      </div>
      <div class="dashboard-actions">
        <el-button type="warning" @click="createVipOrder('MONTHLY')">包月</el-button>
        <el-button type="warning" plain @click="createVipOrder('YEARLY')">包年</el-button>
      </div>
    </section>

    <section class="stats-grid">
      <article class="stat-card">
        <p>VIP</p>
        <strong>{{ vipStatus.active ? vipStatus.vipType : '未开通' }}</strong>
      </article>
      <article class="stat-card">
        <p>资源</p>
        <strong>{{ resources.length }}</strong>
      </article>
      <article class="stat-card">
        <p>可下载</p>
        <strong>{{ downloadableCount }}</strong>
      </article>
      <article class="stat-card">
        <p>已支付订单</p>
        <strong>{{ paidOrderCount }}</strong>
      </article>
      <article class="stat-card">
        <p>学习时长</p>
        <strong>{{ formatDuration(totalWatchedSeconds) }}</strong>
      </article>
    </section>

    <section class="content-grid content-grid--wide">
      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">ENTRY</p>
            <h2>快捷入口</h2>
          </div>
        </div>
        <div class="quick-grid">
          <router-link
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            class="quick-link-card"
          >
            <strong>{{ item.label }}</strong>
            <span>{{ item.description }}</span>
          </router-link>
        </div>
      </article>

      <article class="glass-panel page-table">
        <div class="section-head">
          <div>
            <p class="section-kicker">RECENT</p>
            <h2>最近学习</h2>
          </div>
        </div>
        <el-table :data="recentCourses" border>
          <el-table-column prop="courseName" label="课程" min-width="180" />
          <el-table-column label="平均进度" min-width="160">
            <template #default="{ row }">
              <el-progress :percentage="toPercent(row.averageProgressPercent)" :stroke-width="10" />
            </template>
          </el-table-column>
          <el-table-column label="学习时长" width="130">
            <template #default="{ row }">{{ formatDuration(row.totalWatchedSeconds) }}</template>
          </el-table-column>
          <el-table-column prop="lastWatchedAt" label="最近时间" min-width="160" />
        </el-table>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { platformApi } from '../../api/platform'
import { CONSOLE_NAV } from '../../config/navigation'
import { formatDuration, parseDateValue, toPercent } from '../../utils/format'

const router = useRouter()
const auth = useAuthStore()
const vipStatus = ref({ active: false, vipType: 'NONE', vipExpireAt: null })
const resources = ref([])
const orders = ref([])
const progressSummary = ref([])
const progressRecords = ref([])

const navItems = computed(() => CONSOLE_NAV.student.filter((item) => item.to !== '/student/overview'))
const downloadableCount = computed(() => resources.value.filter((item) => item.canDownload).length)
const paidOrderCount = computed(() => orders.value.filter((item) => item.status === 'PAID').length)
const totalWatchedSeconds = computed(() => progressRecords.value.reduce((sum, item) => sum + Number(item.watchedSeconds || 0), 0))
const recentCourses = computed(() =>
  [...progressSummary.value]
    .sort((a, b) => parseDateValue(b.lastWatchedAt) - parseDateValue(a.lastWatchedAt))
    .slice(0, 5)
)

async function loadData() {
  try {
    const [vip, resourceRows, orderRows, summaryRows, progressRows] = await Promise.all([
      platformApi.student.vipStatus(),
      platformApi.student.resources(),
      platformApi.student.orders(),
      platformApi.student.courseProgressSummary(),
      platformApi.student.learningProgress()
    ])
    vipStatus.value = vip || { active: false, vipType: 'NONE', vipExpireAt: null }
    resources.value = resourceRows || []
    orders.value = orderRows || []
    progressSummary.value = summaryRows || []
    progressRecords.value = progressRows || []
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function createVipOrder(planType) {
  try {
    const result = await platformApi.student.createVipOrder({ planType })
    ElMessage.success(`VIP 订单已创建：${result.orderNo}`)
    router.push('/student/orders')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadData)
</script>

<style scoped>
.dashboard-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 24px 28px;
  border-radius: 24px;
  background: rgba(255, 251, 245, 0.82);
  border: 1px solid rgba(24, 49, 76, 0.08);
  box-shadow: 0 18px 40px rgba(24, 40, 58, 0.1);
}

.dashboard-hero--student {
  background: linear-gradient(135deg, rgba(255, 247, 238, 0.94), rgba(250, 241, 228, 0.92));
}

.dashboard-hero h2 {
  margin: 6px 0 8px;
  font-size: 34px;
}

.dashboard-hero p {
  margin: 0;
  color: #5e7183;
}

.dashboard-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
