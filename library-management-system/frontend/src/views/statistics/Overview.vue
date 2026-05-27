<template>
  <div class="statistics-overview-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon><DataAnalysis /></el-icon>
          统计分析概览
        </h1>
        <p class="page-subtitle">图书馆借阅数据统计分析和趋势展示</p>
      </div>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
          style="width: 260px"
        />
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <div class="metrics-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="metric-card total-books">
            <div class="metric-icon">
              <el-icon><Reading /></el-icon>
            </div>
            <div class="metric-content">
              <div class="metric-number" v-loading="loading.metrics">
                {{ formatNumber(metrics.totalBooks) }}
              </div>
              <div class="metric-label">图书总数</div>
              <div class="metric-change positive" v-if="metrics.booksGrowth > 0">
                <el-icon><CaretTop /></el-icon>
                +{{ metrics.booksGrowth }}
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card total-users">
            <div class="metric-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="metric-content">
              <div class="metric-number" v-loading="loading.metrics">
                {{ formatNumber(metrics.totalUsers) }}
              </div>
              <div class="metric-label">注册用户</div>
              <div class="metric-change positive" v-if="metrics.usersGrowth > 0">
                <el-icon><CaretTop /></el-icon>
                +{{ metrics.usersGrowth }}
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card total-borrows">
            <div class="metric-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="metric-content">
              <div class="metric-number" v-loading="loading.metrics">
                {{ formatNumber(metrics.totalBorrows) }}
              </div>
              <div class="metric-label">总借阅量</div>
              <div class="metric-change positive" v-if="metrics.borrowsGrowth > 0">
                <el-icon><CaretTop /></el-icon>
                +{{ metrics.borrowsGrowth }}
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card current-borrows">
            <div class="metric-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="metric-content">
              <div class="metric-number" v-loading="loading.metrics">
                {{ formatNumber(metrics.currentBorrows) }}
              </div>
              <div class="metric-label">在借图书</div>
              <div class="metric-ratio">
                {{ ((metrics.currentBorrows / metrics.totalBooks) * 100).toFixed(1) }}%
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 图表区域 -->
    <div class="charts-section">
      <el-row :gutter="20">
        <!-- 借阅趋势图 -->
        <el-col :span="24">
          <div class="chart-card">
            <div class="card-header">
              <div class="card-title">
                <el-icon><TrendCharts /></el-icon>
                借阅趋势分析
              </div>
              <div class="card-actions">
                <el-radio-group v-model="trendPeriod" @change="fetchTrendData" size="small">
                  <el-radio-button value="week">最近7天</el-radio-button>
                  <el-radio-button value="month">最近30天</el-radio-button>
                  <el-radio-button value="quarter">最近3个月</el-radio-button>
                </el-radio-group>
              </div>
            </div>
            <div class="chart-content">
              <div
                ref="trendChartRef"
                class="chart-container"
                v-loading="loading.trend"
              ></div>
            </div>
          </div>
        </el-col>


      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <!-- 热门图书排行 -->
        <el-col :span="12">
          <div class="chart-card">
            <div class="card-header">
              <div class="card-title">
                <el-icon><Trophy /></el-icon>
                热门图书排行
              </div>
              <div class="card-actions">
                <el-button link @click="viewAllPopular">查看全部</el-button>
              </div>
            </div>
            <div class="chart-content">
              <div class="ranking-list" v-loading="loading.popular">
                <div
                  v-for="(book, index) in popularBooks"
                  :key="book.id"
                  class="ranking-item"
                >
                  <div class="rank-number" :class="getRankClass(index)">
                    {{ index + 1 }}
                  </div>
                  <div class="book-info">
                    <div class="book-title">{{ book.title }}</div>
                    <div class="book-author">{{ book.author }}</div>
                  </div>
                  <div class="borrow-count">
                    <span class="count">{{ book.borrowCount }}</span>
                    <span class="label">次借阅</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-col>

        <!-- 用户活跃度 -->
        <el-col :span="12">
          <div class="chart-card">
            <div class="card-header">
              <div class="card-title">
                <el-icon><Avatar /></el-icon>
                用户活跃度统计
              </div>
            </div>
            <div class="chart-content">
              <div class="activity-stats" v-loading="loading.activity">
                <div class="activity-item">
                  <div class="activity-icon active">
                    <el-icon><User /></el-icon>
                  </div>
                  <div class="activity-info">
                    <div class="activity-label">活跃用户</div>
                    <div class="activity-number">{{ userStats.activeUsers }}</div>
                    <div class="activity-desc">本月有借阅行为</div>
                  </div>
                </div>
                
                <div class="activity-item">
                  <div class="activity-icon new">
                    <el-icon><UserFilled /></el-icon>
                  </div>
                  <div class="activity-info">
                    <div class="activity-label">新注册用户</div>
                    <div class="activity-number">{{ userStats.newUsers }}</div>
                    <div class="activity-desc">本月新增</div>
                  </div>
                </div>
                
                <div class="activity-item">
                  <div class="activity-icon frequent">
                    <el-icon><Star /></el-icon>
                  </div>
                  <div class="activity-info">
                    <div class="activity-label">高频用户</div>
                    <div class="activity-number">{{ userStats.frequentUsers }}</div>
                    <div class="activity-desc">月借阅5次以上</div>
                  </div>
                </div>
              </div>
              
              <!-- 用户类型分布 -->
              <div class="user-distribution">
                <div class="distribution-title">用户类型分布</div>
                <div class="distribution-chart">
                  <div
                    v-for="type in userTypeDistribution"
                    :key="type.name"
                    class="distribution-bar"
                  >
                    <div class="bar-label">{{ type.name }}</div>
                    <div class="bar-container">
                      <div
                        class="bar-fill"
                        :class="type.class"
                        :style="{ width: type.percentage + '%' }"
                      ></div>
                      <span class="bar-text">{{ type.count }} ({{ type.percentage }}%)</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 实时动态 -->
    <div class="activity-section">
      <div class="section-card">
        <div class="card-header">
          <div class="card-title">
            <el-icon><Bell /></el-icon>
            实时动态
          </div>
          <div class="card-actions">
            <el-button link @click="viewAllActivities">查看全部</el-button>
          </div>
        </div>
        <div class="card-content">
          <el-timeline class="activity-timeline" v-loading="loading.activities">
            <el-timeline-item
              v-for="activity in recentActivities"
              :key="activity.id"
              :timestamp="formatRelativeTime(activity.time)"
              :type="getActivityType(activity.type)"
              :size="activity.important ? 'large' : 'normal'"
            >
              <div class="timeline-content">
                <div class="activity-text">
                  <span class="user-name">{{ activity.userName }}</span>
                  {{ activity.action }}
                  <span class="book-name">《{{ activity.bookTitle }}》</span>
                </div>
                <div class="activity-meta" v-if="activity.extra">
                  {{ activity.extra }}
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import statisticsApi from '@/api/statistics'
import {
  DataAnalysis,
  Refresh,
  Download,
  Reading,
  User,
  Document,
  Clock,
  TrendCharts,
  Trophy,
  Avatar,
  UserFilled,
  Star,
  Bell,
  CaretTop
} from '@element-plus/icons-vue'

