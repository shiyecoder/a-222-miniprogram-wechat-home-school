// utils/request.js - 封装网络请求

const app = getApp()

/**
 * 发起网络请求
 * @param {Object} options - 请求配置
 * @param {string} options.url - 请求地址（不含baseUrl）
 * @param {string} options.method - 请求方法，默认GET
 * @param {Object} options.data - 请求数据
 * @param {boolean} options.showLoading - 是否显示loading，默认false
 * @param {boolean} options.showError - 是否显示错误提示，默认true
 */
function request(options) {
  return new Promise((resolve, reject) => {
    const { url, method = 'GET', data = {}, showLoading = false, showError = true } = options

    if (showLoading) {
      wx.showLoading({ title: '加载中...', mask: true })
    }

    const header = {
      'Content-Type': 'application/json'
    }

    // 添加token
    if (app.globalData.token) {
      header['Authorization'] = 'Bearer ' + app.globalData.token
    }

    wx.request({
      url: app.globalData.baseUrl + url,
      method: method,
      data: data,
      header: header,
      success: (res) => {
        if (showLoading) {
          wx.hideLoading()
        }

        if (res.statusCode === 200) {
          const result = res.data
          if (result.code === 200) {
            resolve(result)
          } else {
            if (showError) {
              wx.showToast({ title: result.message || '请求失败', icon: 'none' })
            }
            reject(result)
          }
        } else if (res.statusCode === 401) {
          // token过期，跳转登录
          app.clearLoginInfo()
          wx.reLaunch({ url: '/pages/login/index' })
          reject({ code: 401, message: '登录已过期' })
        } else {
          if (showError) {
            wx.showToast({ title: '网络错误', icon: 'none' })
          }
          reject({ code: res.statusCode, message: '网络错误' })
        }
      },
      fail: (err) => {
        if (showLoading) {
          wx.hideLoading()
        }
        if (showError) {
          wx.showToast({ title: '网络连接失败', icon: 'none' })
        }
        reject({ code: -1, message: '网络连接失败', error: err })
      }
    })
  })
}

// GET 请求
function get(url, data = {}, options = {}) {
  return request({ url, method: 'GET', data, ...options })
}

// POST 请求
function post(url, data = {}, options = {}) {
  return request({ url, method: 'POST', data, ...options })
}

// PUT 请求
function put(url, data = {}, options = {}) {
  return request({ url, method: 'PUT', data, ...options })
}

// DELETE 请求
function del(url, data = {}, options = {}) {
  return request({ url, method: 'DELETE', data, ...options })
}

module.exports = {
  request,
  get,
  post,
  put,
  del
}








