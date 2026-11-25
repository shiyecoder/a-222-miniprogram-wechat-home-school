const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    children: [],
    selectedChild: null,
    warningData: null,
    absentStats: null,
    loading: false
  },

  onLoad() {
    this.loadChildren()
  },

  onPullDownRefresh() {
    if (this.data.selectedChild) {
      this.loadWarning()
    }
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  loadChildren() {
    api.getMyChildren().then(res => {
      const children = res.data || []
      this.setData({ children })
      if (children.length > 0) {
        this.setData({ selectedChild: children[0] })
        this.loadWarning()
      }
    })
  },

  onChildChange(e) {
    const index = e.detail.value
    this.setData({ selectedChild: this.data.children[index] })
    this.loadWarning()
  },

  loadWarning() {
    if (!this.data.selectedChild) return
    this.setData({ loading: true })
    const studentId = this.data.selectedChild.id

    Promise.all([
      api.getRetentionWarning(studentId),
      api.getAbsentStats(studentId)
    ]).then(([warningRes, absentRes]) => {
      this.setData({
        warningData: warningRes.data,
        absentStats: absentRes.data
      })
    }).catch(err => {
      console.error('加载预警数据失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  getWarningColor(level) {
    const colors = { 0: '#27ae60', 1: '#f1c40f', 2: '#e67e22', 3: '#e74c3c' }
    return colors[level] || '#27ae60'
  }
})
