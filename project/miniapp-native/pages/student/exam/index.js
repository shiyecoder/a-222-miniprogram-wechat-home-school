// pages/student/exam/index.js
const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    tabs: ['可报名', '已报名'],
    currentTab: 0,
    examList: [],
    mySignups: [],
    loading: false
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  // 切换Tab
  switchTab(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ currentTab: index })
    this.loadData()
  },

  // 加载数据
  loadData() {
    if (this.data.currentTab === 0) {
      this.loadExams()
    } else {
      this.loadMySignups()
    }
  },

  // 加载可报名考试
  loadExams() {
    this.setData({ loading: true })

    api.getExamList({
      current: 1,
      size: 50,
      status: 1 // 报名中
    }).then(res => {
      const records = (res.data.records || []).map(item => ({
        ...item,
        signupStartDate: util.formatDate(item.signupStartTime, 'MM-DD'),
        signupEndDate: util.formatDate(item.signupEndTime, 'MM-DD'),
        examDate: util.formatDate(item.examTime, 'MM-DD HH:mm')
      }))
      this.setData({ examList: records })
    }).catch(err => {
      console.error('加载失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 加载我的报名
  loadMySignups() {
    const userInfo = app.globalData.userInfo || {}
    this.setData({ loading: true })

    api.getMyExamSignups({
      current: 1,
      size: 50,
      studentId: userInfo.userId
    }).then(res => {
      const records = (res.data.records || []).map(item => ({
        ...item,
        signupDate: util.formatDate(item.signupTime, 'MM-DD HH:mm'),
        payStatusName: item.payStatus === 1 ? '已支付' : '待支付',
        statusName: item.status === 1 ? '有效' : '已取消'
      }))
      this.setData({ mySignups: records })
    }).catch(err => {
      console.error('加载失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 报名考试
  signupExam(e) {
    const exam = e.currentTarget.dataset.exam
    const userInfo = app.globalData.userInfo || {}

    wx.showModal({
      title: '确认报名',
      content: `确定要报名"${exam.examName}"吗？报名费：${exam.fee || 0}元`,
      success: (res) => {
        if (res.confirm) {
          api.signupExam({
            examId: exam.id,
            studentId: userInfo.userId
          }).then(() => {
            wx.showToast({ title: '报名成功', icon: 'success' })
            this.loadExams()
          }).catch(err => {
            console.error('报名失败:', err)
          })
        }
      }
    })
  },

  // 查看详情
  viewDetail(e) {
    const signup = e.currentTarget.dataset.signup
    wx.showModal({
      title: signup.examName,
      content: `报名时间：${signup.signupDate}\n支付状态：${signup.payStatusName}\n报名状态：${signup.statusName}`,
      showCancel: false
    })
  }
})
