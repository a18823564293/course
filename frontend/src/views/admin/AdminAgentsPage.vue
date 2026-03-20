<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">AGENT ACCESS</p>
        <h2>代理权限单独成页，授权动作更明确。</h2>
        <p>你可以专注处理代理账号和权限，不会再被课程、订单信息干扰。</p>
      </div>
    </section>

    <section class="glass-panel page-table">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">LIST</p>
          <h2>代理账号</h2>
        </div>
        <el-button plain @click="loadAgents">刷新代理列表</el-button>
      </div>
      <el-table :data="agents" border>
        <el-table-column prop="agentId" label="ID" width="90" />
        <el-table-column prop="displayName" label="代理名称" min-width="160" />
        <el-table-column prop="username" label="账号" min-width="140" />
        <el-table-column label="权限" min-width="360">
          <template #default="{ row }">
            <el-space wrap>
              <el-tag v-for="item in row.permissions || []" :key="item" type="info">{{ item }}</el-tag>
              <span v-if="!(row.permissions || []).length" class="muted">暂无权限</span>
            </el-space>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="grantAll(row.agentId)">授予完整权限</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { platformApi } from '../../api/platform'

const FULL_PERMISSIONS = ['AGENT_COURSE_MANAGE', 'AGENT_ORDER_MANAGE', 'AGENT_STUDENT_VIEW', 'AGENT_DASHBOARD_VIEW']
const agents = ref([])

async function loadAgents() {
  try {
    agents.value = await platformApi.admin.agents()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function grantAll(agentId) {
  try {
    await platformApi.admin.assignPermissions(agentId, { permissionCodes: FULL_PERMISSIONS })
    ElMessage.success('代理权限已更新')
    await loadAgents()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(loadAgents)
</script>
