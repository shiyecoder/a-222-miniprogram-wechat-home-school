import request from '@/utils/request'

// 分页查询校历
export function pageCalendar(params) {
  return request({
    url: '/calendar/page',
    method: 'get',
    params
  })
}

// 获取校历列表
export function listCalendar(semester, schoolId) {
  return request({
    url: '/calendar/list',
    method: 'get',
    params: { semester, schoolId }
  })
}

// 新增校历事件
export function addCalendar(data) {
  return request({
    url: '/calendar',
    method: 'post',
    data
  })
}

// 修改校历事件
export function updateCalendar(data) {
  return request({
    url: '/calendar',
    method: 'put',
    data
  })
}

// 删除校历事件
export function deleteCalendar(id) {
  return request({
    url: `/calendar/${id}`,
    method: 'delete'
  })
}
