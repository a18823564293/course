<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">AGENT STUDENTS</p>
        <h2>学员列表单独展示，更适合做跟进。</h2>
        <p>如果你只想看渠道学员，这里不会再被课程和订单信息打断。</p>
      </div>
    </section>

    <section v-if="canStudentView" class="glass-panel page-table">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">LIST</p>
          <h2>渠道学员</h2>
        </div>
        <el-button plain @click="loadStudents">刷新学员</el-button>
      </div>
      <el-table :data="students" border>
        <el-table-column prop="studentId" label="学员 ID" width="120" />
        <el-table-column prop="studentName" label="学员姓名" min-width="160" />
        <el-table-column prop="username" label="账号" min-width="160" />
      </el-table>
    </section>

    <section v-else class="glass-panel">
      <div class="placeholder-box">
        <h3>当前账号没有学员查看权限</h3>
        <p>请联系管理员授予 `AGENT_STUDENT_VIEW`。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { platformApi } from '../../api/platform'

const auth = useAuthStore()
const students = ref([])
const canStudentView = computed(() => (auth.user?.permissions || []).includes('AGENT_STUDENT_VIEW'))

async function loadStudents() {
  if (!canStudentView.value) return
  try {
    students.value = await platformApi.agent.students()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadStudents)
</script>
