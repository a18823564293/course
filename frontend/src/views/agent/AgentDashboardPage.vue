<template>
  <div class="page-stack">
    <section class="dashboard-hero">
      <div>
        <p class="section-kicker">AGENT</p>
        <h2>渠道首页</h2>
        <p>先看经营数据，再进入货架、订单和学员页。</p>
      </div>
      <div class="dashboard-actions">
        <el-button type="primary" @click="loadData">刷新</el-button>
      </div>
    </section>

    <section v-if="canDashboard" class="stats-grid">
      <article class="stat-card">
        <p>上架课程</p>
        <strong>{{ dashboard.shelfCourseCount || 0 }}</strong>
      </article>
      <article class="stat-card">
        <p>订单</p>
        <strong>{{ dashboard.orderCount || 0 }}</strong>
      </article>
      <article class="stat-card">
        <p>销售额</p>
        <strong>￥{{ dashboard.totalSales || 0 }}</strong>
      </article>
      <article class="stat-card">
        <p>学员</p>
        <strong>{{ dashboard.studentCount || 0 }}</strong>
      </article>
    </section>

    <section v-if="canDashboard" class="content-grid content-grid--wide">
      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">ENTRY</p>
            <h2>快捷入口</h2>
          </div>
        </div>
        <div class="quick-grid">
          <router-link class="quick-link-card" to="/agent/courses">
            <strong>课程货架</strong>
            <span>查看和维护上架课程。</span>
          </router-link>
          <router-link class="quick-link-card" to="/agent/orders">
            <strong>渠道订单</strong>
            <span>查看订单并导出。</span>
          </router-link>
          <router-link class="quick-link-card" to="/agent/students">
            <strong>学员列表</strong>
            <span>查看当前渠道学员。</span>
          </router-link>
        </div>
      </article>

      <article class="glass-panel focus-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">TIP</p>
            <h2>当前建议</h2>
          </div>
        </div>
        <ul class="focus-list">
          <li>先看课程是否已正确上架。</li>
          <li>再看待处理订单。</li>
          <li>最后跟进学员数据。</li>
        </ul>
      </article>
    </section>

    <section v-else class="glass-panel">
      <div class="placeholder-box">
        <h3>当前账号没有首页查看权限</h3>
        <p>请联系管理员授予 `AGENT_DASHBOARD_VIEW`。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { platformApi } from '../../api/platform'

const auth = useAuthStore()
const dashboard = reactive({})
const canDashboard = computed(() => (auth.user?.permissions || []).includes('AGENT_DASHBOARD_VIEW'))

async function loadData() {
  if (!canDashboard.value) return
  try {
    Object.assign(dashboard, await platformApi.agent.dashboard())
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
