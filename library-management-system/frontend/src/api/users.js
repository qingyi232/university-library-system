import request from './request'

// 用户相关API
const userApi = {
  // 获取用户列表
  getUsers(params) {
    return request({
      url: '/users',
      method: 'get',
      params: {
        current: params.page || 1,
        size: params.size || 20,
        keyword: params.username || params.realName || '',
        role: params.role || '',
        status: params.status,
        department: params.department
      }
    })
  },

  // 获取用户详情
  getUserDetail(id) {
    return request({
      url: `/users/${id}`,
      method: 'get'
    })
  },

  // 创建用户
  createUser(data) {
    return request({
      url: '/users/create',
      method: 'post',
      data
    })
  },

  // 更新用户信息
  updateUser(id, data) {
    return request({
      url: `/users/${id}`,
      method: 'put',
      data
    })
  },

  // 更新用户个人资料
  updateUserProfile(id, data) {
    return request({
      url: `/users/${id}`,
      method: 'put',
      data
    })
  },

  // 删除用户
  deleteUser(id) {
    return request({
      url: `/users/${id}`,
      method: 'delete'
    })
  },

  // 批量删除用户
  batchDeleteUsers(ids) {
    return request({
      url: '/users',
      method: 'delete',
      data: ids
    })
  },

  // 启用/禁用用户
  toggleUserStatus(id, enabled) {
    return request({
      url: `/users/${id}/status`,
      method: 'put',
      data: { enabled }
    })
  },

  // 重置用户密码
  resetUserPassword(id, password) {
    return request({
      url: `/users/${id}/reset-password`,
      method: 'put',
      data: { password }
    })
  },

  // 修改密码
  changePassword(id, data) {
    return request({
      url: `/users/${id}/change-password`,
      method: 'put',
      data
    })
  },

  // 上传头像
  updateAvatar(data) {
    return request({
      url: '/users/avatar',
      method: 'post',
      data
    })
  },

  // 获取用户权限列表
  getUserPermissions(params) {
    return request({
      url: '/users/permissions',
      method: 'get',
      params
    })
  },

  // 更新用户权限
  updateUserPermissions(id, data) {
    return request({
      url: `/users/${id}/permissions`,
      method: 'put',
      data
    })
  },

  // 获取用户统计信息
  getUserStatistics(params) {
    return request({
      url: '/users/statistics',
      method: 'get',
      params
    })
  },

  // 导入用户
  importUsers(data) {
    return request({
      url: '/users/import',
      method: 'post',
      data
    })
  },

  // 导出用户
  exportUsers(params) {
    return request({
      url: '/users/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 搜索用户
  searchUsers(params) {
    return request({
      url: '/users/search',
      method: 'get',
      params
    })
  },

  // 获取当前用户信息
  getCurrentUser() {
    return request({
      url: '/users/profile',
      method: 'get'
    })
  }
}

export default userApi
