<template>
  <div class="student-dashboard">
    <!-- 学生端标题 -->
    <div class="dashboard-header">
      <h1 class="dashboard-title">
        <el-icon><Van /></el-icon>
        学生学习中心
      </h1>
      <p class="dashboard-subtitle">助力学习成长，享受阅读乐趣</p>
    </div>

    <!-- 个人借阅状态 -->
    <div class="personal-status">
      <el-row :gutter="16">
        <el-col :span="8">
          <div class="status-card current">
            <div class="status-icon">
              <el-icon><Reading /></el-icon>
            </div>
            <div class="status-content">
              <div class="status-number">{{ personalStatus.currentBorrows }}</div>
              <div class="status-label">正在阅读</div>
              <div class="status-detail">还可借 {{ personalStatus.remainingQuota }} 本</div>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="status-card due-soon">
            <div class="status-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="status-content">
              <div class="status-number">{{ personalStatus.dueSoon }}</div>
              <div class="status-label">即将到期</div>
              <div class="status-detail">3天内到期</div>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="status-card total">
            <div class="status-icon">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="status-content">
              <div class="status-number">{{ personalStatus.totalRead }}</div>
              <div class="status-label">本学期阅读</div>
              <div class="status-detail">超过 68% 的同学</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-row :gutter="20" class="main-content">
      <!-- 我的图书 -->
      <el-col :span="14">
        <el-card class="my-books-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Reading /></el-icon>
                <span>我的图书</span>
              </div>
              <el-segmented 
                v-model="activeTab" 
                :options="tabOptions"
                size="small"
              />
            </div>
          </template>
          
          <!-- 当前借阅 -->
          <div v-if="activeTab === 'current'" class="book-list">
            <div v-if="currentBooks.length === 0" class="empty-state">
              <el-icon><DocumentRemove /></el-icon>
              <p>还没有借阅图书</p>
              <el-button type="primary" @click="$router.push('/search')">
                去借书
              </el-button>
            </div>
            <div v-else>
              <div 
                v-for="book in currentBooks" 
                :key="book.id" 
                class="book-item"
                :class="{ 'due-warning': book.isDueSoon }"
              >
                <div class="book-cover">
                  <img :src="book.cover || '/placeholder-book.png'" :alt="book.title" />
                  <div v-if="book.isDueSoon" class="due-badge">即将到期</div>
                </div>
                <div class="book-info">
                  <h3>{{ book.title }}</h3>
                  <p class="author">{{ book.author }}</p>
                  <div class="book-meta">
                    <span class="borrow-date">借于 {{ formatDate(book.borrowDate) }}</span>
                    <span class="due-date" :class="{ 'text-warning': book.isDueSoon }">
                      {{ formatDate(book.dueDate) }} 到期
                    </span>
                  </div>
                  <div class="book-actions">
                    <el-button size="small" type="primary" @click="renewBook(book)">
                      续借
                    </el-button>
                    <el-button size="small" @click="returnBook(book)">
                      还书
                    </el-button>
                    <el-button size="small" type="text" @click="viewDetails(book)">
                      详情
                    </el-button>
                  </div>
                </div>
                <div class="reading-progress">
                  <div class="progress-label">阅读进度</div>
                  <el-progress 
                    :percentage="book.readingProgress" 
                    :color="getProgressColor(book.readingProgress)"
                    :stroke-width="6"
                  />
                </div>
              </div>
            </div>
          </div>

          <!-- 预约图书 -->
          <div v-if="activeTab === 'reserved'" class="reservation-list">
            <div v-if="reservations.length === 0" class="empty-state">
              <el-icon><Clock /></el-icon>
              <p>暂无预约图书</p>
            </div>
            <div v-else>
              <div v-for="reservation in reservations" :key="reservation.id" class="reservation-item">
                <div class="book-cover">
                  <img :src="reservation.cover || '/placeholder-book.png'" :alt="reservation.title" />
                </div>
                <div class="book-info">
                  <h4>{{ reservation.title }}</h4>
                  <p>{{ reservation.author }}</p>
                  <div class="reservation-meta">
                    <el-tag :type="getReservationStatusType(reservation.status)">
                      {{ getReservationStatusText(reservation.status) }}
                    </el-tag>
                    <span class="expire-date">{{ formatDate(reservation.expireDate) }} 到期</span>
                  </div>
                </div>
                <div class="reservation-actions">
                  <el-button 
                    size="small" 
                    type="success" 
                    v-if="reservation.status === 'READY'"
                    @click="borrowReservedBook(reservation)"
                  >
                    立即借阅
                  </el-button>
                  <el-button size="small" type="danger" @click="cancelReservation(reservation)">
                    取消预约
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 侧边栏 -->
      <el-col :span="10">
        <!-- 快速操作 -->
        <el-card class="quick-actions-card">
          <template #header>
            <div class="card-header">
              <el-icon><Lightning /></el-icon>
              <span>快速操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button class="action-btn search" type="primary" @click="$router.push('/search')">
              <el-icon><Search /></el-icon>
              <div class="btn-content">
                <div class="btn-title">图书检索</div>
                <div class="btn-subtitle">搜索感兴趣的图书</div>
              </div>
            </el-button>
            <el-button class="action-btn history" type="success" @click="$router.push('/my-books/history')">
              <el-icon><DocumentCopy /></el-icon>
              <div class="btn-content">
                <div class="btn-title">借阅历史</div>
                <div class="btn-subtitle">查看过往借阅记录</div>
              </div>
            </el-button>
            <el-button class="action-btn profile" type="warning" @click="$router.push('/profile')">
              <el-icon><User /></el-icon>
              <div class="btn-content">
                <div class="btn-title">个人设置</div>
                <div class="btn-subtitle">修改个人信息</div>
              </div>
            </el-button>
          </div>
        </el-card>

        <!-- 阅读统计 -->
        <el-card class="reading-stats-card">
          <template #header>
            <div class="card-header">
              <el-icon><TrendCharts /></el-icon>
              <span>本月阅读</span>
            </div>
          </template>
          <div class="reading-stats">
            <div class="stat-item">
              <div class="stat-value">{{ readingStats.booksThisMonth }}</div>
              <div class="stat-label">完成阅读</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ readingStats.hoursThisMonth }}</div>
              <div class="stat-label">阅读时长</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ readingStats.favCategory }}</div>
              <div class="stat-label">偏爱分类</div>
            </div>
          </div>
          <div class="reading-chart">
            <!-- 这里可以放置阅读时长图表 -->
            <div class="chart-placeholder">
              <el-icon><TrendCharts /></el-icon>
              <p>阅读时长趋势</p>
            </div>
          </div>
        </el-card>

        <!-- 推荐阅读 -->
        <el-card class="recommendations-card">
          <template #header>
            <div class="card-header">
              <el-icon><Star /></el-icon>
              <span>推荐阅读</span>
            </div>
          </template>
          <div class="recommendations">
            <div v-for="book in recommendations" :key="book.id" class="recommendation-item">
              <div class="book-cover">
                <img :src="book.cover || '/placeholder-book.png'" :alt="book.title" />
                <div class="rating">
                  <el-icon><Star /></el-icon>
                  {{ book.rating }}
                </div>
              </div>
              <div class="book-info">
                <h4>{{ book.title }}</h4>
                <p>{{ book.author }}</p>
                <div class="book-meta">
                  <span class="category">{{ book.category }}</span>
                  <el-button 
                    size="small" 
                    type="primary" 
                    @click="borrowBook(book)"
                  >
                    借阅
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Van, Reading, Clock, Trophy, DocumentRemove, Lightning, Search, 
  DocumentCopy, User, TrendCharts, Star
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import borrowApi from '@/api/borrow'
import bookApi from '@/api/books'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const activeTab = ref('current')

