import request from '@/utils/request'

// 登录
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 注册
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 发送验证码
export function sendSmsCode(phone) {
  return request({
    url: '/auth/sendSmsCode',
    method: 'post',
    params: { phone }
  })
}

// 绑定手机号
export function bindPhone(phone, code) {
  return request({
    url: '/auth/bindPhone',
    method: 'post',
    params: { phone, code }
  })
}

// 退出登录
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/auth/info',
    method: 'get'
  })
}


