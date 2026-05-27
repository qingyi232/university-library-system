import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import authApi from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  // 安全解析localStorage数据
  const parseUserInfo = () => {
    try {
      const userInfoStr = localStorage.getItem('userInfo')
      return userInfoStr ? JSON.parse(userInfoStr) : null
    } catch (error) {
      console.warn('用户信息解析失败，清除本地数据:', error)
      localStorage.removeItem('userInfo')
      localStorage.removeItem('token')
      return null
    }
  }
  
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(parseUserInfo())
  
  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const userId = computed(() => userInfo.value?.id || null)
  const username = computed(() => userInfo.value?.username || '')
  const userName = computed(() => userInfo.value?.username || '')
  const realName = computed(() => userInfo.value?.realName || '')
  const email = computed(() => userInfo.value?.email || '')
  const phone = computed(() => userInfo.value?.phone || '')
  const avatar = computed(() => userInfo.value?.avatar || '')
  const userRole = computed(() => userInfo.value?.role || '')
  const isAdmin = computed(() => userRole.value === 'ADMIN')
  const isLibrarian = computed(() => userRole.value === 'LIBRARIAN')
  const isTeacher = computed(() => userRole.value === 'TEACHER')
  const isStudent = computed(() => userRole.value === 'STUDENT')
  
  // 三角色权限映射系统
  const permissions = computed(() => {
    const rolePermissions = {
      // 系统管理员：具有所有权限（包含原图书管理员功能）
      'ADMIN': [
        '*', // 全部权限
        'system:admin', 'system:config',
        'user:read', 'user:write', 'user:delete', 'user:manage',
        'book:read', 'book:write', 'book:delete', 'book:manage', 'book:import',
        'category:read', 'category:write', 'category:delete',
        'borrow:read', 'borrow:write', 'borrow:manage', 'borrow:return', 'borrow:renew',
        'reservation:read', 'reservation:write', 'reservation:manage',
        'statistics:read', 'statistics:export',
        'fine:read', 'fine:write', 'fine:manage'
      ],
      // 图书管理员：图书和借阅管理权限
      'LIBRARIAN': [
        'book:read', 'book:write', 'book:delete', 'book:manage', 'book:import',
        'category:read', 'category:write', 'category:delete',
        'borrow:read', 'borrow:write', 'borrow:manage', 'borrow:return', 'borrow:renew',
        'reservation:read', 'reservation:write', 'reservation:manage',
        'statistics:read', 'statistics:export',
        'fine:read', 'fine:write', 'fine:manage',
        'user:read',
        'profile:read', 'profile:write'
      ],
      // 教师：较高借阅权限和部分管理权限
      'TEACHER': [
        'book:read', 'book:search',
        'borrow:read', 'borrow:write', 'borrow:renew',
        'reservation:read', 'reservation:write',
        'profile:read', 'profile:write',
        'statistics:read:self' // 只能查看自己的统计
      ],
      // 学生：基础借阅权限
      'STUDENT': [
        'book:read', 'book:search',
        'borrow:read:self', 'borrow:write:self', // 只能操作自己的借阅
        'reservation:read:self', 'reservation:write:self',
        'profile:read', 'profile:write'
      ]
    }
    
    return rolePermissions[userRole.value] || []
  })
  
  // 权限检查方法
  const hasPermission = (permission) => {
    if (permissions.value.includes('*')) {
      return true
    }
    return permissions.value.includes(permission)
  }
  
  // Actions
  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }
  
  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }
  
  const login = async (loginForm) => {
    try {
      const response = await authApi.login(loginForm)
      
      if (response.code === 200) {
        setToken(response.data.token)
        setUserInfo(response.data.userInfo)  // 修复：使用userInfo而不是user
        return response
      } else {
        throw new Error(response.message || '登录失败')
      }
    } catch (error) {
      throw error
    }
  }
  
  const register = async (registerForm) => {
    try {
      const response = await authApi.register(registerForm)
      return response
    } catch (error) {
      throw error
    }
  }
  
  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  const refreshUserInfo = async () => {
    try {
      const response = await authApi.getUserInfo()
      if (response.code === 200) {
        setUserInfo(response.data)
      }
    } catch (error) {
      console.error('刷新用户信息失败:', error)
    }
  }
  
  return {
    // 状态
    token,
    userInfo,
    
    // Getters
    isLoggedIn,
    userId,
    username,
    userName,
    realName,
    email,
    phone,
    avatar,
    userRole,
    isAdmin,
    isLibrarian,
    isTeacher,
    isStudent,
    permissions,
    
    // Actions
    setToken,
    setUserInfo,
    login,
    register,
    logout,
    refreshUserInfo,
    hasPermission
  }
})
