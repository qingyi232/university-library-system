<template>
  <div class="portal-book-list">
    <!-- 顶部导航 -->
    <header class="portal-header">
      <div class="header-container">
        <div class="logo-section" @click="router.push('/portal')">
          <el-icon :size="32"><Reading /></el-icon>
          <span class="logo-text">高校图书馆</span>
        </div>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索图书、作者、ISBN..."
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <div class="main-content">
      <div class="content-container">
        <!-- 侧边栏分类 -->
        <aside class="sidebar">
          <h3>图书分类</h3>
          <el-menu :default-active="activeCategory" @select="handleCategorySelect">
            <el-menu-item index="all">全部图书</el-menu-item>
            <el-tooltip 
              v-for="category in categories" 
              :key="category.id"
              :content="`${category.name} (${category.count})`"
              placement="right"
              :disabled="category.name.length <= 10"
            >
              <el-menu-item :index="String(category.id)">
                {{ category.name }} ({{ category.count }})
              </el-menu-item>
            </el-tooltip>
          </el-menu>
        </aside>

        <!-- 图书列表 -->
        <main class="book-list">
          <div class="list-header">
            <h2>{{ categoryName }}</h2>
            <el-radio-group v-model="sortType" @change="loadBooks">
              <el-radio-button label="hot">热门</el-radio-button>
              <el-radio-button label="new">最新</el-radio-button>
            </el-radio-group>
          </div>

          <el-row :gutter="20" v-loading="loading">
            <el-col :span="6" v-for="book in books" :key="book.id">
              <el-card class="book-card" shadow="hover">
                <img :src="book.coverUrl || '/images/default-book.svg'" class="book-cover" @error="(e) => e.target.src = '/images/default-book.svg'" />
                <div class="book-info">
                  <h3 class="book-title">{{ book.title }}</h3>
                  <p class="book-author">{{ book.author }}</p>
                  <p class="book-publisher">{{ book.publisher }}</p>
                  <div class="book-status">
                    <el-tag v-if="book.availableQuantity > 0" type="success" size="small">
                      可借 {{ book.availableQuantity }} 本
                    </el-tag>
                    <el-tag v-else type="info" size="small">已借完</el-tag>
                  </div>
                  <div class="book-actions">
                    <el-button type="primary" size="small" @click="borrowBook(book)" :disabled="book.availableQuantity === 0">
                      借阅
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <div class="pagination" v-if="total > 0">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="total"
              layout="total, prev, pager, next"
              @current-change="loadBooks"
            />
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading, Search } from '@element-plus/icons-vue'
import { getCategoriesWithCount, getPopularBooks, getNewBooks, getBooksByCategory, searchBooks } from '@/api/portal'
import { useUserStore } from '@/stores/user'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const activeCategory = ref('all')
const categoryName = ref('全部图书')
const sortType = ref('hot')
const loading = ref(false)

const categories = ref([])
const books = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 加载分类
const loadCategories = async () => {
  try {
    const res = await getCategoriesWithCount()
    if (res.code === 200) {
      categories.value = res.data
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 加载图书
const loadBooks = async () => {
  loading.value = true
  try {
    let res
    
    // 如果有搜索关键词，优先搜索
    if (searchKeyword.value.trim()) {
      res = await searchBooks(searchKeyword.value.trim(), 1, pageSize.value)
    } else if (activeCategory.value !== 'all') {
      res = await getBooksByCategory(activeCategory.value, sortType.value, pageSize.value)
    } else {
      if (sortType.value === 'hot') {
        res = await getPopularBooks(pageSize.value)
      } else {
        res = await getNewBooks(pageSize.value)
      }
    }
    
    if (res.code === 200) {
      books.value = res.data
      total.value = res.data.length
    }
  } catch (error) {
    console.error('加载图书失败:', error)
    ElMessage.error('加载图书失败')
  } finally {
    loading.value = false
  }
}

// 分类选择
const handleCategorySelect = (index) => {
  activeCategory.value = index
  if (index === 'all') {
    categoryName.value = '全部图书'
  } else {
    const category = categories.value.find(c => String(c.id) === index)
    categoryName.value = category?.name || '图书列表'
  }
  loadBooks()
}

// 搜索
const handleSearch = () => {
  loadBooks()
}

// 借阅图书 - 真实调用后端API
const borrowBook = async (book) => {
  // 检查是否登录
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (book.availableQuantity <= 0) {
    ElMessage.warning('该图书暂无可借库存')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要借阅《${book.title}》吗？`,
      '确认借阅',
      {
        confirmButtonText: '确定借阅',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    // 调用后端借阅API
    const res = await request({
      url: '/borrow/borrow',
      method: 'post',
      data: {
        userId: userStore.userId,
        bookIds: [book.id]
      }
    })
    
    if (res.code === 200) {
      ElMessage.success(`《${book.title}》借阅成功！`)
      // 更新图书可借数量
      book.availableQuantity = Math.max(0, book.availableQuantity - 1)
    } else {
      ElMessage.error(res.message || '借阅失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('借阅失败:', error)
      ElMessage.error(error.message || '借阅失败，请稍后重试')
    }
  }
}

// 监听路由变化
watch(() => route.query.category, (newCategory) => {
  if (newCategory) {
    activeCategory.value = String(newCategory)
    handleCategorySelect(String(newCategory))
  }
}, { immediate: true })

onMounted(() => {
  loadCategories()
  loadBooks()
})
</script>

<style lang="scss" scoped>
.portal-book-list {
  min-height: 100vh;
  background: #f5f7fa;
}

.portal-header {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  
  .header-container {
    max-width: 1400px;
    margin: 0 auto;
    padding: 20px 24px;
    display: flex;
    align-items: center;
    gap: 40px;
  }
  
  .logo-section {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    
    .el-icon {
      color: #D4AF37;
    }
    
    .logo-text {
      font-size: 20px;
      font-weight: 700;
      background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .search-box {
    flex: 1;
    max-width: 600px;
  }
}

.main-content {
  padding: 24px;
  
  .content-container {
    max-width: 1400px;
    margin: 0 auto;
    display: flex;
    gap: 24px;
  }
}

.sidebar {
  width: 240px;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  height: fit-content;
  
  h3 {
    margin-bottom: 16px;
    font-size: 18px;
    color: #1a1a2e;
  }
  
  :deep(.el-menu-item) {
    height: 40px;
    line-height: 40px;
    padding: 0 20px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.book-list {
  flex: 1;
  
  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h2 {
      font-size: 24px;
      color: #1a1a2e;
    }
  }
  
  .book-card {
    margin-bottom: 20px;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }
  }
  
  .book-cover {
    width: 100%;
    height: 240px;
    object-fit: cover;
    border-radius: 4px;
  }
  
  .book-info {
    padding: 12px 0;
  }
  
  .book-title {
    font-size: 16px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .book-author, .book-publisher {
    font-size: 14px;
    color: #909399;
    margin-bottom: 4px;
  }
  
  .book-status {
    margin: 12px 0;
  }
  
  .book-actions {
    display: flex;
    gap: 8px;
    
    .el-button {
      flex: 1;
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 32px;
  }
}
</style>