const router = useRouter()

// 响应式数据
const dateRange = ref([])
const trendPeriod = ref('month')
const trendChartRef = ref()

// 加载状态
const loading = reactive({
  metrics: false,
  trend: false,
  popular: false,
  activity: false,
  activities: false
})

// 核心指标数据
const metrics = ref({
  totalBooks: 0,
  booksGrowth: 0,
  totalUsers: 0,
  usersGrowth: 0,
  totalBorrows: 0,
  borrowsGrowth: 0,
  currentBorrows: 0
})

// 热门图书数据
const popularBooks = ref([])

// 用户统计数据
const userStats = ref({
  activeUsers: 0,
  newUsers: 0,
  frequentUsers: 0
})

// 用户类型分布
const userTypeDistribution = ref([])

// 实时动态
const recentActivities = ref([])

// 图表实例
let trendChart = null

// 方法
const fetchMetrics = async () => {
  loading.metrics = true
  try {
    const res = await statisticsApi.getDashboardStats()
    if (res.code === 200 && res.data) {
      const data = res.data
      const metricsData = data.metrics || data
      
      metrics.value = {
        totalBooks: metricsData.totalBooks || 0,
        booksGrowth: metricsData.booksGrowth || 0,
        totalUsers: metricsData.totalUsers || 0,
        usersGrowth: metricsData.usersGrowth || 0,
        totalBorrows: metricsData.totalBorrows || 0,
        borrowsGrowth: metricsData.borrowsGrowth || 0,
        currentBorrows: metricsData.currentBorrows || 0
      }
      
      // 更新热门图书
      if (data.popularBooks) {
        popularBooks.value = data.popularBooks.slice(0, 5)
      }
      
      // 更新用户统计
      if (data.userActivity) {
        userStats.value = {
          activeUsers: data.userActivity.activeUsers || 0,
          newUsers: data.userActivity.newUsers || 0,
          frequentUsers: data.userActivity.frequentUsers || 0
        }
        
        // 更新用户类型分布
        if (data.userActivity.userTypeStats) {
          userTypeDistribution.value = data.userActivity.userTypeStats.map(item => ({
            name: item.userType === 'STUDENT' ? '学生' : item.userType === 'TEACHER' ? '教师' : '管理员',
            count: item.count,
            percentage: Math.round(item.percentage),
            class: item.userType.toLowerCase()
          }))
        }
      }
      
      // 更新最近活动
      if (data.recentActivities) {
        recentActivities.value = data.recentActivities.map(item => ({
          id: item.id,
          userName: item.userRealName || item.userName,
          action: item.action,
          bookTitle: item.bookTitle,
          time: new Date(item.time),
          type: item.action === '借阅了' ? 'borrow' : item.action === '归还了' ? 'return' : 'renew'
        }))
      }
    }
  } catch (error) {
    console.error('获取统计指标失败:', error)
    ElMessage.error('获取统计指标失败')
  } finally {
    loading.metrics = false
  }
}

