// app.js
App({
  globalData: {
    userInfo: null,
    token: null,
    miniMenus: [], // 小程序菜单
    baseUrl: 'http://localhost:8080/api'
  },

  onLaunch() {
    // 从本地存储读取登录信息
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    const miniMenus = wx.getStorageSync('miniMenus')
    
    if (token) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
      this.globalData.miniMenus = miniMenus || []
    }
  },

  // 检查是否登录
  checkLogin() {
    return !!this.globalData.token
  },

  // 设置登录信息
  setLoginInfo(token, userInfo, miniMenus) {
    this.globalData.token = token
    this.globalData.userInfo = userInfo
    this.globalData.miniMenus = miniMenus || []
    wx.setStorageSync('token', token)
    wx.setStorageSync('userInfo', userInfo)
    wx.setStorageSync('miniMenus', miniMenus || [])
  },

  // 清除登录信息
  clearLoginInfo() {
    this.globalData.token = null
    this.globalData.userInfo = null
    this.globalData.miniMenus = []
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('miniMenus')
  },

  // 获取功能菜单（非Tab页的菜单，展开树形结构）
  getFeatureMenus() {
    const menus = this.globalData.miniMenus || []
    const result = []
    
    // 递归展开树形菜单
    const flattenMenus = (items) => {
      for (const item of items) {
        // 只要有 pagePath 的功能页菜单（menuType=2）
        if (item.menuType === 2 && item.pagePath) {
          result.push(item)
        }
        // 递归处理子菜单
        if (item.children && item.children.length > 0) {
          flattenMenus(item.children)
        }
      }
    }
    
    flattenMenus(menus)
    return result
  }
})








