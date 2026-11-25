const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    tabs: ['可选课程', '已选课程'],
    currentTab: 0,
    courseList: [],
    myCourses: [],
    selectedCourseIds: [],
    loading: false,
    currentSemester: '2025-2026-2'
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData()
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  switchTab(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ currentTab: index })
    this.loadData()
  },

  loadData() {
    if (this.data.currentTab === 0) {
      this.loadCourses()
    } else {
      this.loadMyCourses()
    }
  },

  loadCourses() {
    this.setData({ loading: true })

    Promise.all([
      api.getCourseList({}),
      api.getMySelections({ semester: this.data.currentSemester })
    ]).then(([courseRes, selRes]) => {
      const selections = selRes.data || []
      const selectedIds = selections.map(s => s.courseId)

      const courses = (courseRes.data || []).map(item => ({
        ...item,
        typeName: this.getCourseTypeName(item.courseType),
        selected: selectedIds.includes(item.id)
      }))
      this.setData({ courseList: courses, selectedCourseIds: selectedIds })
    }).catch(err => {
      console.error('加载课程失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  loadMyCourses() {
    this.setData({ loading: true })

    api.getMySelections({ semester: this.data.currentSemester }).then(res => {
      const list = (res.data || []).map(item => ({
        ...item,
        statusName: item.status === 1 ? '已选' : '已退'
      }))
      this.setData({ myCourses: list })
    }).catch(err => {
      console.error('加载已选课程失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  getCourseTypeName(type) {
    const types = { 1: '必修课', 2: '选修课', 3: '公共课', 4: '实践课' }
    return types[type] || '其他'
  },

  selectCourse(e) {
    const course = e.currentTarget.dataset.course
    if (course.selected) {
      wx.showToast({ title: '您已选过该课程', icon: 'none' })
      return
    }

    wx.showModal({
      title: '确认选课',
      content: `确定要选择"${course.courseName}"吗？`,
      success: (res) => {
        if (res.confirm) {
          api.selectCourse({
            courseId: course.id,
            semester: this.data.currentSemester
          }).then(() => {
            wx.showToast({ title: '选课成功', icon: 'success' })
            this.loadData()
          }).catch(err => {
            wx.showToast({ title: err.message || '选课失败', icon: 'none' })
          })
        }
      }
    })
  },

  dropCourse(e) {
    const item = e.currentTarget.dataset.item
    wx.showModal({
      title: '确认退选',
      content: `确定要退选"${item.courseName}"吗？`,
      success: (res) => {
        if (res.confirm) {
          api.dropCourse(item.id).then(() => {
            wx.showToast({ title: '退选成功', icon: 'success' })
            this.loadData()
          }).catch(err => {
            wx.showToast({ title: err.message || '退选失败', icon: 'none' })
          })
        }
      }
    })
  },

  viewDetail(e) {
    const course = e.currentTarget.dataset.course
    wx.showModal({
      title: course.courseName,
      content: `课程类型：${course.typeName || '-'}\n学分：${course.credit || '-'}\n学时：${course.hours || '-'}\n授课教师：${course.teacherName || '待定'}`,
      showCancel: false
    })
  }
})
