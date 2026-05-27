<template>
  <div class="reserved-books-page">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <div class="header-left">
            <el-icon class="header-icon"><Calendar /></el-icon>
            <h2>我的预约</h2>
          </div>
          <div class="header-right">
            <el-tag type="warning">共 {{ reservedBooks.length }} 本</el-tag>
          </div>
        </div>
      </template>
      
      <div class="content" v-loading="loading">
        <!-- 空状态 -->
        <div v-if="reservedBooks.length === 0" class="empty-state">
          <el-empty description="暂无预约图书">
            <el-button type="primary" @click="goToSearch">
              <el-icon><Search /></el-icon>
              去预约图书
            </el-button>
          </el-empty>
        </div>
        
        <!-- 预约列表 -->
        <div v-else class="books-list">
          <div v-for="book in reservedBooks" :key="book.id" class="book-item">
            <div class="book-cover">
              <el-image
                :src="book.coverUrl || '/placeholder-book.svg'"
                :alt="book.bookTitle || book.title"
                fit="cover"
              >
                <template #error>
                  <div class="cover-placeholder">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            
            <div class="book-info">
              <h3 class="book-title">{{ book.bookTitle || book.title || '未知图书' }}</h3>
              <p class="book-author">作者：{{ book.bookAuthor || book.author || '-' }}</p>
              
              <div class="reserve-info">
                <div class="info-item">
                  <span class="label">预约日期：</span>
                  <span class="value">{{ formatDate(book.reservationDate || book.reserveDate) }}</span>
                </div>
                <div class="info-item">
                  <span class="label">预约状态：</span>
                  <el-tag :type="getStatusType(book.status)" size="small">
                    {{ getStatusText(book.status) }}
                  </el-tag>
                </div>
                <div class="info-item" v-if="book.expireDate">
                  <span class="label">到期日期：</span>
                  <span class="value">{{ formatDate(book.expireDate) }}</span>
                </div>
              </div>
            </div>
            
            <div class="book-actions">
              <el-button 
                v-if="book.status === 'READY'"
                type="success"
                @click="handleBorrow(book)"
              >
                <el-icon><Check /></el-icon>
                立即借阅
              </el-button>
              <el-button 
                v-if="book.status === 'WAITING'"
                type="danger"
                @click="handleCancel(book)"
              >
                <el-icon><Close /></el-icon>
                取消预约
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Search, Picture, Check, Close } from '@element-plus/icons-vue'
import borrowApi from '@/api/borrow'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const reservedBooks = ref([])

// 获取预约图书
const fetchReservedBooks = async () => {
  try {
    loading.value = true
    const userId = userStore.userInfo?.id
    if (!userId) return
    const response = await borrowApi.getReservationRecords({ userId, status: 'ACTIVE' })
    if (response.code === 200 && response.data) {
      reservedBooks.value = response.data.records || response.data || []
    } else {
      reservedBooks.value = []
    }
  } catch (error) {
    console.error('获取预约图书失败:', error)
    reservedBooks.value = []
  } finally {
    loading.value = false
  }
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD')
}

const getStatusType = (status) => {
  const map = {
    'WAITING': 'warning',
    'READY': 'success',
    'EXPIRED': 'info',
    'CANCELLED': 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'WAITING': '等待中',
    'READY': '可借阅',
    'EXPIRED': '已过期',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const handleBorrow = async (book) => {
  try {
    const response = await borrowApi.processReservation(book.id, { action: 'FULFILL' })
    if (response.code === 200) {
      ElMessage.success(`《${book.bookTitle || book.title}》借阅成功`)
      fetchReservedBooks()
    } else {
      ElMessage.error(response.message || '借阅失败')
    }
  } catch (error) {
    ElMessage.error('借阅失败')
  }
}

const handleCancel = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消预约《${book.bookTitle || book.title}》吗？`,
      '取消确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await borrowApi.cancelReservation(book.id)
    if (response.code === 200) {
      ElMessage.success('预约已取消')
      fetchReservedBooks()
    } else {
      ElMessage.error(response.message || '取消失败')
    }
  } catch (error) {
    // 用户取消操作
  }
}

const goToSearch = () => {
  router.push('/search')
}

onMounted(() => {
  fetchReservedBooks()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.reserved-books-page {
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
          color: $warning-color;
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
            
            .book-author {
              margin: 0 0 $spacing-md 0;
              color: $text-color-secondary;
              font-size: $font-size-small;
            }
            
            .reserve-info {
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
</style>
