<template>
  <div class="login-shell">
    <section class="login-intro">
      <p class="login-kicker">SIGN IN</p>
      <h1>登录</h1>
      <p>输入账号后进入对应工作台。</p>

      <div class="login-points">
        <article>
          <strong>后台</strong>
          <span>管理课程、内容、订单和代理权限。</span>
        </article>
        <article>
          <strong>渠道</strong>
          <span>维护上架课程、订单和学员。</span>
        </article>
        <article>
          <strong>学习</strong>
          <span>选课、下单、学习和查看进度。</span>
        </article>
      </div>
    </section>

    <section class="login-card">
      <div class="section-head">
        <div>
          <p class="section-kicker">ACCOUNT</p>
          <h2>账号登录</h2>
        </div>
      </div>

      <el-form label-position="top" :model="form" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="full-btn" :loading="loading" @click="submit">登录</el-button>
        </el-form-item>
      </el-form>

      <p class="auth-footnote">
        没有账号？
        <router-link to="/register">去注册</router-link>
      </p>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { homePath } from '../config/navigation'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

async function submit() {
  if (!form.username.trim() || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }

  loading.value = true
  try {
    const data = await auth.login({
      username: form.username.trim(),
      password: form.password
    })
    ElMessage.success('登录成功')
    router.replace(homePath(data.role))
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const userFromQuery = typeof route.query.username === 'string' ? route.query.username : ''
  if (userFromQuery) {
    form.username = userFromQuery
  }
})
</script>

<style scoped>
.login-shell {
  width: min(1080px, calc(100vw - 32px));
  min-height: 100vh;
  margin: 0 auto;
  padding: 32px 0;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 420px;
  gap: 18px;
  align-items: stretch;
}

.login-intro,
.login-card {
  border-radius: 28px;
  border: 1px solid rgba(24, 49, 76, 0.12);
  box-shadow: 0 28px 80px rgba(24, 40, 58, 0.14);
}

.login-intro {
  padding: 40px;
  background: linear-gradient(145deg, rgba(18, 37, 56, 0.96), rgba(28, 58, 88, 0.92));
  color: #f7f3ed;
}

.login-kicker {
  margin: 0;
  letter-spacing: 2.8px;
  font-size: 12px;
  font-weight: 700;
  color: rgba(222, 232, 242, 0.86);
}

.login-intro h1 {
  margin: 12px 0 8px;
  font-size: clamp(40px, 6vw, 72px);
  line-height: 1;
  font-family: 'Georgia', 'Times New Roman', 'Songti SC', serif;
}

.login-intro > p {
  margin: 0;
  max-width: 520px;
  color: rgba(247, 243, 237, 0.76);
  line-height: 1.8;
}

.login-points {
  margin-top: 28px;
  display: grid;
  gap: 14px;
}

.login-points article {
  padding: 18px 20px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.login-points strong,
.login-points span {
  display: block;
}

.login-points span {
  margin-top: 6px;
  color: rgba(247, 243, 237, 0.72);
}

.login-card {
  padding: 30px;
  background: rgba(255, 253, 249, 0.94);
}

@media (max-width: 980px) {
  .login-shell {
    grid-template-columns: 1fr;
  }
}
</style>
