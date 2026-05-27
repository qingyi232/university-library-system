<template>
  <div class="book-statistics-container">
    <!-- 统计卡片 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><Reading /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.totalBooks }}</div>
              <div class="stat-label">图书总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card available">
            <div class="stat-icon">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.availableBooks }}</div>
              <div class="stat-label">可借图书</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card borrowed">
            <div class="stat-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.borrowedBooks }}</div>
              <div class="stat-label">已借图书</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card overdue">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.overdueBooks }}</div>
              <div class="stat-label">逾期图书</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-row :gutter="20">
      <!-- 图书分类分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <h3>图书分类分布</h3>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 借阅量趋势 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <h3>借阅量趋势</h3>
          </template>
          <div ref="borrowTrendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="bottom-row">
      <!-- 热门图书排行 -->
      <el-col :span="12">
        <el-card class="rank-card">
          <template #header>
            <h3>热门图书排行</h3>
          </template>
          <div class="rank-list">
            <div v-for="(book, index) in hotBooks" :key="book.id" class="rank-item">
              <div class="rank-badge" :class="`rank-${index + 1}`">{{ index + 1 }}</div>
              <div class="book-info">
                <div class="book-title">{{ book.title }}</div>
                <div class="book-author">{{ book.author }}</div>
              </div>
              <div class="borrow-count">{{ book.borrowCount }}次</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 新增图书 -->
      <el-col :span="12">
        <el-card class="new-books-card">
          <template #header>
            <h3>最新入库图书</h3>
          </template>
          <div class="new-books-list">
            <div v-for="book in newBooks" :key="book.id" class="new-book-item">
              <div class="book-cover">
                <img :src="book.cover || '/placeholder-book.png'" :alt="book.title" />
              </div>
              <div class="book-details">
                <div class="book-title">{{ book.title }}</div>
                <div class="book-author">{{ book.author }}</div>
                <div class="book-date">{{ formatDate(book.addDate) }}</div>
              </div>
              <el-tag :type="getStatusTagType(book.status)" size="small">
                {{ getStatusText(book.status) }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Reading, Check, Document, Warning } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import statisticsApi from '@/api/statistics'

// 图表引用
const categoryChartRef = ref(null)
const borrowTrendChartRef = ref(null)
const loading = ref(false)

// 统计数据
const statistics = ref({
  totalBooks: 0,
  availableBooks: 0,
  borrowedBooks: 0,
  overdueBooks: 0
})

// 热门图书
const hotBooks = ref([])

// 新增图书
const newBooks = ref([])

// 加载统计数据
const loadStatistics = async () => {
  loading.value = true
  try {
    const res = await statisticsApi.getDashboardStats()
    if (res.code === 200 && res.data) {
      const data = res.data
      const metrics = data.metrics || data
      
      statistics.value = {
        totalBooks: metrics.totalBooks || 0,
        availableBooks: (metrics.totalBooks || 0) - (metrics.currentBorrows || 0),
        borrowedBooks: metrics.currentBorrows || 0,
        overdueBooks: 0 // 需要单独接口
      }
      
      // 加载热门图书
      if (data.popularBooks) {
        hotBooks.value = data.popularBooks.slice(0, 8)
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 初始化分类分布图表
const initCategoryChart = () => {
  const chart = echarts.init(categoryChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '20',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 4250, name: '计算机科学' },
          { value: 3580, name: '文学艺术' },
          { value: 2890, name: '自然科学' },
          { value: 2340, name: '社会科学' },
          { value: 1980, name: '工程技术' },
          { value: 1390, name: '其他' }
        ]
      }
    ]
  }
  chart.setOption(option)
}

// 初始化借阅趋势图表
const initBorrowTrendChart = () => {
  const chart = echarts.init(borrowTrendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['借阅量', '归还量']
    },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '借阅量',
        data: [820, 932, 901, 934, 1290, 1330, 1320, 1450, 1200, 1100, 950, 890],
        type: 'line',
        smooth: true,
        itemStyle: {
          color: '#409EFF'
        },
        areaStyle: {
          opacity: 0.3
        }
      },
      {
        name: '归还量',
        data: [780, 890, 850, 920, 1250, 1280, 1290, 1380, 1150, 1050, 920, 850],
        type: 'line',
        smooth: true,
        itemStyle: {
          color: '#67C23A'
        },
        areaStyle: {
          opacity: 0.3
        }
      }
    ]
  }
  chart.setOption(option)
}

