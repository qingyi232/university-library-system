<template>
  <div class="book-list-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon><Reading /></el-icon>
          图书管理
        </h1>
        <p class="page-subtitle">管理图书信息、库存状态和借阅设置</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAddBook" v-if="userStore.hasPermission('book:write')">
          <el-icon><Plus /></el-icon>
          添加图书
        </el-button>
        <el-button @click="handleImport" v-if="userStore.hasPermission('book:write')">
          <el-icon><Upload /></el-icon>
          批量导入
        </el-button>
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>
      </div>
    </div>

    <!-- 搜索筛选区域 -->
    <div class="search-section">
      <el-form :model="searchForm" class="search-form" @submit.prevent="handleSearch">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="关键词">
              <el-input
                v-model="searchForm.keyword"
                placeholder="书名、作者、ISBN"
                clearable
                @keyup.enter="handleSearch"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="图书分类">
              <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable>
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="图书状态">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
                <el-option label="正常" :value="1" />
                <el-option label="停用" :value="0" />
                <el-option label="维护中" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item label="可借状态">
              <el-select v-model="searchForm.availableOnly" placeholder="全部" clearable>
                <el-option label="可借" :value="true" />
                <el-option label="不可借" :value="false" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item>
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
              <el-button @click="handleReset">
                <el-icon><Refresh /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 数据表格区域 -->
    <div class="table-section">
      <div class="table-header">
        <div class="table-info">
          <span class="total-count">共 {{ total }} 条记录</span>
          <el-tag v-if="selectedBooks.length > 0" type="info">
            已选择 {{ selectedBooks.length }} 项
          </el-tag>
        </div>
        <div class="table-actions">
          <el-button
            v-if="selectedBooks.length > 0 && userStore.hasPermission('book:write')"
            type="warning"
            size="small"
            @click="handleBatchStatus"
          >
            <el-icon><Edit /></el-icon>
            批量状态
          </el-button>
          <el-button
            v-if="selectedBooks.length > 0 && userStore.hasPermission('book:delete')"
            type="danger"
            size="small"
            @click="handleBatchDelete"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
          <el-dropdown @command="handleTableAction">
            <el-button size="small">
              <el-icon><MoreFilled /></el-icon>
              更多操作
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="refresh">刷新数据</el-dropdown-item>
                <el-dropdown-item command="columns">列设置</el-dropdown-item>
                <el-dropdown-item command="fullscreen">全屏模式</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="bookList"
        :height="tableHeight"
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange"
        class="book-table"
      >
        <el-table-column type="selection" width="55" fixed="left" />
        <el-table-column prop="id" label="ID" width="80" sortable="custom" />
        
        <el-table-column label="图书信息" width="300" fixed="left">
          <template #default="{ row }">
            <div class="book-info">
              <div class="book-cover">
                <el-image
                  :src="row.coverUrl || '/default-book-cover.png'"
                  :alt="row.title"
                  fit="cover"
                  class="cover-image"
                >
                  <template #error>
                    <div class="cover-placeholder">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
              </div>
              <div class="book-details">
                <div class="book-title" :title="row.title">{{ row.title }}</div>
                <div class="book-author">{{ row.author }}</div>
                <div class="book-isbn">ISBN: {{ row.isbn || '暂无' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="publisher" label="出版社" width="150" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="location" label="馆藏位置" width="120" show-overflow-tooltip />
        
        <el-table-column label="库存信息" width="120" align="center">
          <template #default="{ row }">
            <div class="stock-info">
              <div class="stock-item">
                <span class="stock-label">总数：</span>
                <span class="stock-value">{{ row.totalQuantity }}</span>
              </div>
              <div class="stock-item">
                <span class="stock-label">可借：</span>
                <span class="stock-value available">{{ row.availableQuantity }}</span>
              </div>
              <div class="stock-item">
                <span class="stock-label">借出：</span>
                <span class="stock-value borrowed">{{ row.borrowedQuantity }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="price" label="价格" width="80" align="center">
          <template #default="{ row }">
            <span v-if="row.price">¥{{ row.price }}</span>
            <span v-else class="text-placeholder">--</span>
          </template>
        </el-table-column>
        
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="getStatusType(row.status)"
              size="small"
              effect="plain"
            >
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="updatedTime" label="更新时间" width="160" sortable="custom">
          <template #default="{ row }">
            {{ formatDateTime(row.updatedTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleViewDetail(row)">
                <el-icon><View /></el-icon>
                详情
              </el-button>
              <el-button 
                v-if="userStore.hasPermission('book:write')"
                type="primary" 
                link 
                size="small" 
                @click="handleEdit(row)"
              >
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-dropdown @command="(command) => handleRowAction(command, row)">
                <el-button type="primary" link size="small">
                  <el-icon><MoreFilled /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="copy">复制图书</el-dropdown-item>
                    <el-dropdown-item command="history">借阅历史</el-dropdown-item>
                    <el-dropdown-item command="qrcode">二维码</el-dropdown-item>
                    <el-dropdown-item 
                      v-if="userStore.hasPermission('book:delete')"
                      command="delete" 
                      divided
                    >
                      删除图书
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="pagination.current"
          :page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 图书详情对话框 -->
    <BookDetailDialog
      v-model="detailDialogVisible"
      :book="selectedBook"
      @refresh="fetchBookList"
    />

    <!-- 批量导入对话框 -->
    <ImportDialog
      v-model="importDialogVisible"
      @success="handleImportSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import bookApi from '@/api/books'
import BookDetailDialog from './components/BookDetailDialog.vue'
import ImportDialog from './components/ImportDialog.vue'
import {
  Reading,
  Plus,
  Upload,
  Download,
  Search,
  Refresh,
  Edit,
  Delete,
  MoreFilled,
  Picture,
  View
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const bookList = ref([])
const categories = ref([])
const selectedBooks = ref([])
const selectedBook = ref(null)
const total = ref(0)
const tableHeight = ref(400)
const detailDialogVisible = ref(false)
const importDialogVisible = ref(false)

// 搜索表单
const searchForm = reactive({
  keyword: '',
  categoryId: null,
  status: null,
  availableOnly: null,
  sortField: 'updated_time',
  sortOrder: 'desc'
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 20
})

// 计算属性
const tableHeaderHeight = computed(() => {
  return window.innerHeight - 320
})

// 方法
const fetchBookList = async () => {
  loading.value = true
  try {
    console.log('BookList: 开始获取图书列表...')
    // 调用真实的图书列表API
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    
    const response = await bookApi.getBooks(params)
    console.log('BookList: API返回:', response)
    
    if (response.code === 200 && response.data) {
      bookList.value = response.data.records || response.data.list || []
      total.value = response.data.total || 0
      console.log(`BookList: 获取到 ${bookList.value.length} 本图书，总数 ${total.value}`)
    } else {
      ElMessage.error(response.message || '获取图书列表失败')
      bookList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('BookList: 获取图书列表失败:', error)
    ElMessage.error('获取图书列表失败: ' + error.message)
    bookList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    console.log('BookList: 获取分类列表...')
    const response = await bookApi.getCategories()
    if (response.code === 200 && response.data) {
      categories.value = response.data
      console.log(`BookList: 获取到 ${categories.value.length} 个分类`)
    }
  } catch (error) {
    console.error('BookList: 获取分类列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchBookList()
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    if (key !== 'sortField' && key !== 'sortOrder') {
      searchForm[key] = key === 'availableOnly' ? null : ''
    }
  })
  pagination.current = 1
  fetchBookList()
}

const handleAddBook = () => {
  router.push('/books/add')
}

const handleEdit = (row) => {
  router.push(`/books/edit/${row.id}`)
}

const handleViewDetail = (row) => {
  selectedBook.value = row
  detailDialogVisible.value = true
}

const handleImport = () => {
  importDialogVisible.value = true
}

const handleExport = () => {
  // 构建导出参数
  const params = new URLSearchParams()
  
  if (searchForm.keyword) {
    params.append('keyword', searchForm.keyword)
  }
  if (searchForm.categoryId) {
    params.append('categoryId', searchForm.categoryId)
  }
  if (searchForm.status !== null && searchForm.status !== '') {
    params.append('status', searchForm.status)
  }
  if (searchForm.sortField) {
    params.append('sortField', searchForm.sortField)
  }
  if (searchForm.sortOrder) {
    params.append('sortOrder', searchForm.sortOrder)
  }
  
  const url = `/api/books/export?${params.toString()}`
  
  // 使用fetch下载文件
  fetch(url, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${userStore.token}`
    }
  })
  .then(response => {
    if (!response.ok) {
      throw new Error('导出失败')
    }
    return response.blob()
  })
  .then(blob => {
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    const timestamp = new Date().toISOString().replace(/[:.]/g, '-').slice(0, -5)
    a.download = `图书数据_${timestamp}.xlsx`
    document.body.appendChild(a)
    a.click()
    window.URL.revokeObjectURL(url)
    document.body.removeChild(a)
    ElMessage.success('导出成功')
  })
  .catch(error => {
    console.error('导出图书数据失败:', error)
    ElMessage.error('导出失败: ' + error.message)
  })
}

const handleSelectionChange = (selection) => {
  selectedBooks.value = selection
}

const handleBatchStatus = async () => {
  if (selectedBooks.value.length === 0) {
    ElMessage.warning('请先选择图书')
    return
  }
  try {
    const { value: status } = await ElMessageBox.prompt('请输入新状态（available/unavailable）', '批量修改状态', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^(available|unavailable)$/,
      inputErrorMessage: '状态只能是 available 或 unavailable'
    })
    const ids = selectedBooks.value.map(book => book.id)
    for (const id of ids) {
      await bookApi.updateBook(id, { status })
    }
    ElMessage.success('批量修改状态成功')
    selectedBooks.value = []
    fetchBookList()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error('批量修改状态失败')
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedBooks.value.length} 本图书吗？`,
      '批量删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const ids = selectedBooks.value.map(book => book.id)
    const response = await bookApi.batchDeleteBooks(ids)
    if (response.code === 200) {
      ElMessage.success('批量删除成功')
      selectedBooks.value = []
      fetchBookList()
    } else {
      ElMessage.error(response.message || '批量删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
    }
  }
}

const handleTableAction = (command) => {
  switch (command) {
    case 'refresh':
      fetchBookList()
      break
    case 'columns':
      ElMessage.success('当前已显示所有列')
      break
    case 'fullscreen':
      if (document.fullscreenElement) {
        document.exitFullscreen()
      } else {
        document.documentElement.requestFullscreen()
      }
      break
  }
}

const handleRowAction = (command, row) => {
  switch (command) {
    case 'copy':
      router.push({ path: '/books/add', query: { copyFrom: row.id } })
      break
    case 'history':
      router.push({ path: '/borrow/records', query: { bookTitle: row.title } })
      break
    case 'qrcode':
      {
        const text = `ISBN: ${row.isbn || ''} | 索书号: ${row.callNumber || ''} | 书名: ${row.title}`
        navigator.clipboard.writeText(text).then(() => {
          ElMessage.success('图书信息已复制到剪贴板')
        }).catch(() => {
          ElMessage.info(`ISBN: ${row.isbn}`)
        })
      }
      break
    case 'delete':
      handleDeleteBook(row)
      break
  }
}

const handleDeleteBook = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除图书《${row.title}》吗？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await bookApi.deleteBook(row.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      fetchBookList()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSortChange = ({ prop, order }) => {
  searchForm.sortField = prop
  searchForm.sortOrder = order === 'ascending' ? 'asc' : 'desc'
  fetchBookList()
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchBookList()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchBookList()
}

const handleImportSuccess = () => {
  ElMessage.success('导入成功')
  fetchBookList()
}

const getStatusType = (status) => {
  const statusMap = {
    0: 'info',
    1: 'success',
    2: 'warning'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '停用',
    1: '正常',
    2: '维护中'
  }
  return statusMap[status] || '未知'
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '--'
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 页面初始化
onMounted(() => {
  fetchBookList()
  fetchCategories()
  
  // 设置表格高度
  nextTick(() => {
    tableHeight.value = tableHeaderHeight.value
  })
  
  // 监听窗口大小变化
  const handleResize = () => {
    tableHeight.value = window.innerHeight - 320
  }
  window.addEventListener('resize', handleResize)
  
  return () => {
    window.removeEventListener('resize', handleResize)
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.book-list-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

// 页面标题
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: $spacing-lg;
  padding: $spacing-lg;
  background: white;
  border-radius: $border-radius-large;
  @include card-style(0, $border-radius-large);
  
  .header-content {
    .page-title {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      margin: 0 0 $spacing-xs 0;
      font-size: $font-size-extra-large;
      font-weight: 600;
      color: $text-color-primary;
      
      .el-icon {
        color: $primary-color;
      }
    }
    
    .page-subtitle {
      margin: 0;
      color: $text-color-secondary;
      font-size: $font-size-base;
    }
  }
  
  .header-actions {
    display: flex;
    gap: $spacing-sm;
    
    :deep(.el-button) {
      @include button-hover;
    }
  }
}

// 搜索区域
.search-section {
  margin-bottom: $spacing-lg;
  padding: $spacing-lg;
  background: white;
  border-radius: $border-radius-large;
  @include card-style(0, $border-radius-large);
  
  .search-form {
    :deep(.el-form-item) {
      margin-bottom: 0;
    }
  }
}

// 表格区域
.table-section {
  flex: 1;
  background: white;
  border-radius: $border-radius-large;
  @include card-style(0, $border-radius-large);
  display: flex;
  flex-direction: column;
  
  .table-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: $spacing-lg $spacing-lg $spacing-md;
    border-bottom: 1px solid $border-color-extra-light;
    
    .table-info {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      
      .total-count {
        color: $text-color-secondary;
        font-size: $font-size-base;
      }
    }
    
    .table-actions {
      display: flex;
      gap: $spacing-sm;
    }
  }
  
  .book-table {
    flex: 1;
    
    // 图书信息列样式
    .book-info {
      display: flex;
      gap: $spacing-sm;
      align-items: flex-start;
      
      .book-cover {
        flex-shrink: 0;
        width: 40px;
        height: 56px;
        border-radius: 4px;
        overflow: hidden;
        
        .cover-image {
          width: 100%;
          height: 100%;
        }
        
        .cover-placeholder {
          width: 100%;
          height: 100%;
          background: $background-color-light;
          @include vertical-center;
          color: $text-color-placeholder;
        }
      }
      
      .book-details {
        flex: 1;
        min-width: 0;
        
        .book-title {
          font-weight: 500;
          color: $text-color-primary;
          margin-bottom: 2px;
          @include ellipsis;
        }
        
        .book-author {
          color: $text-color-secondary;
          font-size: $font-size-small;
          margin-bottom: 2px;
          @include ellipsis;
        }
        
        .book-isbn {
          color: $text-color-placeholder;
          font-size: $font-size-extra-small;
          @include ellipsis;
        }
      }
    }
    
    // 库存信息样式
    .stock-info {
      .stock-item {
        display: flex;
        justify-content: space-between;
        margin-bottom: 2px;
        font-size: $font-size-small;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .stock-label {
          color: $text-color-secondary;
        }
        
        .stock-value {
          font-weight: 500;
          
          &.available {
            color: $success-color;
          }
          
          &.borrowed {
            color: $warning-color;
          }
        }
      }
    }
    
    // 操作按钮样式
    .action-buttons {
      display: flex;
      gap: $spacing-xs;
      flex-wrap: wrap;
    }
  }
  
  // 分页区域
  .pagination-container {
    padding: $spacing-lg;
    border-top: 1px solid $border-color-extra-light;
    display: flex;
    justify-content: flex-end;
  }
}

// 响应式适配
@include respond-to(tablet) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: $spacing-md;
  }
  
  .search-section {
    .search-form {
      :deep(.el-col) {
        margin-bottom: $spacing-md;
      }
    }
  }
  
  .table-header {
    flex-direction: column;
    align-items: stretch;
    gap: $spacing-sm;
  }
}

@include respond-to(mobile) {
  .book-info {
    .book-cover {
      width: 36px;
      height: 48px;
    }
  }
  
  .action-buttons {
    flex-direction: column;
    gap: 2px;
  }
}
</style>
