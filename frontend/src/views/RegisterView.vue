<template>
  <div class="auth-page">
    <section class="auth-showcase">
      <p class="marketing-kicker">CREATE ACCOUNT</p>
      <h1>先注册，再进入更清晰的学员学习台。</h1>
      <p>
        注册成功后会回到登录页，并自动帮你填好用户名。之后你可以单独进入课程市场、订单中心、学习中心和进度分析页面。
      </p>
      <div class="feature-card feature-card--soft">
        <h2>注册规则</h2>
        <ul class="check-list">
          <li>用户名支持 4 到 32 位字母、数字或下划线。</li>
          <li>显示名称建议填写真实昵称，后续会出现在学习台和日志中。</li>
          <li>密码至少 6 位。</li>
        </ul>
      </div>
    </section>

    <section class="auth-card">
      <div class="section-head">
        <div>
          <p class="section-kicker">REGISTER</p>
          <h2>学员注册</h2>
        </div>
      </div>

      <el-form label-position="top" :model="form" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="例如 student_new" />
        </el-form-item>
        <el-form-item label="显示名称">
          <el-input v-model="form.displayName" placeholder="请输入昵称或姓名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="full-btn" :loading="loading" @click="submit">注册并返回登录</el-button>
        </el-form-item>
      </el-form>

      <p class="auth-footnote">
        已有账号？
        <router-link to="/login">去登录</router-link>
      </p>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { platformApi } from '../api/platform'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  displayName: '',
  password: '',
  confirmPassword: ''
})

function usernameValid(value) {
  return /^[a-zA-Z0-9_]{4,32}$/.test(value || '')
}

async function submit() {
  if (!usernameValid(form.username)) {
    ElMessage.warning('用户名需为 4 到 32 位字母、数字或下划线')
    return
  }
  if (!form.displayName.trim() || form.displayName.trim().length < 2) {
    ElMessage.warning('显示名称至少需要 2 个字符')
    return
  }
  if (!form.password || form.password.length < 6) {
    ElMessage.warning('密码至少需要 6 位')
    return
  }
  if (form.password !== form.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }

  loading.value = true
  try {
    await platformApi.auth.register({
      username: form.username.trim(),
      displayName: form.displayName.trim(),
      password: form.password
    })
    ElMessage.success('注册成功，请登录')
    router.replace({
      path: '/login',
      query: { username: form.username.trim() }
    })
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    loading.value = false
  }
}
</script>
