import request from '@/utils/request'

// 分页查询志愿活动
export function pageVolunteer(params) {
  return request({
    url: '/volunteer/page',
    method: 'get',
    params
  })
}

// 获取志愿活动列表
export function listVolunteer(status) {
  return request({
    url: '/volunteer/list',
    method: 'get',
    params: { status }
  })
}

// 新增志愿活动
export function addVolunteer(data) {
  return request({
    url: '/volunteer',
    method: 'post',
    data
  })
}

// 修改志愿活动
export function updateVolunteer(data) {
  return request({
    url: '/volunteer',
    method: 'put',
    data
  })
}

// 删除志愿活动
export function deleteVolunteer(id) {
  return request({
    url: `/volunteer/${id}`,
    method: 'delete'
  })
}