// 工具方法
const formatDate = (date) => {
  return dayjs(date).format('MM-DD')
}

const getStatusTagType = (status) => {
  const statusTypes = {
    'available': 'success',
    'processing': 'warning',
    'maintenance': 'info'
  }
  return statusTypes[status] || 'info'
}

const getStatusText = (status) => {
  const statusTexts = {
    'available': '可借阅',
    'processing': '处理中',
    'maintenance': '维护中'
  }
  return statusTexts[status] || status
}

// 初始化
onMounted(() => {
  loadStatistics()
  nextTick(() => {
    initCategoryChart()
    initBorrowTrendChart()
  })
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.book-statistics-container {
  padding: $spacing-lg;
}

.stats-section {
  margin-bottom: $spacing-lg;
  
  .stat-card {
    background: white;
    border-radius: $border-radius-base;
    padding: $spacing-lg;
    box-shadow: $box-shadow-light;
    display: flex;
    align-items: center;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: $box-shadow-hover;
    }
    
    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 50%;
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
        font-size: 24px;
        font-weight: 600;
        margin-bottom: 4px;
      }
      
      .stat-label {
        color: $text-color-secondary;
        font-size: $font-size-small;
      }
    }
    
    &.total {
      .stat-icon {
        background: rgba($primary-color, 0.15);
        color: $primary-color;
      }
      .stat-number {
        color: $primary-color;
      }
    }
    
    &.available {
      .stat-icon {
        background: rgba($success-color, 0.15);
        color: $success-color;
      }
      .stat-number {
        color: $success-color;
      }
    }
    
    &.borrowed {
      .stat-icon {
        background: rgba($warning-color, 0.15);
        color: $warning-color;
      }
      .stat-number {
        color: $warning-color;
      }
    }
    
    &.overdue {
      .stat-icon {
        background: rgba($danger-color, 0.15);
        color: $danger-color;
      }
      .stat-number {
        color: $danger-color;
      }
    }
  }
}

.chart-card {
  @include card-style;
  margin-bottom: $spacing-lg;
  
  .chart-container {
    height: 300px;
  }
}

.bottom-row {
  .rank-card, .new-books-card {
    @include card-style;
    height: 400px;
    
    .rank-list, .new-books-list {
      max-height: 320px;
      overflow-y: auto;
    }
  }
}

.rank-list {
  .rank-item {
    display: flex;
    align-items: center;
    padding: $spacing-md 0;
    border-bottom: 1px solid $border-color-extra-light;
    
    &:last-child {
      border-bottom: none;
    }
    
    .rank-badge {
      width: 24px;
      height: 24px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: $font-size-small;
      font-weight: 600;
      color: white;
      margin-right: $spacing-md;
      
      &.rank-1 {
        background: #FFD700;
      }
      
      &.rank-2 {
        background: #C0C0C0;
      }
      
      &.rank-3 {
        background: #CD7F32;
      }
      
      &:not(.rank-1):not(.rank-2):not(.rank-3) {
        background: $text-color-placeholder;
      }
    }
    
    .book-info {
      flex: 1;
      
      .book-title {
        font-weight: 500;
        color: $text-color-primary;
        @include ellipsis;
      }
      
      .book-author {
        color: $text-color-secondary;
        font-size: $font-size-small;
        margin-top: 2px;
        @include ellipsis;
      }
    }
    
    .borrow-count {
      color: $primary-color;
      font-weight: 600;
      font-size: $font-size-small;
    }
  }
}

.new-books-list {
  .new-book-item {
    display: flex;
    align-items: center;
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
    
    .book-details {
      flex: 1;
      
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
      
      .book-date {
        color: $text-color-placeholder;
        font-size: $font-size-extra-small;
      }
    }
  }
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
