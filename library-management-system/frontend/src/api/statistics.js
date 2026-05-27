import request from './request'

// 统计相关API
const statisticsApi = {
  // 获取仪表板统计数据
  getDashboardStats() {
    return request({
      url: '/statistics/dashboard',
      method: 'get'
    })
  },

  // 获取总体统计数据
  getOverviewStats(data) {
    return request({
      url: '/statistics/overview',
      method: 'post',
      data
    })
  },

  // 获取核心指标
  getCoreMetrics() {
    return request({
      url: '/statistics/metrics',
      method: 'get'
    })
  },

  // 获取图书统计
  getBookStatistics(params) {
    return request({
      url: '/statistics/books',
      method: 'get',
      params
    })
  },

  // 获取用户统计
  getUserStatistics(params) {
    return request({
      url: '/statistics/users',
      method: 'get',
      params
    })
  },

  // 获取借阅趋势数据
  getBorrowTrends(data) {
    return request({
      url: '/statistics/trend',
      method: 'post',
      data
    })
  },

  // 获取图书分类分布
  getCategoryDistribution() {
    return request({
      url: '/statistics/categories',
      method: 'get'
    })
  },

  // 获取热门图书排行
  getPopularBooksRanking(data) {
    return request({
      url: '/statistics/popular-books',
      method: 'post',
      data
    })
  },

  // 获取活跃用户排行
  getActiveUsersRanking(params) {
    return request({
      url: '/statistics/active-users',
      method: 'get',
      params
    })
  },

  // 获取逾期统计
  getOverdueStatistics() {
    return request({
      url: '/statistics/overdue',
      method: 'get'
    })
  },

  // 获取月度报告
  getMonthlyReport(year) {
    return request({
      url: `/statistics/monthly-report/${year}`,
      method: 'get'
    })
  },

  // 获取年度报告
  getYearlyReport(params) {
    return request({
      url: '/statistics/yearly-report',
      method: 'get',
      params
    })
  },

  // 获取最近活动/操作记录
  getRecentActivities(limit = 10) {
    return request({
      url: '/statistics/recent-activities',
      method: 'get',
      params: { limit }
    })
  },

  // 导出统计报告
  exportReport(data) {
    return request({
      url: '/statistics/export',
      method: 'post',
      data,
      responseType: 'blob'
    })
  }
}

export default statisticsApi
