import request from '@/utils/request'

// 获取统计概览
export function getOverview() {
  return request({
    url: '/dashboard/overview',
    method: 'get'
  })
}

// 获取用户类型分布
export function getUserTypeDistribution() {
  return request({
    url: '/dashboard/user-type-distribution',
    method: 'get'
  })
}

// 获取活动类型统计
export function getActivityTypeStats() {
  return request({
    url: '/dashboard/activity-type-stats',
    method: 'get'
  })
}

// 获取近7天活动趋势
export function getActivityTrend() {
  return request({
    url: '/dashboard/activity-trend',
    method: 'get'
  })
}

// 获取学院人数统计
export function getCollegeUserStats() {
  return request({
    url: '/dashboard/college-user-stats',
    method: 'get'
  })
}

// 获取学时排行榜
export function getCreditRanking() {
  return request({
    url: '/dashboard/credit-ranking',
    method: 'get'
  })
}

// 获取请假统计
export function getLeaveStats() {
  return request({
    url: '/dashboard/leave-stats',
    method: 'get'
  })
}

// 获取月度活动统计
export function getMonthlyActivityStats() {
  return request({
    url: '/dashboard/monthly-activity-stats',
    method: 'get'
  })
}

// 获取最新活动
export function getRecentActivities() {
  return request({
    url: '/dashboard/recent-activities',
    method: 'get'
  })
}

// 获取最新通知
export function getRecentNotices() {
  return request({
    url: '/dashboard/recent-notices',
    method: 'get'
  })
}









