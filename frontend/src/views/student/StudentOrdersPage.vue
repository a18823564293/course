<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">ORDER CENTER</p>
        <h2>课程订单和 VIP 订单集中在这里处理。</h2>
        <p>下单、支付、取消都放到同一页，学习页只做学习，市场页只做选课。</p>
      </div>
      <div class="page-hero-actions">
        <span class="status-pill">VIP 到期：{{ vipStatus.vipExpireAt || '未开通' }}</span>
        <el-button type="warning" @click="createVipOrder('MONTHLY')">新建包月单</el-button>
        <el-button type="warning" plain @click="createVipOrder('YEARLY')">新建包年单</el-button>
      </div>
    </section>

    <section class="content-grid">
      <article class="glass-panel page-table">
        <div class="section-head">
          <div>
            <p class="section-kicker">VIP ORDER</p>
            <h2>VIP 订单</h2>
          </div>
        </div>
        <el-table :data="vipOrders" border>
          <el-table-column prop="orderNo" label="订单号" min-width="170" />
          <el-table-column prop="planName" label="套餐" width="110" />
          <el-table-column label="金额" width="100">
            <template #default="{ row }">￥{{ formatMoney(row.amount) }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="110" />
          <el-table-column prop="createdAt" label="创建时间" min-width="160" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="row.status === 'PENDING'" type="success" size="small" @click="payVipOrder(row.orderNo)">模拟支付</el-button>
                <el-button v-if="row.status === 'PENDING'" type="danger" plain size="small" @click="cancelVipOrder(row.orderNo)">取消</el-button>
                <span v-if="row.status !== 'PENDING'">-</span>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </article>

      <article class="glass-panel page-table">
        <div class="section-head">
          <div>
            <p class="section-kicker">COURSE ORDER</p>
            <h2>课程订单</h2>
          </div>
        </div>
        <el-table :data="orders" border>
          <el-table-column prop="orderNo" label="订单号" min-width="170" />
          <el-table-column prop="courseName" label="课程" min-width="160" />
          <el-table-column label="金额" width="100">
            <template #default="{ row }">￥{{ formatMoney(row.amount) }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="110" />
          <el-table-column prop="createdAt" label="创建时间" min-width="160" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="row.status === 'PENDING'" type="success" size="small" @click="payOrder(row.orderNo)">模拟支付</el-button>
                <el-button v-if="row.status === 'PENDING'" type="danger" plain size="small" @click="cancelOrder(row.orderNo)">取消</el-button>
                <span v-if="row.status !== 'PENDING'">-</span>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </article>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { platformApi } from '../../api/platform'
import { formatMoney } from '../../utils/format'

const auth = useAuthStore()
const vipStatus = ref({ active: false, vipType: 'NONE', vipExpireAt: null })
const vipOrders = ref([])
const orders = ref([])

async function loadData() {
  try {
    const [vip, vipOrderRows, orderRows] = await Promise.all([
      platformApi.student.vipStatus(),
      platformApi.student.vipOrders(),
      platformApi.student.orders()
    ])
    vipStatus.value = vip || { active: false, vipType: 'NONE', vipExpireAt: null }
    vipOrders.value = vipOrderRows || []
    orders.value = orderRows || []
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function createVipOrder(planType) {
  try {
    const result = await platformApi.student.createVipOrder({ planType })
    ElMessage.success(`VIP 订单已创建：${result.orderNo}`)
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function payVipOrder(orderNo) {
  try {
    await platformApi.student.payVipOrderMock(orderNo, 'MOCK')
    await auth.refreshMe().catch(() => undefined)
    ElMessage.success('VIP 支付成功')
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function cancelVipOrder(orderNo) {
  try {
    await platformApi.student.cancelVipOrder(orderNo, { reason: '学员主动取消 VIP 订单' })
    ElMessage.success('VIP 订单已取消')
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function payOrder(orderNo) {
  try {
    await platformApi.student.payOrderMock(orderNo, 'MOCK')
    ElMessage.success('课程订单支付成功')
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function cancelOrder(orderNo) {
  try {
    await platformApi.student.cancelOrder(orderNo, { reason: '学员主动取消课程订单' })
    ElMessage.success('课程订单已取消')
    await loadData()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadData)
</script>
