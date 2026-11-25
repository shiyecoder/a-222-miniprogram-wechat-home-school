const app = getApp()
const { get, post, put, del } = require('../../../utils/request')
const util = require('../../../utils/util')

Page({
  data: {
    tabs: ['报名中', '进行中', '已结束'],
    currentTab: 0,
    activityList: [],
    loading: false
  },

  onLoad() {
    this.loadActivities()
  },

  onPullDownRefresh() {
    this.loadActivities()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  switchTab(e) {
    this.setData({ currentTab: e.currentTarget.dataset.index })
    this.loadActivities()
  },

  loadActivities() {
    this.setData({ loading: true })
    const statusMap = [1, 2, 3]
    get('/volunteer/list', { status: statusMap[this.data.currentTab] }).then(res => {
      const list = (res.data || []).map(item => ({
        ...item,
        activityName: item.title,
        statusName: this.getStatusName(item.status),
        shortDate: util.formatDate(item.startTime, 'YYYY-MM-DD'),
        endDate: util.formatDate(item.endTime, 'YYYY-MM-DD'),
        signupCount: item.currentParticipants || 0,
        maxVolunteers: item.maxParticipants || 0
      }))
      this.setData({ activityList: list })
    }).catch(err => {
      console.error('加载失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  getStatusName(status) {
    const map = { 0: '未开始', 1: '报名中', 2: '进行中', 3: '已结束' }
    return map[status] || '未知'
  },

  changeStatus(e) {
    const { id, status } = e.currentTarget.dataset
    const nextStatus = status + 1
    const names = { 2: '开始活动', 3: '结束活动' }
    wx.showModal({
      title: '确认操作',
      content: `确定${names[nextStatus] || '更改状态'}吗？`,
      success: res => {
        if (res.confirm) {
          put('/volunteer', { id, status: nextStatus }).then(() => {
            wx.showToast({ title: '操作成功', icon: 'success' })
            this.loadActivities()
          })
        }
      }
    })
  },

  deleteActivity(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定删除该活动吗？',
      success: res => {
        if (res.confirm) {
          del(`/volunteer/${id}`).then(() => {
            wx.showToast({ title: '已删除', icon: 'success' })
            this.loadActivities()
          })
        }
      }
    })
  },

  viewDetail(e) {
    const item = e.currentTarget.dataset.item
    const lines = [
      `活动名称：${item.activityName}`,
      `状态：${item.statusName}`,
      `时间：${item.shortDate} 至 ${item.endDate}`,
      `地点：${item.location || '未设置'}`,
      `志愿者：${item.signupCount}/${item.maxVolunteers || '不限'}`,
      `学时：${item.creditHours || 0}`
    ]
    wx.showModal({
      title: '活动详情',
      content: lines.join('\n'),
      showCancel: false
    })
  }
})
