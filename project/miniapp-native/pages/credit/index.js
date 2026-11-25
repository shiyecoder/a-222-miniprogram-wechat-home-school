// pages/credit/index.js
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    summary: {
      totalHours: 0,
      schoolHours: 0,
      collegeHours: 0,
      communityHours: 0
    },
    records: [],
    loading: false
  },

  onShow() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  loadData() {
    this.loadSummary()
    this.loadRecords()
  },

  // 加载学时汇总
  loadSummary() {
    api.getCreditSummary()
      .then(res => {
        this.setData({ summary: res.data || this.data.summary })
      })
      .catch(err => console.error('加载汇总失败:', err))
  },

  // 加载学时记录
  loadRecords() {
    this.setData({ loading: true })
    api.getCreditRecords({ pageNum: 1, pageSize: 50 })
      .then(res => {
        const list = (res.data.records || []).map(item => ({
          ...item,
          dateStr: util.formatDate(item.createTime, 'YYYY-MM-DD')
        }))
        this.setData({ records: list })
      })
      .catch(err => console.error('加载记录失败:', err))
      .finally(() => this.setData({ loading: false }))
  }
})








