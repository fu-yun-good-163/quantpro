import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo } from '@/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('admin_token') || '',
    userInfo: null
  }),
  actions: {
    async login(data) {
      const res = await loginApi(data)
      const token = res?.data?.token
      if (!token) {
        throw new Error(res?.message || '登录失败：未获取到 token')
      }
      this.token = token
      localStorage.setItem('admin_token', token)
      return res
    },
    async getUserInfo() {
      const res = await getUserInfo()
      this.userInfo = res.data
      return res.data
    },
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('admin_token')
    }
  }
})
