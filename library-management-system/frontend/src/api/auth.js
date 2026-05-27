import request from './request'

/**
 * 认证相关API
 */
export default {
  /**
   * 用户登录
   */
  login(data) {
    return request({
      url: '/auth/login',
      method: 'POST',
      data
    })
  },

  /**
   * 用户注册
   */
  register(data) {
    return request({
      url: '/auth/register',
      method: 'POST',
      data
    })
  },

  /**
   * 获取用户信息
   */
  getUserInfo() {
    return request({
      url: '/users/profile',
      method: 'GET'
    })
  },

  /**
   * 刷新Token
   */
  refreshToken() {
    return request({
      url: '/auth/refresh',
      method: 'POST'
    })
  },

  /**
   * 用户登出
   */
  logout() {
    return request({
      url: '/auth/logout',
      method: 'POST'
    })
  }
}
