import request from '@/utils/request'

// ========== 学校管理 ==========

export function pageSchool(params) {
  return request({
    url: '/org/school/page',
    method: 'get',
    params
  })
}

export function listSchool() {
  return request({
    url: '/org/school/list',
    method: 'get'
  })
}

export function addSchool(data) {
  return request({
    url: '/org/school',
    method: 'post',
    data
  })
}

export function updateSchool(data) {
  return request({
    url: '/org/school',
    method: 'put',
    data
  })
}

export function deleteSchool(id) {
  return request({
    url: `/org/school/${id}`,
    method: 'delete'
  })
}

// ========== 学院管理 ==========

export function pageCollege(params) {
  return request({
    url: '/org/college/page',
    method: 'get',
    params
  })
}

export function listCollege(schoolId) {
  return request({
    url: '/org/college/list',
    method: 'get',
    params: { schoolId }
  })
}

export function addCollege(data) {
  return request({
    url: '/org/college',
    method: 'post',
    data
  })
}

export function updateCollege(data) {
  return request({
    url: '/org/college',
    method: 'put',
    data
  })
}

export function deleteCollege(id) {
  return request({
    url: `/org/college/${id}`,
    method: 'delete'
  })
}

// ========== 专业管理 ==========

export function pageMajor(params) {
  return request({
    url: '/org/major/page',
    method: 'get',
    params
  })
}

export function listMajor(collegeId) {
  return request({
    url: '/org/major/list',
    method: 'get',
    params: { collegeId }
  })
}

export function addMajor(data) {
  return request({
    url: '/org/major',
    method: 'post',
    data
  })
}

export function updateMajor(data) {
  return request({
    url: '/org/major',
    method: 'put',
    data
  })
}

export function deleteMajor(id) {
  return request({
    url: `/org/major/${id}`,
    method: 'delete'
  })
}

// ========== 班级管理 ==========

export function pageClass(params) {
  return request({
    url: '/org/class/page',
    method: 'get',
    params
  })
}

export function listClass(majorId) {
  return request({
    url: '/org/class/list',
    method: 'get',
    params: { majorId }
  })
}

export function listClassByCollege(collegeId) {
  return request({
    url: '/org/class/listByCollege',
    method: 'get',
    params: { collegeId }
  })
}

export function addClass(data) {
  return request({
    url: '/org/class',
    method: 'post',
    data
  })
}

export function updateClass(data) {
  return request({
    url: '/org/class',
    method: 'put',
    data
  })
}

export function deleteClass(id) {
  return request({
    url: `/org/class/${id}`,
    method: 'delete'
  })
}









