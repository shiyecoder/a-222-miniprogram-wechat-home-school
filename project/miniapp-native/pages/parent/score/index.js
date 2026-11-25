// pages/parent/score/index.js
const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    children: [],
    selectedChild: null,
    semesters: ['2024-2025-2', '2024-2025-1', '2023-2024-2', '2023-2024-1'],
    semesterIndex: 0,
    scoreList: [],
    summary: {
      avgScore: 0,
      avgGpa: 0
    },
    loading: false
  },

  onLoad() {
    this.loadChildren()
  },

  onPullDownRefresh() {
    if (this.data.selectedChild) {
      this.loadScores()
    }
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  // 加载绑定的学生
  loadChildren() {
    api.getMyChildren().then(res => {
      const children = res.data || []
      this.setData({ children })
      if (children.length > 0) {
        this.setData({ selectedChild: children[0] })
        this.loadScores()
      }
    }).catch(err => {
      console.error('加载失败:', err)
    })
  },

  // 切换学生
  onChildChange(e) {
    const index = e.detail.value
    this.setData({ selectedChild: this.data.children[index] })
    this.loadScores()
  },

  // 切换学期
  onSemesterChange(e) {
    this.setData({ semesterIndex: e.detail.value })
    this.loadScores()
  },

  // 加载成绩
  loadScores() {
    if (!this.data.selectedChild) return
    
    this.setData({ loading: true })

    api.getChildScores(this.data.selectedChild.id, {
      current: 1,
      size: 100,
      semester: this.data.semesters[this.data.semesterIndex]
    }).then(res => {
      const records = res.data.records || []
      
      // 计算平均分和绩点
      let totalScore = 0, totalGpa = 0
      records.forEach(item => {
        totalScore += item.totalScore || 0
        totalGpa += item.gpa || 0
      })

      const avgScore = records.length > 0 ? (totalScore / records.length).toFixed(1) : 0
      const avgGpa = records.length > 0 ? (totalGpa / records.length).toFixed(2) : 0

      this.setData({
        scoreList: records,
        summary: { avgScore, avgGpa }
      })
    }).catch(err => {
      console.error('加载成绩失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  }
})
