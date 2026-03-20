export const ROLE_LABELS = {
  SUPER_ADMIN: '超级管理员',
  AGENT: '代理商',
  STUDENT: '学员'
}

export const CONSOLE_NAV = {
  admin: [
    { to: '/admin/dashboard', label: '首页', icon: '01', description: '平台总览' },
    { to: '/admin/categories', label: '分类', icon: '02', description: '课程分类' },
    { to: '/admin/courses', label: '课程', icon: '03', description: '课程资料' },
    { to: '/admin/content', label: '内容', icon: '04', description: '章节资源' },
    { to: '/admin/agents', label: '代理', icon: '05', description: '代理权限' },
    { to: '/admin/orders', label: '订单', icon: '06', description: '平台订单' },
    { to: '/admin/operations', label: '运维', icon: '07', description: '日志限流' }
  ],
  agent: [
    { to: '/agent/dashboard', label: '首页', icon: '01', description: '经营数据' },
    { to: '/agent/courses', label: '货架', icon: '02', description: '上架课程' },
    { to: '/agent/orders', label: '订单', icon: '03', description: '渠道订单' },
    { to: '/agent/students', label: '学员', icon: '04', description: '渠道学员' }
  ],
  student: [
    { to: '/student/overview', label: '首页', icon: '01', description: '学习总览' },
    { to: '/student/market', label: '市场', icon: '02', description: '选课下单' },
    { to: '/student/orders', label: '订单', icon: '03', description: '课程与 VIP' },
    { to: '/student/learn', label: '学习', icon: '04', description: '播放下载' },
    { to: '/student/progress', label: '进度', icon: '05', description: '学习记录' },
    { to: '/student/ai', label: 'AI', icon: '06', description: '智能客服' }
  ]
}

export function roleToConsole(role) {
  if (role === 'SUPER_ADMIN') return 'admin'
  if (role === 'AGENT') return 'agent'
  if (role === 'STUDENT') return 'student'
  return ''
}

export function homePath(role) {
  if (role === 'SUPER_ADMIN') return '/admin/dashboard'
  if (role === 'AGENT') return '/agent/dashboard'
  if (role === 'STUDENT') return '/student/overview'
  return '/login'
}
