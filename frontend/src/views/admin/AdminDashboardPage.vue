<template>
  <div class="page-stack">
    <section class="dashboard-hero">
      <div>
        <p class="section-kicker">ADMIN</p>
        <h2>管理首页</h2>
        <p>先看平台数据，再进入对应模块处理。</p>
      </div>
      <div class="dashboard-actions">
        <el-button type="primary" @click="loadData">刷新</el-button>
        <router-link class="hero-link hero-link--ghost" to="/admin/content">内容中心</router-link>
      </div>
    </section>

    <section class="stats-grid">
      <article class="stat-card">
        <p>课程</p>
        <strong>{{ summary.totalCourses || 0 }}</strong>
      </article>
      <article class="stat-card">
        <p>代理</p>
        <strong>{{ summary.totalAgents || 0 }}</strong>
      </article>
      <article class="stat-card">
        <p>学员</p>
        <strong>{{ summary.totalStudents || 0 }}</strong>
      </article>
      <article class="stat-card">
        <p>订单</p>
        <strong>{{ summary.orderCount || 0 }}</strong>
      </article>
      <article class="stat-card">
        <p>销售额</p>
        <strong>￥{{ formatMoney(summary.totalSales) }}</strong>
      </article>
    </section>

    <section class="content-grid content-grid--wide">
      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">MODULES</p>
            <h2>常用入口</h2>
          </div>
        </div>
        <div class="quick-grid">
          <router-link
            v-for="item in quickEntries"
            :key="item.to"
            :to="item.to"
            class="quick-link-card"
          >
            <strong>{{ item.label }}</strong>
            <span>{{ item.description }}</span>
          </router-link>
        </div>
      </article>

      <article class="glass-panel focus-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">TODAY</p>
            <h2>当前关注</h2>
          </div>
        </div>
        <ul class="focus-list">
          <li>先检查课程与内容是否完整。</li>
          <li>再看代理权限和订单情况。</li>
          <li>最后处理日志和限流规则。</li>
        </ul>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { platformApi } from '../../api/platform'
import { CONSOLE_NAV } from '../../config/navigation'
import { formatMoney } from '../../utils/format'

const summary = reactive({})
const quickEntries = computed(() => CONSOLE_NAV.admin.filter((item) => item.to !== '/admin/dashboard'))

async function loadData() {
  try {
    Object.assign(summary, await platformApi.admin.dashboard())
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

.focus-panel {
  background: linear-gradient(180deg, rgba(255, 247, 238, 0.96), rgba(255, 252, 247, 0.9));
}

.focus-list {
  margin: 0;
  padding-left: 18px;
  color: #5e7183;
  line-height: 2;
}
</style>