const fetchTrendData = async () => {
  loading.trend = true
  try {
    const periodMap = { 'week': 'WEEKLY', 'month': 'MONTHLY', 'quarter': 'QUARTERLY' }
    const response = await statisticsApi.getBorrowTrends({
      period: periodMap[trendPeriod.value] || 'MONTHLY'
    })
    if (response.code === 200 && response.data) {
      const trendData = response.data
      const dates = trendData.map(item => item.date || item.label || '')
      const borrows = trendData.map(item => item.borrowCount || item.borrows || 0)
      const returns = trendData.map(item => item.returnCount || item.returns || 0)
      updateTrendChart({ dates, borrows, returns })
    } else {
      updateTrendChart(generateFallbackTrendData())
    }
  } catch (error) {
    console.error('获取趋势数据失败:', error)
    updateTrendChart(generateFallbackTrendData())
  } finally {
    loading.trend = false
  }
}

const generateFallbackTrendData = () => {
  const days = trendPeriod.value === 'week' ? 7 : 
                trendPeriod.value === 'month' ? 30 : 90
  const dates = []
  const borrows = []
  const returns = []
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }))
    borrows.push(0)
    returns.push(0)
  }
  return { dates, borrows, returns }
}

const updateTrendChart = (data) => {
  if (!trendChart) return
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['借阅量', '归还量'],
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.dates,
      axisLine: {
        lineStyle: {
          color: '#E4E7ED'
        }
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#E4E7ED'
        }
      },
      splitLine: {
        lineStyle: {
          color: '#F5F7FA'
        }
      }
    },
    series: [
      {
        name: '借阅量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        data: data.borrows,
        itemStyle: {
          color: '#409EFF'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ]
          }
        }
      },
      {
        name: '归还量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        data: data.returns,
        itemStyle: {
          color: '#67C23A'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
            ]
          }
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}



const initCharts = () => {
  nextTick(() => {
    if (trendChartRef.value) {
      trendChart = echarts.init(trendChartRef.value)
      fetchTrendData()
    }
    
    // 响应式调整
    window.addEventListener('resize', handleResize)
  })
}

const handleResize = () => {
  if (trendChart) {
    trendChart.resize()
  }
}

const handleDateChange = (dates) => {
  if (dates) {
    ElMessage.success('日期范围已更新')
    refreshData()
  }
}

const refreshData = () => {
  fetchMetrics()
  fetchTrendData()
}

const exportReport = async () => {
  try {
    const response = await statisticsApi.exportReport({
      reportType: 'overview',
      format: 'excel',
      period: trendPeriod.value
    })
    if (response instanceof Blob || (response && response.data instanceof Blob)) {
      const blob = response instanceof Blob ? response : response.data
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `统计报告_${new Date().toISOString().slice(0,10)}.xlsx`
      a.click()
      URL.revokeObjectURL(url)
      ElMessage.success('报告导出成功')
    } else {
      ElMessage.warning('导出数据格式异常')
    }
  } catch (error) {
    console.error('报告导出失败:', error)
    ElMessage.error('报告导出失败')
  }
}

const viewAllPopular = () => {
  router.push('/statistics/books')
}

