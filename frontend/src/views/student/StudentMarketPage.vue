<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">COURSE MARKET</p>
        <h2>课程市场独立出来，买课体验更像正常产品页。</h2>
        <p>选课、看价格、下单三件事放在同一页，不和学习、订单混在一起。</p>
      </div>
    </section>

    <section class="glass-panel page-table">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">MARKET</p>
          <h2>课程列表</h2>
        </div>
        <div class="inline-actions">
          <el-input v-model="keyword" placeholder="搜索课程名" clearable style="width: 220px" />
          <el-button plain @click="loadCourses">刷新市场</el-button>
        </div>
      </div>
      <el-table :data="filteredCourses" border>
        <el-table-column prop="agentCourseId" label="渠道课程 ID" width="130" />
        <el-table-column prop="courseName" label="课程" min-width="190" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column label="价格" width="120">
          <template #default="{ row }">￥{{ formatMoney(row.price) }}</template>
        </el-table-column>
        <el-table-column prop="agentId" label="代理商" width="100" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="buy(row.agentCourseId)">下单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { platformApi } from '../../api/platform'
import { formatMoney } from '../../utils/format'

const router = useRouter()
const keyword = ref('')
const courses = ref([])

const filteredCourses = computed(() => {
  const search = keyword.value.trim().toLowerCase()
  if (!search) return courses.value
  return courses.value.filter((item) => String(item.courseName || '').toLowerCase().includes(search))
})

async function loadCourses() {
  try {
    courses.value = await platformApi.student.marketCourses()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function buy(agentCourseId) {
  try {
    const result = await platformApi.student.createOrder({ agentCourseId })
    ElMessage.success(`下单成功：${result.orderNo}`)
    router.push('/student/orders')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadCourses)
</script>
