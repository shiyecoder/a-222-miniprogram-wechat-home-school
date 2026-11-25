// pages/counselor/student/index.js
const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    studentList: [],
    searchKey: '',
    loading: false
  },

  onLoad() {
    this.loadStudents()
  },

  onPullDownRefresh() {
    this.loadStudents()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  // 加载学生列表
  loadStudents() {
    const userInfo = app.globalData.userInfo || {}
    if (!userInfo.classId) {
      // 如果没有绑定班级，尝试加载所有学生
    }

    this.setData({ loading: true })

    // 调用用户列表接口获取学生
    const request = require('../../../utils/request')
    request.get('/user/page', {
      current: 1,
      size: 100,
      userType: 1 // 学生类型
    }).then(res => {
      const records = res.data.records || []
      this.setData({ studentList: records })
    }).catch(err => {
      console.error('加载学生失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 搜索
  onSearchInput(e) {
    this.setData({ searchKey: e.detail.value })
  },

  onSearch() {
    this.loadStudents()
  },

  // 查看详情
  viewDetail(e) {
    const student = e.currentTarget.dataset.student
    wx.showModal({
      title: student.realName,
      content: `学号：${student.username || '-'}\n班级：${student.className || '-'}\n手机：${student.phone || '-'}\n邮箱：${student.email || '-'}`,
      showCancel: false
    })
  },

  // 联系学生
  contactStudent(e) {
    const student = e.currentTarget.dataset.student
    if (student.phone) {
      wx.makePhoneCall({ phoneNumber: student.phone })
    } else {
      wx.showToast({ title: '暂无联系电话', icon: 'none' })
    }
  }
})