const viewAllActivities = () => {
  router.push('/borrow/records')
}

const formatNumber = (num) => {
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

const formatRelativeTime = (date) => {
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN')
}

const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

const getActivityType = (type) => {
  const typeMap = {
    'borrow': 'primary',
    'return': 'success',
    'renew': 'warning',
    'reserve': 'info'
  }
  return typeMap[type] || 'primary'
}

// 生命周期
onMounted(() => {
  fetchMetrics()
  initCharts()
})

onUnmounted(() => {
  if (trendChart) {
    trendChart.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.statistics-overview-container {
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
    align-items: center;
    
    :deep(.el-button) {
      @include button-hover;
    }
  }
}

// 核心指标卡片
.metrics-section {
  margin-bottom: $spacing-lg;
  
  .metric-card {
    display: flex;
    align-items: center;
    gap: $spacing-lg;
    padding: $spacing-xl;
    background: white;
    border-radius: $border-radius-large;
    box-shadow: $box-shadow-base;
    border-left: 4px solid transparent;
    transition: $transition-base;
    height: 120px;
    
    &:hover {
      @include shadow-level(2);
      transform: translateY(-2px);
    }
    
    .metric-icon {
      width: 64px;
      height: 64px;
      border-radius: 50%;
      @include vertical-center;
      color: white;
      font-size: 28px;
      flex-shrink: 0;
    }
    
    .metric-content {
      flex: 1;
      
      .metric-number {
        font-size: 32px;
        font-weight: 700;
        color: $text-color-primary;
        line-height: 1;
        margin-bottom: $spacing-xs;
      }
      
      .metric-label {
        font-size: $font-size-base;
        color: $text-color-secondary;
        margin-bottom: $spacing-xs;
      }
      
      .metric-change {
        display: flex;
        align-items: center;
        gap: 2px;
        font-size: $font-size-small;
        font-weight: 500;
        
        &.positive {
          color: $success-color;
        }
        
        &.negative {
          color: $danger-color;
        }
      }
      
      .metric-ratio {
        font-size: $font-size-small;
        color: $text-color-secondary;
      }
    }
    
    &.total-books {
      border-left-color: $primary-color;
      .metric-icon { background: $primary-color; }
    }
    
    &.total-users {
      border-left-color: $success-color;
      .metric-icon { background: $success-color; }
    }
    
    &.total-borrows {
      border-left-color: $warning-color;
      .metric-icon { background: $warning-color; }
    }
    
    &.current-borrows {
      border-left-color: $info-color;
      .metric-icon { background: $info-color; }
    }
  }
}

// 图表区域
.charts-section {
  margin-bottom: $spacing-lg;
  
  .chart-card {
    background: white;
    border-radius: $border-radius-large;
    @include card-style(0, $border-radius-large);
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
        gap: $spacing-sm;
        font-size: $font-size-medium;
        font-weight: 600;
        color: $text-color-primary;
        
        .el-icon {
          color: $primary-color;
        }
      }
      
      .card-actions {
        :deep(.el-radio-group) {
          .el-radio-button__inner {
            font-size: $font-size-small;
            padding: 6px 12px;
          }
        }
      }
    }
    
    .chart-content {
      flex: 1;
      padding: $spacing-md;
      
      .chart-container {
        width: 100%;
        height: 100%;
      }
    }
    
    // 排行榜样式
    .ranking-list {
      .ranking-item {
        display: flex;
        align-items: center;
        gap: $spacing-md;
        padding: $spacing-md;
        border-radius: $border-radius-base;
        transition: $transition-base;
        
        &:hover {
          background: $background-color-light;
        }
        
        .rank-number {
          width: 32px;
          height: 32px;
          border-radius: 50%;
          @include vertical-center;
          font-weight: 700;
          color: white;
          background: $text-color-placeholder;
          
          &.gold {
            background: linear-gradient(135deg, #FFD700, #FFA500);
          }
          
          &.silver {
            background: linear-gradient(135deg, #C0C0C0, #A0A0A0);
          }
          
          &.bronze {
            background: linear-gradient(135deg, #CD7F32, #B87333);
          }
        }
        
        .book-info {
          flex: 1;
          
          .book-title {
            font-weight: 500;
            color: $text-color-primary;
            margin-bottom: 2px;
            @include ellipsis;
          }
          
          .book-author {
            font-size: $font-size-small;
            color: $text-color-secondary;
            @include ellipsis;
          }
        }
        
        .borrow-count {
          text-align: right;
          
          .count {
            font-size: $font-size-large;
            font-weight: 600;
            color: $primary-color;
          }
          
          .label {
            font-size: $font-size-small;
            color: $text-color-secondary;
          }
        }
      }
    }
    
    // 活跃度统计样式
    .activity-stats {
      margin-bottom: $spacing-lg;
      
      .activity-item {
        display: flex;
        align-items: center;
        gap: $spacing-md;
        padding: $spacing-md;
        border-radius: $border-radius-base;
        transition: $transition-base;
        
        &:hover {
          background: $background-color-light;
        }
        
        .activity-icon {
          width: 48px;
          height: 48px;
          border-radius: 50%;
          @include vertical-center;
          color: white;
          font-size: 20px;
          
          &.active {
            background: $success-color;
          }
          
          &.new {
            background: $primary-color;
          }
          
          &.frequent {
            background: $warning-color;
          }
        }
        
        .activity-info {
          .activity-label {
            font-weight: 500;
            color: $text-color-secondary;
            margin-bottom: 2px;
          }
          
          .activity-number {
            font-size: 24px;
            font-weight: 700;
            color: $text-color-primary;
            margin-bottom: 2px;
          }
          
          .activity-desc {
            font-size: $font-size-small;
            color: $text-color-placeholder;
          }
        }
      }
    }
    
    // 用户分布图表
    .user-distribution {
      .distribution-title {
        font-weight: 600;
        color: $text-color-primary;
        margin-bottom: $spacing-md;
        text-align: center;
      }
      
      .distribution-chart {
        .distribution-bar {
          margin-bottom: $spacing-md;
          
          .bar-label {
            font-size: $font-size-small;
            color: $text-color-secondary;
            margin-bottom: $spacing-xs;
          }
          
          .bar-container {
            position: relative;
            height: 24px;
            background: $border-color-extra-light;
            border-radius: 12px;
            overflow: hidden;
            
            .bar-fill {
              height: 100%;
              border-radius: 12px;
              transition: width 0.8s ease;
              
              &.student {
                background: $primary-color;
              }
              
              &.teacher {
                background: $success-color;
              }
              
              &.admin {
                background: $warning-color;
              }
            }
            
            .bar-text {
              position: absolute;
              right: $spacing-sm;
              top: 50%;
              transform: translateY(-50%);
              font-size: $font-size-small;
              color: $text-color-secondary;
              font-weight: 500;
            }
          }
        }
      }
    }
  }
}

// 实时动态区域
.activity-section {
  .section-card {
    background: white;
    border-radius: $border-radius-large;
    @include card-style(0, $border-radius-large);
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: $spacing-lg $spacing-lg $spacing-md;
      border-bottom: 1px solid $border-color-extra-light;
      
      .card-title {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        font-size: $font-size-medium;
        font-weight: 600;
        color: $text-color-primary;
        
        .el-icon {
          color: $primary-color;
        }
      }
    }
    
    .card-content {
      padding: $spacing-lg;
      
      .activity-timeline {
        .timeline-content {
          .activity-text {
            color: $text-color-primary;
            margin-bottom: $spacing-xs;
            
            .user-name {
              font-weight: 500;
              color: $primary-color;
            }
            
            .book-name {
              font-weight: 500;
              color: $text-color-primary;
            }
          }
          
          .activity-meta {
            font-size: $font-size-small;
            color: $text-color-secondary;
          }
        }
      }
    }
  }
}

// 响应式适配
@include respond-to(desktop) {
  .metrics-section {
    :deep(.el-col) {
      margin-bottom: $spacing-md;
    }
  }
  
  .charts-section {
    :deep(.el-col) {
      margin-bottom: $spacing-md;
    }
  }
}

@include respond-to(tablet) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: $spacing-md;
  }
  
  .metric-card {
    height: auto !important;
    padding: $spacing-md !important;
    
    .metric-icon {
      width: 48px !important;
      height: 48px !important;
      font-size: 20px !important;
    }
    
    .metric-number {
      font-size: 24px !important;
    }
  }
  
  .chart-card {
    height: 300px !important;
  }
}

@include respond-to(mobile) {
  .metric-card {
    flex-direction: column !important;
    text-align: center;
    gap: $spacing-sm !important;
  }
  
  .ranking-item {
    flex-direction: column !important;
    text-align: center;
  }
  
  .activity-item {
    flex-direction: column !important;
    text-align: center;
  }
}
</style>
