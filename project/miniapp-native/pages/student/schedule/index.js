// pages/student/schedule/index.js
const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    weekDays: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    sections: ['1-2节', '3-4节', '5-6节', '7-8节', '9-10节'],
    scheduleList: [],
    scheduleMap: {}, // 用于快速查找
    semester: '2024-2025-2',
    loading: false
  },

  onLoad() {
    this.loadSchedule()
  },

  onPullDownRefresh() {
    this.loadSchedule()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  // 加载课表
  loadSchedule() {
    const userInfo = app.globalData.userInfo || {}
    
    this.setData({ loading: true })

    const params = {
      current: 1,
      size: 100,
      semester: this.data.semester
    }
    
    // 优先使用 classId，如果没有则使用 userId（后端会处理）
    if (userInfo.classId) {
      params.classId = userInfo.classId
    }

    api.getMySchedule(params).then(res => {
      const records = res.data.records || []
      // 构建课表Map
      const scheduleMap = {}
      records.forEach(item => {
        const key = `${item.weekDay}-${item.startSection}`
        scheduleMap[key] = item
      })
      this.setData({ scheduleList: records, scheduleMap })
    }).catch(err => {
      console.error('加载课表失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 获取课程信息
  getCourse(weekDay, section) {
    const key = `${weekDay}-${section}`
    return this.data.scheduleMap[key]
  },

  // 点击课程
  onCourseTap(e) {
    const { weekday, section } = e.currentTarget.dataset
    const course = this.getCourse(weekday, section)
    if (course) {
      wx.showModal({
        title: course.courseName,
        content: `教师：${course.teacherName || '未知'}\n地点：${course.classroom || '未知'}\n时间：${this.data.weekDays[weekday - 1]} ${this.data.sections[Math.floor((section - 1) / 2)]}`,
        showCancel: false
      })
    }
  }
})
