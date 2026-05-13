import { defineStore } from 'pinia'
import { login, register, logout, getInfo } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: {},
    roles: []
  }),
  getters: {
    isAdmin: (state) => state.roles.includes('admin'),
    isStudent: (state) => state.roles.includes('student')
  },
  actions: {
    async loginAction(loginForm) {
      const res = await login(loginForm)
      this.token = res.data.token
      setToken(res.data.token)
      this.userInfo = res.data.userInfo
      this.roles = res.data.userInfo.roles
      localStorage.setItem('exam_roles', JSON.stringify(this.roles))
      if (this.roles.includes('admin')) {
        router.push('/admin/dashboard')
      } else {
        router.push('/student/home')
      }
    },
    async registerAction(registerForm) {
      await register(registerForm)
      router.push('/login')
    },
    async logoutAction() {
      await logout()
      this.token = ''
      this.userInfo = {}
      this.roles = []
      removeToken()
      localStorage.removeItem('exam_roles')
      router.push('/login')
    },
    async getInfoAction() {
      const res = await getInfo()
      this.userInfo = res.data
      this.roles = res.data.roles
      localStorage.setItem('exam_roles', JSON.stringify(this.roles))
    }
  }
})