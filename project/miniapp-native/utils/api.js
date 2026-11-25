// utils/api.js - API 接口

const { get, post, put } = require('./request')

// ========== 认证相关 ==========
// 小程序登录（返回小程序菜单）
function login(data) {
  return post('/auth/mini/login', data)
}

// 获取用户信息
function getUserInfo() {
  return get('/auth/info')
}

// 登出
function logout() {
  return post('/auth/logout')
}

// ========== 通知相关 ==========
// 获取通知列表
function getNoticeList(params) {
  return get('/notice/list', params)
}

// 获取通知详情
function getNoticeDetail(id) {
  return get(`/notice/${id}`)
}

// 标记通知已读
function markNoticeRead(id) {
  return post(`/notice/${id}/read`)
}

// ========== 活动相关 ==========
// 获取活动列表
function getActivityList(params) {
  return get('/activity/list', params)
}

// 获取活动详情
function getActivityDetail(id) {
  return get(`/activity/${id}`)
}

// 活动报名
function signupActivity(id) {
  return post(`/activity/${id}/signup`)
}

// 取消报名
function cancelActivitySignup(id) {
  return post(`/activity/${id}/cancelSignup`)
}

// 活动签到
function activitySignIn(id) {
  return post(`/activity/${id}/checkIn`)
}

// 扫码签到
function scanSignIn(signCode) {
  return post('/activity/scanSign', { signCode })
}

// 获取我的活动
function getMyActivities(params) {
  return get('/activity/my', params)
}

// ========== 请假相关 ==========
// 提交请假申请
function submitLeave(data) {
  return post('/leave/apply', data)
}

// 获取我的请假记录
function getMyLeaves(params) {
  return get('/leave/my', params)
}

// 取消请假
function cancelLeave(id) {
  return post(`/leave/${id}/cancel`)
}

// ========== 学时相关 ==========
// 获取学时汇总
function getCreditSummary() {
  return get('/credit/summary')
}

// 获取学时记录
function getCreditRecords(params) {
  return get('/credit/records', params)
}

// ========== 用户相关 ==========
// 更新个人资料
function updateProfile(data) {
  return put('/user/profile', data)
}

// 修改密码
function changePassword(data) {
  return put('/user/password', data)
}

// 发送短信验证码
function sendSmsCode(phone) {
  return post('/user/send-sms', { phone })
}

// 绑定手机号
function bindPhone(data) {
  return post('/user/bind-phone', data)
}

// ========== 课表相关 ==========
// 获取我的课表
function getMySchedule(params) {
  return get('/education/schedule/page', params)
}

// ========== 成绩相关 ==========
// 获取我的成绩
function getMyScores(params) {
  return get('/education/score/page', params)
}

// ========== 考勤相关 ==========
// 获取考勤记录
function getAttendanceList(params) {
  return get('/education/attendance/page', params)
}

// 录入考勤
function addAttendance(data) {
  return post('/education/attendance', data)
}

// ========== 考试相关 ==========
// 获取可报名考试列表
function getExamList(params) {
  return get('/exam/level/page', params)
}

// 报名考试
function signupExam(data) {
  return post('/exam/signup', data)
}

// 获取我的报名记录
function getMyExamSignups(params) {
  return get('/exam/signup/page', params)
}

// ========== 消息相关 ==========
// 获取消息列表
function getMessageList(params) {
  return get('/message/page', params)
}

// 发送消息
function sendMessage(data) {
  return post('/message', data)
}

// 标记已读
function markMessageRead(id) {
  return post(`/message/${id}/read`)
}

// 标记全部已读
function markAllMessageRead() {
  return post('/message/readAll')
}

// ========== 家长相关 ==========
// 获取绑定的学生
function getMyChildren() {
  return get('/parent/children')
}

// 获取学生考勤
function getChildAttendance(studentId, params) {
  return get(`/parent/attendance/${studentId}`, params)
}

// 获取学生成绩
function getChildScores(studentId, params) {
  return get(`/parent/scores/${studentId}`, params)
}

// 获取学生的辅导员信息
function getChildCounselor(studentId) {
  return get(`/parent/counselor/${studentId}`)
}

// 审批请假
function approveLeave(id, data) {
  return post(`/leave/${id}/approve`, data)
}

// 获取待审批请假
function getPendingLeaves(params) {
  return get('/leave/pending', params)
}

// ========== 注册相关 ==========
function register(data) {
  return post('/auth/register', data)
}

// ========== 留级预警 ==========
function getRetentionWarning(studentId) {
  return get(`/parent/warning/${studentId}`)
}

// 旷课统计
function getAbsentStats(studentId) {
  return get(`/parent/absent-stats/${studentId}`)
}

// ========== 考勤统计（教师端） ==========
function getAttendanceStats(params) {
  return get('/education/attendance/stats', params)
}

// ========== 课程相关 ==========
function getCourseList(params) {
  return get('/education/course/list', params)
}

function selectCourse(data) {
  return post('/education/course/select', data)
}

function dropCourse(id) {
  return post(`/education/course/drop/${id}`)
}

function getMySelections(params) {
  return get('/education/course/my-selections', params)
}

// ========== 班级学生相关 ==========
function getClassStudents(classId) {
  return get(`/org/class/${classId}/students`)
}

module.exports = {
  login,
  getUserInfo,
  logout,
  getNoticeList,
  getNoticeDetail,
  markNoticeRead,
  getActivityList,
  getActivityDetail,
  signupActivity,
  cancelActivitySignup,
  activitySignIn,
  getMyActivities,
  submitLeave,
  getMyLeaves,
  cancelLeave,
  getCreditSummary,
  getCreditRecords,
  updateProfile,
  changePassword,
  sendSmsCode,
  bindPhone,
  getMySchedule,
  getMyScores,
  getAttendanceList,
  addAttendance,
  getExamList,
  signupExam,
  getMyExamSignups,
  getMessageList,
  sendMessage,
  markMessageRead,
  markAllMessageRead,
  getMyChildren,
  getChildAttendance,
  getChildScores,
  getChildCounselor,
  approveLeave,
  getPendingLeaves,
  register,
  getRetentionWarning,
  getAbsentStats,
  getAttendanceStats,
  getCourseList,
  selectCourse,
  dropCourse,
  getMySelections,
  getClassStudents,
  scanSignIn
}








