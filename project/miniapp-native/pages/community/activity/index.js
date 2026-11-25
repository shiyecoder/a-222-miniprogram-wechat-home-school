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
      startTime: '',
      endTime: '',
      location: '',
      maxParticipants: '',
      creditHours: ''
    },
    isEdit: false,
    editId: null,
    loading: false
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
    get('/volunteer/list').then(res => {
      const list = (res.data || []).map(item => ({
        ...item,
        statusName: this.getStatusName(item.status),
        shortDate: util.formatDate(item.startTime, 'YYYY-MM-DD')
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

  showAdd() {
    const today = util.formatDate(new Date(), 'YYYY-MM-DD')
    this.setData({
      showForm: true, isEdit: false, editId: null,
      formData: {
        title: '', content: '',
        startTime: today, endTime: today,
        location: '', maxParticipants: '', creditHours: ''
      }
    })
  },

  showEdit(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      showForm: true, isEdit: true, editId: item.id,
      formData: {
        title: item.title || '',
        content: item.content || '',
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

  onDateChange(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`formData.${field}`]: e.detail.value })
  },

  submitForm() {
    const { formData, isEdit, editId } = this.data
    if (!formData.title.trim()) {
      wx.showToast({ title: '请输入活动名称', icon: 'none' }); return
    }

    const data = {
      title: formData.title,
      content: formData.content,
      location: formData.location,
      startTime: formData.startTime + ' 00:00:00',
      endTime: formData.endTime + ' 23:59:59',
      maxParticipants: formData.maxParticipants ? parseInt(formData.maxParticipants) : null,
      creditHours: formData.creditHours ? parseFloat(formData.creditHours) : null,
      status: 1
    }

    this.setData({ loading: true })
    const req = isEdit ? put('/volunteer', { ...data, id: editId }) : post('/volunteer', data)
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
      content: '确定删除该志愿活动吗？',
      success: res => {
        if (res.confirm) {
          del(`/volunteer/${id}`).then(() => {
            wx.showToast({ title: '已删除', icon: 'success' })
            this.loadActivities()
          })
        }
      }
    })
  }
})
