<template>
  <div class="borrowed-books-page">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <div class="header-left">
            <el-icon class="header-icon"><Reading /></el-icon>
            <h2>当前借阅</h2>
          </div>
          <div class="header-right">
            <el-tag type="info">共 {{ borrowedBooks.length }} 本</el-tag>
          </div>
        </div>
      </template>
      
      <div class="content" v-loading="loading">
        <!-- 空状态 -->
        <div v-if="borrowedBooks.length === 0" class="empty-state">
          <el-empty description="暂无借阅图书">
            <el-button type="primary" @click="goToSearch">
              <el-icon><Search /></el-icon>
              去借阅图书
            </el-button>
          </el-empty>
        </div>
        
        <!-- 图书列表 -->
        <div v-else class="books-list">
          <div v-for="book in borrowedBooks" :key="book.id" class="book-item">
            <div class="book-cover">
              <el-image
                :src="book.book?.coverUrl || '/placeholder-book.svg'"
                :alt="book.book?.title || book.bookTitle"
                fit="cover"
                @error="handleImageError"
              >
                <template #error>
                  <div class="cover-placeholder">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            
            <div class="book-info">
              <h3 class="book-title">{{ book.book?.title || book.bookTitle || '未知书名' }}</h3>
              <p class="book-author">作者：{{ book.book?.author || book.bookAuthor || '-' }}</p>
              <p class="book-publisher">出版社：{{ book.book?.publisher || '-' }}</p>
              
              <div class="borrow-info">
                <div class="info-item">
                  <span class="label">借阅日期：</span>
                  <span class="value">{{ formatDate(book.borrowDate) }}</span>
                </div>
                <div class="info-item">
                  <span class="label">应还日期：</span>
                  <span class="value" :class="{ 'overdue': isOverdue(book) }">
                    {{ formatDate(book.dueDate) }}
                    <el-tag v-if="isOverdue(book)" type="danger" size="small">已逾期</el-tag>
                    <el-tag v-else-if="isDueSoon(book)" type="warning" size="small">即将到期</el-tag>
                  </span>
                </div>
                <div class="info-item" v-if="book.renewTimes > 0">
                  <span class="label">续借次数：</span>
                  <span class="value">{{ book.renewTimes }} 次</span>
                </div>
              </div>
            </div>
            
            <div class="book-actions">
              <el-button 
                type="primary" 
                :disabled="!canRenew(book)"
                @click="handleRenew(book)"
              >
                <el-icon><Refresh /></el-icon>
                续借
              </el-button>
              <el-button 
                type="success"
                @click="handleReturn(book)"
              >
                <el-icon><Check /></el-icon>
                归还
              </el-button>
              <el-button 
                type="info"
                @click="handleViewDetail(book)"
              >
                <el-icon><View /></el-icon>
                详情
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading, Search, Picture, Refresh, Check, View } from '@element-plus/icons-vue'
import borrowApi from '@/api/borrow'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const borrowedBooks = ref([])

// 获取当前借阅的图书
const fetchBorrowedBooks = async () => {
  try {
    loading.value = true
    const response = await borrowApi.getMyBorrows({ status: 'BORROWED' })
    if (response.code === 200) {
      borrowedBooks.value = response.data?.records || response.data || []
    } else {
      ElMessage.error(response.message || '获取借阅图书失败')
    }
  } catch (error) {
    console.error('获取借阅图书失败:', error)
    borrowedBooks.value = []
  } finally {
    loading.value = false
  }
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD')
}

// 判断是否逾期
const isOverdue = (book) => {
  return dayjs().isAfter(dayjs(book.dueDate))
}

// 判断是否即将到期（7天内）
const isDueSoon = (book) => {
  const daysLeft = dayjs(book.dueDate).diff(dayjs(), 'day')
  return daysLeft >= 0 && daysLeft <= 7
}

// 判断是否可以续借
const canRenew = (book) => {
  return book.renewTimes < book.maxRenewTimes && !isOverdue(book)
}

