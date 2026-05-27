<template>
  <div class="dashboard-container">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <div class="welcome-text">
          <h1 class="welcome-title">
            <el-icon class="title-icon"><Sunny /></el-icon>
            {{ getGreeting() }}，{{ userStore.userName }}！
          </h1>
          <p class="welcome-subtitle">欢迎回到高校图书馆管理系统</p>
        </div>
        <div class="welcome-stats">
          <div class="stat-item">
            <el-icon class="stat-icon"><Calendar /></el-icon>
            <div class="stat-content">
              <div class="stat-label">今日日期</div>
              <div class="stat-value">{{ getCurrentDate() }}</div>
            </div>
          </div>
          <div class="stat-item">
            <el-icon class="stat-icon"><Clock /></el-icon>
            <div class="stat-content">
              <div class="stat-label">当前时间</div>
              <div class="stat-value">{{ currentTime }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 统计卡片区域 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6" :md="6" :lg="6" :xl="6" v-for="stat in statsData" :key="stat.key">
          <div class="stat-card" :class="`stat-${stat.type}`">
            <div class="stat-card-content">
              <div class="stat-info">
                <div class="stat-number">
                  <el-statistic
                    :value="stat.value"
                    :precision="0"
                    class="statistic"
                  >
                    <template #suffix>
                      <span class="stat-unit">{{ stat.unit }}</span>
                    </template>
                  </el-statistic>
                </div>
                <div class="stat-title">{{ stat.title }}</div>
              </div>
              <div class="stat-icon-container">
                <el-icon :size="40" class="stat-main-icon">
                  <component :is="stat.icon" />
                </el-icon>
              </div>
            </div>
            <div class="stat-footer">
              <div class="stat-trend" :class="stat.trend.type">
                <el-icon :size="14">
                  <component :is="stat.trend.type === 'up' ? 'TrendCharts' : 'Bottom'" />
                </el-icon>
                <span>{{ stat.trend.value }}%</span>
              </div>
              <span class="stat-description">{{ stat.description }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 图表和列表区域 -->
    <el-row :gutter="20" class="content-row">
      <!-- 借阅趋势图表 -->
      <el-col :xs="24" :sm="24" :md="14" :lg="14" :xl="14">
        <div class="chart-card">
          <div class="card-header">
            <h3 class="card-title">
              <el-icon><TrendCharts /></el-icon>
              借阅统计趋势
            </h3>
            <el-segmented v-model="chartTimeRange" :options="timeRangeOptions" size="small" />
          </div>
          <div class="chart-content" ref="borrowChartRef"></div>
        </div>
      </el-col>

      <!-- 热门图书排行 -->
      <el-col :xs="24" :sm="24" :md="10" :lg="10" :xl="10">
        <div class="ranking-card">
          <div class="card-header">
            <h3 class="card-title">
              <el-icon><Trophy /></el-icon>
              热门图书排行
            </h3>
            <el-link type="primary" :underline="false">查看更多</el-link>
          </div>
          <div class="ranking-content">
            <div
              v-for="(book, index) in hotBooks"
              :key="book.id"
              class="ranking-item"
            >
              <div class="ranking-index" :class="`rank-${index + 1}`">
                {{ index + 1 }}
              </div>
              <div class="ranking-info">
                <div class="book-title">{{ book.title }}</div>
                <div class="book-author">{{ book.author }}</div>
              </div>
              <div class="ranking-stats">
                <div class="borrow-count">{{ book.borrowCount }}次</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <!-- 最近借阅记录 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="recent-card">
          <div class="card-header">
            <h3 class="card-title">
              <el-icon><Document /></el-icon>
              最近借阅记录
            </h3>
            <el-link type="primary" :underline="false" @click="$router.push('/borrow/records')">
              查看全部
            </el-link>
          </div>
          <div class="recent-content">
            <div v-if="recentBorrows.length === 0" class="empty-state">
              <el-icon :size="40"><DocumentCopy /></el-icon>
              <p>暂无借阅记录</p>
            </div>
            <div
              v-else
              v-for="record in recentBorrows"
              :key="record.id"
              class="recent-item"
            >
              <div class="recent-avatar">
                <el-avatar :size="36">{{ record.userName.charAt(0) }}</el-avatar>
              </div>
              <div class="recent-info">
                <div class="recent-title">{{ record.bookTitle }}</div>
                <div class="recent-meta">
                  <span class="user-name">{{ record.userName }}</span>
                  <span class="separator">•</span>
                  <span class="borrow-date">{{ formatDate(record.borrowDate) }}</span>
                </div>
              </div>
              <div class="recent-status">
                <el-tag
                  :type="record.status === 'BORROWED' ? 'success' : record.status === 'OVERDUE' ? 'danger' : 'info'"
                  size="small"
                >
                  {{ getStatusText(record.status) }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 系统通知 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <div class="notice-card">
          <div class="card-header">
            <h3 class="card-title">
              <el-icon><Bell /></el-icon>
              系统通知
            </h3>
            <el-link type="primary" :underline="false">全部通知</el-link>
          </div>
          <div class="notice-content">
            <el-tabs v-model="noticeActiveTab" class="notice-tabs">
              <el-tab-pane label="系统消息" name="system">
                <div
                  v-for="notice in systemNotices"
                  :key="notice.id"
                  class="notice-item"
                >
                  <div class="notice-icon">
                    <el-icon :color="notice.type === 'warning' ? '#E6A23C' : '#67C23A'">
                      <component :is="notice.type === 'warning' ? 'Warning' : 'SuccessFilled'" />
                    </el-icon>
                  </div>
                  <div class="notice-info">
                    <div class="notice-title">{{ notice.title }}</div>
                    <div class="notice-time">{{ formatTime(notice.createdTime) }}</div>
                  </div>
                </div>
              </el-tab-pane>
              <el-tab-pane label="到期提醒" name="reminder">
                <div
                  v-for="reminder in dueSoonBooks"
                  :key="reminder.id"
                  class="notice-item"
                >
                  <div class="notice-icon">
                    <el-icon color="#F56C6C">
                      <AlarmClock />
                    </el-icon>
                  </div>
                  <div class="notice-info">
                    <div class="notice-title">{{ reminder.bookTitle }} 即将到期</div>
                    <div class="notice-time">归还日期：{{ formatDate(reminder.dueDate) }}</div>
                  </div>
                </div>
              </el-tab-pane>
            </el-tabs>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作区域 -->
    <div class="quick-actions" v-if="userStore.isAdmin || userStore.isLibrarian">
      <div class="actions-header">
        <h3>快捷操作</h3>
        <p>常用功能快速入口</p>
      </div>
      <div class="actions-grid">
        <div
          v-for="action in quickActions"
          :key="action.key"
          class="action-item"
          @click="handleQuickAction(action)"
        >
          <div class="action-icon">
            <el-icon :size="24">
              <component :is="action.icon" />
            </el-icon>
          </div>
          <div class="action-text">
            <div class="action-title">{{ action.title }}</div>
            <div class="action-desc">{{ action.description }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import statisticsApi from '@/api/statistics'
import {
  Sunny,
  Calendar,
  Clock,
  Reading,
  User,
  Document,
  TrendCharts,
  Trophy,
  Bell,
  DocumentCopy,
  Warning,
  SuccessFilled,
  AlarmClock,
  Bottom,
  Plus,
  Search,
  Setting,
  DataAnalysis
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const currentTime = ref('')
const chartTimeRange = ref('7days')
const noticeActiveTab = ref('system')
const borrowChartRef = ref()
let borrowChart = null
const loading = ref(false)

// 时间范围选项
const timeRangeOptions = [
  { label: '7天', value: '7days' },
  { label: '30天', value: '30days' },
  { label: '90天', value: '90days' }
]

// 统计数据
const statsData = ref([
  {
    key: 'totalBooks',
    title: '馆藏图书',
    value: 0,
    unit: '本',
    type: 'primary',
    icon: 'Reading',
    trend: { type: 'up', value: 0 },
    description: '较上月增长'
  },
  {
    key: 'borrowedBooks',
    title: '在借图书',
    value: 0,
    unit: '本',
    type: 'success',
    icon: 'Document',
    trend: { type: 'up', value: 0 },
    description: '较上月增长'
  },
  {
    key: 'totalUsers',
    title: '注册用户',
    value: 0,
    unit: '人',
    type: 'warning',
    icon: 'User',
    trend: { type: 'up', value: 0 },
    description: '较上月增长'
  },
  {
    key: 'overdueBooks',
    title: '逾期图书',
    value: 0,
    unit: '本',
    type: 'danger',
    icon: 'Warning',
    trend: { type: 'down', value: 0 },
    description: '较上月下降'
  }
])

// 热门图书数据
const hotBooks = ref([])

// 最近借阅记录
const recentBorrows = ref([])

// 系统通知
const systemNotices = ref([])

// 到期提醒
const dueSoonBooks = ref([])

// 快捷操作
const quickActions = computed(() => [
  {
    key: 'addBook',
    title: '添加图书',
    description: '录入新的图书信息',
    icon: 'Plus',
    action: () => router.push('/books/add')
  },
  {
    key: 'searchBook',
    title: '图书检索',
    description: '查找图书信息',
    icon: 'Search',
    action: () => router.push('/search')
  },
  {
    key: 'borrowManage',
    title: '借阅管理',
    description: '处理借还书业务',
    icon: 'Document',
    action: () => router.push('/borrow/records')
  },
  {
    key: 'statistics',
    title: '数据统计',
    description: '查看各类统计报表',
    icon: 'DataAnalysis',
    action: () => router.push('/statistics/overview')
  }
])

// 计算属性和方法
const getGreeting = () => {
  const hour = new Date().getHours()
  if (hour < 6) return '深夜好'
  else if (hour < 9) return '早上好'
  else if (hour < 12) return '上午好'
  else if (hour < 14) return '中午好'
  else if (hour < 17) return '下午好'
  else if (hour < 19) return '傍晚好'
  else return '晚上好'
}

const getCurrentDate = () => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
}

const updateTime = () => {
  currentTime.value = new Date().toLocaleTimeString('zh-CN')
}

const formatDate = (date) => {
  return date.toLocaleDateString('zh-CN')
}

const formatTime = (date) => {
  return date.toLocaleString('zh-CN')
}

const getStatusText = (status) => {
  const statusMap = {
    'BORROWED': '借出',
    'RETURNED': '已还',
    'OVERDUE': '逾期',
    'RESERVED': '预约'
  }
  return statusMap[status] || status
}

const handleQuickAction = (action) => {
  action.action()
}

// 初始化借阅趋势图表
const initBorrowChart = () => {
  if (borrowChart) {
    borrowChart.dispose()
  }
  
  borrowChart = echarts.init(borrowChartRef.value)
  
  const option = {
    title: {
      show: false
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: ['借阅量', '归还量'],
      bottom: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '5%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        boundaryGap: false,
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
      }
    ],
    yAxis: [
      {
        type: 'value'
      }
    ],
    series: [
      {
        name: '借阅量',
        type: 'line',
        stack: 'Total',
        smooth: true,
        lineStyle: {
          width: 3
        },
        areaStyle: {
          opacity: 0.3
        },
        emphasis: {
          focus: 'series'
        },
        data: [45, 62, 58, 71, 85, 76, 68]
      },
      {
        name: '归还量',
        type: 'line',
        stack: 'Total',
        smooth: true,
        lineStyle: {
          width: 3
        },
        areaStyle: {
          opacity: 0.3
        },
        emphasis: {
          focus: 'series'
        },
        data: [38, 55, 49, 63, 72, 69, 61]
      }
    ]
  }
  
  borrowChart.setOption(option)
}

// 加载仪表板数据
const loadDashboardData = async () => {
  loading.value = true
  try {
    console.log('开始加载仪表板数据...')
    const res = await statisticsApi.getDashboardStats()
    console.log('API返回数据:', res)
    
    if (res.code === 200 && res.data) {
      const data = res.data
      console.log('解析后的data:', data)
      
      // dashboard返回的是OverviewResponse，包含metrics对象
      const metrics = data.metrics
      console.log('metrics数据:', metrics)
      
      if (metrics) {
        // 更新统计卡片数据
        statsData.value[0].value = metrics.totalBooks || 0
        statsData.value[1].value = metrics.currentBorrows || 0
        statsData.value[2].value = metrics.totalUsers || 0
        statsData.value[3].value = 0 // 逾期图书需要单独接口
        
        console.log('更新后的statsData:', statsData.value)
      } else {
        console.error('metrics数据为空')
      }
      
      // 更新热门图书
      if (data.popularBooks && data.popularBooks.length > 0) {
        hotBooks.value = data.popularBooks.slice(0, 5).map(book => ({
          id: book.bookId,
          title: book.title,
          author: book.author,
          borrowCount: book.borrowCount
        }))
        console.log('热门图书:', hotBooks.value)
      }
      
      // 更新最近借阅记录
      if (data.recentActivities && data.recentActivities.length > 0) {
        recentBorrows.value = data.recentActivities.slice(0, 4).map(item => ({
          id: item.id,
          userName: item.userRealName || item.userName,
          bookTitle: item.bookTitle,
          borrowDate: new Date(item.time),
          status: item.action === '借阅了' ? 'BORROWED' : item.action === '归还了' ? 'RETURNED' : 'BORROWED'
        }))
        console.log('最近借阅:', recentBorrows.value)
      }
    } else {
      console.error('API返回错误:', res)
      ElMessage.error('获取数据失败')
    }
  } catch (error) {
    console.error('加载仪表板数据失败:', error)
    ElMessage.error('加载数据失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 生命周期钩子
onMounted(() => {
  updateTime()
  const timer = setInterval(updateTime, 1000)
  
  // 加载数据
  loadDashboardData()
  
  // 初始化图表
  setTimeout(() => {
    initBorrowChart()
  }, 100)
  
  // 监听窗口大小变化
  const handleResize = () => {
    if (borrowChart) {
      borrowChart.resize()
    }
  }
  window.addEventListener('resize', handleResize)
  
  onUnmounted(() => {
    clearInterval(timer)
    if (borrowChart) {
      borrowChart.dispose()
    }
    window.removeEventListener('resize', handleResize)
  })
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.dashboard-container {
  padding: 0;
  min-height: calc(100vh - 120px);
}

// 欢迎区域
.welcome-section {
  background: $primary-gradient;
  border-radius: $border-radius-large;
  padding: $spacing-xl;
  margin-bottom: $spacing-lg;
  color: white;
  
  .welcome-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .welcome-text {
      .welcome-title {
        display: flex;
        align-items: center;
        font-size: $font-size-extra-large + 4px;
        font-weight: 600;
        margin: 0 0 $spacing-sm 0;
        
        .title-icon {
          margin-right: $spacing-sm;
          color: #FFA726;
        }
      }
      
      .welcome-subtitle {
        font-size: $font-size-medium;
        opacity: 0.9;
        margin: 0;
      }
    }
    
    .welcome-stats {
      display: flex;
      gap: $spacing-xl;
      
      .stat-item {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        
        .stat-icon {
          font-size: 20px;
          opacity: 0.8;
        }
        
        .stat-content {
          .stat-label {
            font-size: $font-size-small;
            opacity: 0.7;
            margin-bottom: 2px;
          }
          
          .stat-value {
            font-size: $font-size-medium;
            font-weight: 500;
          }
        }
      }
    }
  }
}

// 统计卡片区域
.stats-section {
  margin-bottom: $spacing-lg;
  
  .stat-card {
    background: white;
    border-radius: $border-radius-large;
    padding: $spacing-lg;
    box-shadow: $box-shadow-base;
    transition: $transition-base;
    border-left: 4px solid transparent;
    
    &:hover {
      @include shadow-level(2);
      transform: translateY(-2px);
    }
    
    &.stat-primary {
      border-left-color: $primary-color;
      
      .stat-main-icon {
        color: $primary-color;
        background: rgba($primary-color, 0.1);
      }
    }
    
    &.stat-success {
      border-left-color: $success-color;
      
      .stat-main-icon {
        color: $success-color;
        background: rgba($success-color, 0.1);
      }
    }
    
    &.stat-warning {
      border-left-color: $warning-color;
      
      .stat-main-icon {
        color: $warning-color;
        background: rgba($warning-color, 0.1);
      }
    }
    
    &.stat-danger {
      border-left-color: $danger-color;
      
      .stat-main-icon {
        color: $danger-color;
        background: rgba($danger-color, 0.1);
      }
    }
    
    .stat-card-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: $spacing-md;
      
      .stat-info {
        .stat-number {
          :deep(.el-statistic) {
            .el-statistic__content {
              font-size: 28px;
              font-weight: 700;
              color: $text-color-primary;
              
              .stat-unit {
                font-size: $font-size-base;
                font-weight: 400;
                margin-left: 2px;
              }
            }
          }
        }
        
        .stat-title {
          color: $text-color-secondary;
          font-size: $font-size-base;
          margin-top: 4px;
        }
      }
      
      .stat-icon-container {
        .stat-main-icon {
          width: 60px;
          height: 60px;
          border-radius: 50%;
          @include vertical-center;
        }
      }
    }
    
    .stat-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .stat-trend {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: $font-size-small;
        font-weight: 500;
        
        &.up {
          color: $success-color;
        }
        
        &.down {
          color: $danger-color;
        }
      }
      
      .stat-description {
        color: $text-color-placeholder;
        font-size: $font-size-small;
      }
    }
  }
}

// 内容行
.content-row {
  margin-bottom: $spacing-lg;
}

// 卡片通用样式
.chart-card,
.ranking-card,
.recent-card,
.notice-card {
  background: white;
  border-radius: $border-radius-large;
  box-shadow: $box-shadow-base;
  height: 400px;
  display: flex;
  flex-direction: column;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: $spacing-lg $spacing-lg $spacing-md;
    border-bottom: 1px solid $border-color-extra-light;
    
    .card-title {
      display: flex;
      align-items: center;
      gap: $spacing-xs;
      margin: 0;
      font-size: $font-size-medium;
      font-weight: 600;
      color: $text-color-primary;
    }
  }
}

// 图表卡片
.chart-card {
  .chart-content {
    flex: 1;
    padding: $spacing-md $spacing-lg $spacing-lg;
  }
}

// 排行卡片
.ranking-card {
  .ranking-content {
    flex: 1;
    padding: $spacing-sm $spacing-lg $spacing-lg;
    overflow-y: auto;
    @include element-scrollbar;
    
    .ranking-item {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      padding: $spacing-sm 0;
      border-bottom: 1px solid $border-color-extra-light;
      
      &:last-child {
        border-bottom: none;
      }
      
      .ranking-index {
        width: 24px;
        height: 24px;
        border-radius: 50%;
        @include vertical-center;
        color: white;
        font-size: $font-size-small;
        font-weight: 600;
        
        &.rank-1 {
          background: linear-gradient(135deg, #FFD700, #FFA500);
        }
        
        &.rank-2 {
          background: linear-gradient(135deg, #C0C0C0, #A9A9A9);
        }
        
        &.rank-3 {
          background: linear-gradient(135deg, #CD7F32, #B8860B);
        }
        
        &:not(.rank-1):not(.rank-2):not(.rank-3) {
          background: $text-color-placeholder;
        }
      }
      
      .ranking-info {
        flex: 1;
        
        .book-title {
          font-weight: 500;
          color: $text-color-primary;
          @include ellipsis;
          margin-bottom: 2px;
        }
        
        .book-author {
          color: $text-color-secondary;
          font-size: $font-size-small;
          @include ellipsis;
        }
      }
      
      .ranking-stats {
        .borrow-count {
          font-size: $font-size-small;
          color: $primary-color;
          font-weight: 500;
        }
      }
    }
  }
}

// 最近记录卡片
.recent-card {
  .recent-content {
    flex: 1;
    padding: $spacing-sm $spacing-lg $spacing-lg;
    overflow-y: auto;
    @include element-scrollbar;
    
    .empty-state {
      height: 100%;
      @include vertical-center;
      flex-direction: column;
      color: $text-color-placeholder;
      
      .el-icon {
        margin-bottom: $spacing-sm;
      }
    }
    
    .recent-item {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      padding: $spacing-sm 0;
      border-bottom: 1px solid $border-color-extra-light;
      
      &:last-child {
        border-bottom: none;
      }
      
      .recent-avatar {
        :deep(.el-avatar) {
          background: $primary-gradient;
          color: white;
        }
      }
      
      .recent-info {
        flex: 1;
        
        .recent-title {
          font-weight: 500;
          color: $text-color-primary;
          @include ellipsis;
          margin-bottom: 2px;
        }
        
        .recent-meta {
          font-size: $font-size-small;
          color: $text-color-secondary;
          
          .separator {
            margin: 0 4px;
          }
        }
      }
      
      .recent-status {
        :deep(.el-tag) {
          border: none;
        }
      }
    }
  }
}

// 通知卡片
.notice-card {
  .notice-content {
    flex: 1;
    padding: 0 $spacing-lg $spacing-lg;
    
    :deep(.notice-tabs) {
      .el-tabs__header {
        margin: 0;
      }
      
      .el-tabs__content {
        padding: $spacing-md 0 0;
      }
    }
    
    .notice-item {
      display: flex;
      align-items: flex-start;
      gap: $spacing-sm;
      padding: $spacing-sm 0;
      border-bottom: 1px solid $border-color-extra-light;
      
      &:last-child {
        border-bottom: none;
      }
      
      .notice-icon {
        margin-top: 2px;
      }
      
      .notice-info {
        flex: 1;
        
        .notice-title {
          font-weight: 500;
          color: $text-color-primary;
          @include ellipsis;
          margin-bottom: 2px;
        }
        
        .notice-time {
          color: $text-color-secondary;
          font-size: $font-size-small;
        }
      }
    }
  }
}

// 快捷操作区域
.quick-actions {
  background: white;
  border-radius: $border-radius-large;
  padding: $spacing-xl;
  box-shadow: $box-shadow-base;
  margin-top: $spacing-lg;
  
  .actions-header {
    text-align: center;
    margin-bottom: $spacing-lg;
    
    h3 {
      margin: 0 0 $spacing-xs;
      font-size: $font-size-large;
      color: $text-color-primary;
    }
    
    p {
      margin: 0;
      color: $text-color-secondary;
      font-size: $font-size-base;
    }
  }
  
  .actions-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: $spacing-lg;
    
    .action-item {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      padding: $spacing-lg;
      border-radius: $border-radius-base;
      border: 1px solid $border-color-light;
      cursor: pointer;
      transition: $transition-base;
      
      &:hover {
        border-color: $primary-color;
        @include shadow-level(1);
        transform: translateY(-2px);
      }
      
      .action-icon {
        width: 48px;
        height: 48px;
        border-radius: $border-radius-base;
        background: rgba($primary-color, 0.1);
        color: $primary-color;
        @include vertical-center;
      }
      
      .action-text {
        .action-title {
          font-weight: 500;
          color: $text-color-primary;
          margin-bottom: 2px;
        }
        
        .action-desc {
          color: $text-color-secondary;
          font-size: $font-size-small;
        }
      }
    }
  }
}

// 响应式适配
@include respond-to(mobile) {
  .welcome-section {
    .welcome-content {
      flex-direction: column;
      align-items: flex-start;
      gap: $spacing-lg;
      
      .welcome-stats {
        width: 100%;
        justify-content: space-between;
      }
    }
  }
  
  .quick-actions {
    .actions-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
