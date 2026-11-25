// pages/activity/detail.js
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    id: null,
    activity: null,
    isSignedUp: false,
    loading: false,
    showCodeInput: false,
    manualCode: ''
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id })
      this.loadDetail()
    }
  },

  // 加载详情
  loadDetail() {
    api.getActivityDetail(this.data.id)
      .then(res => {
        const activity = res.data
        activity.typeName = util.getActivityTypeName(activity.activityType)
        activity.statusName = util.getActivityStatusName(activity.status)
        activity.startTimeStr = util.formatDate(activity.startTime, 'YYYY-MM-DD HH:mm')
        activity.endTimeStr = util.formatDate(activity.endTime, 'YYYY-MM-DD HH:mm')
        activity.coverImage = util.getImageUrl(activity.coverImage)
        
        this.setData({ 
          activity,
          isSignedUp: activity.isSignedUp || false
        })
      })
      .catch(err => console.error('加载详情失败:', err))
  },

  // 报名
  handleSignup() {
    if (this.data.loading) return
    this.setData({ loading: true })

    api.signupActivity(this.data.id)
      .then(res => {
        wx.showToast({ title: '报名成功', icon: 'success' })
        this.setData({ isSignedUp: true })
        this.loadDetail()
      })
      .catch(err => {
        console.error('报名失败:', err)
        wx.showToast({ title: err.message || '报名失败', icon: 'none' })
      })
      .finally(() => this.setData({ loading: false }))
  },

  // 取消报名
  handleCancel() {
    wx.showModal({
      title: '提示',
      content: '确定要取消报名吗？',
      success: (res) => {
        if (res.confirm) {
          this.setData({ loading: true })
          api.cancelActivitySignup(this.data.id)
            .then(res => {
              wx.showToast({ title: '已取消报名', icon: 'success' })
              this.setData({ isSignedUp: false })
              this.loadDetail()
            })
            .catch(err => console.error('取消失败:', err))
            .finally(() => this.setData({ loading: false }))
        }
      }
    })
  },

  // 扫码签到
  handleScanSign() {
    const that = this
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ['qrCode', 'barCode'],
      success(res) {
        const signCode = res.result
        if (!signCode) {
          wx.showToast({ title: '未识别到签到码', icon: 'none' })
          return
        }
        that.doScanSign(signCode)
      },
      fail(err) {
        if (err.errMsg && err.errMsg.indexOf('cancel') === -1) {
          wx.showToast({ title: '扫码失败', icon: 'none' })
        }
      }
    })
  },

  // 显示手动输入框
  showManualInput() {
    this.setData({ showCodeInput: true, manualCode: '' })
  },

  // 手动输入签到码
  onCodeInput(e) {
    this.setData({ manualCode: e.detail.value })
  },

  // 提交手动输入的签到码
  submitManualCode() {
    const code = this.data.manualCode.trim()
    if (!code) {
      wx.showToast({ title: '请输入签到码', icon: 'none' })
      return
    }
    this.doScanSign(code)
  },

  // 取消手动输入
  cancelManualInput() {
    this.setData({ showCodeInput: false, manualCode: '' })
  },

  // 执行扫码签到
  doScanSign(signCode) {
    this.setData({ loading: true })
    api.scanSignIn(signCode)
      .then(res => {
        wx.showToast({ title: '签到成功', icon: 'success' })
        this.setData({ showCodeInput: false, manualCode: '' })
        this.loadDetail()
      })
      .catch(err => {
        console.error('签到失败:', err)
        wx.showToast({ title: err.message || '签到失败', icon: 'none' })
      })
      .finally(() => this.setData({ loading: false }))
  },

  // 旧签到（保留兼容）
  handleSignIn() {
    this.handleScanSign()
  }
})







