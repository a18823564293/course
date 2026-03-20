<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">ORDER CENTER</p>
        <h2>平台订单集中查看，导出也单独处理。</h2>
        <p>在这里查看全平台订单，不再和课程编辑、权限配置混杂在同一页面。</p>
      </div>
      <div class="page-hero-actions">
        <el-button type="primary" @click="exportOrders">导出 CSV</el-button>
      </div>
    </section>

    <section class="stats-grid">
      <article class="stat-card">
        <p>订单总数</p>
        <strong>{{ orders.length }}</strong>
      </article>
      <article class="stat-card">
        <p>已支付订单</p>
        <strong>{{ paidOrders }}</strong>
      </article>
      <article class="stat-card">
        <p>待支付订单</p>
        <strong>{{ pendingOrders }}</strong>
      </article>
      <article class="stat-card">
        <p>累计销售额</p>
        <strong>￥{{ totalSales }}</strong>
      </article>
    </section>

    <section class="glass-panel page-table">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">LIST</p>
          <h2>订单列表</h2>
        </div>
        <el-button plain @click="loadOrders">刷新订单</el-button>
      </div>
      <el-table :data="orders" border>
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="studentId" label="学员 ID" width="100" />
        <el-table-column prop="agentId" label="代理 ID" width="100" />
        <el-table-column label="金额" width="110">
          <template #default="{ row }">￥{{ formatMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column prop="payChannel" label="支付渠道" width="140" />
        <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { platformApi } from '../../api/platform'
import { extractFileName, triggerBlobDownload } from '../../utils/file'
import { formatMoney } from '../../utils/format'

const orders = ref([])

const paidOrders = computed(() => orders.value.filter((item) => item.status === 'PAID').length)
const pendingOrders = computed(() => orders.value.filter((item) => item.status === 'PENDING').length)
const totalSales = computed(() => {
  const sum = orders.value.filter((item) => item.status === 'PAID').reduce((acc, item) => acc + Number(item.amount || 0), 0)
  return formatMoney(sum)
})

async function loadOrders() {
  try {
    orders.value = await platformApi.admin.orders()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function exportOrders() {
  try {
    const response = await platformApi.admin.exportOrdersBlob()
    const fileName = extractFileName(response.headers['content-disposition'] || '') || 'admin-orders.csv'
    triggerBlobDownload(response.data, fileName)
    ElMessage.success('订单导出成功')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadOrders)
</script>
