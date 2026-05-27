import request from './request'

// 图书相关API
const bookApi = {
  // 获取图书列表
  getBooks(params) {
    return request({
      url: '/books',
      method: 'get',
      params
    })
  },

  // 搜索图书
  searchBooks(params) {
    return request({
      url: '/books/search',
      method: 'post',
      data: params
    })
  },

  // 获取图书详情
  getBookDetail(id) {
    return request({
      url: `/books/${id}`,
      method: 'get'
    })
  },

  // 创建图书
  createBook(data) {
    return request({
      url: '/books',
      method: 'post',
      data
    })
  },

  // 更新图书
  updateBook(id, data) {
    return request({
      url: `/books/${id}`,
      method: 'put',
      data
    })
  },

  // 删除图书
  deleteBook(id) {
    return request({
      url: `/books/${id}`,
      method: 'delete'
    })
  },

  // 批量删除图书
  batchDeleteBooks(ids) {
    return request({
      url: '/books',
      method: 'delete',
      data: ids
    })
  },

  // 获取图书分类列表
  getCategories() {
    return request({
      url: '/books/categories',
      method: 'get'
    })
  },

  // 获取图书分类列表（别名）
  getBookCategories() {
    return this.getCategories()
  },

  // 创建图书分类
  createCategory(data) {
    return request({
      url: '/categories',
      method: 'post',
      data
    })
  },

  // 更新图书分类
  updateCategory(id, data) {
    return request({
      url: `/categories/${id}`,
      method: 'put',
      data
    })
  },

  // 删除图书分类
  deleteCategory(id) {
    return request({
      url: `/categories/${id}`,
      method: 'delete'
    })
  },

  // 上传图书封面
  uploadCover(data) {
    return request({
      url: '/books/upload/cover',
      method: 'post',
      data,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 导入图书
  importBooks(data) {
    return request({
      url: '/books/import',
      method: 'post',
      data,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 导出图书
  exportBooks(params) {
    return request({
      url: '/books/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 获取图书统计信息
  getBookStatistics(params) {
    return request({
      url: '/books/statistics',
      method: 'get',
      params
    })
  },

  // 获取热门图书
  getPopularBooks(params) {
    return request({
      url: '/books/popular',
      method: 'get',
      params
    })
  },

  // 获取新书推荐
  getNewBooks(params) {
    return request({
      url: '/books/new',
      method: 'get',
      params
    })
  },

  // 获取图书借阅历史
  getBookBorrowHistory(id, params) {
    return request({
      url: `/books/${id}/borrow-history`,
      method: 'get',
      params
    })
  },

  // 检查ISBN是否存在
  checkISBN(isbn) {
    return request({
      url: '/books/check-isbn',
      method: 'get',
      params: { isbn }
    })
  },

  // 根据ISBN获取图书信息
  getBookByISBN(isbn) {
    return request({
      url: '/books/isbn',
      method: 'get',
      params: { isbn }
    })
  },

  // 更新图书库存
  updateBookStock(id, data) {
    return request({
      url: `/books/${id}/stock`,
      method: 'put',
      data
    })
  },

  // 生成索书号
  generateCallNumber(categoryId) {
    return request({
      url: '/books/generate-call-number',
      method: 'get',
      params: { categoryId }
    })
  }
}

export default bookApi
