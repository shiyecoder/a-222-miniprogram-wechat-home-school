// pages/student/score/index.js
const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    semesters: ['2024-2025-2', '2024-2025-1', '2023-2024-2', '2023-2024-1'],
    semesterIndex: 0,
    scoreList: [],
    summary: {
      totalCredits: 0,
      avgGpa: 0,
      passRate: 0
    },
    loading: false
  },

  onLoad() {
    this.loadScores()
  },

  onPullDownRefresh() {
    this.loadScores()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  // 切换学期
  onSemesterChange(e) {
    this.setData({ semesterIndex: e.detail.value })
    this.loadScores()
  },

  // 加载成绩
  loadScores() {
    const userInfo = app.globalData.userInfo || {}
    if (!userInfo.userId) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    api.getMyScores({
      current: 1,
      size: 100,
      semester: this.data.semesters[this.data.semesterIndex],
      studentId: userInfo.userId
    }).then(res => {
      const records = res.data.records || []
      // 计算汇总
      let totalCredits = 0
      let totalGpa = 0
      let passCount = 0

      records.forEach(item => {
        totalCredits += item.credit || 0
        totalGpa += (item.gpa || 0) * (item.credit || 1)
        if (item.totalScore >= 60) passCount++
      })

      const avgGpa = records.length > 0 ? (totalGpa / totalCredits).toFixed(2) : 0
      const passRate = records.length > 0 ? ((passCount / records.length) * 100).toFixed(0) : 0

      this.setData({
        scoreList: records,
        summary: {
          totalCredits,
          avgGpa,
          passRate
        }
      })
    }).catch(err => {
      console.error('加载成绩失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 查看成绩详情
  onScoreTap(e) {
    const score = e.currentTarget.dataset.score
    wx.showModal({
      title: score.courseName,
      content: `平时成绩：${score.regularScore || '-'}\n期中成绩：${score.midtermScore || '-'}\n期末成绩：${score.finalScore || '-'}\n总成绩：${score.totalScore || '-'}\n绩点：${score.gpa || '-'}`,
      showCancel: false
    })
  }
})
