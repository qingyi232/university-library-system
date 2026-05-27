import request from './request'

// 借阅相关API
const borrowApi = {
  // 获取借阅记录列表
  getBorrowRecords(params) {
    return request({
      url: '/borrow/records',
      method: 'get',
      params
    })
  },

  // 借书
  borrowBook(data) {
    return request({
      url: '/borrow/borrow',
      method: 'post',
      data
    })
  },

  // 还书
  returnBook(data) {
    return request({
      url: '/borrow/return',
      method: 'post',
      data
    })
  },

  // 续借
  renewBook(data) {
    return request({
      url: '/borrow/renew',
      method: 'post',
      data
    })
  },

  // 获取借阅详情
  getBorrowDetail(id) {
    return request({
      url: `/borrow/detail/${id}`,
      method: 'get'
    })
  },

  // 获取逾期记录
  getOverdueRecords(params) {
    return request({
      url: '/borrow/overdue',
      method: 'get',
      params
    })
  },

  // 获取预约记录
  getReservationRecords(params) {
    return request({
      url: '/reservations',
      method: 'get',
      params
    })
  },

  // 预约图书
  reserveBook(data) {
    return request({
      url: '/reservations',
      method: 'post',
      data
    })
  },

  // 取消预约
  cancelReservation(id) {
    return request({
      url: `/reservations/${id}/cancel`,
      method: 'post'
    })
  },

  // 处理预约（管理员）
  processReservation(id, data) {
    return request({
      url: `/reservations/${id}/fulfill`,
      method: 'post',
      data
    })
  },

  // 获取用户借阅统计
  getUserBorrowStats(userId) {
    return request({
      url: `/borrow/stats/user/${userId}`,
      method: 'get'
    })
  },

  // 获取图书借阅统计
  getBookBorrowStats(bookId) {
    return request({
      url: `/borrow/stats/book/${bookId}`,
      method: 'get'
    })
  },

  // 批量处理逾期
  batchProcessOverdue(data) {
    return request({
      url: '/borrow/overdue/batch',
      method: 'post',
      data
    })
  },

  // 获取待审批的借阅申请
  getPendingBorrowRequests() {
    return request({
      url: '/borrow/pending',
      method: 'get'
    })
  },

  // 审批通过借阅申请
  approveBorrowRequest(id, data) {
    return request({
      url: `/borrow/${id}/approve`,
      method: 'post',
      data
    })
  },

  // 拒绝借阅申请
  rejectBorrowRequest(id, data) {
    return request({
      url: `/borrow/${id}/reject`,
      method: 'post',
      data
    })
  },

  // 获取当前用户的待审批申请
  getMyPendingRequests() {
    return request({
      url: '/borrow/my-pending',
      method: 'get'
    })
  },

  // 获取我的借阅记录
  getMyBorrows(params) {
    return request({
      url: '/borrow/my-borrowed',
      method: 'get',
      params
    })
  },

  // 获取我的预约记录
  getMyReservations(params) {
    return request({
      url: '/borrow/my-reservations',
      method: 'get',
      params
    })
  },

  // 获取我的借阅历史
  getMyHistory(params) {
    return request({
      url: '/borrow/my-history',
      method: 'get',
      params
    })
  },

  // 获取逾期图书列表（管理员）
  getOverdueBooks(params) {
    return request({
      url: '/borrow/overdue',
      method: 'get',
      params
    })
  }
}

export default borrowApi

// 导出单独的函数供组件使用
export const {
  getBorrowRecords,
  borrowBook,
  returnBook,
  renewBook,
  getBorrowDetail,
  getOverdueRecords,
  getReservationRecords,
  reserveBook,
  cancelReservation,
  processReservation,
  getUserBorrowStats,
  getBookBorrowStats,
  batchProcessOverdue,
  getPendingBorrowRequests,
  approveBorrowRequest,
  rejectBorrowRequest,
  getMyPendingRequests,
  getMyBorrows,
  getMyReservations,
  getMyHistory,
  getOverdueBooks
} = borrowApi