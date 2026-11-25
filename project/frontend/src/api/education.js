import request from '@/utils/request'

// ========== 课程管理 ==========

export function pageCourse(params) {
  return request({
    url: '/education/course/page',
    method: 'get',
    params
  })
}

export function listCourse(collegeId) {
  return request({
    url: '/education/course/list',
    method: 'get',
    params: { collegeId }
  })
}

export function addCourse(data) {
  return request({
    url: '/education/course',
    method: 'post',
    data
  })
}

export function updateCourse(data) {
  return request({
    url: '/education/course',
    method: 'put',
    data
  })
}

export function deleteCourse(id) {
  return request({
    url: `/education/course/${id}`,
    method: 'delete'
  })
}

// ========== 课表管理 ==========

export function pageSchedule(params) {
  return request({
    url: '/education/schedule/page',
    method: 'get',
    params
  })
}

export function addSchedule(data) {
  return request({
    url: '/education/schedule',
    method: 'post',
    data
  })
}

export function updateSchedule(data) {
  return request({
    url: '/education/schedule',
    method: 'put',
    data
  })
}

export function deleteSchedule(id) {
  return request({
    url: `/education/schedule/${id}`,
    method: 'delete'
  })
}

// ========== 成绩管理 ==========

export function pageScore(params) {
  return request({
    url: '/education/score/page',
    method: 'get',
    params
  })
}

export function addScore(data) {
  return request({
    url: '/education/score',
    method: 'post',
    data
  })
}

export function updateScore(data) {
  return request({
    url: '/education/score',
    method: 'put',
    data
  })
}

export function deleteScore(id) {
  return request({
    url: `/education/score/${id}`,
    method: 'delete'
  })
}

// ========== 考勤管理 ==========

export function pageAttendance(params) {
  return request({
    url: '/education/attendance/page',
    method: 'get',
    params
  })
}

export function addAttendance(data) {
  return request({
    url: '/education/attendance',
    method: 'post',
    data
  })
}

export function updateAttendance(data) {
  return request({
    url: '/education/attendance',
    method: 'put',
    data
  })
}

export function deleteAttendance(id) {
  return request({
    url: `/education/attendance/${id}`,
    method: 'delete'
  })
}

// ========== 请假管理 ==========

export function pageLeave(params) {
  return request({
    url: '/leave/page',
    method: 'get',
    params
  })
}

export function approveLeave(id, status, opinion) {
  return request({
    url: `/leave/${id}/approve`,
    method: 'post',
    data: { status, approveRemark: opinion }
  })
}