const tabOptions = [
  { label: '当前借阅', value: 'current' },
  { label: '我的预约', value: 'reserved' }
]

// 个人状态
const personalStatus = reactive({
  currentBorrows: 0,
  remainingQuota: 10,
  dueSoon: 0,
  totalRead: 0
})

// 阅读统计
const readingStats = reactive({
  booksThisMonth: 0,
  hoursThisMonth: 0,
  favCategory: '--'
})

// 当前借阅的图书
const currentBooks = ref([])

// 预约图书
const reservations = ref([])

// 推荐图书
const recommendations = ref([])

// 工具方法
const formatDate = (date) => {
  return dayjs(date).format('MM-DD')
}

const getProgressColor = (percentage) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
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
    'WAITING': '排队中',
    'READY': '可借阅',
    'EXPIRED': '已过期'
  }
  return statusTexts[status] || status
}

// 操作方法
const renewBook = async (book) => {
  try {
    await ElMessageBox.confirm('确认续借这本书吗？', '续借确认')
    await borrowApi.renewBook({ borrowRecordIds: [book.id] })
    ElMessage.success('续借成功')
    // 刷新数据
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('续借失败')
    }
  }
}

const returnBook = async (book) => {
  try {
    await ElMessageBox.confirm('确认归还这本书吗？', '归还确认')
    await borrowApi.returnBook({ borrowRecordIds: [book.id] })
    ElMessage.success('归还成功')
    // 从列表中移除
    const index = currentBooks.value.findIndex(b => b.id === book.id)
    if (index !== -1) {
      currentBooks.value.splice(index, 1)
      personalStatus.currentBorrows--
      personalStatus.remainingQuota++
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('归还失败')
    }
  }
}

