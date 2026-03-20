<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">AGENT ORDERS</p>
        <h2>渠道订单单独查看，导出也更直接。</h2>
        <p>这里专门看属于当前代理的订单数据，不再和课程管理混在一起。</p>
      </div>
      <div class="page-hero-actions">
        <el-button type="primary" @click="exportOrders">导出 CSV</el-button>
      </div>
    </section>

    <section v-if="canOrderManage" class="glass-panel page-table">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">LIST</p>
          <h2>渠道订单</h2>
        </div>
        <el-button plain @click="loadOrders">刷新列表</el-button>
      </div>
      <el-table :data="orders" border>
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="studentId" label="学员 ID" width="100" />
        <el-table-column prop="amount" label="金额" width="100" />
        <el-table-column prop="status" label="状态" width="100" />
      </el-table>
    </section>

    <section v-else class="glass-panel">
      <div class="placeholder-box">
        <h3>当前账号没有订单查看权限</h3>
        <p>请联系管理员授予 `AGENT_ORDER_MANAGE`。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { platformApi } from '../../api/platform'
import { extractFileName, triggerBlobDownload } from '../../utils/file'

const auth = useAuthStore()
const orders = ref([])
const canOrderManage = computed(() => (auth.user?.permissions || []).includes('AGENT_ORDER_MANAGE'))

async function loadOrders() {
  if (!canOrderManage.value) return
  try {
    orders.value = await platformApi.agent.orders()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function exportOrders() {
  if (!canOrderManage.value) return
  try {
    const response = await platformApi.agent.exportOrdersBlob()
    triggerBlobDownload(response.data, extractFileName(response.headers['content-disposition'] || '') || 'agent-orders.csv')
    ElMessage.success('订单导出成功')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadOrders)
</script>
