import request from '@/utils/request'

// ========== 用户管理 ==========

// 分页查询用户
export function pageUser(params) {
  return request({
    url: '/system/user/page',
    method: 'get',
    params
  })
}

// 获取用户详情
export function getUser(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

// 获取用户角色
export function getUserRoles(id) {
  return request({
    url: `/system/user/${id}/roles`,
    method: 'get'
  })
}

// 新增用户
export function addUser(data, roleIds) {
  return request({
    url: '/system/user',
    method: 'post',
    data,
    params: { roleIds }
  })
}

// 修改用户
export function updateUser(data, roleIds) {
  return request({
    url: '/system/user',
    method: 'put',
    data,
    params: { roleIds }
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

// 重置密码
export function resetPassword(id, newPassword) {
  return request({
    url: `/system/user/${id}/resetPassword`,
    method: 'put',
    params: { newPassword }
  })
}

// 修改状态
export function updateUserStatus(id, status) {
  return request({
    url: `/system/user/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// ========== 角色管理 ==========

// 分页查询角色
export function pageRole(params) {
  return request({
    url: '/system/role/page',
    method: 'get',
    params
  })
}

// 获取所有角色
export function listRole() {
  return request({
    url: '/system/role/list',
    method: 'get'
  })
}

// 获取角色详情
export function getRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'get'
  })
}

// 获取角色菜单
export function getRoleMenus(id) {
  return request({
    url: `/system/role/${id}/menus`,
    method: 'get'
  })
}

// 获取角色小程序菜单
export function getRoleMiniMenus(id) {
  return request({
    url: `/system/role/${id}/miniMenus`,
    method: 'get'
  })
}

// 新增角色
export function addRole(data, menuIds, miniMenuIds) {
  return request({
    url: '/system/role',
    method: 'post',
    data,
    params: { menuIds, miniMenuIds }
  })
}

// 修改角色
export function updateRole(data, menuIds, miniMenuIds) {
  return request({
    url: '/system/role',
    method: 'put',
    data,
    params: { menuIds, miniMenuIds }
  })
}

// 删除角色
export function deleteRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'delete'
  })
}

// ========== 菜单管理 ==========

// 获取菜单树
export function getMenuTree() {
  return request({
    url: '/system/menu/tree',
    method: 'get'
  })
}

// 获取菜单列表
export function listMenu() {
  return request({
    url: '/system/menu/list',
    method: 'get'
  })
}

// 新增菜单
export function addMenu(data) {
  return request({
    url: '/system/menu',
    method: 'post',
    data
  })
}

// 修改菜单
export function updateMenu(data) {
  return request({
    url: '/system/menu',
    method: 'put',
    data
  })
}

// 删除菜单
export function deleteMenu(id) {
  return request({
    url: `/system/menu/${id}`,
    method: 'delete'
  })
}

// ========== 小程序菜单管理 ==========

// 获取小程序菜单树
export function getMiniMenuTree() {
  return request({
    url: '/system/miniMenu/tree',
    method: 'get'
  })
}

// 获取小程序菜单列表
export function listMiniMenu() {
  return request({
    url: '/system/miniMenu/list',
    method: 'get'
  })
}

// 新增小程序菜单
export function addMiniMenu(data) {
  return request({
    url: '/system/miniMenu',
    method: 'post',
    data
  })
}

// 修改小程序菜单
export function updateMiniMenu(data) {
  return request({
    url: '/system/miniMenu',
    method: 'put',
    data
  })
}

// 删除小程序菜单
export function deleteMiniMenu(id) {
  return request({
    url: `/system/miniMenu/${id}`,
    method: 'delete'
  })
}









