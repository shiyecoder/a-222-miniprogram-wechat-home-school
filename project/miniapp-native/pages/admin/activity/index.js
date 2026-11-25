const app = getApp()
const { get, post, put, del } = require('../../../utils/request')
const util = require('../../../utils/util')

Page({
  data: {
    activityList: [],
    showForm: false,
    formData: {
      title: '',
      content: '',
      activityType: 1,
      startTime: '',
      endTime: '',
      location: '',
      maxParticipants: '',
      creditHours: ''
    },
    isEdit: false,
    editId: null,
    loading: false,
    types: ['校级活动', '院级活动'],
    typeIndex: 0
  },

  onLoad() {
    this.loadActivities()
  },

  onPullDownRefresh() {
    this.loadActivities()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  loadActivities() {
    this.setData({ loading: true })
    get('/activity/list', { pageNum: 1, pageSize: 100 }).then(res => {
      const list = (res.data.records || res.data || []).map(item => ({
        ...item,
        typeName: item.activityType === 1 ? '校级' : '院级',
        statusName: util.getActivityStatusName(item.status),
        shortDate: util.formatDate(item.startTime, 'MM-DD')
      }))
      this.setData({ activityList: list })
    }).catch(err => {
      console.error('加载活动失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  showAdd() {
    const today = util.formatDate(new Date(), 'YYYY-MM-DD')
    this.setData({
      showForm: true,
      isEdit: false,
      editId: null,
      typeIndex: 0,
      formData: {
        title: '', content: '', activityType: 1,
        startTime: today, endTime: today,
        location: '', maxParticipants: '', creditHours: ''
      }
    })
  },

  showEdit(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      showForm: true,
      isEdit: true,
      editId: item.id,
      typeIndex: (item.activityType || 1) - 1,
      formData: {
        title: item.title,
        content: item.content || '',
        activityType: item.activityType,
        startTime: util.formatDate(item.startTime, 'YYYY-MM-DD'),
        endTime: util.formatDate(item.endTime, 'YYYY-MM-DD'),
        location: item.location || '',
        maxParticipants: item.maxParticipants ? String(item.maxParticipants) : '',
        creditHours: item.creditHours ? String(item.creditHours) : ''
      }
    })
  },

  hideForm() { this.setData({ showForm: false }) },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`formData.${field}`]: e.detail.value })
  },

  onTypeChange(e) {
    this.setData({
      typeIndex: parseInt(e.detail.value),
      'formData.activityType': parseInt(e.detail.value) + 1
    })
  },

  onDateChange(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`formData.${field}`]: e.detail.value })
  },

  submitForm() {
    const { formData, isEdit, editId } = this.data
    if (!formData.title.trim()) {
      wx.showToast({ title: '请输入活动标题', icon: 'none' }); return
    }
    if (!formData.startTime || !formData.endTime) {
      wx.showToast({ title: '请选择活动时间', icon: 'none' }); return
    }

    const data = {
      ...formData,
      startTime: formData.startTime + ' 00:00:00',
      endTime: formData.endTime + ' 23:59:59',
      maxParticipants: formData.maxParticipants ? parseInt(formData.maxParticipants) : null,
      creditHours: formData.creditHours ? parseFloat(formData.creditHours) : null,
      status: 1
    }

    this.setData({ loading: true })
    const req = isEdit ? put('/activity', { ...data, id: editId }) : post('/activity', data)
    req.then(() => {
      wx.showToast({ title: isEdit ? '修改成功' : '发布成功', icon: 'success' })
      this.setData({ showForm: false })
      this.loadActivities()
    }).catch(err => {
      console.error('提交失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  deleteActivity(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定删除该活动吗？',
      success: res => {
        if (res.confirm) {
          del(`/activity/${id}`).then(() => {
            wx.showToast({ title: '已删除', icon: 'success' })
            this.loadActivities()
          })
        }
      }
    })
  }
})
