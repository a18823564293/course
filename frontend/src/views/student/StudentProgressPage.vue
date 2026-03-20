<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">PROGRESS ANALYTICS</p>
        <h2>学习进度和登录记录集中查看。</h2>
        <p>进度分析页只做复盘和追踪，学习页专注播放，职责更清楚。</p>
      </div>
    </section>

    <section class="content-grid">
      <article class="glass-panel page-table">
        <div class="section-head">
          <div>
            <p class="section-kicker">COURSE SUMMARY</p>
            <h2>课程进度汇总</h2>
          </div>
        </div>
        <el-table :data="courseSummary" border>
          <el-table-column prop="courseName" label="课程" min-width="180" />
          <el-table-column label="平均进度" min-width="150">
            <template #default="{ row }">
              <el-progress :percentage="toPercent(row.averageProgressPercent)" :stroke-width="10" />
            </template>
          </el-table-column>
          <el-table-column label="完成率" min-width="150">
            <template #default="{ row }">
              <el-progress :percentage="toPercent(row.completionPercent)" status="success" :stroke-width="10" />
            </template>
          </el-table-column>
          <el-table-column label="累计学习" width="130">
            <template #default="{ row }">{{ formatDuration(row.totalWatchedSeconds) }}</template>
          </el-table-column>
        </el-table>
      </article>

      <article class="glass-panel page-table">
        <div class="section-head">
          <div>
            <p class="section-kicker">DETAIL</p>
            <h2>资源明细进度</h2>
          </div>
        </div>
        <el-table :data="progressRecords" border>
          <el-table-column prop="courseName" label="课程" min-width="160" />
          <el-table-column prop="title" label="资源" min-width="180" />
          <el-table-column label="进度" min-width="150">
            <template #default="{ row }">
              <el-progress :percentage="toPercent(row.progressPercent)" :stroke-width="10" />
            </template>
          </el-table-column>
          <el-table-column label="学习时长" width="150">
            <template #default="{ row }">{{ formatDuration(row.watchedSeconds) }} / {{ formatDuration(row.durationSeconds) }}</template>
          </el-table-column>
        </el-table>
      </article>
    </section>

    <section class="glass-panel page-table">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">LOGIN LOG</p>
          <h2>最近登录记录</h2>
        </div>
        <el-button plain @click="loadLoginLogs">刷新记录</el-button>
      </div>
      <el-table :data="loginLogs" border>
        <el-table-column prop="action" label="动作" width="130" />
        <el-table-column prop="message" label="结果说明" min-width="220" />
        <el-table-column prop="ip" label="IP" width="150" />
        <el-table-column prop="createdAt" label="时间" min-width="180" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { platformApi } from '../../api/platform'
import { firstRecords, formatDuration, toPercent } from '../../utils/format'

const courseSummary = ref([])
const progressRecords = ref([])
const loginLogs = ref([])

async function loadProgress() {
  try {
    const [summaryRows, progressRows] = await Promise.all([
      platformApi.student.courseProgressSummary(),
      platformApi.student.learningProgress()
    ])
    courseSummary.value = summaryRows || []
    progressRecords.value = progressRows || []
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function loadLoginLogs() {
  try {
    const result = await platformApi.auth.loginLogs({ page: 1, size: 20 })
    loginLogs.value = firstRecords(result)
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(async () => {
  await Promise.all([loadProgress(), loadLoginLogs()])
})
</script>
