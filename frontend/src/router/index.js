import { createRouter, createWebHistory } from 'vue-router'
import { homePath } from '../config/navigation'

const HomeView = () => import('../views/HomeView.vue')
const LoginView = () => import('../views/LoginView.vue')
const RegisterView = () => import('../views/RegisterView.vue')
const ConsoleLayout = () => import('../layouts/ConsoleLayout.vue')
const AdminDashboardPage = () => import('../views/admin/AdminDashboardPage.vue')
const AdminCategoriesPage = () => import('../views/admin/AdminCategoriesPage.vue')
const AdminCoursesPage = () => import('../views/admin/AdminCoursesPage.vue')
const AdminContentPage = () => import('../views/admin/AdminContentPage.vue')
const AdminAgentsPage = () => import('../views/admin/AdminAgentsPage.vue')
const AdminOrdersPage = () => import('../views/admin/AdminOrdersPage.vue')
const AdminOperationsPage = () => import('../views/admin/AdminOperationsPage.vue')
const AgentDashboardPage = () => import('../views/agent/AgentDashboardPage.vue')
const AgentCoursesPage = () => import('../views/agent/AgentCoursesPage.vue')
const AgentOrdersPage = () => import('../views/agent/AgentOrdersPage.vue')
const AgentStudentsPage = () => import('../views/agent/AgentStudentsPage.vue')
const StudentOverviewPage = () => import('../views/student/StudentOverviewPage.vue')
const StudentMarketPage = () => import('../views/student/StudentMarketPage.vue')
const StudentOrdersPage = () => import('../views/student/StudentOrdersPage.vue')
const StudentLearnPage = () => import('../views/student/StudentLearnPage.vue')
const StudentProgressPage = () => import('../views/student/StudentProgressPage.vue')
const StudentAiPage = () => import('../views/student/StudentAiPage.vue')

function getUser() {
  const raw = localStorage.getItem('course_user')
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

const routes = [
  { path: '/', component: HomeView, meta: { public: true } },
  { path: '/login', component: LoginView, meta: { guestOnly: true } },
  { path: '/register', component: RegisterView, meta: { guestOnly: true } },
  {
    path: '/admin',
    component: ConsoleLayout,
    meta: { role: 'SUPER_ADMIN', console: 'admin' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: AdminDashboardPage, meta: { role: 'SUPER_ADMIN', console: 'admin', title: '管理首页', description: '平台总览。' } },
      { path: 'categories', component: AdminCategoriesPage, meta: { role: 'SUPER_ADMIN', console: 'admin', title: '分类管理', description: '维护课程分类。' } },
      { path: 'courses', component: AdminCoursesPage, meta: { role: 'SUPER_ADMIN', console: 'admin', title: '课程管理', description: '维护课程资料。' } },
      { path: 'content', component: AdminContentPage, meta: { role: 'SUPER_ADMIN', console: 'admin', title: '内容中心', description: '管理章节与资源。' } },
      { path: 'agents', component: AdminAgentsPage, meta: { role: 'SUPER_ADMIN', console: 'admin', title: '代理权限', description: '查看代理权限。' } },
      { path: 'orders', component: AdminOrdersPage, meta: { role: 'SUPER_ADMIN', console: 'admin', title: '订单中心', description: '查看平台订单。' } },
      { path: 'operations', component: AdminOperationsPage, meta: { role: 'SUPER_ADMIN', console: 'admin', title: '运维中心', description: '查看日志与规则。' } }
    ]
  },
  {
    path: '/agent',
    component: ConsoleLayout,
    meta: { role: 'AGENT', console: 'agent' },
    children: [
      { path: '', redirect: '/agent/dashboard' },
      { path: 'dashboard', component: AgentDashboardPage, meta: { role: 'AGENT', console: 'agent', title: '代理首页', description: '查看经营数据。' } },
      { path: 'courses', component: AgentCoursesPage, meta: { role: 'AGENT', console: 'agent', title: '课程货架', description: '维护上架课程。' } },
      { path: 'orders', component: AgentOrdersPage, meta: { role: 'AGENT', console: 'agent', title: '渠道订单', description: '查看渠道订单。' } },
      { path: 'students', component: AgentStudentsPage, meta: { role: 'AGENT', console: 'agent', title: '学员列表', description: '查看渠道学员。' } }
    ]
  },
  {
    path: '/student',
    component: ConsoleLayout,
    meta: { role: 'STUDENT', console: 'student' },
    children: [
      { path: '', redirect: '/student/overview' },
      { path: 'overview', component: StudentOverviewPage, meta: { role: 'STUDENT', console: 'student', title: '学习首页', description: '查看学习总览。' } },
      { path: 'market', component: StudentMarketPage, meta: { role: 'STUDENT', console: 'student', title: '课程市场', description: '浏览课程并下单。' } },
      { path: 'orders', component: StudentOrdersPage, meta: { role: 'STUDENT', console: 'student', title: '订单中心', description: '查看课程与 VIP 订单。' } },
      { path: 'learn', component: StudentLearnPage, meta: { role: 'STUDENT', console: 'student', title: '学习中心', description: '播放和下载资源。' } },
      { path: 'progress', component: StudentProgressPage, meta: { role: 'STUDENT', console: 'student', title: '进度分析', description: '查看学习记录。' } },
      { path: 'ai', component: StudentAiPage, meta: { role: 'STUDENT', console: 'student', title: 'AI 客服', description: '查看聊天会话。' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('course_token')
  const user = getUser()
  const guestOnly = to.matched.some((item) => item.meta.guestOnly)
  const requiredRole = [...to.matched].reverse().find((item) => item.meta.role)?.meta.role

  if (guestOnly && token) {
    next(homePath(user?.role))
    return
  }

  if (requiredRole && !token) {
    next('/login')
    return
  }

  if (requiredRole && user?.role !== requiredRole) {
    next(homePath(user?.role))
    return
  }

  next()
})

export default router
