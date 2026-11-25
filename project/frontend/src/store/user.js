import { defineStore } from 'pinia'
import { login, logout } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: localStorage.getItem('userId') || '',
    username: localStorage.getItem('username') || '',
    realName: localStorage.getItem('realName') || '',
    avatar: localStorage.getItem('avatar') || '',
    userType: localStorage.getItem('userType') || '',
    menus: JSON.parse(localStorage.getItem('menus') || '[]'),
    permissions: JSON.parse(localStorage.getItem('permissions') || '[]')
  }),
  
  getters: {
    isLogin: (state) => !!state.token
  },
  
  actions: {
    // 登录
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        if (res.code === 200) {
          const data = res.data
          this.token = data.token
          this.userId = data.userId
          this.username = data.username
          this.realName = data.realName
          this.avatar = data.avatar
          this.userType = data.userType
          this.menus = data.menus || []
          this.permissions = data.permissions || []
          
          // 持久化存储
          localStorage.setItem('token', data.token)
          localStorage.setItem('userId', data.userId)
          localStorage.setItem('username', data.username)
          localStorage.setItem('realName', data.realName)
          localStorage.setItem('avatar', data.avatar || '')
          localStorage.setItem('userType', data.userType)
          localStorage.setItem('menus', JSON.stringify(data.menus || []))
          localStorage.setItem('permissions', JSON.stringify(data.permissions || []))
          
          return true
        }
        return false
      } catch (error) {
        console.error('登录失败:', error)
        return false
      }
    },
    
    // 退出登录
    logout() {
      this.token = ''
      this.userId = ''
      this.username = ''
      this.realName = ''
      this.avatar = ''
      this.userType = ''
      this.menus = []
      this.permissions = []
      
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('username')
      localStorage.removeItem('realName')
      localStorage.removeItem('avatar')
      localStorage.removeItem('userType')
      localStorage.removeItem('menus')
      localStorage.removeItem('permissions')
    },
    
    // 检查权限
    hasPermission(permission) {
      return this.permissions.includes(permission)
    }
  }
})









