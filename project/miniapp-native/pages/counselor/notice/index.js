// pages/counselor/notice/index.js - 发布通知
const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    noticeList: [],
    showModal: false,
    form: {
      title: '',
      content: ''
    },
    loading: false
  },

  onLoad() {
    this.loadNotices()
  },

  onPullDownRefresh() {
    this.loadNotices()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  // 加载通知列表
  loadNotices() {
    this.setData({ loading: true })

    api.getNoticeList({
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const records = (res.data.records || []).map(item => ({
        ...item,
        typeName: util.getNoticeTypeName(item.noticeType),
        publishDate: util.formatDate(item.publishTime, 'MM-DD HH:mm')
      }))
      this.setData({ noticeList: records })
    }).catch(err => {
      console.error('加载通知失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 显示发布弹窗
  showPublish() {
    this.setData({
      showModal: true,
      form: { title: '', content: '' }
    })
  },

  // 隐藏弹窗
  hideModal() {
    this.setData({ showModal: false })
  },

  // 输入标题
  onTitleInput(e) {
    this.setData({ 'form.title': e.detail.value })
  },

  // 输入内容
  onContentInput(e) {
    this.setData({ 'form.content': e.detail.value })
  },

  // 发布通知
  publishNotice() {
    const { form } = this.data

    if (!form.title.trim()) {
      wx.showToast({ title: '请输入通知标题', icon: 'none' })
      return
    }

    if (!form.content.trim()) {
      wx.showToast({ title: '请输入通知内容', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    const request = require('../../../utils/request')
    request.post('/notice', {
      title: form.title,
      content: form.content,
      noticeType: 4, // 班级通知
      status: 1
    }).then(() => {
      wx.showToast({ title: '发布成功', icon: 'success' })
      this.setData({ showModal: false })
      this.loadNotices()
    }).catch(err => {
      console.error('发布失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 查看详情
  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/notice/detail?id=${id}` })
  }
})
