import request from '@/utils/request'

// ========== 等级考试 ==========

// 分页查询等级考试
export function pageLevelExam(params) {
  return request({
    url: '/exam/level/page',
    method: 'get',
    params
  })
}

// 获取等级考试列表
export function listLevelExam() {
  return request({
    url: '/exam/level/list',
    method: 'get'
  })
}

// 新增等级考试
export function addLevelExam(data) {
  return request({
    url: '/exam/level',
    method: 'post',
    data
  })
}

// 修改等级考试
export function updateLevelExam(data) {
  return request({
    url: '/exam/level',
    method: 'put',
    data
  })
}

// 删除等级考试
export function deleteLevelExam(id) {
  return request({
    url: `/exam/level/${id}`,
    method: 'delete'
  })
}

// ========== 考试报名 ==========

// 分页查询考试报名
export function pageExamSignup(params) {
  return request({
    url: '/exam/signup/page',
    method: 'get',
    params
  })
}

// 确认支付
export function confirmPay(id) {
  return request({
    url: `/exam/signup/${id}/confirmPay`,
    method: 'post'
  })
}

// 取消报名
export function cancelSignup(id) {
  return request({
    url: `/exam/signup/${id}/cancel`,
    method: 'post'
  })
}
