// pages/leave/index.js
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    showForm: false,
    leaveTypes: ['事假', '病假', '其他'],
    typeIndex: 0,
    formData: {
      startDate: '',
      endDate: '',
      reason: ''
    },
    leaveList: [],
    loading: false
  },

  onShow() {
    this.loadLeaves()
  },

  // 加载请假记录
  loadLeaves() {
    api.getMyLeaves({ pageNum: 1, pageSize: 20 })
      .then(res => {
        const list = (res.data.records || []).map(item => ({
          ...item,
          typeName: util.getLeaveTypeName(item.leaveType),
          statusName: util.getApprovalStatusName(item.status),
          startDateStr: util.formatDate(item.startTime, 'MM-DD'),
          endDateStr: util.formatDate(item.endTime, 'MM-DD')
        }))
        this.setData({ leaveList: list })
      })
      .catch(err => console.error('加载失败:', err))
  },

  // 显示表单
  showApplyForm() {
    const today = util.formatDate(new Date(), 'YYYY-MM-DD')
    this.setData({ 
      showForm: true,
      formData: { startDate: today, endDate: today, reason: '' },
      typeIndex: 0
    })
  },

  // 隐藏表单
  hideForm() {
    this.setData({ showForm: false })
  },

  // 选择请假类型
  onTypeChange(e) {
    this.setData({ typeIndex: e.detail.value })
  },

  // 选择开始日期
  onStartDateChange(e) {
    this.setData({ 'formData.startDate': e.detail.value })
  },

  // 选择结束日期
  onEndDateChange(e) {
    this.setData({ 'formData.endDate': e.detail.value })
  },

  // 输入请假事由
  onReasonInput(e) {
    this.setData({ 'formData.reason': e.detail.value })
  },

  // 提交申请
  submitApply() {
    const { formData, typeIndex, loading } = this.data
    
    if (loading) return
    
    if (!formData.startDate || !formData.endDate) {
      wx.showToast({ title: '请选择日期', icon: 'none' })
      return
    }
    
    if (!formData.reason.trim()) {
      wx.showToast({ title: '请输入请假事由', icon: 'none' })
      return
    }
    
    this.setData({ loading: true })
    
    api.submitLeave({
      leaveType: typeIndex + 1,
      startTime: formData.startDate + ' 00:00:00',
      endTime: formData.endDate + ' 23:59:59',
      reason: formData.reason
    })
      .then(res => {
        wx.showToast({ title: '申请成功', icon: 'success' })
        this.setData({ showForm: false })
        this.loadLeaves()
      })
      .catch(err => console.error('提交失败:', err))
      .finally(() => this.setData({ loading: false }))
  },

  // 取消申请
  cancelLeave(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定要取消这条请假申请吗？',
      success: (res) => {
        if (res.confirm) {
          api.cancelLeave(id)
            .then(() => {
              wx.showToast({ title: '已取消', icon: 'success' })
              this.loadLeaves()
            })
            .catch(err => console.error('取消失败:', err))
        }
      }
    })
  }
})