const viewDetails = (book) => {
  router.push({ path: '/portal/book-detail', query: { id: book.id } })
}

const borrowReservedBook = async (reservation) => {
  try {
    await borrowApi.borrowBook({ bookIds: [reservation.bookId] })
    ElMessage.success('借阅成功')
    // 从预约列表移除，添加到借阅列表
  } catch (error) {
    ElMessage.error('借阅失败')
  }
}

const cancelReservation = async (reservation) => {
  try {
    await ElMessageBox.confirm('确认取消预约吗？', '取消确认')
    await borrowApi.cancelReservation(reservation.id)
    ElMessage.success('预约已取消')
    // 从列表中移除
    const index = reservations.value.findIndex(r => r.id === reservation.id)
    if (index !== -1) {
      reservations.value.splice(index, 1)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消预约失败')
    }
  }
}

const borrowBook = async (book) => {
  try {
    await borrowApi.borrowBook({ bookIds: [book.id] })
    ElMessage.success('借阅成功')
  } catch (error) {
    ElMessage.error('借阅失败')
  }
}

const fetchDashboardData = async () => {
  try {
    // 获取当前借阅
    const borrowRes = await borrowApi.getMyBorrows({ status: 'BORROWED' })
    if (borrowRes.code === 200 && borrowRes.data) {
      const books = borrowRes.data.records || borrowRes.data || []
      currentBooks.value = books.map(b => ({
        ...b,
        isDueSoon: b.dueDate && (new Date(b.dueDate) - new Date()) < 3 * 24 * 60 * 60 * 1000
      }))
      personalStatus.currentBorrows = currentBooks.value.length
      personalStatus.remainingQuota = 10 - personalStatus.currentBorrows
      personalStatus.dueSoon = currentBooks.value.filter(b => b.isDueSoon).length
    }

    // 获取借阅统计
    const userId = userStore.userInfo?.id
    if (userId) {
      const statsRes = await borrowApi.getUserBorrowStats(userId)
      if (statsRes.code === 200 && statsRes.data) {
        personalStatus.totalRead = statsRes.data.totalBorrows || 0
        readingStats.booksThisMonth = statsRes.data.monthBorrows || 0
      }
    }

    // 获取推荐图书
    const recRes = await bookApi.getPopularBooks({ limit: 3 })
    if (recRes.code === 200 && recRes.data) {
      recommendations.value = recRes.data.list || recRes.data || []
    }
  } catch (error) {
    console.error('获取仪表板数据失败:', error)
  }
}

