<template>
  <div class="book-search-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <h2><el-icon><Search /></el-icon>图书检索</h2>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdvancedSearch">
              <el-icon><Filter /></el-icon>
              高级检索
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-section">
        <div class="quick-search">
          <el-input
            v-model="searchKeyword"
            placeholder="请输入图书名称、作者、ISBN或关键词"
            size="large"
            @keyup.enter="handleQuickSearch"
            clearable
          >
            <template #prepend>
              <el-select v-model="searchType" style="width: 100px">
                <el-option label="全部" value="all" />
                <el-option label="书名" value="title" />
                <el-option label="作者" value="author" />
                <el-option label="ISBN" value="isbn" />
                <el-option label="关键词" value="keyword" />
              </el-select>
            </template>
            <template #append>
              <el-button type="primary" @click="handleQuickSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
        
        <!-- 高级搜索 -->
        <div v-if="showAdvancedSearch" class="advanced-search">
          <el-form :model="advancedForm" :inline="true">
            <el-form-item label="分类">
              <el-select v-model="advancedForm.categoryId" placeholder="请选择分类" clearable>
                <el-option 
                  v-for="category in categories" 
                  :key="category.id" 
                  :label="category.name" 
                  :value="category.id" 
                />
              </el-select>
            </el-form-item>
            <el-form-item label="出版社">
              <el-input v-model="advancedForm.publisher" placeholder="请输入出版社" clearable />
            </el-form-item>
            <el-form-item label="出版年份">
              <el-date-picker
                v-model="advancedForm.publishYear"
                type="year"
                placeholder="选择年份"
                clearable
              />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="advancedForm.status" placeholder="请选择状态" clearable>
                <el-option label="可借阅" value="available" />
                <el-option label="已借出" value="borrowed" />
                <el-option label="维护中" value="maintenance" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleAdvancedSearchSubmit">搜索</el-button>
              <el-button @click="handleResetAdvanced">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
      
      <!-- 搜索结果 -->
      <div class="search-results">
        <!-- 结果统计 -->
        <div v-if="searchPerformed" class="result-stats">
          <span>找到 <strong>{{ total }}</strong> 本图书</span>
          <div class="sort-options">
            <span>排序：</span>
            <el-radio-group v-model="sortBy" size="small" @change="handleSort">
              <el-radio-button label="relevance">相关度</el-radio-button>
              <el-radio-button label="title">书名</el-radio-button>
              <el-radio-button label="author">作者</el-radio-button>
              <el-radio-button label="publish_date">出版时间</el-radio-button>
            </el-radio-group>
          </div>
        </div>
        
        <!-- 图书列表 -->
        <div v-if="bookList.length > 0" class="book-list">
          <div v-for="book in bookList" :key="book.id" class="book-item">
            <div class="book-cover">
              <img 
                :src="book.cover_url || book.coverUrl || '/placeholder-book.svg'" 
                :alt="book.title"
                @error="handleImageError"
              />
            </div>
            <div class="book-content">
              <div class="book-header">
                <h3 class="book-title">{{ book.title }}</h3>
                <div class="book-status">
                  <el-tag 
                    :type="getStatusTagType(book.status)" 
                    :color="getStatusColor(book.status)"
                  >
                    {{ getStatusText(book.status) }}
                  </el-tag>
                </div>
              </div>
              <div class="book-info">
                <p><strong>作者：</strong>{{ book.author }}</p>
                <p><strong>出版社：</strong>{{ book.publisher }}</p>
                <p><strong>出版时间：</strong>{{ formatDate(book.publishDate) }}</p>
                <p><strong>ISBN：</strong>{{ book.isbn }}</p>
                <p><strong>分类：</strong>{{ book.categoryName }}</p>
                <p><strong>索书号：</strong>{{ book.callNumber }}</p>
                <p><strong>馆藏：</strong>{{ book.totalQuantity }} 本，可借：{{ book.availableQuantity }} 本</p>
              </div>
              <div class="book-summary" v-if="book.summary">
                <p class="summary-text">{{ book.summary }}</p>
              </div>
              <div class="book-actions">
                <el-button type="primary" size="small" @click="handleViewDetail(book)">
                  查看详情
                </el-button>
                <el-button 
                  v-if="book.availableQuantity > 0" 
                  type="success" 
                  size="small" 
                  @click="handleBorrow(book)"
                >
                  立即借阅
                </el-button>
                <el-button 
                  v-else 
                  type="warning" 
                  size="small" 
                  @click="handleReserve(book)"
                >
                  预约图书
                </el-button>
                <el-button type="info" size="small" @click="handleAddToFavorites(book)">
                  <el-icon><Star /></el-icon>
                  收藏
                </el-button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 无结果 -->
        <div v-else-if="searchPerformed" class="no-results">
          <el-empty description="未找到相关图书">
            <template #image>
              <el-icon size="100"><Document /></el-icon>
            </template>
            <el-button type="primary" @click="handleResetSearch">重新搜索</el-button>
          </el-empty>
        </div>
        
        <!-- 默认状态 -->
        <div v-else class="default-content">
          <div class="hot-books">
            <h3>热门图书</h3>
            <el-row :gutter="20">
              <el-col v-for="book in hotBooks" :key="book.id" :span="6">
                <el-card class="hot-book-card" @click="handleViewDetail(book)">
                  <img 
                    :src="book.cover_url || book.coverUrl || '/placeholder-book.svg'" 
                    :alt="book.title"
                    @error="handleImageError"
                  />
                  <div class="book-title">{{ book.title }}</div>
                  <div class="book-author">{{ book.author }}</div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <div class="search-tips">
            <h3>搜索技巧</h3>
            <ul>
              <li>使用关键词进行模糊搜索，如"Java 编程"</li>
              <li>精确搜索请使用引号，如"Java核心技术"</li>
              <li>可以使用ISBN进行精确查找</li>
              <li>使用高级搜索可以按分类、出版社等条件筛选</li>
            </ul>
          </div>
        </div>
        
        <!-- 分页 -->
        <el-pagination
          v-if="total > 0"
          :current-page="pagination.page"
          :page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          class="pagination"
        />
      </div>
    </el-card>
    
    <!-- 图书详情对话框 - 暂时注释，待实现 -->
    <!-- <book-detail-dialog
      v-model="detailDialogVisible"
      :book-data="currentBook"
      @borrow="handleBorrow"
      @reserve="handleReserve"
    /> -->
    
    <!-- 借阅对话框 - 暂时注释，待实现 -->
    <!-- <borrow-dialog
      v-model="borrowDialogVisible"
      :book-data="currentBook"
      @success="handleBorrowSuccess"
    /> -->
    
    <!-- 预约对话框 - 暂时注释，待实现 -->
    <!-- <reserve-dialog
      v-model="reserveDialogVisible"
      :book-data="currentBook"
      @success="handleReserveSuccess"
    /> -->
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Filter, Star, Document } from '@element-plus/icons-vue'
import bookApi from '@/api/books'
import borrowApi from '@/api/borrow'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const searchKeyword = ref('')
const searchType = ref('all')
const showAdvancedSearch = ref(false)
const searchPerformed = ref(false)
const bookList = ref([])
const hotBooks = ref([])
const categories = ref([])
const total = ref(0)
const sortBy = ref('relevance')

