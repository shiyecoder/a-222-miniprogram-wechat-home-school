// pages/index/index.js
const app = getApp()
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    greeting: '',
    userName: '同学',
    roleId: 4, // 默认学生
    quickMenus: [],
    noticeList: [],
    activityList: []
  },

  onLoad() {
    this.setData({ greeting: util.getGreeting() })
  },

  onShow() {
    // 设置 tabBar 选中状态
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 0 })
    }

    // 检查登录状态
    if (!app.checkLogin()) {
      wx.reLaunch({ url: '/pages/login/index' })
      return
    }

    // 获取用户信息
    const userInfo = app.globalData.userInfo
    if (userInfo && userInfo.realName) {
      this.setData({ 
        userName: userInfo.realName,
        roleId: userInfo.roleId || 4
      })
    }

    // 根据角色设置快捷菜单
    this.setupMenus()
    this.loadData()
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

    // 颜色轮换
    const colors = ['blue', 'orange', 'green', 'purple', 'red']

    // 转换菜单数据格式
    const menus = featureMenus.slice(0, 4).map((item, index) => ({
      icon: iconMap[item.icon] || '📋',
      text: item.menuName,
      color: colors[index % colors.length],
      path: item.pagePath,
      permission: item.permission
    }))

    this.setData({ quickMenus: menus })
  },

  // 处理菜单点击
  handleMenuTap(e) {
    const path = e.currentTarget.dataset.path
    if (path) {
      // 检查页面是否存在，如果不存在则提示
      wx.navigateTo({
        url: path,
        fail: () => {
          wx.showToast({ title: '页面开发中', icon: 'none' })
        }
      })
    }
  },

  onPullDownRefresh() {
    this.loadData()
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 加载数据
  loadData() {
    this.loadNotices()
    this.loadActivities()
  },

  // 加载通知
  loadNotices() {
    api.getNoticeList({ pageNum: 1, pageSize: 5 })
      .then(res => {
        const list = (res.data.records || []).map(item => ({
          ...item,
          typeName: util.getNoticeTypeName(item.noticeType),
          shortDate: util.formatShortDate(item.publishTime)
        }))
        this.setData({ noticeList: list })
      })
      .catch(err => {
        console.error('加载通知失败:', err)
      })
  },

  // 加载活动
  loadActivities() {
    api.getActivityList({ pageNum: 1, pageSize: 5, status: 1 })
      .then(res => {
        const list = (res.data.records || []).map(item => ({
          ...item,
          shortDate: util.formatShortDate(item.startTime),
          coverImage: util.getImageUrl(item.coverImage)
        }))
        this.setData({ activityList: list })
      })
      .catch(err => {
        console.error('加载活动失败:', err)
      })
  },

  // 获取通知标签样式
  getNoticeTagClass(type) {
    const classes = { 1: 'tag-school', 2: 'tag-college', 3: 'tag-grade', 4: 'tag-class' }
    return classes[type] || 'tag-default'
  },

  // 跳转到通知列表
  goNotice() {
    wx.switchTab({ url: '/pages/notice/index' })
  },

  // 跳转到活动列表
  goActivity() {
    wx.switchTab({ url: '/pages/activity/index' })
  },

  // 跳转到通知详情
  goNoticeDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/notice/detail?id=${id}` })
  },

  // 跳转到活动详情
  goActivityDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/activity/detail?id=${id}` })
  }
})







