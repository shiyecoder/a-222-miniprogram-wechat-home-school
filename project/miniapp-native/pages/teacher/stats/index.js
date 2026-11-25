const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    courses: [],
    courseIndex: -1,
    stats: null,
    loading: false
  },

  onLoad() {
    this.loadCourses()
  },

  onPullDownRefresh() {
    if (this.data.courseIndex >= 0) {
      this.loadStats()
    }
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  loadCourses() {
    api.getCourseList().then(res => {
      const courses = res.data || []
      this.setData({ courses })
      if (courses.length > 0) {
        this.setData({ courseIndex: 0 })
        this.loadStats()
      }
    })
  },

  onCourseChange(e) {
    this.setData({ courseIndex: parseInt(e.detail.value) })
    this.loadStats()
  },

  loadStats() {
    const course = this.data.courses[this.data.courseIndex]
    if (!course) return

    this.setData({ loading: true })
    api.getAttendanceStats({ courseId: course.id }).then(res => {
      const stats = res.data || {}
      const studentStats = (stats.studentStats || []).sort((a, b) => b.absentRate - a.absentRate)
      stats.studentStats = studentStats
      this.setData({ stats })
    }).catch(err => {
      console.error('加载统计失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  }
})
