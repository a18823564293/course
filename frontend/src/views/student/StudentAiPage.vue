<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">AI SERVICE</p>
        <h2>把 AI 客服独立成页，对话会更像真实产品。</h2>
        <p>左边看历史会话，右边持续聊天；学习中心不再承担消息列表和客服逻辑。</p>
      </div>
      <div class="page-hero-actions">
        <span class="status-pill">{{ wsConnected ? 'WebSocket 已连接' : 'WebSocket 未连接' }}</span>
        <el-button type="primary" @click="refreshSessions">刷新会话</el-button>
      </div>
    </section>

    <section class="content-grid">
      <article class="glass-panel page-table">
        <div class="toolbar-row">
          <div>
            <p class="section-kicker">SESSION LIST</p>
            <h2>历史会话</h2>
          </div>
        </div>
        <el-table :data="sessions" border @row-click="openSession">
          <el-table-column prop="id" label="会话 ID" width="120" />
          <el-table-column prop="lastActiveAt" label="最近活跃" min-width="180" />
        </el-table>
      </article>

      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">CHAT</p>
            <h2>智能客服对话</h2>
          </div>
        </div>

        <div class="chat-thread">
          <div v-if="!messages.length" class="chat-empty">发送第一条消息后，会在这里展示完整对话。</div>
          <div
            v-for="msg in messages"
            :key="msg.id || `${msg.createdAt}-${msg.content}`"
            class="chat-bubble"
            :class="{ 'chat-bubble--self': msg.sender === 'USER' || msg.sender === 'STUDENT' }"
          >
            <strong>{{ msg.sender }}</strong>
            <p>{{ msg.content }}</p>
            <span>{{ msg.createdAt }}</span>
          </div>
        </div>

        <div class="chat-composer">
          <el-input v-model="chatText" placeholder="输入咨询内容" @keyup.enter="sendChat" />
          <el-button type="primary" @click="sendChat">发送</el-button>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { platformApi } from '../../api/platform'

const sessions = ref([])
const messages = ref([])
const currentSessionId = ref(null)
const chatText = ref('')
const wsConnected = ref(false)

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

async function refreshSessions() {
  try {
    sessions.value = await platformApi.ai.sessions()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function openSession(row) {
  try {
    currentSessionId.value = row.id
    messages.value = await platformApi.ai.messages(row.id)
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function sendChat() {
  if (!chatText.value.trim()) return
  try {
    const result = await platformApi.ai.chat({
      sessionId: currentSessionId.value,
      content: chatText.value.trim()
    })
    currentSessionId.value = result.sessionId
    messages.value = result.messages || []
    chatText.value = ''
    await refreshSessions()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function connectWs() {
  const token = localStorage.getItem('course_token')
  if (!token) return

  clearReconnectTimer()
  ws = new WebSocket(`${wsBaseUrl()}/ws/chat?token=${encodeURIComponent(token)}`)

  ws.onopen = () => {
    wsConnected.value = true
  }

  ws.onclose = () => {
    wsConnected.value = false
    if (!destroyed) {
      reconnectTimer = setTimeout(connectWs, 2500)
    }
  }

  ws.onerror = () => {
    wsConnected.value = false
  }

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
      // ignore malformed pushes
    }
  }
}

onMounted(async () => {
  await refreshSessions()
  connectWs()
})

onBeforeUnmount(() => {
  destroyed = true
  clearReconnectTimer()
  if (ws) {
    ws.close()
    ws = null
  }
})
</script>

<style scoped>
.chat-thread {
  display: grid;
  gap: 12px;
  min-height: 360px;
  max-height: 520px;
  overflow: auto;
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.68);
  border: 1px solid rgba(24, 49, 76, 0.08);
}

.chat-empty {
  color: #65788a;
  text-align: center;
  margin-top: 100px;
}

.chat-bubble {
  justify-self: start;
  max-width: 86%;
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(17, 39, 58, 0.08);
  color: #173149;
}

.chat-bubble--self {
  justify-self: end;
  background: rgba(200, 106, 61, 0.12);
}

.chat-bubble strong,
.chat-bubble p,
.chat-bubble span {
  display: block;
}

.chat-bubble p {
  margin: 8px 0 0;
  line-height: 1.6;
}

.chat-bubble span {
  margin-top: 8px;
  font-size: 12px;
  color: #6c8092;
}

.chat-composer {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 12px;
  margin-top: 16px;
}
</style>
