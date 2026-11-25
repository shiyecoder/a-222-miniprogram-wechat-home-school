// pages/activity/index.js
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    tabs: ['全部', '校级', '院级', '社区'],
    currentTab: 0,
    activityList: [],
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    loading: false
  },

  onShow() {
    // 设置 tabBar 选中状态
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 1 })
    }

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
    this.setData({ 
      currentTab: index, 
      pageNum: 1, 
      activityList: [], 
      hasMore: true 
    })
    this.loadActivities()
  },

  // 加载活动列表
  loadActivities() {
    if (this.data.loading) return
    this.setData({ loading: true })

    const params = {
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize
    }

    // 根据Tab筛选类型
    if (this.data.currentTab > 0) {
      params.activityType = this.data.currentTab
    }

    api.getActivityList(params)
      .then(res => {
        const records = res.data.records || []
        const list = records.map(item => ({
          ...item,
          typeName: util.getActivityTypeName(item.activityType),
          statusName: util.getActivityStatusName(item.status),
          shortDate: util.formatShortDate(item.startTime),
          coverImage: util.getImageUrl(item.coverImage)
        }))

        this.setData({
          activityList: this.data.pageNum === 1 ? list : this.data.activityList.concat(list),
          pageNum: this.data.pageNum + 1,
          hasMore: list.length >= this.data.pageSize
        })
      })
      .catch(err => console.error('加载活动失败:', err))
      .finally(() => this.setData({ loading: false }))
  },

  // 跳转详情
  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/activity/detail?id=${id}` })
  }
})







