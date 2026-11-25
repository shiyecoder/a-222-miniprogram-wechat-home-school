const app = getApp()
const api = require('../../utils/api')
const util = require('../../utils/util')
const { del } = require('../../utils/request')

Page({
  data: {
    tabs: ['全部', '未读', '系统消息', '预警通知'],
    currentTab: 0,
    messageList: [],
    loading: false,
    pageNum: 1,
    pageSize: 20,
    hasMore: true
  },

  onLoad() {
    this.loadMessages()
  },

  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 2 })
    }
  },

  onPullDownRefresh() {
    this.setData({ pageNum: 1, messageList: [], hasMore: true })
    this.loadMessages()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMessages()
    }
  },

  switchTab(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ currentTab: index, pageNum: 1, messageList: [], hasMore: true })
    this.loadMessages()
  },

  loadMessages() {
    if (this.data.loading) return
    this.setData({ loading: true })

    const params = { current: this.data.pageNum, size: this.data.pageSize }
    const tab = this.data.currentTab
    if (tab === 1) params.readStatus = 0
    else if (tab === 2) params.msgType = 1
    else if (tab === 3) params.msgType = 3

    api.getMessageList(params).then(res => {
      const records = (res.data.records || []).map(item => ({
        ...item,
        shortTime: util.formatDate(item.createTime, 'MM-DD HH:mm'),
        typeName: this.getMsgTypeName(item.msgType)
      }))
      this.setData({
        messageList: this.data.pageNum === 1 ? records : this.data.messageList.concat(records),
        pageNum: this.data.pageNum + 1,
        hasMore: records.length >= this.data.pageSize
      })
    }).catch(err => {
      console.error('加载消息失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  getMsgTypeName(type) {
    const types = { 1: '系统消息', 2: '私信', 3: '预警通知' }
    return types[type] || '消息'
  },

  readMessage(e) {
    const item = e.currentTarget.dataset.item
    if (item.readStatus === 0) {
      api.markMessageRead(item.id).then(() => {
        const list = this.data.messageList.map(m =>
          m.id === item.id ? { ...m, readStatus: 1 } : m
        )
        this.setData({ messageList: list })
      })
    }
    wx.showModal({
      title: item.title,
      content: item.content || '无内容',
      showCancel: false
    })
  },

  markAllRead() {
    api.markAllMessageRead().then(() => {
      wx.showToast({ title: '全部已读', icon: 'success' })
      const list = this.data.messageList.map(m => ({ ...m, readStatus: 1 }))
      this.setData({ messageList: list })
    })
  },

  deleteMessage(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定删除这条消息吗？',
      success: res => {
        if (res.confirm) {
          del(`/message/${id}`).then(() => {
            wx.showToast({ title: '已删除', icon: 'success' })
            const list = this.data.messageList.filter(m => m.id !== id)
            this.setData({ messageList: list })
          })
        }
      }
    })
  }
})
