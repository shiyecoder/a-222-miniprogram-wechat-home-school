// pages/login/index.js
const app = getApp()
const api = require('../../utils/api')

Page({
  data: {
    username: '',
    password: '',
    rememberMe: false,
    loading: false
  },

  onLoad() {
    // 检查是否已登录
    if (app.checkLogin()) {
      wx.switchTab({ url: '/pages/index/index' })
      return
    }
    
    // 恢复保存的账号密码
    const savedUsername = wx.getStorageSync('savedUsername')
    const savedPassword = wx.getStorageSync('savedPassword')
    if (savedUsername) {
      this.setData({
        username: savedUsername,
        password: savedPassword,
        rememberMe: true
      })
    }
  },

  // 输入用户名
  onUsernameInput(e) {
    this.setData({ username: e.detail.value })
  },

  // 输入密码
  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },

  // 切换记住密码
  toggleRememberMe() {
    this.setData({ rememberMe: !this.data.rememberMe })
  },

  // 登录
  handleLogin() {
    const { username, password, rememberMe, loading } = this.data

    if (loading) return

    if (!username.trim()) {
      wx.showToast({ title: '请输入用户名', icon: 'none' })
      return
    }

    if (!password.trim()) {
      wx.showToast({ title: '请输入密码', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    api.login({ username, password })
      .then(res => {
        // 登录接口直接返回用户信息和小程序菜单
        const loginData = res.data
        // 构建用户信息对象
        const userInfo = {
          userId: loginData.userId,
          username: loginData.username,
          realName: loginData.realName,
          avatar: loginData.avatar,
          userType: loginData.userType,
          schoolId: loginData.schoolId,
          collegeId: loginData.collegeId
        }
        // 保存token、用户信息和小程序菜单
        app.setLoginInfo(loginData.token, userInfo, loginData.miniMenus || [])
        
        // 记住密码
        if (rememberMe) {
          wx.setStorageSync('savedUsername', username)
          wx.setStorageSync('savedPassword', password)
        } else {
          wx.removeStorageSync('savedUsername')
          wx.removeStorageSync('savedPassword')
        }

        wx.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => {
          wx.switchTab({ url: '/pages/index/index' })
        }, 1500)
      })
      .catch(err => {
        console.error('登录失败:', err)
      })
      .finally(() => {
        this.setData({ loading: false })
      })
  },

  forgotPassword() {
    wx.showToast({ title: '请联系管理员重置密码', icon: 'none' })
  },

  goRegister() {
    wx.navigateTo({ url: '/pages/register/index' })
  }
})








