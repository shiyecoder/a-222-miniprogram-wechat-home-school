import request from '@/utils/request'

// 分页查询活动
export function pageActivity(params) {
  return request({
    url: '/activity/page',
    method: 'get',
    params
  })
}

// 获取活动详情
export function getActivity(id) {
  return request({
    url: `/activity/${id}`,
    method: 'get'
  })
}

// 新增活动
export function addActivity(data) {
  return request({
    url: '/activity',
    method: 'post',
    data
  })
}

// 修改活动
export function updateActivity(data) {
  return request({
    url: '/activity',
    method: 'put',
    data
  })
}

// 删除活动
export function deleteActivity(id) {
  return request({
    url: `/activity/${id}`,
    method: 'delete'
  })
}

// 报名活动
export function signupActivity(id) {
  return request({
    url: `/activity/${id}/signup`,
    method: 'post'
  })
}

// 取消报名
export function cancelSignup(id) {
  return request({
    url: `/activity/${id}/cancelSignup`,
    method: 'post'
  })
}

// 签到
export function checkIn(id) {
  return request({
    url: `/activity/${id}/checkIn`,
    method: 'post'
  })
}

// 发放学时
export function grantCreditHours(id) {
  return request({
    url: `/activity/${id}/grantCreditHours`,
    method: 'post'
  })
}

// 获取活动签到码
export function getSignCode(id) {
  return request({
    url: `/activity/${id}/signCode`,
    method: 'get'
  })
}









