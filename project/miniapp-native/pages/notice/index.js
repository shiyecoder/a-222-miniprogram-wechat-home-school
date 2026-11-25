// pages/notice/index.js
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    noticeList: [],
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    loading: false
  },

  onShow() {
    // 设置 tabBar 选中状态
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 2 })
    }

    this.setData({ pageNum: 1, noticeList: [], hasMore: true })
    this.loadNotices()
  },

  onPullDownRefresh() {
    this.setData({ pageNum: 1, noticeList: [], hasMore: true })
    this.loadNotices()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadNotices()
    }
  },

  // 加载通知列表
  loadNotices() {
    if (this.data.loading) return
    this.setData({ loading: true })

    api.getNoticeList({
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize
    })
      .then(res => {
        const records = res.data.records || []
        const list = records.map(item => ({
          ...item,
          typeName: util.getNoticeTypeName(item.noticeType),
          dateStr: util.formatDate(item.publishTime, 'YYYY-MM-DD HH:mm')
        }))

        this.setData({
          noticeList: this.data.pageNum === 1 ? list : this.data.noticeList.concat(list),
          pageNum: this.data.pageNum + 1,
          hasMore: list.length >= this.data.pageSize
        })
      })
      .catch(err => console.error('加载通知失败:', err))
      .finally(() => this.setData({ loading: false }))
  },

  // 跳转详情
  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/notice/detail?id=${id}` })
  }
})







