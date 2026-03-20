import { defineStore } from 'pinia'
import { platformApi } from '../api/platform'

function parseUser() {
  const raw = localStorage.getItem('course_user')
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('course_token') || '',
    user: parseUser()
  }),
  actions: {
    applyAuth(authData) {
      this.token = authData.token
      this.user = {
        userId: authData.userId,
        displayName: authData.displayName,
        role: authData.role,
        permissions: authData.permissions || [],
        vipType: authData.vipType || 'NONE',
        vipExpireAt: authData.vipExpireAt || null
      }
      localStorage.setItem('course_token', this.token)
      localStorage.setItem('course_user', JSON.stringify(this.user))
    },
    async login(payload) {
      const data = await platformApi.auth.login(payload)
      this.applyAuth(data)
      return data
    },
    async refreshMe() {
      if (!this.token) return
      const me = await platformApi.auth.me()
      this.user = {
        userId: me.userId,
        displayName: me.displayName,
        role: me.role,
        permissions: me.permissions || [],
        vipType: me.vipType || 'NONE',
        vipExpireAt: me.vipExpireAt || null
      }
      localStorage.setItem('course_user', JSON.stringify(this.user))
    },
    async logout() {
      if (this.token) {
        try {
          await platformApi.auth.logout()
        } catch {
          // ignore logout failures
        }
      }
      this.token = ''
      this.user = null
      localStorage.removeItem('course_token')
      localStorage.removeItem('course_user')
    }
  }
})
