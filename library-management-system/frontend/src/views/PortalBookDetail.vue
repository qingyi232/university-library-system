<template>
  <div class="portal-book-detail">
    <!-- 顶部导航 -->
    <header class="portal-header">
      <div class="header-container">
        <div class="logo-section" @click="router.push('/portal')">
          <el-icon :size="32"><Reading /></el-icon>
          <span class="logo-text">高校图书馆</span>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <div class="main-content" v-loading="loading">
      <div class="content-container" v-if="book">
        <!-- 返回按钮 -->
        <el-button class="back-btn" @click="router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>

        <!-- 图书详情 -->
        <div class="book-detail-card">
          <div class="book-cover-section">
            <img :src="book.coverUrl || '/images/default-book.svg'" class="book-cover" />
          </div>

          <div class="book-info-section">
            <h1 class="book-title">{{ book.title }}</h1>
            <p class="book-subtitle" v-if="book.subtitle">{{ book.subtitle }}</p>

            <div class="book-meta">
              <div class="meta-item">
                <span class="meta-label">作者：</span>
                <span class="meta-value">{{ book.author }}</span>
              </div>
              <div class="meta-item" v-if="book.translator">
                <span class="meta-label">译者：</span>
                <span class="meta-value">{{ book.translator }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">出版社：</span>
                <span class="meta-value">{{ book.publisher }}</span>
              </div>
              <div class="meta-item" v-if="book.publishDate">
                <span class="meta-label">出版日期：</span>
                <span class="meta-value">{{ book.publishDate }}</span>
              </div>
              <div class="meta-item" v-if="book.isbn">
                <span class="meta-label">ISBN：</span>
                <span class="meta-value">{{ book.isbn }}</span>
              </div>
              <div class="meta-item" v-if="book.pages">
                <span class="meta-label">页数：</span>
                <span class="meta-value">{{ book.pages }} 页</span>
              </div>
              <div class="meta-item" v-if="book.price">
                <span class="meta-label">定价：</span>
                <span class="meta-value">¥{{ book.price }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">索书号：</span>
                <span class="meta-value">{{ book.callNumber }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">馆藏位置：</span>
                <span class="meta-value">{{ book.location }}</span>
              </div>
            </div>

            <div class="book-status">
              <div class="status-item">
                <span class="status-label">馆藏状态：</span>
                <el-tag v-if="book.availableQuantity > 0" type="success" size="large">
                  可借
                </el-tag>
                <el-tag v-else type="info" size="large">已借完</el-tag>
              </div>
              <div class="status-item">
                <span class="status-label">可借数量：</span>
                <span class="status-value">{{ book.availableQuantity }} / {{ book.totalQuantity }}</span>
              </div>
            </div>

            <div class="book-actions">
              <el-button 
                type="primary" 
                size="large" 
                @click="handleBorrow" 
                :disabled="book.availableQuantity === 0 || isBorrowed"
              >
                <el-icon><Reading /></el-icon>
                {{ borrowStatus === 'pending' ? '审批中' : (borrowStatus === 'borrowed' ? '已借阅' : '立即借阅') }}
              </el-button>
              <el-button size="large" @click="handleReserve" :disabled="book.availableQuantity > 0">
                <el-icon><Clock /></el-icon>
                预约图书
              </el-button>
            </div>
          </div>
        </div>

        <!-- 图书简介 -->
        <div class="book-summary" v-if="book.summary">
          <h2>内容简介</h2>
          <p>{{ book.summary }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Reading, ArrowLeft, Clock } from '@element-plus/icons-vue'
import request from '@/api/request'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const bookId = ref(route.query.id)
const loading = ref(false)
const book = ref(null)
const isBorrowed = ref(false)  // 是否已借阅或申请中
const borrowStatus = ref('')  // 借阅状态：'borrowed' 或 'pending'

// 加载图书详情
const loadBookDetail = async () => {
  if (!bookId.value) {
    ElMessage.error('图书ID不存在')
    router.back()
    return
  }

  loading.value = true
  try {
    const res = await request({
      url: `/books/${bookId.value}`,
      method: 'get'
    })

    if (res.code === 200) {
      book.value = res.data
      // 检查是否已借阅
      await checkIfBorrowed()
    }
  } catch (error) {
    console.error('加载图书详情失败:', error)
    ElMessage.error('加载图书详情失败')
  } finally {
    loading.value = false
  }
}

// 检查是否已借阅或申请借阅此书
const checkIfBorrowed = async () => {
  if (!userStore.isLoggedIn) {
    isBorrowed.value = false
    borrowStatus.value = ''
    return
  }

  try {
    // 检查当前借阅
    const borrowedRes = await request({
      url: '/borrow/my-borrowed',
      method: 'get'
    })

    if (borrowedRes.code === 200) {
      const borrowedRecords = borrowedRes.data || []
      if (borrowedRecords.some(record => record.bookId === parseInt(bookId.value))) {
        isBorrowed.value = true
        borrowStatus.value = 'borrowed'
        return
      }
    }

    // 检查待审批申请
    const pendingRes = await request({
      url: '/borrow/my-pending',
      method: 'get'
    })

    if (pendingRes.code === 200) {
      const pendingRecords = pendingRes.data || []
      if (pendingRecords.some(record => record.bookId === parseInt(bookId.value))) {
        isBorrowed.value = true
        borrowStatus.value = 'pending'
        return
      }
    }

    isBorrowed.value = false
    borrowStatus.value = ''
  } catch (error) {
    console.error('检查借阅状态失败:', error)
  }
}

// 借阅图书
const handleBorrow = async () => {
  // 检查是否登录
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  // 防止重复点击
  if (loading.value) {
    return
  }

  loading.value = true
  try {
    console.log('=== 开始借阅 ===')
    console.log('用户ID:', userStore.userInfo.id)
    console.log('图书ID:', bookId.value)
    
    const res = await request({
      url: '/borrow/borrow',
      method: 'post',
      data: {
        userId: userStore.userInfo.id,
        bookIds: [parseInt(bookId.value)]
      }
    })

    console.log('借阅响应:', res)

    if (res.code === 200) {
      ElMessage.success(`《${book.value.title}》借阅申请已提交，请等待管理员审批`)
      // 重新加载图书详情以更新可借数量
      await loadBookDetail()
    } else {
      ElMessage.error(res.message || '借阅失败')
    }
  } catch (error) {
    console.error('借阅失败:', error)
    ElMessage.error('借阅失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 预约图书
const handleReserve = async () => {
  // 检查是否登录
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const res = await request({
      url: '/reservations',
      method: 'post',
      data: {
        userId: userStore.userInfo.id,
        bookId: parseInt(bookId.value)
      }
    })

    if (res.code === 200) {
      ElMessage.success(`《${book.value.title}》预约成功！`)
    } else {
      ElMessage.error(res.message || '预约失败')
    }
  } catch (error) {
    console.error('预约失败:', error)
    ElMessage.error('预约失败，请稍后重试')
  }
}

onMounted(() => {
  loadBookDetail()
})
</script>

<style lang="scss" scoped>
.portal-book-detail {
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
}

.main-content {
  padding: 40px 24px;
  
  .content-container {
    max-width: 1200px;
    margin: 0 auto;
  }
}

.back-btn {
  margin-bottom: 24px;
}

.book-detail-card {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  display: flex;
  gap: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 24px;
}

.book-cover-section {
  flex-shrink: 0;
  
  .book-cover {
    width: 300px;
    height: 400px;
    object-fit: cover;
    border-radius: 8px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.book-info-section {
  flex: 1;
}

.book-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 8px;
}

.book-subtitle {
  font-size: 18px;
  color: #606266;
  margin-bottom: 24px;
}

.book-meta {
  margin-bottom: 32px;
  
  .meta-item {
    display: flex;
    margin-bottom: 12px;
    font-size: 16px;
    
    .meta-label {
      color: #909399;
      min-width: 100px;
    }
    
    .meta-value {
      color: #303133;
      font-weight: 500;
    }
  }
}

.book-status {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 32px;
  
  .status-item {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .status-label {
      font-size: 16px;
      color: #606266;
      margin-right: 12px;
    }
    
    .status-value {
      font-size: 18px;
      font-weight: 600;
      color: #D4AF37;
    }
  }
}

.book-actions {
  display: flex;
  gap: 16px;
}

.book-summary {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  
  h2 {
    font-size: 24px;
    font-weight: 700;
    color: #1a1a2e;
    margin-bottom: 16px;
  }
  
  p {
    font-size: 16px;
    line-height: 1.8;
    color: #606266;
  }
}

@media (max-width: 768px) {
  .book-detail-card {
    flex-direction: column;
    padding: 24px;
  }
  
  .book-cover-section .book-cover {
    width: 100%;
    height: auto;
  }
}
</style>
