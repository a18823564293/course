<template>
  <div class="marketing-page">
    <section class="home-hero">
      <div>
        <p class="marketing-kicker">COURSE PLATFORM</p>
        <h1>课程、渠道、学习三端分开处理。</h1>
        <p class="marketing-lead">按角色进入对应工作台，不在一个页面里堆所有事情。</p>
        <div class="marketing-actions">
          <router-link class="hero-link hero-link--primary" :to="primaryEntry">
            {{ auth.token ? '进入工作台' : '登录' }}
          </router-link>
          <router-link class="hero-link hero-link--ghost" to="/register">注册</router-link>
        </div>
      </div>

      <div class="home-matrix">
        <article>
          <strong>管理员</strong>
          <span>课程、内容、订单、运维</span>
        </article>
        <article>
          <strong>代理商</strong>
          <span>货架、订单、学员</span>
        </article>
        <article>
          <strong>学员</strong>
          <span>选课、学习、进度、AI</span>
        </article>
      </div>
    </section>

    <section class="feature-grid">
      <article class="feature-card">
        <h2>管理员端</h2>
        <p>独立处理分类、课程、内容、订单和运维。</p>
        <router-link to="/admin/dashboard">进入后台</router-link>
      </article>
      <article class="feature-card">
        <h2>代理商端</h2>
        <p>独立处理上架课程、渠道订单和学员。</p>
        <router-link to="/agent/dashboard">进入渠道台</router-link>
      </article>
      <article class="feature-card">
        <h2>学员端</h2>
        <p>独立处理选课、订单、学习和 AI 咨询。</p>
        <router-link to="/student/overview">进入学习台</router-link>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '../stores/auth'
import { homePath } from '../config/navigation'

const auth = useAuthStore()

const primaryEntry = computed(() => {
  if (!auth.token) return '/login'
  return homePath(auth.user?.role)
})
</script>

<style scoped>
.home-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) 360px;
  gap: 20px;
  padding: 34px;
  border-radius: 28px;
  border: 1px solid rgba(24, 49, 76, 0.12);
  background: linear-gradient(135deg, rgba(19, 39, 58, 0.96), rgba(24, 54, 82, 0.92));
  color: #f9f7f3;
  box-shadow: 0 28px 80px rgba(24, 40, 58, 0.14);
}

.home-hero h1 {
  margin: 10px 0 12px;
  font-size: clamp(34px, 5vw, 58px);
  line-height: 1.08;
  font-family: 'Georgia', 'Times New Roman', 'Songti SC', serif;
}

.home-matrix {
  display: grid;
  gap: 14px;
}

.home-matrix article {
  padding: 18px 20px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.home-matrix strong,
.home-matrix span {
  display: block;
}

.home-matrix span {
  margin-top: 6px;
  color: rgba(248, 246, 241, 0.72);
}

@media (max-width: 980px) {
  .home-hero {
    grid-template-columns: 1fr;
  }
}
</style>
