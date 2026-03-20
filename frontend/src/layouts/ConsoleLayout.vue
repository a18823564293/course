<template>
  <div class="console-shell">
    <aside class="console-sidebar">
      <router-link to="/" class="console-brand">
        <span class="console-brand-mark">CP</span>
        <div>
          <strong>Course Platform</strong>
          <small>{{ roleLabel }}</small>
        </div>
      </router-link>

      <nav class="console-nav">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="console-nav-item"
        >
          <span class="console-nav-icon">{{ item.icon }}</span>
          <span class="console-nav-copy">
            <strong>{{ item.label }}</strong>
            <small>{{ item.description }}</small>
          </span>
        </router-link>
      </nav>

      <div class="console-user-card">
        <p class="console-user-name">{{ auth.user?.displayName || '未命名用户' }}</p>
        <p class="console-user-meta">{{ auth.user?.role || 'NO_ROLE' }}</p>
        <div class="console-user-actions">
          <el-button text @click="goHome">站点首页</el-button>
          <el-button text @click="refreshProfile">刷新</el-button>
        </div>
      </div>
    </aside>

    <div class="console-main">
      <header class="console-header">
        <div>
          <p class="console-header-kicker">{{ roleLabel }}</p>
          <h1>{{ pageTitle }}</h1>
          <p>{{ pageDescription }}</p>
        </div>
        <div class="console-header-actions">
          <el-tag class="console-tag" type="success">{{ auth.user?.displayName || '未登录' }}</el-tag>
          <el-button type="danger" plain @click="logout">退出</el-button>
        </div>
      </header>

      <main class="console-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { CONSOLE_NAV, ROLE_LABELS, roleToConsole } from '../config/navigation'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const consoleKey = computed(() => route.meta.console || roleToConsole(auth.user?.role))
const navItems = computed(() => CONSOLE_NAV[consoleKey.value] || [])
const roleLabel = computed(() => ROLE_LABELS[auth.user?.role] || '控制台')
const pageTitle = computed(() => route.meta.title || '控制台')
const pageDescription = computed(() => route.meta.description || '查看当前工作内容。')

async function refreshProfile() {
  await auth.refreshMe()
}

async function logout() {
  await auth.logout()
  router.replace('/login')
}

function goHome() {
  router.push('/')
}
</script>
