// pages/student/credit/index.js
const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    summary: {
      totalHours: 0,
      activityCount: 0
    },
    creditList: [],
    loading: false,
    pageNum: 1,
    pageSize: 20,
    hasMore: true
  },

  onLoad() {
    this.loadSummary()
    this.loadCredits()
  },

  onPullDownRefresh() {
    this.setData({ pageNum: 1, creditList: [], hasMore: true })
    this.loadSummary()
    this.loadCredits()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadCredits()
    }
  },

  // 加载汇总数据
  loadSummary() {
    api.getCreditSummary().then(res => {
      if (res.data) {
        this.setData({
          'summary.totalHours': res.data.totalHours || 0,
          'summary.activityCount': res.data.activityCount || 0
        })
      }
    }).catch(err => {
      console.error('加载汇总失败:', err)
    })
  },

  // 加载学时记录
  loadCredits() {
    if (this.data.loading) return
    this.setData({ loading: true })

    api.getCreditRecords({
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize
    }).then(res => {
      const records = (res.data.records || []).map(item => ({
        ...item,
        earnDate: util.formatDate(item.earnTime, 'YYYY-MM-DD'),
        typeName: this.getCreditTypeName(item.creditType)
      }))
      this.setData({
        creditList: this.data.pageNum === 1 ? records : this.data.creditList.concat(records),
        pageNum: this.data.pageNum + 1,
        hasMore: records.length >= this.data.pageSize
      })
    }).catch(err => {
      console.error('加载学时记录失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 获取学时类型名称
  getCreditTypeName(type) {
    const types = {
      1: '校级活动',
      2: '院级活动',
      3: '志愿服务',
      4: '社会实践',
      5: '其他'
    }
    return types[type] || '其他'
  }
})
