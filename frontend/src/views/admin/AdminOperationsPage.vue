<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">OPERATIONS</p>
        <h2>把运维能力集中到一页，但仍然按主题分区。</h2>
        <p>审计日志、登录日志和限流规则不再散在别的页面里，后台治理会更顺手。</p>
      </div>
      <div class="page-hero-actions">
        <el-button type="primary" @click="loadAll">刷新全部</el-button>
      </div>
    </section>

    <section class="glass-panel">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="审计日志" name="audit">
          <div class="toolbar-row">
            <div class="inline-actions">
              <el-input v-model="auditQuery.username" placeholder="账号" clearable style="width: 180px" />
              <el-input v-model="auditQuery.path" placeholder="接口路径" clearable style="width: 220px" />
              <el-select v-model="auditQuery.success" placeholder="是否成功" clearable style="width: 140px">
                <el-option label="成功" value="true" />
                <el-option label="失败" value="false" />
              </el-select>
            </div>
            <div class="inline-actions">
              <el-button type="primary" @click="searchAudit">查询</el-button>
              <el-button @click="resetAudit">重置</el-button>
            </div>
          </div>

          <div class="page-table">
            <el-table :data="auditRows" border>
              <el-table-column prop="username" label="账号" width="140" />
              <el-table-column prop="httpMethod" label="方法" width="90" />
              <el-table-column prop="path" label="路径" min-width="220" />
              <el-table-column label="结果" width="90">
                <template #default="{ row }">
                  <el-tag :type="row.success ? 'success' : 'danger'">{{ row.success ? '成功' : '失败' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="durationMs" label="耗时(ms)" width="110" />
              <el-table-column prop="errorMessage" label="错误信息" min-width="180" />
              <el-table-column prop="createdAt" label="时间" min-width="170" />
            </el-table>
            <el-pagination
              layout="prev, pager, next, total"
              :current-page="auditQuery.page"
              :page-size="auditQuery.size"
              :total="auditTotal"
              style="margin-top: 16px"
              @current-change="changeAuditPage"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="登录日志" name="login">
          <div class="toolbar-row">
            <div class="inline-actions">
              <el-input v-model="loginQuery.username" placeholder="账号" clearable style="width: 180px" />
              <el-input v-model="loginQuery.action" placeholder="动作，例如 LOGIN_SUCCESS" clearable style="width: 220px" />
            </div>
            <div class="inline-actions">
              <el-button type="primary" @click="searchLogin">查询</el-button>
              <el-button @click="resetLogin">重置</el-button>
            </div>
          </div>

          <div class="page-table">
            <el-table :data="loginRows" border>
              <el-table-column prop="username" label="账号" width="140" />
              <el-table-column prop="role" label="角色" width="120" />
              <el-table-column prop="action" label="动作" width="150" />
              <el-table-column prop="message" label="说明" min-width="220" />
              <el-table-column prop="ip" label="IP" width="150" />
              <el-table-column prop="createdAt" label="时间" min-width="170" />
            </el-table>
            <el-pagination
              layout="prev, pager, next, total"
              :current-page="loginQuery.page"
              :page-size="loginQuery.size"
              :total="loginTotal"
              style="margin-top: 16px"
              @current-change="changeLoginPage"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="限流规则" name="rate">
          <div class="content-grid">
            <article class="glass-panel">
              <div class="section-head">
                <div>
                  <p class="section-kicker">RULE EDITOR</p>
                  <h2>{{ ruleForm.ruleKey ? '编辑限流规则' : '新建覆盖规则' }}</h2>
                </div>
              </div>
              <el-form label-position="top">
                <el-form-item label="规则键">
                  <el-input v-model="ruleForm.ruleKey" placeholder="例如 auth_login" />
                </el-form-item>
                <div class="form-grid">
                  <el-form-item label="最大请求数">
                    <el-input-number v-model="ruleForm.maxRequests" :min="1" />
                  </el-form-item>
                  <el-form-item label="窗口秒数">
                    <el-input-number v-model="ruleForm.windowSeconds" :min="1" />
                  </el-form-item>
                </div>
                <el-form-item label="是否启用">
                  <el-switch v-model="ruleForm.enabled" active-text="启用" inactive-text="停用" />
                </el-form-item>
                <div class="inline-actions">
                  <el-button type="primary" @click="saveRule">保存规则</el-button>
                  <el-button @click="resetRuleForm">重置</el-button>
                </div>
              </el-form>
            </article>

            <article class="glass-panel page-table">
              <div class="toolbar-row">
                <div>
                  <p class="section-kicker">RULE LIST</p>
                  <h2>规则列表</h2>
                </div>
                <el-button plain @click="loadRateData">刷新规则</el-button>
              </div>
              <el-table :data="rules" border>
                <el-table-column prop="ruleKey" label="规则键" min-width="170" />
                <el-table-column prop="path" label="路径" min-width="180" />
                <el-table-column label="默认值" min-width="160">
                  <template #default="{ row }">{{ row.defaultMaxRequests ?? '-' }} / {{ row.defaultWindowSeconds ?? '-' }}</template>
                </el-table-column>
                <el-table-column label="当前值" min-width="160">
                  <template #default="{ row }">{{ row.maxRequests }} / {{ row.windowSeconds }}</template>
                </el-table-column>
                <el-table-column label="启用" width="90">
                  <template #default="{ row }">
                    <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="覆盖" width="90">
                  <template #default="{ row }">
                    <el-tag :type="row.overridden ? 'warning' : 'info'">{{ row.overridden ? '已覆盖' : '默认' }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180">
                  <template #default="{ row }">
                    <el-space>
                      <el-button size="small" @click="editRule(row)">编辑</el-button>
                      <el-button size="small" type="danger" plain @click="deleteRule(row.ruleKey)">删除</el-button>
                    </el-space>
                  </template>
                </el-table-column>
              </el-table>
            </article>
          </div>

          <div class="glass-panel page-table" style="margin-top: 18px">
            <div class="toolbar-row">
              <div>
                <p class="section-kicker">COUNTERS</p>
                <h2>当前计数器快照</h2>
              </div>
              <el-button plain @click="loadCounters">刷新计数器</el-button>
            </div>
            <el-table :data="counters" border>
              <el-table-column prop="ruleKey" label="规则键" min-width="180" />
              <el-table-column prop="requester" label="请求方" min-width="180" />
              <el-table-column prop="currentCount" label="当前计数" width="120" />
              <el-table-column prop="ttlSeconds" label="剩余 TTL(s)" width="130" />
              <el-table-column prop="counterKey" label="Counter Key" min-width="260" />
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { platformApi } from '../../api/platform'

const activeTab = ref('audit')

const auditQuery = reactive({
  username: '',
  path: '',
  success: '',
  page: 1,
  size: 10
})
const auditRows = ref([])
const auditTotal = ref(0)

const loginQuery = reactive({
  username: '',
  action: '',
  page: 1,
  size: 10
})
const loginRows = ref([])
const loginTotal = ref(0)

const rules = ref([])
const counters = ref([])
const ruleForm = reactive({
  ruleKey: '',
  maxRequests: 60,
  windowSeconds: 60,
  enabled: true
})

async function loadAudit() {
  try {
    const params = {
      page: auditQuery.page,
      size: auditQuery.size
    }
    if (auditQuery.username.trim()) params.username = auditQuery.username.trim()
    if (auditQuery.path.trim()) params.path = auditQuery.path.trim()
    if (auditQuery.success !== '') params.success = auditQuery.success === 'true'

    const result = await platformApi.admin.auditLogs(params)
    auditRows.value = result.records || []
    auditTotal.value = Number(result.total || 0)
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function loadLogin() {
  try {
    const params = {
      page: loginQuery.page,
      size: loginQuery.size
    }
    if (loginQuery.username.trim()) params.username = loginQuery.username.trim()
    if (loginQuery.action.trim()) params.action = loginQuery.action.trim()

    const result = await platformApi.admin.loginLogs(params)
    loginRows.value = result.records || []
    loginTotal.value = Number(result.total || 0)
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function loadRateData() {
  try {
    rules.value = await platformApi.admin.rateLimitRules()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function loadCounters() {
  try {
    counters.value = await platformApi.admin.rateLimitCounters(100)
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function loadAll() {
  await Promise.all([loadAudit(), loadLogin(), loadRateData(), loadCounters()])
}

function searchAudit() {
  auditQuery.page = 1
  loadAudit()
}

function changeAuditPage(page) {
  auditQuery.page = page
  loadAudit()
}

function resetAudit() {
  Object.assign(auditQuery, { username: '', path: '', success: '', page: 1, size: 10 })
  loadAudit()
}

function searchLogin() {
  loginQuery.page = 1
  loadLogin()
}

function changeLoginPage(page) {
  loginQuery.page = page
  loadLogin()
}

function resetLogin() {
  Object.assign(loginQuery, { username: '', action: '', page: 1, size: 10 })
  loadLogin()
}

function editRule(row) {
  Object.assign(ruleForm, {
    ruleKey: row.ruleKey,
    maxRequests: Number(row.maxRequests || 1),
    windowSeconds: Number(row.windowSeconds || 1),
    enabled: Boolean(row.enabled)
  })
  activeTab.value = 'rate'
}

function resetRuleForm() {
  Object.assign(ruleForm, {
    ruleKey: '',
    maxRequests: 60,
    windowSeconds: 60,
    enabled: true
  })
}

async function saveRule() {
  if (!ruleForm.ruleKey.trim()) {
    ElMessage.warning('请填写规则键')
    return
  }
  try {
    await platformApi.admin.saveRateLimitRule({
      ruleKey: ruleForm.ruleKey.trim(),
      maxRequests: Number(ruleForm.maxRequests),
      windowSeconds: Number(ruleForm.windowSeconds),
      enabled: ruleForm.enabled
    })
    ElMessage.success('限流规则已保存')
    resetRuleForm()
    await Promise.all([loadRateData(), loadCounters()])
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function deleteRule(ruleKey) {
  try {
    await ElMessageBox.confirm(`确认删除规则“${ruleKey}”吗？`, '删除确认', { type: 'warning' })
    await platformApi.admin.deleteRateLimitRule(ruleKey)
    ElMessage.success('限流规则已删除')
    await Promise.all([loadRateData(), loadCounters()])
  } catch (err) {
    if (err?.message && err.message !== 'cancel') {
      ElMessage.error(err.message)
    }
  }
}

onMounted(loadAll)
</script>