// 续借
const handleRenew = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要续借《${book.book?.title || book.bookTitle}》吗？`,
      '续借确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await borrowApi.renewBook({ borrowRecordIds: [book.id] })
    
    if (response.code === 200) {
      ElMessage.success('续借成功')
      fetchBorrowedBooks()
    } else {
      ElMessage.error(response.message || '续借失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('续借失败:', error)
      ElMessage.error('续借失败')
    }
  }
}

// 归还
const handleReturn = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要归还《${book.book?.title || book.bookTitle}》吗？`,
      '归还确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await borrowApi.returnBook({ borrowRecordIds: [book.id] })
    
    if (response.code === 200) {
      ElMessage.success('归还成功')
      fetchBorrowedBooks()
    } else {
      ElMessage.error(response.message || '归还失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('归还失败:', error)
      ElMessage.error('归还失败')
    }
  }
}

// 查看详情
const handleViewDetail = (book) => {
  if (userStore.userRole === 'STUDENT') {
    router.push({ path: '/portal/book-detail', query: { id: book.bookId } })
  } else {
    router.push({ path: '/search', query: { keyword: book.book?.title || book.bookTitle } })
  }
}

// 去搜索页面
const goToSearch = () => {
  router.push('/search')
}

// 图片加载失败处理
const handleImageError = (e) => {
  e.target.src = '/placeholder-book.svg'
}

// 页面加载时获取数据
onMounted(() => {
  fetchBorrowedBooks()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.borrowed-books-page {
  padding: $spacing-lg;
  
  .page-card {
    @include card-style;
    border-radius: $border-radius-large;
    
    .header-content {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .header-left {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        
        .header-icon {
          font-size: 24px;
          color: $primary-color;
        }
        
        h2 {
          margin: 0;
          color: $text-color-primary;
          font-size: $font-size-large;
        }
      }
    }
    
    .content {
      min-height: 400px;
      
      .empty-state {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 400px;
      }
      
      .books-list {
        display: flex;
        flex-direction: column;
        gap: $spacing-lg;
        
        .book-item {
          display: flex;
          gap: $spacing-lg;
          padding: $spacing-lg;
          background: $background-color-light;
          border-radius: $border-radius-base;
          transition: $transition-base;
          
          &:hover {
            @include shadow-level(1);
            transform: translateY(-2px);
          }
          
          .book-cover {
            width: 100px;
            height: 140px;
            flex-shrink: 0;
            border-radius: $border-radius-small;
            overflow: hidden;
            box-shadow: $box-shadow-base;
            
            .el-image {
              width: 100%;
              height: 100%;
            }
            
            .cover-placeholder {
              width: 100%;
              height: 100%;
              background: white;
              @include vertical-center;
              color: $text-color-placeholder;
              font-size: 32px;
            }
          }
          
          .book-info {
            flex: 1;
            
            .book-title {
              margin: 0 0 $spacing-sm 0;
              font-size: $font-size-large;
              color: $text-color-primary;
              font-weight: 600;
            }
            
            .book-author,
            .book-publisher {
              margin: 0 0 $spacing-xs 0;
              color: $text-color-secondary;
              font-size: $font-size-small;
            }
            
            .borrow-info {
              margin-top: $spacing-md;
              padding-top: $spacing-md;
              border-top: 1px solid $border-color-extra-light;
              
              .info-item {
                display: flex;
                align-items: center;
                margin-bottom: $spacing-xs;
                
                .label {
                  color: $text-color-secondary;
                  font-size: $font-size-small;
                  min-width: 80px;
                }
                
                .value {
                  color: $text-color-primary;
                  font-size: $font-size-small;
                  display: flex;
                  align-items: center;
                  gap: $spacing-xs;
                  
                  &.overdue {
                    color: $danger-color;
                    font-weight: 600;
                  }
                }
              }
            }
          }
          
          .book-actions {
            display: flex;
            flex-direction: column;
            gap: $spacing-sm;
            justify-content: center;
            
            .el-button {
              width: 100px;
            }
          }
        }
      }
    }
  }
}

@include respond-to(tablet) {
  .book-item {
    flex-direction: column !important;
    
    .book-cover {
      width: 100% !important;
      height: 200px !important;
    }
    
    .book-actions {
      flex-direction: row !important;
      
      .el-button {
        flex: 1;
      }
    }
  }
}
</style>
