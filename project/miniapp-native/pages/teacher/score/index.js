// pages/teacher/score/index.js
const app = getApp()
const api = require('../../../utils/api')

Page({
  data: {
    courses: [],
    selectedCourse: null,
    semesters: ['2024-2025-2', '2024-2025-1', '2023-2024-2', '2023-2024-1'],
    semesterIndex: 0,
    scoreList: [],
    showModal: false,
    editScore: null,
    form: {
      regularScore: '',
      midtermScore: '',
      finalScore: ''
    },
    loading: false
  },

  onLoad() {
    this.loadCourses()
  },

  // 加载教师课程
  loadCourses() {
    api.getCourseList({}).then(res => {
      const courses = res.data || []
      this.setData({ courses })
      if (courses.length > 0) {
        this.setData({ selectedCourse: courses[0] })
        this.loadScores()
      }
    }).catch(err => {
      console.error('加载课程失败:', err)
    })
  },

  // 切换课程
  onCourseChange(e) {
    const index = e.detail.value
    this.setData({ selectedCourse: this.data.courses[index] })
    this.loadScores()
  },

  // 切换学期
  onSemesterChange(e) {
    this.setData({ semesterIndex: e.detail.value })
    this.loadScores()
  },

  // 加载成绩列表
  loadScores() {
    if (!this.data.selectedCourse) return

    this.setData({ loading: true })

    api.getMyScores({
      current: 1,
      size: 100,
      courseId: this.data.selectedCourse.id,
      semester: this.data.semesters[this.data.semesterIndex]
    }).then(res => {
      const records = res.data.records || []
      this.setData({ scoreList: records })
    }).catch(err => {
      console.error('加载成绩失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 编辑成绩
  editScore(e) {
    const score = e.currentTarget.dataset.score
    this.setData({
      showModal: true,
      editScore: score,
      form: {
        regularScore: score.regularScore || '',
        midtermScore: score.midtermScore || '',
        finalScore: score.finalScore || ''
      }
    })
  },

  // 隐藏弹窗
  hideModal() {
    this.setData({ showModal: false, editScore: null })
  },

  // 输入成绩
  onRegularInput(e) {
    this.setData({ 'form.regularScore': e.detail.value })
  },

  onMidtermInput(e) {
    this.setData({ 'form.midtermScore': e.detail.value })
  },

  onFinalInput(e) {
    this.setData({ 'form.finalScore': e.detail.value })
  },

  // 保存成绩
  saveScore() {
    const { form, editScore } = this.data

    // 验证
    const regular = parseFloat(form.regularScore)
    const midterm = parseFloat(form.midtermScore)
    const final = parseFloat(form.finalScore)

    if (regular < 0 || regular > 100 || midterm < 0 || midterm > 100 || final < 0 || final > 100) {
      wx.showToast({ title: '成绩应在0-100之间', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    // 调用后端接口保存成绩
    const request = require('../../../utils/request')
    request.put('/education/score', {
      id: editScore.id,
      regularScore: regular || 0,
      midtermScore: midterm || 0,
      finalScore: final || 0
    }).then(() => {
      wx.showToast({ title: '保存成功', icon: 'success' })
      this.setData({ showModal: false, editScore: null })
      this.loadScores()
    }).catch(err => {
      console.error('保存失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  }
})
