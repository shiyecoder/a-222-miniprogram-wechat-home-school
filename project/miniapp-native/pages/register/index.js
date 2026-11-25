const app = getApp()
const { post, get } = require('../../utils/request')

Page({
  data: {
    userType: 1,
    username: '',
    password: '',
    confirmPassword: '',
    realName: '',
    phone: '',
    inviteCode: '',
    schools: [],
    colleges: [],
    classes: [],
    schoolIndex: -1,
    collegeIndex: -1,
    classIndex: -1,
    loading: false
  },

  onLoad() {
    this.loadSchools()
  },

  selectType(e) {
    this.setData({ userType: parseInt(e.currentTarget.dataset.type) })
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [field]: e.detail.value })
  },

  loadSchools() {
    get('/org/school/list').then(res => {
      this.setData({ schools: res.data || [] })
    }).catch(() => {})
  },

  onSchoolChange(e) {
    const index = parseInt(e.detail.value)
    this.setData({ schoolIndex: index, collegeIndex: -1, classIndex: -1, colleges: [], classes: [] })
    const schoolId = this.data.schools[index].id
    get('/org/college/list', { schoolId }).then(res => {
      this.setData({ colleges: res.data || [] })
    }).catch(() => {})
  },

  onCollegeChange(e) {
    const index = parseInt(e.detail.value)
    this.setData({ collegeIndex: index, classIndex: -1, classes: [] })
    const collegeId = this.data.colleges[index].id
    get('/org/class/listByCollege', { collegeId }).then(res => {
      this.setData({ classes: res.data || [] })
    }).catch(() => {})
  },

  onClassChange(e) {
    this.setData({ classIndex: parseInt(e.detail.value) })
  },

  handleRegister() {
    const { userType, username, password, confirmPassword, realName, phone, inviteCode, loading } = this.data
    if (loading) return

    if (!username.trim()) {
      wx.showToast({ title: userType === 1 ? '请输入学号' : '请输入手机号', icon: 'none' })
      return
    }
    if (!realName.trim()) {
      wx.showToast({ title: '请输入真实姓名', icon: 'none' })
      return
    }
    if (!password || password.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' })
      return
    }
    if (password !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }

    const data = { username, password, realName, userType, phone }

    if (userType === 1) {
      if (this.data.schoolIndex < 0) {
        wx.showToast({ title: '请选择学校', icon: 'none' })
        return
      }
      data.schoolId = this.data.schools[this.data.schoolIndex].id
      if (this.data.collegeIndex >= 0) {
        data.collegeId = this.data.colleges[this.data.collegeIndex].id
      }
      if (this.data.classIndex >= 0) {
        data.classId = this.data.classes[this.data.classIndex].id
      }
    }

    if (userType === 2) {
      if (!inviteCode.trim()) {
        wx.showToast({ title: '请输入学生邀请码', icon: 'none' })
        return
      }
      data.inviteCode = inviteCode.trim()
    }

    this.setData({ loading: true })
    post('/auth/register', data).then(() => {
      wx.showToast({ title: '注册成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1500)
    }).catch(err => {
      console.error('注册失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  goLogin() {
    wx.navigateBack()
  }
})
