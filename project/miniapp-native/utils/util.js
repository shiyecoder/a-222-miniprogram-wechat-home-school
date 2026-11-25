// utils/util.js - 工具函数

/**
 * 格式化日期
 * @param {string|Date} date - 日期字符串或Date对象
 * @param {string} format - 格式化模板，默认 'YYYY-MM-DD'
 */
function formatDate(date, format = 'YYYY-MM-DD') {
  if (!date) return ''
  
  const d = typeof date === 'string' ? new Date(date) : date
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

/**
 * 格式化日期为简短格式
 * @param {string|Date} date - 日期
 */
function formatShortDate(date) {
  if (!date) return ''
  const d = typeof date === 'string' ? new Date(date) : date
  return `${d.getMonth() + 1}-${d.getDate()}`
}

/**
 * 获取问候语
 */
function getGreeting() {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
}

/**
 * 通知类型名称
 */
function getNoticeTypeName(type) {
  const types = { 1: '校级', 2: '院级', 3: '年级', 4: '班级' }
  return types[type] || '通知'
}

/**
 * 活动类型名称
 */
function getActivityTypeName(type) {
  const types = { 1: '校级活动', 2: '院级活动', 3: '社区活动', 4: '志愿服务' }
  return types[type] || '活动'
}

/**
 * 活动状态名称
 */
function getActivityStatusName(status) {
  const statuses = { 0: '未开始', 1: '报名中', 2: '进行中', 3: '已结束' }
  return statuses[status] || '未知'
}

/**
 * 请假类型名称
 */
function getLeaveTypeName(type) {
  const types = { 1: '事假', 2: '病假', 3: '其他' }
  return types[type] || '其他'
}

/**
 * 审批状态名称
 */
function getApprovalStatusName(status) {
  const statuses = { 0: '待家长审批', 1: '待辅导员审批', 2: '已通过', 3: '已拒绝', 4: '已销假' }
  return statuses[status] || '未知'
}

/**
 * 获取图片完整URL
 * @param {string} path - 图片路径
 */
function getImageUrl(path) {
  if (!path) return ''
  // 如果已经是完整URL，直接返回
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return path
  }
  // 拼接后端文件服务地址
  const app = getApp()
  const baseUrl = app.globalData.baseUrl || 'http://localhost:8080/api'
  return `${baseUrl}/files/${path}`
}

module.exports = {
  formatDate,
  formatShortDate,
  getGreeting,
  getNoticeTypeName,
  getActivityTypeName,
  getActivityStatusName,
  getLeaveTypeName,
  getApprovalStatusName,
  getImageUrl
}







