<template>
  <div class="user-statistics-container">
    <!-- 统计卡片 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><UserFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.totalUsers }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card active">
            <div class="stat-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.activeUsers }}</div>
              <div class="stat-label">活跃用户</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card new">
            <div class="stat-icon">
              <el-icon><Plus /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.newUsers }}</div>
              <div class="stat-label">新增用户</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card disabled">
            <div class="stat-icon">
              <el-icon><Lock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.disabledUsers }}</div>
              <div class="stat-label">禁用用户</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-row :gutter="20">
      <!-- 用户角色分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <h3>用户角色分布</h3>
          </template>
          <div ref="roleChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 用户注册趋势 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <h3>用户注册趋势</h3>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="bottom-row">
      <!-- 活跃用户排行 -->
      <el-col :span="8">
        <el-card class="rank-card">
          <template #header>
            <h3>活跃用户排行</h3>
          </template>
          <div class="rank-list">
            <div v-for="(user, index) in activeUserRank" :key="user.id" class="rank-item">
              <div class="rank-badge" :class="`rank-${index + 1}`">{{ index + 1 }}</div>
              <div class="user-info">
                <div class="username">{{ user.username }}</div>
                <div class="real-name">{{ user.realName }}</div>
              </div>
              <div class="activity-score">{{ user.activityScore }}分</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 最近登录用户 -->
      <el-col :span="8">
        <el-card class="recent-card">
          <template #header>
            <h3>最近登录用户</h3>
          </template>
          <div class="recent-list">
            <div v-for="user in recentLoginUsers" :key="user.id" class="recent-item">
              <el-avatar :src="user.avatar" :size="32">{{ user.realName?.charAt(0) }}</el-avatar>
              <div class="user-details">
                <div class="username">{{ user.username }}</div>
                <div class="login-time">{{ formatTime(user.lastLoginTime) }}</div>
              </div>
              <el-tag :type="getStatusTagType(user.status)" size="small">
                {{ getStatusText(user.status) }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 用户分布统计 -->
      <el-col :span="8">
        <el-card class="distribution-card">
          <template #header>
            <h3>部门分布</h3>
          </template>
          <div class="distribution-list">
            <div v-for="dept in departmentStats" :key="dept.name" class="distribution-item">
              <div class="dept-name">{{ dept.name }}</div>
              <div class="dept-progress">
                <el-progress 
                  :percentage="dept.percentage" 
                  :color="dept.color"
                  :show-text="false"
                  :stroke-width="8"
                />
              </div>
              <div class="dept-count">{{ dept.count }}人</div>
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
import { UserFilled, User, Plus, Lock } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import statisticsApi from '@/api/statistics'

// 图表引用
const roleChartRef = ref(null)
const trendChartRef = ref(null)
const loading = ref(false)

// 统计数据
const statistics = ref({
  totalUsers: 0,
  activeUsers: 0,
  newUsers: 0,
  disabledUsers: 0
})

// 活跃用户排行
const activeUserRank = ref([])

// 最近登录用户
const recentLoginUsers = ref([])

// 部门统计
const departmentStats = ref([])

// 加载统计数据
const loadStatistics = async () => {
  loading.value = true
  try {
    const res = await statisticsApi.getDashboardStats()
    if (res.code === 200 && res.data) {
      const data = res.data
      const metrics = data.metrics || data
      const userActivity = data.userActivity || {}
      
      statistics.value = {
        totalUsers: metrics.totalUsers || 0,
        activeUsers: userActivity.activeUsers || 0,
        newUsers: userActivity.newUsers || 0,
        disabledUsers: 0 // 需要单独接口
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 初始化角色分布图表
const initRoleChart = () => {
  if (!roleChartRef.value) return
  const chart = echarts.init(roleChartRef.value)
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
        radius: '50%',
        data: [
          { value: 5, name: '管理员' },
          { value: 25, name: '图书馆员' },
          { value: 156, name: '教师' },
          { value: 1070, name: '学生' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  chart.setOption(option)
}

// 初始化注册趋势图表
const initTrendChart = () => {
  if (!trendChartRef.value) return
  const chart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: [120, 132, 101, 134, 90, 230],
        type: 'line',
        smooth: true,
        itemStyle: {
          color: '#409EFF'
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
const formatTime = (time) => {
  const now = dayjs()
  const target = dayjs(time)
  const diff = now.diff(target, 'minute')
  
  if (diff < 1) return '刚刚'
  if (diff < 60) return `${diff}分钟前`
  if (diff < 1440) return `${Math.floor(diff / 60)}小时前`
  return target.format('MM-DD HH:mm')
}

const getStatusTagType = (status) => {
  const statusTypes = {
    'online': 'success',
    'offline': 'info',
    'busy': 'warning',
    'away': 'danger'
  }
  return statusTypes[status] || 'info'
}

const getStatusText = (status) => {
  const statusTexts = {
    'online': '在线',
    'offline': '离线',
    'busy': '忙碌',
    'away': '离开'
  }
  return statusTexts[status] || status
}

// 初始化
onMounted(() => {
  loadStatistics()
  nextTick(() => {
    initRoleChart()
    initTrendChart()
  })
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.user-statistics-container {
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
    
    &.active {
      .stat-icon {
        background: rgba($success-color, 0.15);
        color: $success-color;
      }
      .stat-number {
        color: $success-color;
      }
    }
    
    &.new {
      .stat-icon {
        background: rgba($warning-color, 0.15);
        color: $warning-color;
      }
      .stat-number {
        color: $warning-color;
      }
    }
    
    &.disabled {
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
  .rank-card, .recent-card, .distribution-card {
    @include card-style;
    height: 400px;
    
    .rank-list, .recent-list, .distribution-list {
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
    
    .user-info {
      flex: 1;
      
      .username {
        font-weight: 500;
        color: $text-color-primary;
      }
      
      .real-name {
        color: $text-color-secondary;
        font-size: $font-size-small;
      }
    }
    
    .activity-score {
      color: $primary-color;
      font-weight: 600;
    }
  }
}

.recent-list {
  .recent-item {
    display: flex;
    align-items: center;
    padding: $spacing-md 0;
    border-bottom: 1px solid $border-color-extra-light;
    
    &:last-child {
      border-bottom: none;
    }
    
    .user-details {
      flex: 1;
      margin-left: $spacing-md;
      
      .username {
        font-weight: 500;
        color: $text-color-primary;
      }
      
      .login-time {
        color: $text-color-secondary;
        font-size: $font-size-small;
      }
    }
  }
}

.distribution-list {
  .distribution-item {
    display: flex;
    align-items: center;
    padding: $spacing-md 0;
    
    .dept-name {
      width: 80px;
      font-size: $font-size-small;
      color: $text-color-primary;
    }
    
    .dept-progress {
      flex: 1;
      margin: 0 $spacing-md;
    }
    
    .dept-count {
      width: 40px;
      text-align: right;
      font-size: $font-size-small;
      color: $text-color-secondary;
    }
  }
}
</style>