// 对话框状态
const detailDialogVisible = ref(false)
const borrowDialogVisible = ref(false)
const reserveDialogVisible = ref(false)
const currentBook = ref(null)

// 高级搜索表单
const advancedForm = reactive({
  categoryId: '',
  publisher: '',
  publishYear: null,
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 20
})

// 快速搜索
const handleQuickSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  performSearch({
    keyword: searchKeyword.value,
    type: searchType.value
  })
}

// 高级搜索
const handleAdvancedSearch = () => {
  showAdvancedSearch.value = !showAdvancedSearch.value
}

const handleAdvancedSearchSubmit = () => {
  const searchParams = {
    keyword: searchKeyword.value,
    type: searchType.value,
    ...advancedForm
  }
  
  performSearch(searchParams)
}

// 执行搜索
const performSearch = async (params = {}) => {
  try {
    loading.value = true
    searchPerformed.value = true
    
    const searchParams = {
      page: pagination.page,
      size: pagination.size,
      sortBy: sortBy.value,
      ...params
    }
    
    const response = await bookApi.getBooks(searchParams)
    
    if (response.code === 200) {
      bookList.value = response.data.records || response.data.list || []
      total.value = response.data.total || 0
    } else {
      ElMessage.error(response.message || '搜索失败')
      bookList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败')
    bookList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 排序
const handleSort = () => {
  pagination.page = 1
  if (searchPerformed.value) {
    performSearch({
      keyword: searchKeyword.value,
      type: searchType.value,
      ...advancedForm
    })
  }
}

// 重置高级搜索
const handleResetAdvanced = () => {
  Object.assign(advancedForm, {
    categoryId: '',
    publisher: '',
    publishYear: null,
    status: ''
  })
}

// 重置搜索
const handleResetSearch = () => {
  searchKeyword.value = ''
  searchType.value = 'all'
  showAdvancedSearch.value = false
  handleResetAdvanced()
  searchPerformed.value = false
  bookList.value = []
  total.value = 0
  pagination.page = 1
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  if (searchPerformed.value) {
    performSearch({
      keyword: searchKeyword.value,
      type: searchType.value,
      ...advancedForm
    })
  }
}

const handlePageChange = (page) => {
  pagination.page = page
  if (searchPerformed.value) {
    performSearch({
      keyword: searchKeyword.value,
      type: searchType.value,
      ...advancedForm
    })
  }
}

const router = useRouter()

// 查看详情
const handleViewDetail = (book) => {
  router.push({ path: '/portal/book-detail', query: { id: book.id } })
}

// 借阅
const handleBorrow = async (book) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要借阅《${book.title}》吗？`, '确认借阅', {
      confirmButtonText: '确定借阅',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await borrowApi.borrowBook({
      userId: userStore.userId,
      bookIds: [book.id]
    })
    if (res.code === 200) {
      ElMessage.success('借阅申请已提交')
      performSearch({ keyword: searchKeyword.value, type: searchType.value, ...advancedForm })
    } else {
      ElMessage.error(res.message || '借阅失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('借阅失败:', error)
      ElMessage.error(error?.message || '借阅失败，请稍后重试')
    }
  }
}

// 预约
const handleReserve = async (book) => {
  try {
    await ElMessageBox.confirm(`该图书暂无库存，确定要预约《${book.title}》吗？`, '确认预约')
    const res = await borrowApi.reserveBook({ bookId: book.id })
    if (res.code === 200) {
      ElMessage.success('预约成功')
    } else {
      ElMessage.error(res.message || '预约失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('预约失败')
    }
  }
}

// 收藏
const handleAddToFavorites = (book) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  const storageKey = `favorites_${userStore.userId}`
  let favorites = []
  try {
    favorites = JSON.parse(localStorage.getItem(storageKey) || '[]')
  } catch { favorites = [] }

  const exists = favorites.some(f => f.id === book.id)
  if (exists) {
    favorites = favorites.filter(f => f.id !== book.id)
    localStorage.setItem(storageKey, JSON.stringify(favorites))
    ElMessage.success(`已取消收藏《${book.title}》`)
  } else {
    favorites.push({
      id: book.id,
      title: book.title,
      author: book.author,
      isbn: book.isbn,
      coverUrl: book.cover_url || book.coverUrl,
      addedAt: new Date().toISOString()
    })
    localStorage.setItem(storageKey, JSON.stringify(favorites))
    ElMessage.success(`已收藏《${book.title}》`)
  }
}

// 借阅成功回调
const handleBorrowSuccess = () => {
  ElMessage.success('借阅成功')
  // 刷新搜索结果
  if (searchPerformed.value) {
    performSearch({
      keyword: searchKeyword.value,
      type: searchType.value,
      ...advancedForm
    })
  }
}

// 预约成功回调
const handleReserveSuccess = () => {
  ElMessage.success('预约成功')
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const response = await bookApi.getBookCategories()
    if (response.code === 200) {
      categories.value = response.data || []
    } else {
      categories.value = []
    }
  } catch (error) {
    console.error('获取分类失败:', error)
    categories.value = []
  }
}

// 获取热门图书
const fetchHotBooks = async () => {
  try {
    const response = await bookApi.getBooks({ 
      page: 1, 
      size: 8,
      sortBy: 'popular' 
    })
    
    if (response.code === 200) {
      const items = response.data.records || response.data.list || response.data || []
      hotBooks.value = Array.isArray(items) ? items.slice(0, 8) : []
    } else {
      hotBooks.value = []
    }
  } catch (error) {
    console.error('获取热门图书失败:', error)
    hotBooks.value = []
  }
}

// 工具方法
const getStatusTagType = (status) => {
  const statusTypes = {
    'available': 'success',
    'borrowed': 'warning',
    'maintenance': 'info'
  }
  return statusTypes[status] || 'info'
}

const getStatusColor = (status) => {
  const statusColors = {
    'available': '#67C23A',
    'borrowed': '#E6A23C',
    'maintenance': '#909399'
  }
  return statusColors[status] || '#909399'
}

const getStatusText = (status) => {
  const statusTexts = {
    'available': '可借阅',
    'borrowed': '已借出',
    'maintenance': '维护中'
  }
  return statusTexts[status] || status
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM')
}

// 图片加载失败处理
const handleImageError = (e) => {
  e.target.src = '/placeholder-book.svg'
}

// 初始化
onMounted(() => {
  fetchCategories()
  fetchHotBooks()
})
</script>

<style scoped>
.book-search-container {
  padding: 20px;
}

.page-card {
  border-radius: 10px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
}

.header-content h2 {
  margin: 0;
  color: #409EFF;
  display: flex;
  align-items: center;
  gap: 8px;
}

.content {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
