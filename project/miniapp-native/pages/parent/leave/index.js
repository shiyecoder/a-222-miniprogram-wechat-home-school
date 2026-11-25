const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    tabs: ['待我审批', '审批中', '已完成'],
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
      params.status = 0 // 待家长审批
    } else if (this.data.currentTab === 1) {
      params.status = 1 // 家长已批，待辅导员审批
    }
    // currentTab === 2 不传 status，查所有

    api.getPendingLeaves(params).then(res => {
      let records = (res.data.records || []).map(item => ({
        ...item,
        typeName: util.getLeaveTypeName(item.leaveType),
        statusName: util.getApprovalStatusName(item.status),
        startDate: util.formatDate(item.startTime, 'MM-DD'),
        endDate: util.formatDate(item.endTime, 'MM-DD'),
        createDate: util.formatDate(item.createTime, 'MM-DD HH:mm')
      }))

      // "已完成"Tab只显示 status >= 2 的
      if (this.data.currentTab === 2) {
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
      content: '确定同意这条请假申请吗？通过后将转交辅导员审批。',
      success: (res) => {
        if (res.confirm) {
          this.doApprove(id, 1, '家长同意')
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
          this.doApprove(id, 3, res.content || '家长不同意')
        }
      }
    })
  },

  doApprove(id, status, remark) {
    api.approveLeave(id, {
      status: status,
      approveRemark: remark
    }).then(() => {
      wx.showToast({ title: status === 1 ? '已同意，转交辅导员' : '已拒绝', icon: 'success' })
      this.loadLeaves()
    }).catch(err => {
      console.error('审批失败:', err)
      wx.showToast({ title: err.message || '审批失败', icon: 'none' })
    })
  }
})
