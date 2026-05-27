<template>
  <div class="teacher-dashboard">
    <!-- 教师端标题 -->
    <div class="dashboard-header">
      <h1 class="dashboard-title">
        <el-icon><School /></el-icon>
        教师工作台
      </h1>
      <p class="dashboard-subtitle">便捷的图书借阅与学术研究支持</p>
    </div>

    <!-- 个人借阅概览 -->
    <div class="personal-stats">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card current-borrows">
            <div class="stat-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ personalStats.currentBorrows }}</div>
              <div class="stat-label">当前借阅</div>
              <div class="stat-limit">限额 {{ personalStats.maxBorrows }} 本</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card reservations">
            <div class="stat-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ personalStats.reservations }}</div>
              <div class="stat-label">预约图书</div>
              <div class="stat-limit">等待中</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card due-soon">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ personalStats.dueSoon }}</div>
              <div class="stat-label">即将到期</div>
              <div class="stat-limit">7天内</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card total-borrowed">
            <div class="stat-icon">
              <el-icon><Reading /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ personalStats.totalBorrowed }}</div>
              <div class="stat-label">累计借阅</div>
              <div class="stat-limit">本学期</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-row :gutter="20" class="main-content">
      <!-- 我的借阅 -->
      <el-col :span="12">
        <el-card class="borrow-card">
          <template #header>
            <div class="card-header">
              <el-icon><Document /></el-icon>
              <span>我的借阅</span>
              <el-button type="text" @click="$router.push('/my-books/borrowed')" class="view-all">
                查看全部
              </el-button>
            </div>
          </template>
          <div class="borrow-list">
            <div v-if="currentBorrows.length === 0" class="empty-state">
              <el-icon><DocumentRemove /></el-icon>
              <p>暂无在借图书</p>
            </div>
            <div v-else>
              <div 
                v-for="borrow in currentBorrows" 
                :key="borrow.id" 
                class="borrow-item"
                :class="{ 'due-warning': borrow.isDueSoon }"
              >
                <div class="book-info">
                  <h4>{{ borrow.bookTitle }}</h4>
                  <p>{{ borrow.author }}</p>
                </div>
                <div class="borrow-info">
                  <div class="due-date">
                    <span class="label">应还日期</span>
                    <span class="date" :class="{ 'text-warning': borrow.isDueSoon }">
                      {{ formatDate(borrow.dueDate) }}
                    </span>
                  </div>
                  <div class="actions">
                    <el-button size="small" type="primary" @click="renewBook(borrow)">
                      续借
                    </el-button>
                    <el-button size="small" @click="returnBook(borrow)">
                      还书
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 我的预约 -->
      <el-col :span="12">
        <el-card class="reservation-card">
          <template #header>
            <div class="card-header">
              <el-icon><Clock /></el-icon>
              <span>我的预约</span>
              <el-button type="text" @click="$router.push('/my-books/reserved')" class="view-all">
                查看全部
              </el-button>
            </div>
          </template>
          <div class="reservation-list">
            <div v-if="reservations.length === 0" class="empty-state">
              <el-icon><Clock /></el-icon>
              <p>暂无预约图书</p>
            </div>
            <div v-else>
              <div 
                v-for="reservation in reservations" 
                :key="reservation.id" 
                class="reservation-item"
              >
                <div class="book-info">
                  <h4>{{ reservation.bookTitle }}</h4>
                  <p>{{ reservation.author }}</p>
                </div>
                <div class="reservation-info">
                  <div class="status">
                    <el-tag :type="getReservationStatusType(reservation.status)">
                      {{ getReservationStatusText(reservation.status) }}
                    </el-tag>
                  </div>
                  <div class="expire-date">
                    <span class="label">预约到期</span>
                    <span class="date">{{ formatDate(reservation.expireDate) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 推荐与服务 -->
    <el-row :gutter="20" class="service-section">
      <!-- 图书推荐 -->
      <el-col :span="8">
        <el-card class="recommendation-card">
          <template #header>
            <div class="card-header">
              <el-icon><Star /></el-icon>
              <span>为您推荐</span>
            </div>
          </template>
          <div class="recommendation-list">
            <div v-for="book in recommendations" :key="book.id" class="recommendation-item">
              <div class="book-cover">
                <img 
                  :src="book.cover_url || book.coverUrl || '/placeholder-book.svg'" 
                  :alt="book.title"
                  @error="handleImageError"
                />
              </div>
              <div class="book-info">
                <h4>{{ book.title }}</h4>
                <p>{{ book.author }}</p>
                <div class="book-meta">
                  <span class="category">{{ book.category }}</span>
                  <span class="rating">
                    <el-icon><Star /></el-icon>
                    {{ book.rating }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 快速操作 -->
      <el-col :span="8">
        <el-card class="quick-actions-card">
          <template #header>
            <div class="card-header">
              <el-icon><Operation /></el-icon>
              <span>快速操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button 
              class="action-btn" 
              type="primary" 
              @click="$router.push('/search')"
            >
              <el-icon><Search /></el-icon>
              图书检索
            </el-button>
            <el-button 
              class="action-btn" 
              type="success" 
              @click="showBorrowDialog = true"
            >
              <el-icon><Plus /></el-icon>
              快速借阅
            </el-button>
            <el-button 
              class="action-btn" 
              type="warning" 
              @click="$router.push('/profile')"
            >
              <el-icon><User /></el-icon>
              个人设置
            </el-button>
            <el-button 
              class="action-btn" 
              type="info" 
              @click="$router.push('/my-books/history')"
            >
              <el-icon><DocumentCopy /></el-icon>
              借阅历史
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 公告通知 -->
      <el-col :span="8">
        <el-card class="notice-card">
          <template #header>
            <div class="card-header">
              <el-icon><Bell /></el-icon>
              <span>公告通知</span>
            </div>
          </template>
          <div class="notice-list">
            <div v-for="notice in notices" :key="notice.id" class="notice-item">
              <div class="notice-content">
                <h4>{{ notice.title }}</h4>
                <p>{{ notice.content }}</p>
              </div>
              <div class="notice-date">
                {{ formatDate(notice.publishDate) }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快速借阅对话框 -->
    <el-dialog v-model="showBorrowDialog" title="快速借阅" width="500px">
      <el-form :model="borrowForm" label-width="80px">
        <el-form-item label="图书ISBN">
          <el-input 
            v-model="borrowForm.isbn" 
            placeholder="请输入图书ISBN号"
            @keyup.enter="searchBook"
          />
        </el-form-item>
        <el-form-item label="图书信息" v-if="selectedBook">
          <div class="selected-book">
            <h4>{{ selectedBook.title }}</h4>
            <p>{{ selectedBook.author }}</p>
            <p>可借数量：{{ selectedBook.availableCopies }}</p>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBorrowDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmBorrow" :disabled="!selectedBook">
          确认借阅
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  School, Document, Clock, Warning, Reading, DocumentRemove, Star, 
  Operation, Search, Plus, User, DocumentCopy, Bell
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import borrowApi from '@/api/borrow'
import bookApi from '@/api/books'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const showBorrowDialog = ref(false)
const selectedBook = ref(null)

// 个人统计数据
const personalStats = reactive({
  currentBorrows: 0,
  maxBorrows: 30,
  reservations: 0,
  dueSoon: 0,
  totalBorrowed: 0
})

// 借阅表单
const borrowForm = reactive({
  isbn: ''
})

// 当前借阅列表
const currentBorrows = ref([])

// 预约列表
const reservations = ref([])

// 推荐图书
const recommendations = ref([])

// 公告通知
const notices = ref([])

// 工具方法
const formatDate = (date) => {
  return dayjs(date).format('MM-DD')
}

// 图片加载失败处理
const handleImageError = (e) => {
  e.target.src = '/placeholder-book.svg'
}

const getReservationStatusType = (status) => {
  const statusTypes = {
    'WAITING': 'warning',
    'READY': 'success',
    'EXPIRED': 'danger'
  }
  return statusTypes[status] || 'info'
}

const getReservationStatusText = (status) => {
  const statusTexts = {
    'WAITING': '等待中',
    'READY': '可借阅',
    'EXPIRED': '已过期'
  }
  return statusTexts[status] || status
}

// 续借图书
const renewBook = async (borrow) => {
  try {
    await borrowApi.renewBook({ borrowRecordIds: [borrow.id] })
    ElMessage.success('续借成功')
    // 刷新数据
  } catch (error) {
    ElMessage.error('续借失败')
  }
}

// 还书
const returnBook = async (borrow) => {
  try {
    await borrowApi.returnBook({ borrowRecordIds: [borrow.id] })
    ElMessage.success('还书成功')
    // 刷新数据
  } catch (error) {
    ElMessage.error('还书失败')
  }
}

// 搜索图书
const searchBook = async () => {
  try {
    const response = await bookApi.getBookByISBN(borrowForm.isbn)
    selectedBook.value = response.data
  } catch (error) {
    ElMessage.error('图书未找到')
  }
}

// 确认借阅
const confirmBorrow = async () => {
  try {
    await borrowApi.borrowBook({
      bookIds: [selectedBook.value.id],
      userId: 1 // 当前用户ID
    })
    ElMessage.success('借阅成功')
    showBorrowDialog.value = false
    borrowForm.isbn = ''
    selectedBook.value = null
  } catch (error) {
    ElMessage.error('借阅失败')
  }
}

const fetchTeacherData = async () => {
  try {
    // 获取当前借阅
    const borrowRes = await borrowApi.getMyBorrows({ status: 'BORROWED' })
    if (borrowRes.code === 200 && borrowRes.data) {
      const books = borrowRes.data.records || borrowRes.data || []
      currentBorrows.value = books.map(b => ({
        ...b,
        isDueSoon: b.dueDate && (new Date(b.dueDate) - new Date()) < 3 * 24 * 60 * 60 * 1000
      }))
      personalStats.currentBorrows = currentBorrows.value.length
      personalStats.dueSoon = currentBorrows.value.filter(b => b.isDueSoon).length
    }

    // 获取借阅统计
    const userId = userStore.userInfo?.id
    if (userId) {
      const statsRes = await borrowApi.getUserBorrowStats(userId)
      if (statsRes.code === 200 && statsRes.data) {
        personalStats.totalBorrowed = statsRes.data.totalBorrows || 0
      }
    }

    // 获取推荐图书
    const recRes = await bookApi.getPopularBooks({ limit: 4 })
    if (recRes.code === 200 && recRes.data) {
      recommendations.value = recRes.data.list || recRes.data || []
    }
  } catch (error) {
    console.error('获取教师仪表板数据失败:', error)
  }
}

onMounted(() => {
  fetchTeacherData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.teacher-dashboard {
  padding: $spacing-lg;
  
  .dashboard-header {
    text-align: center;
    margin-bottom: $spacing-xl;
    
    .dashboard-title {
      font-size: 28px;
      font-weight: 700;
      background: $success-gradient;
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      margin-bottom: $spacing-sm;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: $spacing-md;
    }
    
    .dashboard-subtitle {
      color: $text-color-secondary;
      font-size: 16px;
      margin: 0;
    }
  }
  
  .personal-stats {
    margin-bottom: $spacing-xl;
    
    .stat-card {
      @include card-style;
      padding: $spacing-lg;
      display: flex;
      align-items: center;
      height: 100px;
      
      .stat-icon {
        width: 50px;
        height: 50px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: $spacing-md;
        
        .el-icon {
          font-size: 24px;
        }
      }
      
      .stat-content {
        .stat-number {
          font-size: 28px;
          font-weight: 700;
          margin-bottom: 4px;
        }
        
        .stat-label {
          font-size: 14px;
          color: $text-color-primary;
          margin-bottom: 2px;
        }
        
        .stat-limit {
          font-size: 12px;
          color: $text-color-secondary;
        }
      }
      
      &.current-borrows {
        .stat-icon {
          background: rgba($primary-color, 0.15);
          color: $primary-color;
        }
        .stat-number { color: $primary-color; }
      }
      
      &.reservations {
        .stat-icon {
          background: rgba($warning-color, 0.15);
          color: $warning-color;
        }
        .stat-number { color: $warning-color; }
      }
      
      &.due-soon {
        .stat-icon {
          background: rgba($danger-color, 0.15);
          color: $danger-color;
        }
        .stat-number { color: $danger-color; }
      }
      
      &.total-borrowed {
        .stat-icon {
          background: rgba($success-color, 0.15);
          color: $success-color;
        }
        .stat-number { color: $success-color; }
      }
    }
  }
  
  .main-content {
    margin-bottom: $spacing-xl;
    
    .borrow-card, .reservation-card {
      @include card-style;
      height: 400px;
      
      .card-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        
        > div {
          display: flex;
          align-items: center;
          gap: $spacing-sm;
          font-weight: 600;
        }
        
        .view-all {
          font-size: 12px;
          color: $primary-color;
        }
      }
      
      .borrow-list, .reservation-list {
        height: 320px;
        overflow-y: auto;
        
        .empty-state {
          text-align: center;
          color: $text-color-secondary;
          padding: $spacing-xl;
          
          .el-icon {
            font-size: 48px;
            margin-bottom: $spacing-md;
          }
        }
        
        .borrow-item, .reservation-item {
          padding: $spacing-md;
          border-bottom: 1px solid $border-color-extra-light;
          
          &:last-child {
            border-bottom: none;
          }
          
          &.due-warning {
            background: rgba($warning-color, 0.05);
            border-left: 4px solid $warning-color;
          }
          
          .book-info {
            h4 {
              margin: 0 0 4px 0;
              font-size: 16px;
              @include ellipsis;
            }
            
            p {
              margin: 0;
              color: $text-color-secondary;
              font-size: 14px;
            }
          }
          
          .borrow-info, .reservation-info {
            margin-top: $spacing-sm;
            display: flex;
            justify-content: space-between;
            align-items: center;
            
            .due-date, .expire-date {
              .label {
                font-size: 12px;
                color: $text-color-secondary;
                margin-right: $spacing-xs;
              }
              
              .date {
                font-size: 14px;
                font-weight: 500;
                
                &.text-warning {
                  color: $warning-color;
                }
              }
            }
            
            .actions {
              display: flex;
              gap: $spacing-xs;
            }
            
            .status {
              margin-bottom: $spacing-xs;
            }
          }
        }
      }
    }
  }
  
  .service-section {
    .recommendation-card, .quick-actions-card, .notice-card {
      @include card-style;
      height: 350px;
      
      .card-header {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        font-weight: 600;
      }
      
      .recommendation-list {
        height: 280px;
        overflow-y: auto;
        
        .recommendation-item {
          display: flex;
          padding: $spacing-md 0;
          border-bottom: 1px solid $border-color-extra-light;
          
          &:last-child {
            border-bottom: none;
          }
          
          .book-cover {
            width: 40px;
            height: 50px;
            margin-right: $spacing-md;
            
            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
              border-radius: $border-radius-small;
            }
          }
          
          .book-info {
            flex: 1;
            
            h4 {
              margin: 0 0 4px 0;
              font-size: 14px;
              @include ellipsis;
            }
            
            p {
              margin: 0 0 $spacing-xs 0;
              color: $text-color-secondary;
              font-size: 12px;
            }
            
            .book-meta {
              display: flex;
              justify-content: space-between;
              font-size: 12px;
              
              .category {
                color: $primary-color;
              }
              
              .rating {
                color: $warning-color;
                display: flex;
                align-items: center;
                gap: 2px;
              }
            }
          }
        }
      }
      
      .quick-actions {
        display: flex;
        flex-direction: column;
        gap: $spacing-md;
        height: 280px;
        
        .action-btn {
          height: 50px;
          font-size: 16px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: flex-start;
          gap: $spacing-md;
          padding-left: $spacing-lg;
        }
      }
      
      .notice-list {
        height: 280px;
        overflow-y: auto;
        
        .notice-item {
          padding: $spacing-md 0;
          border-bottom: 1px solid $border-color-extra-light;
          
          &:last-child {
            border-bottom: none;
          }
          
          .notice-content {
            h4 {
              margin: 0 0 $spacing-xs 0;
              font-size: 14px;
              @include ellipsis;
            }
            
            p {
              margin: 0;
              color: $text-color-secondary;
              font-size: 12px;
              line-height: 1.4;
            }
          }
          
          .notice-date {
            text-align: right;
            margin-top: $spacing-xs;
            font-size: 12px;
            color: $text-color-placeholder;
          }
        }
      }
    }
  }
}

// 对话框样式
.selected-book {
  padding: $spacing-md;
  background: $background-color-light;
  border-radius: 8px;
  
  h4 {
    margin: 0 0 4px 0;
    color: $text-color-primary;
  }
  
  p {
    margin: 0 0 4px 0;
    color: $text-color-secondary;
    font-size: 14px;
  }
}
</style>