onMounted(() => {
  fetchDashboardData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.student-dashboard {
  padding: $spacing-lg;
  
  .dashboard-header {
    text-align: center;
    margin-bottom: $spacing-xl;
    
    .dashboard-title {
      font-size: 28px;
      font-weight: 700;
      background: $warning-gradient;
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
  
  .personal-status {
    margin-bottom: $spacing-xl;
    
    .status-card {
      @include card-style;
      padding: $spacing-lg;
      display: flex;
      align-items: center;
      height: 90px;
      
      .status-icon {
        width: 45px;
        height: 45px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: $spacing-md;
        
        .el-icon {
          font-size: 20px;
        }
      }
      
      .status-content {
        .status-number {
          font-size: 24px;
          font-weight: 700;
          margin-bottom: 2px;
        }
        
        .status-label {
          font-size: 14px;
          color: $text-color-primary;
          margin-bottom: 2px;
        }
        
        .status-detail {
          font-size: 12px;
          color: $text-color-secondary;
        }
      }
      
      &.current {
        .status-icon {
          background: rgba($primary-color, 0.15);
          color: $primary-color;
        }
        .status-number { color: $primary-color; }
      }
      
      &.due-soon {
        .status-icon {
          background: rgba($warning-color, 0.15);
          color: $warning-color;
        }
        .status-number { color: $warning-color; }
      }
      
      &.total {
        .status-icon {
          background: rgba($success-color, 0.15);
          color: $success-color;
        }
        .status-number { color: $success-color; }
      }
    }
  }
  
  .main-content {
    .my-books-card {
      @include card-style;
      height: 600px;
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .header-left {
          display: flex;
          align-items: center;
          gap: $spacing-sm;
          font-weight: 600;
        }
      }
      
      .book-list, .reservation-list {
        height: 520px;
        overflow-y: auto;
        
        .empty-state {
          text-align: center;
          padding: $spacing-xl;
          color: $text-color-secondary;
          
          .el-icon {
            font-size: 48px;
            margin-bottom: $spacing-md;
          }
          
          p {
            margin-bottom: $spacing-md;
          }
        }
        
        .book-item {
          display: flex;
          padding: $spacing-lg;
          border: 1px solid transparent;
          border-radius: 12px;
          margin-bottom: $spacing-md;
          background: $background-color-light;
          transition: all 0.3s ease;
          
          &:hover {
            background: white;
            border-color: $primary-color;
            transform: translateY(-2px);
            box-shadow: $shadow-md;
          }
          
          &.due-warning {
            background: rgba($warning-color, 0.05);
            border-color: $warning-color;
          }
          
          .book-cover {
            position: relative;
            width: 60px;
            height: 75px;
            margin-right: $spacing-lg;
            
            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
              border-radius: 6px;
            }
            
            .due-badge {
              position: absolute;
              top: -8px;
              right: -8px;
              background: $danger-color;
              color: white;
              font-size: 10px;
              padding: 2px 6px;
              border-radius: 10px;
              white-space: nowrap;
            }
          }
          
          .book-info {
            flex: 1;
            
            h3 {
              margin: 0 0 $spacing-xs 0;
              font-size: 16px;
              font-weight: 600;
              @include ellipsis;
            }
            
            .author {
              margin: 0 0 $spacing-sm 0;
              color: $text-color-secondary;
              font-size: 14px;
            }
            
            .book-meta {
              display: flex;
              gap: $spacing-md;
              margin-bottom: $spacing-md;
              font-size: 12px;
              
              .borrow-date {
                color: $text-color-secondary;
              }
              
              .due-date {
                color: $text-color-primary;
                
                &.text-warning {
                  color: $warning-color;
                  font-weight: 500;
                }
              }
            }
            
            .book-actions {
              display: flex;
              gap: $spacing-xs;
            }
          }
          
          .reading-progress {
            width: 100px;
            padding-left: $spacing-md;
            
            .progress-label {
              font-size: 12px;
              color: $text-color-secondary;
              margin-bottom: $spacing-xs;
              text-align: center;
            }
          }
        }
        
        .reservation-item {
          display: flex;
          align-items: center;
          padding: $spacing-md;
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
              border-radius: 4px;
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
            
            .reservation-meta {
              display: flex;
              align-items: center;
              gap: $spacing-md;
              
              .expire-date {
                font-size: 12px;
                color: $text-color-secondary;
              }
            }
          }
          
          .reservation-actions {
            display: flex;
            gap: $spacing-xs;
          }
        }
      }
    }
    
    .quick-actions-card, .reading-stats-card, .recommendations-card {
      @include card-style;
      margin-bottom: $spacing-lg;
      
      .card-header {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        font-weight: 600;
      }
      
      &.quick-actions-card {
        .quick-actions {
          display: flex;
          flex-direction: column;
          gap: $spacing-md;
          
          .action-btn {
            height: 60px;
            padding: $spacing-md;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: flex-start;
            gap: $spacing-md;
            
            .el-icon {
              font-size: 20px;
            }
            
            .btn-content {
              text-align: left;
              
              .btn-title {
                font-size: 14px;
                font-weight: 500;
                line-height: 1.2;
              }
              
              .btn-subtitle {
                font-size: 12px;
                opacity: 0.8;
                margin-top: 2px;
              }
            }
          }
        }
      }
      
      &.reading-stats-card {
        .reading-stats {
          display: flex;
          justify-content: space-around;
          margin-bottom: $spacing-lg;
          
          .stat-item {
            text-align: center;
            
            .stat-value {
              font-size: 20px;
              font-weight: 600;
              color: $primary-color;
              margin-bottom: 4px;
            }
            
            .stat-label {
              font-size: 12px;
              color: $text-color-secondary;
            }
          }
        }
        
        .reading-chart {
          .chart-placeholder {
            text-align: center;
            padding: $spacing-xl;
            color: $text-color-secondary;
            background: $background-color-light;
            border-radius: 8px;
            
            .el-icon {
              font-size: 32px;
              margin-bottom: $spacing-sm;
            }
            
            p {
              margin: 0;
              font-size: 14px;
            }
          }
        }
      }
      
      &.recommendations-card {
        .recommendations {
          .recommendation-item {
            display: flex;
            padding: $spacing-md 0;
            border-bottom: 1px solid $border-color-extra-light;
            
            &:last-child {
              border-bottom: none;
            }
            
            .book-cover {
              position: relative;
              width: 35px;
              height: 45px;
              margin-right: $spacing-md;
              
              img {
                width: 100%;
                height: 100%;
                object-fit: cover;
                border-radius: 4px;
              }
              
              .rating {
                position: absolute;
                bottom: -6px;
                right: -6px;
                background: $warning-color;
                color: white;
                font-size: 10px;
                padding: 2px 4px;
                border-radius: 8px;
                display: flex;
                align-items: center;
                gap: 2px;
              }
            }
            
            .book-info {
              flex: 1;
              
              h4 {
                margin: 0 0 2px 0;
                font-size: 13px;
                @include ellipsis;
              }
              
              p {
                margin: 0 0 $spacing-xs 0;
                color: $text-color-secondary;
                font-size: 11px;
              }
              
              .book-meta {
                display: flex;
                justify-content: space-between;
                align-items: center;
                
                .category {
                  font-size: 11px;
                  color: $primary-color;
                }
                
                .el-button {
                  font-size: 11px;
                  height: 24px;
                  padding: 0 8px;
                }
              }
            }
          }
        }
      }
    }
  }
}
</style>
