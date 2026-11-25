// pages/profile/index.js
const app = getApp()
const api = require('../../utils/api')

Page({
  data: {
    userInfo: null,
    formData: {
      realName: '',
      phone: '',
      email: '',
      avatar: ''
    },
    avatarUrl: '',
    loading: false
  },

  onLoad() {
    const userInfo = app.globalData.userInfo || {}
    const avatar = userInfo.avatar || ''
    this.setData({
      userInfo,
      formData: {
        realName: userInfo.realName || '',
        phone: userInfo.phone || '',
        email: userInfo.email || '',
        avatar: avatar
      },
      avatarUrl: this.getAvatarUrl(avatar)
    })
  },

  // 处理头像URL
  getAvatarUrl(avatar) {
    if (!avatar) return ''
    if (avatar.startsWith('http')) return avatar
    // 后端返回的url可能是 /api/files/... 或 /files/...
    if (avatar.startsWith('/api')) return app.globalData.baseUrl.replace('/api', '') + avatar
    if (avatar.startsWith('/files')) return app.globalData.baseUrl + avatar
    return avatar
  },

  onRealNameInput(e) {
    this.setData({ 'formData.realName': e.detail.value })
  },

  onPhoneInput(e) {
    this.setData({ 'formData.phone': e.detail.value })
  },

  onEmailInput(e) {
    this.setData({ 'formData.email': e.detail.value })
  },

  // 选择头像
  chooseAvatar() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath
        this.uploadAvatar(tempFilePath)
      }
    })
  },

  // 上传头像
  uploadAvatar(filePath) {
    wx.showLoading({ title: '上传中...', mask: true })
    
    wx.uploadFile({
      url: app.globalData.baseUrl + '/files/upload',
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + app.globalData.token
      },
      success: (res) => {
        wx.hideLoading()
        try {
          const data = JSON.parse(res.data)
          if (data.code === 200) {
            const avatarUrl = data.data.url
            this.setData({
              'formData.avatar': avatarUrl,
              avatarUrl: this.getAvatarUrl(avatarUrl)
            })
            wx.showToast({ title: '头像上传成功', icon: 'success' })
          } else {
            wx.showToast({ title: data.msg || '上传失败', icon: 'none' })
          }
        } catch (e) {
          wx.showToast({ title: '上传失败', icon: 'none' })
        }
      },
      fail: () => {
        wx.hideLoading()
        wx.showToast({ title: '上传失败', icon: 'none' })
      }
    })
  },

  // 保存资料
  saveProfile() {
    if (this.data.loading) return

    const { formData } = this.data

    if (!formData.realName.trim()) {
      wx.showToast({ title: '请输入姓名', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    api.updateProfile(formData)
      .then(res => {
        // 更新全局用户信息
        const newUserInfo = { ...app.globalData.userInfo, ...formData }
        app.globalData.userInfo = newUserInfo
        wx.setStorageSync('userInfo', newUserInfo)
        
        wx.showToast({ title: '保存成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1500)
      })
      .catch(err => console.error('保存失败:', err))
      .finally(() => this.setData({ loading: false }))
  }
})
