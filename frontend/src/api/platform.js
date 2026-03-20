import axios from 'axios'
import http from './http'

const binaryHttp = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 30000
})

binaryHttp.interceptors.request.use((config) => {
  const token = localStorage.getItem('course_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export const platformApi = {
  auth: {
    register: (payload) => http.post('/api/auth/register', payload),
    login: (payload) => http.post('/api/auth/login', payload),
    me: () => http.get('/api/auth/me'),
    logout: () => http.post('/api/auth/logout'),
    loginLogs: (params) => http.get('/api/auth/login-logs', { params })
  },
  admin: {
    dashboard: () => http.get('/api/admin/dashboard'),
    agents: () => http.get('/api/admin/agents'),
    assignPermissions: (agentId, payload) => http.post(`/api/admin/agents/${agentId}/permissions`, payload),
    categories: () => http.get('/api/admin/categories'),
    createCategory: (payload) => http.post('/api/admin/categories', payload),
    updateCategory: (categoryId, payload) => http.put(`/api/admin/categories/${categoryId}`, payload),
    deleteCategory: (categoryId) => http.delete(`/api/admin/categories/${categoryId}`),
    courses: () => http.get('/api/admin/courses'),
    createCourse: (payload) => http.post('/api/admin/courses', payload),
    updateCourse: (courseId, payload) => http.put(`/api/admin/courses/${courseId}`, payload),
    updateCourseStatus: (courseId, status) =>
      http.post(`/api/admin/courses/${courseId}/status`, null, { params: { status } }),
    courseChapters: (courseId) => http.get(`/api/admin/courses/${courseId}/chapters`),
    createCourseChapter: (courseId, payload) => http.post(`/api/admin/courses/${courseId}/chapters`, payload),
    updateCourseChapter: (courseId, chapterId, payload) =>
      http.put(`/api/admin/courses/${courseId}/chapters/${chapterId}`, payload),
    reorderCourseChapters: (courseId, payload) =>
      http.post(`/api/admin/courses/${courseId}/chapters/reorder`, payload),
    deleteCourseChapter: (courseId, chapterId) =>
      http.delete(`/api/admin/courses/${courseId}/chapters/${chapterId}`),
    orders: () => http.get('/api/admin/orders'),
    exportOrdersBlob: () =>
      binaryHttp.get('/api/admin/orders/export', { responseType: 'blob' }),
    courseResources: (courseId) => http.get(`/api/admin/courses/${courseId}/resources`),
    createTextResource: (courseId, payload) => http.post(`/api/admin/courses/${courseId}/resources/text`, payload),
    uploadCourseResource: (courseId, formData, config = {}) =>
      http.post(`/api/admin/courses/${courseId}/resources/upload`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
        timeout: 120000,
        ...config
      }),
    deleteCourseResource: (courseId, resourceId) =>
      http.delete(`/api/admin/courses/${courseId}/resources/${resourceId}`),
    auditLogs: (params) => http.get('/api/admin/ops/audit/logs', { params }),
    loginLogs: (params) => http.get('/api/admin/ops/login/logs', { params }),
    rateLimitRules: () => http.get('/api/admin/ops/rate-limit/rules'),
    saveRateLimitRule: (payload) => http.post('/api/admin/ops/rate-limit/rules', payload),
    deleteRateLimitRule: (ruleKey) =>
      http.delete(`/api/admin/ops/rate-limit/rules/${encodeURIComponent(ruleKey)}`),
    rateLimitCounters: (limit = 200) =>
      http.get('/api/admin/ops/rate-limit/counters', { params: { limit } })
  },
  agent: {
    availableCourses: () => http.get('/api/agent/courses/available'),
    shelfCourse: (payload) => http.post('/api/agent/courses/shelf', payload),
    myCourses: () => http.get('/api/agent/courses/mine'),
    orders: () => http.get('/api/agent/orders'),
    exportOrdersBlob: () =>
      binaryHttp.get('/api/agent/orders/export', { responseType: 'blob' }),
    dashboard: () => http.get('/api/agent/dashboard'),
    students: () => http.get('/api/agent/students')
  },
  student: {
    marketCourses: () => http.get('/api/student/courses'),
    createOrder: (payload) => http.post('/api/student/orders', payload),
    createOrderAlipayPayment: (orderNo) => http.post(`/api/student/orders/${orderNo}/pay/alipay-f2f`),
    refreshOrderAlipayPayment: (orderNo) => http.post(`/api/student/orders/${orderNo}/pay/alipay-f2f/refresh`),
    payOrderMock: (orderNo, channel = 'MOCK') =>
      http.post(`/api/student/orders/${orderNo}/pay-mock`, null, { params: { channel } }),
    cancelOrder: (orderNo, payload) => http.post(`/api/student/orders/${orderNo}/cancel`, payload || {}),
    orders: () => http.get('/api/student/orders'),
    vipStatus: () => http.get('/api/student/vip/status'),
    createVipOrder: (payload) => http.post('/api/student/vip/orders', payload),
    vipOrders: () => http.get('/api/student/vip/orders'),
    createVipAlipayPayment: (orderNo) => http.post(`/api/student/vip/orders/${orderNo}/pay/alipay-f2f`),
    refreshVipAlipayPayment: (orderNo) => http.post(`/api/student/vip/orders/${orderNo}/pay/alipay-f2f/refresh`),
    payVipOrderMock: (orderNo, channel = 'MOCK') =>
      http.post(`/api/student/vip/orders/${orderNo}/pay-mock`, null, { params: { channel } }),
    cancelVipOrder: (orderNo, payload) => http.post(`/api/student/vip/orders/${orderNo}/cancel`, payload || {}),
    resources: () => http.get('/api/student/resources'),
    learningProgress: () => http.get('/api/student/progress'),
    courseProgressSummary: () => http.get('/api/student/progress/course-summary'),
    updateLearningProgress: (resourceId, payload) =>
      http.post(`/api/student/resources/${resourceId}/progress`, payload),
    playResourceBlob: (resourceId) =>
      binaryHttp.get(`/api/student/resources/${resourceId}/play`, { responseType: 'blob' }),
    downloadResourceBlob: (resourceId) =>
      binaryHttp.get(`/api/student/resources/${resourceId}/download`, { responseType: 'blob' })
  },
  ai: {
    chat: (payload) => http.post('/api/ai/chat', payload),
    sessions: () => http.get('/api/ai/sessions'),
    messages: (sessionId) => http.get(`/api/ai/sessions/${sessionId}/messages`)
  }
}
