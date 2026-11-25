// pages/activity/my.js
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    tabs: ['已报名', '已参与', '已结束'],
    currentTab: 0,
    activityList: [],
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    loading: false
  },

  onShow() {
    this.setData({ pageNum: 1, activityList: [], hasMore: true })
    this.loadActivities()
  },

  onPullDownRefresh() {
    this.setData({ pageNum: 1, activityList: [], hasMore: true })
    this.loadActivities()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadActivities()
    }
  },

  // 切换Tab
  switchTab(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ currentTab: index, pageNum: 1, activityList: [], hasMore: true })
    this.loadActivities()
  },

  // 加载我的活动
  loadActivities() {
    if (this.data.loading) return
    this.setData({ loading: true })

    const params = {
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize
    }
    if (this.data.currentTab === 1) {
      params.checkInStatus = 1
    } else if (this.data.currentTab === 2) {
      params.checkInStatus = 2
    }

    api.getMyActivities(params)
      .then(res => {
        const records = res.data.records || []
        const list = records.map(item => ({
          ...item,
          // 后端返回的是 activityName, activityTime, activityCreditHours
          title: item.activityName || '活动',
          typeName: util.getActivityTypeName(item.activityType),
          shortDate: util.formatShortDate(item.activityTime),
          creditHours: item.activityCreditHours || 0,
          coverImage: util.getImageUrl(item.coverImage)
        }))

        this.setData({
          activityList: this.data.pageNum === 1 ? list : this.data.activityList.concat(list),
          pageNum: this.data.pageNum + 1,
          hasMore: list.length >= this.data.pageSize
        })
      })
      .catch(err => console.error('加载失败:', err))
      .finally(() => this.setData({ loading: false }))
  },

  goDetail(e) {
    const item = e.currentTarget.dataset.item
    const activityId = item.activityId || item.id
    wx.navigateTo({ url: `/pages/activity/detail?id=${activityId}` })
  }
})







