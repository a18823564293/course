<template>
  <div class="student-studio">
    <div class="bg-orb orb-a"></div>
    <div class="bg-orb orb-b"></div>

    <section class="hero-card reveal">
      <div class="hero-left">
        <p class="eyebrow">LEARNING STUDIO</p>
        <h1 class="hero-title">欢迎回来，{{ authStore.user?.displayName || '学员' }}</h1>
        <p class="hero-subtitle">购课、开通VIP、学习和下载都在一个工作台里完成。</p>
        <div class="hero-tags">
          <el-tag class="soft-tag" :type="vipStatus.active ? 'success' : 'info'">
            {{ vipStatus.active ? `VIP生效中（${vipStatus.vipType}）` : '当前未开通VIP' }}
          </el-tag>
          <el-tag class="soft-tag" type="warning">VIP到期：{{ vipStatus.vipExpireAt || '未开通' }}</el-tag>
          <el-tag class="soft-tag" type="primary">待支付VIP订单：{{ pendingVipOrderCount }}</el-tag>
        </div>
      </div>

      <div class="hero-right">
        <div class="metric-grid">
          <article class="metric-item">
            <p class="metric-label">可学习资源</p>
            <p class="metric-value">{{ playableResourceCount }}</p>
          </article>
          <article class="metric-item">
            <p class="metric-label">可下载资源</p>
            <p class="metric-value">{{ downloadableResourceCount }}</p>
          </article>
          <article class="metric-item">
            <p class="metric-label">已支付课程</p>
            <p class="metric-value">{{ paidOrderCount }}</p>
          </article>
          <article class="metric-item">
            <p class="metric-label">累计学习时长</p>
            <p class="metric-value">{{ formatDuration(totalWatchedSeconds) }}</p>
          </article>
        </div>

        <div class="hero-actions">
          <el-button type="warning" class="action-btn" @click="createVipOrder('MONTHLY')">开通包月（先下单）</el-button>
          <el-button type="warning" plain class="action-btn" @click="createVipOrder('YEARLY')">开通包年（先下单）</el-button>
        </div>
      </div>
    </section>

    <section class="glass-panel reveal">
      <div class="panel-head">
        <h2 class="panel-title">学习工作台</h2>
        <p class="panel-desc">购买课程或开通VIP可在线观看；仅购买课程可下载课程文件。</p>
      </div>

      <el-tabs v-model="activeTab" class="studio-tabs">
        <el-tab-pane label="学习中心" name="learn">
          <div class="sub-head">
            <h3>可学习课程资源</h3>
            <span>支持断点续播，播放中自动同步学习进度</span>
          </div>
          <el-table :data="resources" border class="studio-table" stripe>
            <el-table-column prop="id" label="资源ID" width="90" />
            <el-table-column prop="courseName" label="课程" min-width="160" />
            <el-table-column prop="title" label="标题" min-width="190" />
            <el-table-column prop="fileName" label="文件名" min-width="220" />
            <el-table-column label="观看" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.accessType === 'PURCHASE' ? 'success' : 'warning'">
                  {{ scope.row.accessType === 'PURCHASE' ? '已购' : 'VIP' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="下载" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.canDownload ? 'success' : 'info'">
                  {{ scope.row.canDownload ? '可下' : '不可' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="进度" min-width="160">
              <template #default="scope">
                <el-progress :percentage="toPercent(scope.row.progressPercent)" :stroke-width="10" />
              </template>
            </el-table-column>
            <el-table-column prop="lastWatchedAt" label="最近学习" min-width="160" />
            <el-table-column label="操作" width="180">
              <template #default="scope">
                <el-space>
                  <el-button size="small" type="primary" @click="playResource(scope.row)">播放</el-button>
                  <el-button size="small" :disabled="!scope.row.canDownload" @click="downloadResource(scope.row)">下载</el-button>
                </el-space>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="订单中心" name="orders">
          <div class="stacked">
            <div class="order-block">
              <div class="sub-head">
                <h3>VIP订单（独立支付链路）</h3>
                <span>下单后再支付，支付成功才开通权益</span>
              </div>
              <el-table :data="vipOrders" border class="studio-table" stripe>
                <el-table-column prop="orderNo" label="VIP订单号" min-width="180" />
                <el-table-column prop="planName" label="套餐" width="100" />
                <el-table-column prop="amount" label="金额" width="100">
                  <template #default="scope">￥{{ formatMoney(scope.row.amount) }}</template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="statusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="创建时间" min-width="160" />
                <el-table-column prop="paidAt" label="支付时间" min-width="160" />
                <el-table-column label="操作" width="180">
                  <template #default="scope">
                    <el-button v-if="scope.row.status === 'PENDING'" type="success" size="small" @click="payVipOrder(scope.row.orderNo)">模拟支付</el-button>
                    <el-button v-if="scope.row.status === 'PENDING'" type="danger" plain size="small" @click="cancelVipOrder(scope.row.orderNo)">取消</el-button>
                    <span v-if="scope.row.status !== 'PENDING'">-</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="order-block">
              <div class="sub-head">
                <h3>课程订单（支付状态机）</h3>
                <span>PENDING -> PAID / CANCELED</span>
              </div>
              <el-table :data="orders" border class="studio-table" stripe>
                <el-table-column prop="orderNo" label="订单号" min-width="170" />
                <el-table-column prop="courseName" label="课程" min-width="150" />
                <el-table-column prop="amount" label="金额" width="100">
                  <template #default="scope">￥{{ formatMoney(scope.row.amount) }}</template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="statusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="创建时间" min-width="160" />
                <el-table-column prop="paidAt" label="支付时间" min-width="160" />
                <el-table-column label="操作" width="180">
                  <template #default="scope">
                    <el-button v-if="scope.row.status === 'PENDING'" type="success" size="small" @click="payMock(scope.row.orderNo)">模拟支付</el-button>
                    <el-button v-if="scope.row.status === 'PENDING'" type="danger" plain size="small" @click="cancelOrder(scope.row.orderNo)">取消</el-button>
                    <span v-if="scope.row.status !== 'PENDING'">-</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="进度分析" name="progress">
          <div class="stacked">
            <div class="sub-head"><h3>按课程聚合统计</h3><span>自动汇总完成率与学习时长</span></div>
            <el-table :data="courseProgressSummary" border class="studio-table" stripe>
              <el-table-column prop="courseName" label="课程" min-width="180" />
              <el-table-column label="来源" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.accessType === 'PURCHASE' ? 'success' : 'warning'">{{ scope.row.accessType === 'PURCHASE' ? '已购' : 'VIP' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="学习资源" width="120">
                <template #default="scope">{{ scope.row.learnedResources }}/{{ scope.row.totalResources }}</template>
              </el-table-column>
              <el-table-column label="完成资源" width="120">
                <template #default="scope">{{ scope.row.completedResources }}/{{ scope.row.totalResources }}</template>
              </el-table-column>
              <el-table-column label="平均进度" min-width="150">
                <template #default="scope"><el-progress :percentage="toPercent(scope.row.averageProgressPercent)" :stroke-width="10" /></template>
              </el-table-column>
              <el-table-column label="完成率" min-width="150">
                <template #default="scope"><el-progress :percentage="toPercent(scope.row.completionPercent)" :stroke-width="10" status="success" /></template>
              </el-table-column>
              <el-table-column label="累计学习" min-width="120">
                <template #default="scope">{{ formatDuration(scope.row.totalWatchedSeconds) }}</template>
              </el-table-column>
            </el-table>
            <div class="sub-head"><h3>资源明细进度</h3><span>定位未完成资源更快</span></div>
            <el-table :data="progressRecords" border class="studio-table" stripe>
              <el-table-column prop="courseName" label="课程" min-width="170" />
              <el-table-column prop="title" label="资源" min-width="190" />
              <el-table-column label="进度" min-width="150">
                <template #default="scope"><el-progress :percentage="toPercent(scope.row.progressPercent)" :stroke-width="10" /></template>
              </el-table-column>
              <el-table-column label="学习时长" min-width="130">
                <template #default="scope">{{ formatDuration(scope.row.watchedSeconds) }} / {{ formatDuration(scope.row.durationSeconds) }}</template>
              </el-table-column>
              <el-table-column prop="lastWatchedAt" label="最近学习" min-width="150" />
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="课程市场" name="market">
          <div class="sub-head"><h3>课程市场</h3><span>下单后到订单中心支付</span></div>
          <el-table :data="marketCourses" border class="studio-table" stripe>
            <el-table-column prop="agentCourseId" label="渠道课程ID" width="120" />
            <el-table-column prop="courseName" label="课程" min-width="180" />
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="price" label="价格" width="110"><template #default="scope">￥{{ formatMoney(scope.row.price) }}</template></el-table-column>
            <el-table-column prop="agentId" label="代理商" width="100" />
            <el-table-column label="操作" width="120"><template #default="scope"><el-button type="primary" size="small" @click="buy(scope.row.agentCourseId)">下单</el-button></template></el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="AI客服" name="ai">
          <div class="sub-head"><h3>AI 智能客服</h3><span>{{ wsConnected ? 'WebSocket 已连接' : 'WebSocket 未连接' }}</span></div>
          <el-row :gutter="14">
            <el-col :xs="24" :md="8">
              <el-table :data="sessions" height="320" class="studio-table" @row-click="openSession">
                <el-table-column prop="id" label="会话ID" width="120" />
                <el-table-column prop="lastActiveAt" label="最近活跃" min-width="160" />
              </el-table>
            </el-col>
            <el-col :xs="24" :md="16">
              <div class="chat-box">
                <div v-for="msg in messages" :key="msg.id || `${msg.createdAt}-${msg.content}`" class="chat-item">
                  <span class="sender">{{ msg.sender }}:</span>
                  <span>{{ msg.content }}</span>
                </div>
              </div>
              <div class="chat-action">
                <el-input v-model="chatText" placeholder="输入咨询内容" @keyup.enter="sendChat" />
                <el-button type="primary" @click="sendChat">发送</el-button>
              </div>
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </section>

    <el-dialog v-model="previewVisible" :title="previewTitle" width="72%" destroy-on-close>
      <video v-if="previewType === 'video'" :key="previewKey" ref="playerRef" :src="previewUrl" controls style="width: 100%; max-height: 72vh" @timeupdate="onPlayerTimeUpdate" @loadedmetadata="onPlayerLoadedMetadata" @ended="onPlayerEnded"></video>
      <audio v-else-if="previewType === 'audio'" :key="previewKey" ref="playerRef" :src="previewUrl" controls style="width: 100%" @timeupdate="onPlayerTimeUpdate" @loadedmetadata="onPlayerLoadedMetadata" @ended="onPlayerEnded"></audio>
      <iframe v-else-if="previewType === 'pdf'" :src="previewUrl" style="width: 100%; height: 72vh; border: 0"></iframe>
      <div v-else>该文件类型不支持内嵌预览，请点击下载。</div>
      <template #footer>
        <el-button @click="closePreview">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { platformApi } from '../api/platform'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()

const marketCourses = ref([])
const orders = ref([])
const vipOrders = ref([])
const resources = ref([])
const progressRecords = ref([])
const courseProgressSummary = ref([])
const vipStatus = ref({ active: false, vipType: 'NONE', vipExpireAt: null })
const sessions = ref([])
const messages = ref([])
const currentSessionId = ref(null)
const chatText = ref('')
const wsConnected = ref(false)
const activeTab = ref('learn')

const previewVisible = ref(false)
const previewTitle = ref('资源预览')
const previewUrl = ref('')
const previewType = ref('file')
const previewKey = ref(0)
const playerRef = ref(null)
const currentPlayingResource = ref(null)
const lastSyncedSeconds = ref(0)
const syncingProgress = ref(false)

const pendingVipOrderCount = computed(() => vipOrders.value.filter((item) => item.status === 'PENDING').length)
const paidOrderCount = computed(() => orders.value.filter((item) => item.status === 'PAID').length)
const playableResourceCount = computed(() => resources.value.length)
const downloadableResourceCount = computed(() => resources.value.filter((item) => item.canDownload).length)
const totalWatchedSeconds = computed(() => progressRecords.value.reduce((sum, item) => sum + Number(item.watchedSeconds || 0), 0))

let ws = null
let reconnectTimer = null
let destroyed = false

function wsBaseUrl() {
  if (import.meta.env.VITE_WS_BASE_URL) return import.meta.env.VITE_WS_BASE_URL
  const apiBase = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  return apiBase.replace(/^http/, 'ws')
}

function clearReconnectTimer() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
}

function clearPreviewUrl() {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
    previewUrl.value = ''
  }
}

function statusTagType(status) {
  if (status === 'PAID') return 'success'
  if (status === 'PENDING') return 'warning'
  if (status === 'CANCELED') return 'info'
  return 'default'
}

function toPercent(value) {
  const num = Number(value || 0)
  if (Number.isNaN(num)) return 0
  if (num < 0) return 0
  if (num > 100) return 100
  return Number(num.toFixed(2))
}

function formatMoney(value) {
  const num = Number(value || 0)
  if (Number.isNaN(num)) return '0.00'
  return num.toFixed(2)
}

function formatDuration(seconds) {
  const value = Number(seconds || 0)
  if (!value || value <= 0) return '00:00'
  const h = Math.floor(value / 3600)
  const m = Math.floor((value % 3600) / 60)
  const s = Math.floor(value % 60)
  if (h > 0) return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function parseDateValue(value) {
  if (!value) return 0
  const ts = new Date(value).getTime()
  return Number.isNaN(ts) ? 0 : ts
}

function sortCourseSummaryRows() {
  courseProgressSummary.value.sort((a, b) => parseDateValue(b.lastWatchedAt) - parseDateValue(a.lastWatchedAt))
}

function rebuildCourseSummaryByCourseId(courseId) {
  const courseResources = resources.value.filter((item) => item.courseId === courseId)
  if (!courseResources.length) return

  let learnedResources = 0
  let completedResources = 0
  let totalByCourse = 0
  let sumProgressPercent = 0
  let lastWatchedAt = null

  courseResources.forEach((item) => {
    const watched = Number(item.watchedSeconds || 0)
    const progress = Number(item.progressPercent || 0)
    if (watched > 0 || progress > 0) learnedResources += 1
    if (item.completed) completedResources += 1
    totalByCourse += watched
    sumProgressPercent += progress
    if (parseDateValue(item.lastWatchedAt) > parseDateValue(lastWatchedAt)) lastWatchedAt = item.lastWatchedAt
  })

  const totalResources = courseResources.length
  const row = {
    courseId,
    courseName: courseResources[0].courseName,
    accessType: courseResources.some((item) => item.accessType === 'PURCHASE') ? 'PURCHASE' : 'VIP',
    totalResources,
    learnedResources,
    completedResources,
    totalWatchedSeconds: totalByCourse,
    averageProgressPercent: totalResources > 0 ? (sumProgressPercent / totalResources).toFixed(2) : '0.00',
    completionPercent: totalResources > 0 ? ((completedResources * 100) / totalResources).toFixed(2) : '0.00',
    lastWatchedAt
  }

  const index = courseProgressSummary.value.findIndex((item) => item.courseId === courseId)
  if (index >= 0) courseProgressSummary.value[index] = row
  else courseProgressSummary.value.push(row)

  sortCourseSummaryRows()
}

watch(previewVisible, (visible) => {
  if (!visible) {
    syncLearningProgress(true)
    clearPreviewUrl()
    currentPlayingResource.value = null
  }
})

function connectWs() {
  const token = localStorage.getItem('course_token')
  if (!token) return

  clearReconnectTimer()
  ws = new WebSocket(`${wsBaseUrl()}/ws/chat?token=${encodeURIComponent(token)}`)

  ws.onopen = () => { wsConnected.value = true }
  ws.onclose = () => {
    wsConnected.value = false
    if (!destroyed) reconnectTimer = setTimeout(connectWs, 2500)
  }
  ws.onerror = () => { wsConnected.value = false }

  ws.onmessage = async (event) => {
    try {
      const payload = JSON.parse(event.data)
      if (payload.type !== 'ai_message') return
      const item = {
        id: payload.messageId,
        sessionId: payload.sessionId,
        sender: payload.sender,
        content: payload.content,
        createdAt: payload.createdAt
      }
      if (currentSessionId.value === payload.sessionId && !messages.value.some((msg) => msg.id === payload.messageId)) {
        messages.value.push(item)
      }
      await refreshSessions()
    } catch {
      // ignore malformed push messages
    }
  }
}

function detectPreviewType(contentType = '', fileName = '') {
  const t = contentType.toLowerCase()
  const n = fileName.toLowerCase()
  if (t.startsWith('video/') || /\.(mp4|webm|mov|m4v)$/.test(n)) return 'video'
  if (t.startsWith('audio/') || /\.(mp3|wav|aac|ogg)$/.test(n)) return 'audio'
  if (t.includes('pdf') || n.endsWith('.pdf')) return 'pdf'
  return 'file'
}
function parseFileNameFromDisposition(disposition = '') {
  const utf8Match = disposition.match(/filename\*=UTF-8''([^;]+)/i)
  if (utf8Match?.[1]) {
    try { return decodeURIComponent(utf8Match[1]) } catch { return utf8Match[1] }
  }
  const plainMatch = disposition.match(/filename="?([^\";]+)"?/i)
  return plainMatch?.[1] || ''
}

function applyProgressToLocal(progress) {
  if (!progress || !progress.resourceId) return

  let updatedResource = null
  resources.value = resources.value.map((item) => {
    if (item.id !== progress.resourceId) return item
    updatedResource = {
      ...item,
      watchedSeconds: progress.watchedSeconds,
      durationSeconds: progress.durationSeconds,
      progressPercent: progress.progressPercent,
      completed: progress.completed,
      lastWatchedAt: progress.lastWatchedAt
    }
    return updatedResource
  })

  const idx = progressRecords.value.findIndex((item) => item.resourceId === progress.resourceId)
  if (idx >= 0) {
    progressRecords.value[idx] = { ...progressRecords.value[idx], ...progress }
  }

  if (updatedResource?.courseId) rebuildCourseSummaryByCourseId(updatedResource.courseId)
}

async function syncLearningProgress(force = false) {
  if (!currentPlayingResource.value) return
  if (previewType.value !== 'video' && previewType.value !== 'audio') return
  if (syncingProgress.value) return

  const player = playerRef.value
  if (!player) return

  const watchedSeconds = Math.floor(player.currentTime || 0)
  const durationSeconds = Math.floor(player.duration || 0)
  if (!force && watchedSeconds - lastSyncedSeconds.value < 10) return

  syncingProgress.value = true
  try {
    const result = await platformApi.student.updateLearningProgress(currentPlayingResource.value.id, {
      watchedSeconds,
      durationSeconds: durationSeconds > 0 ? durationSeconds : 0
    })
    lastSyncedSeconds.value = watchedSeconds
    applyProgressToLocal(result)
  } catch {
    // ignore transient errors
  } finally {
    syncingProgress.value = false
  }
}

function onPlayerLoadedMetadata() {
  const player = playerRef.value
  if (!player || !currentPlayingResource.value) return
  const resumeSeconds = Number(currentPlayingResource.value.watchedSeconds || 0)
  if (resumeSeconds > 0 && Number.isFinite(player.duration) && player.duration > resumeSeconds + 5) {
    try { player.currentTime = resumeSeconds } catch { /* ignore */ }
  }
}

function onPlayerTimeUpdate() { syncLearningProgress(false) }
function onPlayerEnded() { syncLearningProgress(true) }
function closePreview() { previewVisible.value = false }
async function refreshSessions() { sessions.value = await platformApi.ai.sessions() }

async function loadAll() {
  const [courseData, orderData, vipData, vipOrderData, resourceData, progressData, summaryData, sessionData] = await Promise.all([
    platformApi.student.marketCourses(),
    platformApi.student.orders(),
    platformApi.student.vipStatus(),
    platformApi.student.vipOrders(),
    platformApi.student.resources(),
    platformApi.student.learningProgress(),
    platformApi.student.courseProgressSummary(),
    platformApi.ai.sessions()
  ])

  marketCourses.value = courseData || []
  orders.value = orderData || []
  vipStatus.value = vipData || { active: false, vipType: 'NONE', vipExpireAt: null }
  vipOrders.value = vipOrderData || []
  resources.value = resourceData || []
  progressRecords.value = progressData || []
  courseProgressSummary.value = summaryData || []
  sessions.value = sessionData || []
  sortCourseSummaryRows()
}

async function createVipOrder(planType) {
  try {
    const data = await platformApi.student.createVipOrder({ planType })
    ElMessage.success(`VIP订单已创建：${data.orderNo}，请在订单中心完成支付`)
    activeTab.value = 'orders'
    await loadAll()
  } catch (err) { ElMessage.error(err.message) }
}

async function payVipOrder(orderNo) {
  try {
    await platformApi.student.payVipOrderMock(orderNo, 'MOCK')
    ElMessage.success('VIP订单支付成功，会员权益已生效')
    await Promise.all([loadAll(), authStore.refreshMe().catch(() => undefined)])
  } catch (err) { ElMessage.error(err.message) }
}

async function cancelVipOrder(orderNo) {
  try {
    await platformApi.student.cancelVipOrder(orderNo, { reason: '学员主动取消VIP订单' })
    ElMessage.success('VIP订单已取消')
    await loadAll()
  } catch (err) { ElMessage.error(err.message) }
}

async function buy(agentCourseId) {
  try {
    const data = await platformApi.student.createOrder({ agentCourseId })
    ElMessage.success(`下单成功：${data.orderNo}（待支付）`)
    activeTab.value = 'orders'
    await loadAll()
  } catch (err) { ElMessage.error(err.message) }
}

async function payMock(orderNo) {
  try { await platformApi.student.payOrderMock(orderNo, 'MOCK'); ElMessage.success('课程订单支付成功'); await loadAll() }
  catch (err) { ElMessage.error(err.message) }
}

async function cancelOrder(orderNo) {
  try { await platformApi.student.cancelOrder(orderNo, { reason: '学员主动取消课程订单' }); ElMessage.success('课程订单已取消'); await loadAll() }
  catch (err) { ElMessage.error(err.message) }
}

async function playResource(resource) {
  if (!resource.canPlay) return ElMessage.warning('当前资源不可播放')
  try {
    const response = await platformApi.student.playResourceBlob(resource.id)
    clearPreviewUrl()
    previewUrl.value = URL.createObjectURL(response.data)
    const contentType = response.headers['content-type'] || resource.contentType || ''
    previewType.value = detectPreviewType(contentType, resource.fileName || '')
    previewTitle.value = `${resource.courseName} / ${resource.title}`
    previewKey.value += 1
    currentPlayingResource.value = resource
    lastSyncedSeconds.value = Number(resource.watchedSeconds || 0)
    previewVisible.value = true
  } catch (err) { ElMessage.error(err.message) }
}

async function downloadResource(resource) {
  if (!resource.canDownload) return ElMessage.warning('仅已购买课程可下载，VIP仅支持在线观看')
  try {
    const response = await platformApi.student.downloadResourceBlob(resource.id)
    const disposition = response.headers['content-disposition'] || ''
    const fileName = parseFileNameFromDisposition(disposition) || resource.fileName || `resource-${resource.id}`
    const blobUrl = URL.createObjectURL(response.data)
    const anchor = document.createElement('a')
    anchor.href = blobUrl
    anchor.download = fileName
    document.body.appendChild(anchor)
    anchor.click()
    document.body.removeChild(anchor)
    URL.revokeObjectURL(blobUrl)
    ElMessage.success('下载开始')
  } catch (err) { ElMessage.error(err.message) }
}

async function sendChat() {
  if (!chatText.value.trim()) return
  try {
    const result = await platformApi.ai.chat({ sessionId: currentSessionId.value, content: chatText.value.trim() })
    currentSessionId.value = result.sessionId
    messages.value = result.messages
    chatText.value = ''
    await refreshSessions()
    if (result.reply) ElMessage.info(result.reply)
  } catch (err) { ElMessage.error(err.message) }
}

async function openSession(row) {
  currentSessionId.value = row.id
  messages.value = await platformApi.ai.messages(row.id)
}

onMounted(async () => {
  try { await loadAll(); connectWs() } catch (err) { ElMessage.error(err.message) }
})

onBeforeUnmount(() => {
  destroyed = true
  clearReconnectTimer()
  syncLearningProgress(true)
  clearPreviewUrl()
  if (ws) { ws.close(); ws = null }
})
</script>
<style scoped>
.student-studio {
  --ink: #eaf1f8;
  --muted: #95a9bf;
  --line: rgba(126, 158, 191, 0.30);
  --gold: #6e95bc;
  --gold-strong: #8bb2d7;
  --bg-deep: #07090e;
  --bg-mid: #0f1420;

  position: relative;
  overflow: hidden;
  border-radius: 22px;
  padding: 22px;
  background:
    radial-gradient(980px 420px at 8% -8%, rgba(136, 171, 207, 0.24) 0%, transparent 58%),
    radial-gradient(760px 360px at 98% 12%, rgba(119, 153, 188, 0.24) 0%, transparent 54%),
    linear-gradient(140deg, #152030 0%, #1a2839 45%, #203041 100%);
}

.student-studio::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: linear-gradient(120deg, rgba(145, 176, 208, 0.08), transparent 32%, rgba(145, 176, 208, 0.08) 100%);
}

.bg-orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  filter: blur(22px);
}

.orb-a {
  width: 260px;
  height: 260px;
  top: -120px;
  right: 14%;
  background: rgba(140, 176, 210, 0.24);
}

.orb-b {
  width: 220px;
  height: 220px;
  left: -80px;
  bottom: 20%;
  background: rgba(119, 153, 188, 0.20);
}

.reveal {
  opacity: 0;
  transform: translateY(14px) scale(0.99);
  animation: reveal-up 620ms cubic-bezier(0.2, 0.65, 0.2, 1) forwards;
}

.reveal:nth-of-type(2) {
  animation-delay: 120ms;
}

@keyframes reveal-up {
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.hero-card {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: 1.3fr 1fr;
  gap: 20px;
  background:
    linear-gradient(145deg, rgba(18, 23, 34, 0.94), rgba(9, 12, 19, 0.88)),
    linear-gradient(90deg, rgba(202, 164, 106, 0.16), transparent);
  border: 1px solid var(--line);
  border-radius: 18px;
  padding: 22px;
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.45), inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

.hero-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  border: 1px solid rgba(145, 176, 208, 0.12);
}

.eyebrow {
  margin: 0;
  color: var(--gold-strong);
  letter-spacing: 2.4px;
  font-size: 11px;
  font-weight: 700;
}

.hero-title {
  margin: 8px 0;
  font-size: clamp(28px, 2.6vw, 38px);
  line-height: 1.18;
  color: var(--ink);
  font-family: 'Bodoni MT', 'Didot', 'Noto Serif SC', 'Songti SC', serif;
  font-weight: 700;
}

.hero-subtitle {
  margin: 0;
  color: #b8c9dc;
  line-height: 1.76;
}

.hero-tags,
.hero-actions,
.metric-grid {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.hero-tags {
  margin-top: 14px;
}

:deep(.soft-tag.el-tag) {
  border-radius: 999px;
  padding: 0 12px;
  border-color: rgba(145, 176, 208, 0.36);
  background: rgba(145, 176, 208, 0.1);
  color: var(--gold-strong);
}

.action-btn {
  border-radius: 10px;
  font-weight: 600;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.action-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 18px rgba(0, 0, 0, 0.3);
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.metric-item {
  background: linear-gradient(145deg, rgba(16, 21, 31, 0.88), rgba(10, 14, 21, 0.9));
  border: 1px solid rgba(126, 158, 191, 0.22);
  border-radius: 12px;
  padding: 10px 12px;
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.metric-item:hover {
  transform: translateY(-2px);
  border-color: rgba(145, 176, 208, 0.55);
  box-shadow: 0 12px 26px rgba(0, 0, 0, 0.34);
}

.metric-label {
  margin: 0;
  color: #8ca1b8;
  font-size: 12px;
}

.metric-value {
  margin: 4px 0 0;
  color: var(--ink);
  font-size: 23px;
  font-weight: 700;
  font-family: 'Avenir Next', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.glass-panel {
  position: relative;
  z-index: 1;
  margin-top: 18px;
  background: linear-gradient(160deg, rgba(12, 16, 24, 0.9), rgba(9, 13, 20, 0.86));
  border: 1px solid var(--line);
  border-radius: 18px;
  padding: 16px;
  backdrop-filter: blur(10px);
  box-shadow: 0 16px 36px rgba(0, 0, 0, 0.36);
}

.panel-head {
  margin-bottom: 12px;
}

.panel-title {
  margin: 0;
  color: var(--ink);
  font-size: 22px;
  font-family: 'Bodoni MT', 'Didot', 'Noto Serif SC', 'Songti SC', serif;
  font-weight: 700;
}

.panel-desc {
  margin: 6px 0 0;
  color: #8ea7be;
  font-size: 13px;
}

.stacked {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-block {
  background: rgba(8, 11, 18, 0.58);
  border: 1px solid rgba(126, 158, 191, 0.2);
  border-radius: 14px;
  padding: 12px;
}

.sub-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin: 8px 0 10px;
}

.sub-head h3 {
  margin: 0;
  color: #e0eaf4;
  font-size: 16px;
}

.sub-head span {
  color: #8ca1b8;
  font-size: 13px;
}

.chat-box {
  border: 1px solid rgba(126, 158, 191, 0.26);
  border-radius: 12px;
  padding: 12px;
  height: 320px;
  overflow: auto;
  background: linear-gradient(160deg, rgba(12, 18, 29, 0.88), rgba(9, 13, 20, 0.92));
}

.chat-item {
  margin-bottom: 8px;
  line-height: 1.5;
  color: #dbe7f3;
}

.chat-item .sender {
  font-weight: 700;
  margin-right: 4px;
  color: #8bb2d7;
}

.chat-action {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

:deep(.studio-tabs .el-tabs__nav-wrap::after) {
  background-color: rgba(126, 158, 191, 0.24);
}

:deep(.studio-tabs .el-tabs__item) {
  font-weight: 600;
  color: #a99573;
}

:deep(.studio-tabs .el-tabs__item.is-active) {
  color: var(--gold-strong);
}

:deep(.studio-tabs .el-tabs__active-bar) {
  background: linear-gradient(90deg, #8bb2d7, #6d93b7);
}

:deep(.studio-table) {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(126, 158, 191, 0.18);
}

:deep(.studio-table.el-table) {
  --el-table-bg-color: rgba(10, 14, 22, 0.86);
  --el-table-tr-bg-color: rgba(10, 14, 22, 0.86);
  --el-table-row-hover-bg-color: rgba(126, 158, 191, 0.13);
  --el-table-header-bg-color: rgba(17, 22, 34, 0.96);
  --el-table-text-color: #d7e3ef;
  --el-table-header-text-color: #8aa7c5;
  --el-table-border-color: rgba(126, 158, 191, 0.24);
}

:deep(.studio-table .el-table__header th) {
  background: linear-gradient(135deg, rgba(23, 30, 45, 0.95), rgba(16, 22, 33, 0.95));
}

:deep(.studio-table .el-table__row td) {
  background: transparent;
}

:deep(.studio-table .el-progress-bar__outer) {
  background-color: rgba(255, 255, 255, 0.12);
}

:deep(.studio-table .el-progress-bar__inner) {
  background: linear-gradient(90deg, #87adcf, #5f7fa0);
}

@media (max-width: 1100px) {
  .hero-card {
    grid-template-columns: 1fr;
  }

  .metric-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .student-studio {
    padding: 14px;
    border-radius: 14px;
  }

  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chat-action {
    flex-direction: column;
  }
}

@media (max-width: 640px) {
  .hero-title {
    font-size: 24px;
  }

  .metric-grid {
    grid-template-columns: 1fr;
  }

  .action-btn {
    width: 100%;
  }
}
</style>


