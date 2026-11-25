const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    tabs: ['待我审批', '已审批'],
    currentTab: 0,
    leaveList: [],
    loading: false
  },

  onLoad() {
    this.loadLeaves()
  },

  onShow() {
    this.loadLeaves()
  },

  onPullDownRefresh() {
    this.loadLeaves()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  switchTab(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ currentTab: index })
    this.loadLeaves()
  },

  loadLeaves() {
    this.setData({ loading: true })

    const params = { current: 1, size: 50 }
    if (this.data.currentTab === 0) {
      params.status = 1 // 家长已批，待辅导员审批
    }

    api.getPendingLeaves(params).then(res => {
      let records = (res.data.records || []).map(item => ({
        ...item,
        typeName: util.getLeaveTypeName(item.leaveType),
        statusName: util.getApprovalStatusName(item.status),
        startDate: util.formatDate(item.startTime, 'MM-DD'),
        endDate: util.formatDate(item.endTime, 'MM-DD'),
        createDate: util.formatDate(item.createTime, 'MM-DD HH:mm')
      }))

      if (this.data.currentTab === 1) {
        records = records.filter(item => item.status >= 2)
      }

      this.setData({ leaveList: records })
    }).catch(err => {
      console.error('加载失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  approve(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '确认审批',
      content: '确定要通过这条请假申请吗？',
      success: (res) => {
        if (res.confirm) {
          this.doApprove(id, 2, '辅导员同意')
        }
      }
    })
  },

  reject(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '拒绝原因',
      editable: true,
      placeholderText: '请输入拒绝原因',
      success: (res) => {
        if (res.confirm) {
          this.doApprove(id, 3, res.content || '不同意')
        }
      }
    })
  },

  doApprove(id, status, remark) {
    api.approveLeave(id, {
      status: status,
      approveRemark: remark
    }).then(() => {
      wx.showToast({ title: status === 2 ? '已通过' : '已拒绝', icon: 'success' })
      this.loadLeaves()
    }).catch(err => {
      console.error('审批失败:', err)
      wx.showToast({ title: err.message || '审批失败', icon: 'none' })
    })
  }
})
