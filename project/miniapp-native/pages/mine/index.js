// pages/mine/index.js
const app = getApp()
const api = require('../../utils/api')

Page({
  data: {
    userInfo: {},
    avatarUrl: '',
    serviceMenus: [],
    showStats: true,
    stats: {
      activityCount: 0,
      creditHours: 0,
      noticeCount: 0
    }
  },

  onLoad() {
    this.loadUserInfo()
  },

  onShow() {
    // 设置tabbar选中状态
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 3 })
    }
    this.loadUserInfo()
    this.setupMenus()
  },

  // 处理头像URL
  getAvatarUrl(avatar) {
    if (!avatar) return ''
    if (avatar.startsWith('http')) return avatar
    // 后端返回的url可能是 /api/files/... 或 /files/...
    if (avatar.startsWith('/api')) return app.globalData.baseUrl.replace('/api', '') + avatar
    if (avatar.startsWith('/files')) return app.globalData.baseUrl + avatar
    return avatar
  },

  // 加载用户信息
  loadUserInfo() {
    const userInfo = app.globalData.userInfo || wx.getStorageSync('userInfo') || {}
    // 获取用户名首字
    const avatarText = userInfo.realName ? userInfo.realName.substring(0, 1) : '用'
    // 根据 userType 获取角色名称
    // userType: 1-学生 2-家长 3-校级管理员 4-院级管理员 5-辅导员 6-任课教师 7-社区
    let roleName = '用户'
    const userType = userInfo.userType
    if (userType === 1) roleName = '学生'
    else if (userType === 2) roleName = '家长'
    else if (userType === 3) roleName = '校级管理员'
    else if (userType === 4) roleName = '院级管理员'
    else if (userType === 5) roleName = '辅导员'
    else if (userType === 6) roleName = '任课教师'
    else if (userType === 7) roleName = '社区'

    // 只有学生显示统计数据
    const showStats = userType === 1

    this.setData({
      userInfo: {
        ...userInfo,
        avatarText,
        roleName
      },
      avatarUrl: this.getAvatarUrl(userInfo.avatar),
      showStats
    })

    // 学生：加载统计数据和邀请码
    if (showStats) {
      this.loadStats()
      this.loadInviteCode()
    }
  },

  loadInviteCode() {
    api.getUserInfo().then(res => {
      if (res.code === 200 && res.data && res.data.inviteCode) {
        this.setData({ 'userInfo.inviteCode': res.data.inviteCode })
      }
    }).catch(() => {})
  },

  copyInviteCode() {
    const code = this.data.userInfo.inviteCode
    if (code) {
      wx.setClipboardData({
        data: code,
        success: () => {
          wx.showToast({ title: '邀请码已复制', icon: 'success' })
        }
      })
    }
  },

  // 根据数据库菜单数据设置菜单
  setupMenus() {
    // 从全局获取小程序菜单
    const featureMenus = app.getFeatureMenus()
    
    // 图标映射
    const iconMap = {
      'document': '📝',
      'notebook': '📚',
      'calendar': '📅',
      'coin': '📊',
      'edit': '✏️',
      'clock': '⏰',
      'chat': '💬',
      'user': '👤',
      'bell': '🔔',
      'flag': '🎯',
      'promotion': '📣',
      'setting': '⚙️',
      'home': '🏠'
    }

    // 描述映射
    const descMap = {
      'student:leave': '提交请假申请',
      'student:course': '选择公共课程',
      'student:schedule': '查看课程安排',
      'student:score': '查看考试成绩',
      'student:exam': '报名等级考试',
      'student:credit': '查看二课学时',
      'parent:attendance': '查看孩子考勤',
      'parent:leave': '审批孩子请假',
      'parent:score': '查看孩子成绩',
      'parent:contact': '联系班主任',
      'teacher:attendance': '管理学生考勤',
      'teacher:score': '录入学生成绩',
      'counselor:leave': '审批学生请假',
      'counselor:student': '管理班级学生',
      'counselor:contact': '联系学生家长',
      'counselor:notice': '发布班级通知',
      'admin:activity': '发布管理活动',
      'admin:notice': '发布管理通知',
      'community:activity': '发布志愿活动',
      'community:manage': '管理志愿活动'
    }

    // 颜色轮换
    const colors = ['blue', 'orange', 'green', 'purple', 'red']

    // 转换菜单数据格式
    const menus = featureMenus.map((item, index) => ({
      icon: iconMap[item.icon] || '📋',
      title: item.menuName,
      desc: descMap[item.permission] || '点击进入',
      color: colors[index % colors.length],
      path: item.pagePath,
      permission: item.permission
    }))

    this.setData({ serviceMenus: menus })
  },

  // 处理菜单点击
  handleMenuTap(e) {
    const path = e.currentTarget.dataset.path
    if (path) {
      wx.navigateTo({
        url: path,
        fail: () => {
          wx.showToast({ title: '页面开发中', icon: 'none' })
        }
      })
    }
  },

  // 加载统计数据
  loadStats() {
    // 加载学时统计
    api.getCreditSummary().then(res => {
      if (res.code === 200 && res.data) {
        this.setData({
          'stats.creditHours': res.data.totalHours || 0
        })
      }
    }).catch(() => {})

    // 加载活动统计
    api.getMyActivities({ pageNum: 1, pageSize: 1 }).then(res => {
      if (res.code === 200 && res.data) {
        this.setData({
          'stats.activityCount': res.data.total || 0
        })
      }
    }).catch(() => {})
  },

  // 个人资料
  goProfile() {
    wx.navigateTo({ url: '/pages/profile/index' })
  },

  // 系统设置
  goSetting() {
    wx.navigateTo({ url: '/pages/setting/index' })
  },

  // 退出登录
  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          // 清除本地存储
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          app.globalData.token = ''
          app.globalData.userInfo = null
          
          // 跳转到登录页
          wx.reLaunch({ url: '/pages/login/index' })
        }
      }
    })
  }
})
