import request from '@/utils/request'

// 分页查询消息
export function pageMessage(params) {
  return request({
    url: '/message/page',
    method: 'get',
    params
  })
}

// 发送消息
export function sendMessage(data) {
  return request({
    url: '/message',
    method: 'post',
    data
  })
}

// 标记消息已读
export function markRead(id) {
  return request({
    url: `/message/${id}/read`,
    method: 'post'
  })
}

// 全部标记已读
export function markAllRead() {
  return request({
    url: '/message/readAll',
    method: 'post'
  })
}

// 删除消息
export function deleteMessage(id) {
  return request({
    url: `/message/${id}`,
    method: 'delete'
  })
}
