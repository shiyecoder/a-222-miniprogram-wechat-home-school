// pages/setting/index.js
const app = getApp()
const api = require('../../utils/api')

Page({
  data: {
    showPasswordModal: false,
    passwordForm: {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    },
    loading: false
  },

  // 显示修改密码弹窗
  showChangePassword() {
    this.setData({
      showPasswordModal: true,
      passwordForm: { oldPassword: '', newPassword: '', confirmPassword: '' }
    })
  },

  // 隐藏弹窗
  hideModal() {
    this.setData({ showPasswordModal: false })
  },

  onOldPasswordInput(e) {
    this.setData({ 'passwordForm.oldPassword': e.detail.value })
  },

  onNewPasswordInput(e) {
    this.setData({ 'passwordForm.newPassword': e.detail.value })
  },

  onConfirmPasswordInput(e) {
    this.setData({ 'passwordForm.confirmPassword': e.detail.value })
  },

  // 提交修改密码
  submitPassword() {
    const { passwordForm, loading } = this.data

    if (loading) return

    if (!passwordForm.oldPassword) {
      wx.showToast({ title: '请输入原密码', icon: 'none' })
      return
    }

    if (!passwordForm.newPassword) {
      wx.showToast({ title: '请输入新密码', icon: 'none' })
      return
    }

    if (passwordForm.newPassword.length < 6) {
      wx.showToast({ title: '新密码至少6位', icon: 'none' })
      return
    }

    if (passwordForm.newPassword !== passwordForm.confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    api.changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
      .then(res => {
        wx.showToast({ title: '修改成功', icon: 'success' })
        this.setData({ showPasswordModal: false })
      })
      .catch(err => console.error('修改失败:', err))
      .finally(() => this.setData({ loading: false }))
  },

  // 清除缓存
  clearCache() {
    wx.showModal({
      title: '提示',
      content: '确定要清除缓存吗？',
      success: (res) => {
        if (res.confirm) {
          wx.clearStorageSync()
          app.clearLoginInfo()
          wx.showToast({ title: '清除成功', icon: 'success' })
          setTimeout(() => {
            wx.reLaunch({ url: '/pages/login/index' })
          }, 1500)
        }
      }
    })
  },

  // 关于我们
  showAbout() {
    wx.showModal({
      title: '关于我们',
      content: '家校社管理系统 v1.0.0\n高校学生综合服务平台',
      showCancel: false
    })
  }
})








