import request from './request'

/**
 * 获取门户首页统计数据
 */
export function getPortalStatistics() {
  return request({
    url: '/portal/statistics',
    method: 'get'
  })
}

/**
 * 获取图书分类及数量
 */
export function getCategoriesWithCount() {
  return request({
    url: '/portal/categories',
    method: 'get'
  })
}

/**
 * 获取热门图书
 */
export function getPopularBooks(limit = 8) {
  return request({
    url: '/portal/popular-books',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取最新图书
 */
export function getNewBooks(limit = 8) {
  return request({
    url: '/portal/new-books',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取推荐图书
 */
export function getRecommendedBooks(limit = 8) {
  return request({
    url: '/portal/recommended-books',
    method: 'get',
    params: { limit }
  })
}

/**
 * 根据分类获取图书
 */
export function getBooksByCategory(categoryId, sortType = 'new', limit = 12) {
  return request({
    url: '/portal/books-by-category',
    method: 'get',
    params: { categoryId, sortType, limit }
  })
}

/**
 * 搜索图书
 */
export function searchBooks(keyword, page = 1, size = 12) {
  return request({
    url: '/portal/search',
    method: 'get',
    params: { keyword, page, size }
  })
}

