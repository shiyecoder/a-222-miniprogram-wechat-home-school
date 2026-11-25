const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')
const { get } = require('../../../utils/request')

Page({
  data: {
    courses: [],
    selectedCourse: null,
    students: [],
    attendanceDate: '',
    attendanceList: [],
    statusOptions: ['出勤', '迟到', '早退', '请假', '旷课'],
    loading: false
  },

  onLoad() {
    const today = util.formatDate(new Date(), 'YYYY-MM-DD')
    this.setData({ attendanceDate: today })
    this.loadCourses()
  },

  loadCourses() {
    api.getCourseList({}).then(res => {
      const courses = res.data || []
      this.setData({ courses })
      if (courses.length > 0) {
        this.setData({ selectedCourse: courses[0] })
        this.loadAttendanceData()
      }
    }).catch(err => {
      console.error('加载课程失败:', err)
    })
  },

  onCourseChange(e) {
    const index = e.detail.value
    this.setData({ selectedCourse: this.data.courses[index] })
    this.loadAttendanceData()
  },

  onDateChange(e) {
    this.setData({ attendanceDate: e.detail.value })
    this.loadAttendanceData()
  },

  loadAttendanceData() {
    if (!this.data.selectedCourse) return
    this.setData({ loading: true })

    api.getAttendanceList({
      current: 1,
      size: 200,
      courseId: this.data.selectedCourse.id,
      attendanceDate: this.data.attendanceDate
    }).then(res => {
      const records = res.data.records || []
      if (records.length > 0) {
        this.setData({ attendanceList: records })
      } else {
        this.loadClassStudents()
        return
      }
    }).catch(err => {
      console.error('加载考勤失败:', err)
      this.loadClassStudents()
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  loadClassStudents() {
    const userInfo = app.globalData.userInfo || {}
    const classId = userInfo.classId
    if (!classId) {
      get('/user/page', { current: 1, size: 200, userType: 1 }).then(res => {
        const students = (res.data.records || []).map(s => ({
          studentId: s.id,
          studentName: s.realName,
          studentNo: s.username,
          status: 1
        }))
        this.setData({ attendanceList: students, loading: false })
      }).catch(() => {
        this.setData({ loading: false })
      })
      return
    }

    get('/user/page', { current: 1, size: 200, classId, userType: 1 }).then(res => {
      const students = (res.data.records || []).map(s => ({
        studentId: s.id,
        studentName: s.realName,
        studentNo: s.username,
        status: 1
      }))
      this.setData({ attendanceList: students, loading: false })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  onStatusChange(e) {
    const { index } = e.currentTarget.dataset
    const status = parseInt(e.detail.value) + 1
    this.setData({ [`attendanceList[${index}].status`]: status })
  },

  submitAttendance() {
    if (!this.data.selectedCourse) {
      wx.showToast({ title: '请选择课程', icon: 'none' }); return
    }
    if (this.data.attendanceList.length === 0) {
      wx.showToast({ title: '暂无学生数据', icon: 'none' }); return
    }

    wx.showModal({
      title: '确认提交',
      content: '确定要提交考勤记录吗？',
      success: (res) => {
        if (res.confirm) {
          this.setData({ loading: true })
          const promises = this.data.attendanceList.map(item => {
            return api.addAttendance({
              studentId: item.studentId,
              courseId: this.data.selectedCourse.id,
              attendanceDate: this.data.attendanceDate,
              status: item.status || 1
            })
          })

          Promise.all(promises).then(() => {
            wx.showToast({ title: '提交成功', icon: 'success' })
          }).catch(err => {
            console.error('提交失败:', err)
          }).finally(() => {
            this.setData({ loading: false })
          })
        }
      }
    })
  }
})
