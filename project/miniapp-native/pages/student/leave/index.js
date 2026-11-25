// pages/student/leave/index.js
const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    leaveList: [],
    showModal: false,
    leaveTypes: ['事假', '病假', '其他'],
    typeIndex: 0,
    startDate: '',
    endDate: '',
    reason: '',
    loading: false,
    pageNum: 1,
    pageSize: 10,
    hasMore: true
  },

  onLoad() {
    const today = util.formatDate(new Date(), 'YYYY-MM-DD')
    this.setData({ startDate: today, endDate: today })
  },

  onShow() {
    this.setData({ pageNum: 1, leaveList: [], hasMore: true })
    this.loadLeaves()
  },

  onPullDownRefresh() {
    this.setData({ pageNum: 1, leaveList: [], hasMore: true })
    this.loadLeaves()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadLeaves()
    }
  },

  // 加载请假记录
  loadLeaves() {
    if (this.data.loading) return
    this.setData({ loading: true })

    api.getMyLeaves({
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize
    }).then(res => {
      const records = res.data.records || []
      const list = records.map(item => ({
        ...item,
        typeName: util.getLeaveTypeName(item.leaveType),
        statusName: util.getApprovalStatusName(item.status),
        startDate: util.formatDate(item.startTime, 'MM-DD'),
        endDate: util.formatDate(item.endTime, 'MM-DD')
      }))
      this.setData({
        leaveList: this.data.pageNum === 1 ? list : this.data.leaveList.concat(list),
        pageNum: this.data.pageNum + 1,
        hasMore: list.length >= this.data.pageSize
      })
    }).catch(err => {
      console.error('加载失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 显示申请弹窗
  showApply() {
    this.setData({ showModal: true })
  },

  // 隐藏弹窗
  hideModal() {
    this.setData({ showModal: false })
  },

  // 选择请假类型
  onTypeChange(e) {
    this.setData({ typeIndex: e.detail.value })
  },

  // 选择开始日期
  onStartDateChange(e) {
    this.setData({ startDate: e.detail.value })
  },

  // 选择结束日期
  onEndDateChange(e) {
    this.setData({ endDate: e.detail.value })
  },

  // 输入请假原因
  onReasonInput(e) {
    this.setData({ reason: e.detail.value })
  },

  // 提交申请
  submitLeave() {
    const { typeIndex, startDate, endDate, reason, leaveTypes } = this.data

    if (!reason.trim()) {
      wx.showToast({ title: '请输入请假原因', icon: 'none' })
      return
    }

    if (startDate > endDate) {
      wx.showToast({ title: '结束日期不能早于开始日期', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    api.submitLeave({
      leaveType: typeIndex + 1,
      startTime: startDate + ' 00:00:00',
      endTime: endDate + ' 23:59:59',
      reason: reason
    }).then(() => {
      wx.showToast({ title: '申请成功', icon: 'success' })
      this.setData({
        showModal: false,
        reason: '',
        typeIndex: 0,
        pageNum: 1,
        leaveList: [],
        hasMore: true
      })
      this.loadLeaves()
    }).catch(err => {
      console.error('申请失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 取消请假
  cancelLeave(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定要取消这条请假申请吗？',
      success: (res) => {
        if (res.confirm) {
          api.cancelLeave(id).then(() => {
            wx.showToast({ title: '已取消', icon: 'success' })
            this.setData({ pageNum: 1, leaveList: [], hasMore: true })
            this.loadLeaves()
          })
        }
      }
    })
  }
})
