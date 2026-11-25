const app = getApp()
const { get, post, put, del } = require('../../../utils/request')
const util = require('../../../utils/util')

Page({
  data: {
    noticeList: [],
    showForm: false,
    formData: {
      title: '',
      content: '',
      noticeType: 1
    },
    isEdit: false,
    editId: null,
    loading: false,
    types: ['校级通知', '院级通知', '年级通知', '班级通知'],
    typeIndex: 0
  },

  onLoad() {
    this.loadNotices()
  },

  onPullDownRefresh() {
    this.loadNotices()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  loadNotices() {
    this.setData({ loading: true })
    get('/notice/list', { pageNum: 1, pageSize: 100 }).then(res => {
      const list = (res.data.records || res.data || []).map(item => ({
        ...item,
        typeName: util.getNoticeTypeName(item.noticeType),
        shortDate: util.formatDate(item.publishTime || item.createTime, 'MM-DD HH:mm')
      }))
      this.setData({ noticeList: list })
    }).catch(err => {
      console.error('加载通知失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  showAdd() {
    this.setData({
      showForm: true, isEdit: false, editId: null, typeIndex: 0,
      formData: { title: '', content: '', noticeType: 1 }
    })
  },

  showEdit(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      showForm: true, isEdit: true, editId: item.id,
      typeIndex: (item.noticeType || 1) - 1,
      formData: {
        title: item.title,
        content: item.content || '',
        noticeType: item.noticeType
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
      'formData.noticeType': parseInt(e.detail.value) + 1
    })
  },

  submitForm() {
    const { formData, isEdit, editId } = this.data
    if (!formData.title.trim()) {
      wx.showToast({ title: '请输入通知标题', icon: 'none' }); return
    }
    if (!formData.content.trim()) {
      wx.showToast({ title: '请输入通知内容', icon: 'none' }); return
    }

    this.setData({ loading: true })
    const data = { ...formData, status: 1 }
    const req = isEdit ? put('/notice', { ...data, id: editId }) : post('/notice', data)
    req.then(() => {
      wx.showToast({ title: isEdit ? '修改成功' : '发布成功', icon: 'success' })
      this.setData({ showForm: false })
      this.loadNotices()
    }).catch(err => {
      console.error('提交失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  deleteNotice(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定删除该通知吗？',
      success: res => {
        if (res.confirm) {
          del(`/notice/${id}`).then(() => {
            wx.showToast({ title: '已删除', icon: 'success' })
            this.loadNotices()
          })
        }
      }
    })
  },

  toggleTop(e) {
    const item = e.currentTarget.dataset.item
    const topFlag = item.topFlag === 1 ? 0 : 1
    put(`/notice/${item.id}/top?topFlag=${topFlag}`).then(() => {
      wx.showToast({ title: topFlag ? '已置顶' : '取消置顶', icon: 'success' })
      this.loadNotices()
    })
  }
})
