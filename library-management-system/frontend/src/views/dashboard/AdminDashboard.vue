<template>
  <div class="admin-dashboard">
    <!-- 管理员专用标题 -->
    <div class="dashboard-header">
      <h1 class="dashboard-title">
        <el-icon><Setting /></el-icon>
        系统管理员控制台
      </h1>
      <p class="dashboard-subtitle">全面管理高校图书馆系统</p>
    </div>

    <!-- 关键数据统计 -->
    <div class="stats-grid">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total-books">
            <div class="stat-icon">
              <el-icon><Reading /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.totalBooks }}</div>
              <div class="stat-label">图书总数</div>
              <div class="stat-change">
                <span class="increase">+{{ statistics.newBooksThisMonth }}</span>
                本月新增
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card total-users">
            <div class="stat-icon">
              <el-icon><UserFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.totalUsers }}</div>
              <div class="stat-label">注册用户</div>
              <div class="stat-change">
                <span class="increase">+{{ statistics.newUsersThisMonth }}</span>
                本月新增
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card active-borrows">
            <div class="stat-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.activeBorrows }}</div>
              <div class="stat-label">在借图书</div>
              <div class="stat-change">
                <span class="neutral">借阅率</span>
                {{ (statistics.borrowRate * 100).toFixed(1) }}%
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card overdue-books">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ statistics.overdueBooks }}</div>
              <div class="stat-label">逾期图书</div>
              <div class="stat-change">
                <span class="decrease">罚金总额</span>
                ¥{{ statistics.totalFines }}
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 管理功能区 -->
    <el-row :gutter="20" class="management-section">
      <!-- 用户管理 -->
      <el-col :span="8">
        <el-card class="management-card">
          <template #header>
            <div class="card-header">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </div>
          </template>
          <div class="management-content">
            <div class="quick-stats">
              <div class="quick-stat">
                <span class="label">管理员</span>
                <span class="value">{{ userStats.admins }}</span>
              </div>
              <div class="quick-stat">
                <span class="label">教师</span>
                <span class="value">{{ userStats.teachers }}</span>
              </div>
              <div class="quick-stat">
                <span class="label">学生</span>
                <span class="value">{{ userStats.students }}</span>
              </div>
            </div>
            <div class="action-buttons">
              <el-button type="primary" @click="$router.push('/users/list')">
                <el-icon><Plus /></el-icon>
                管理用户
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 图书管理 -->
      <el-col :span="8">
        <el-card class="management-card">
          <template #header>
            <div class="card-header">
              <el-icon><Reading /></el-icon>
              <span>图书管理</span>
            </div>
          </template>
          <div class="management-content">
            <div class="quick-stats">
              <div class="quick-stat">
                <span class="label">可借</span>
                <span class="value">{{ bookStats.available }}</span>
              </div>
              <div class="quick-stat">
                <span class="label">在借</span>
                <span class="value">{{ bookStats.borrowed }}</span>
              </div>
              <div class="quick-stat">
                <span class="label">逾期</span>
                <span class="value text-danger">{{ bookStats.overdue }}</span>
              </div>
            </div>
            <div class="action-buttons">
              <el-button type="success" @click="$router.push('/books')">
                <el-icon><Plus /></el-icon>
                管理图书
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 系统监控 -->
      <el-col :span="8">
        <el-card class="management-card">
          <template #header>
            <div class="card-header">
              <el-icon><Monitor /></el-icon>
              <span>系统监控</span>
            </div>
          </template>
          <div class="management-content">
            <div class="system-info">
              <div class="info-item">
                <span class="label">系统版本</span>
                <span class="value">v1.0.0</span>
              </div>
              <div class="info-item">
                <span class="label">数据库状态</span>
                <span class="value text-success">正常</span>
              </div>
              <div class="info-item">
                <span class="label">在线用户</span>
                <span class="value">{{ systemStats.onlineUsers }}</span>
              </div>
            </div>
            <div class="action-buttons">
              <el-button type="info" @click="$router.push('/statistics')">
                <el-icon><DataAnalysis /></el-icon>
                系统统计
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待处理事项 -->
    <el-card class="pending-tasks-card">
      <template #header>
        <div class="card-header">
          <el-icon><Bell /></el-icon>
          <span>待处理事项</span>
        </div>
      </template>
      <div class="pending-tasks">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="task-list">
              <h4>紧急待处理</h4>
              <div class="task-item urgent" v-for="task in urgentTasks" :key="task.id">
                <el-icon><WarningFilled /></el-icon>
                <span>{{ task.message }}</span>
                <el-button type="text" size="small" @click="handleTask(task)">处理</el-button>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="task-list">
              <h4>一般待处理</h4>
              <div class="task-item normal" v-for="task in normalTasks" :key="task.id">
                <el-icon><InfoFilled /></el-icon>
                <span>{{ task.message }}</span>
                <el-button type="text" size="small" @click="handleTask(task)">处理</el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Setting, Reading, UserFilled, Document, Warning, User, Plus, 
  Monitor, DataAnalysis, Bell, WarningFilled, InfoFilled 
} from '@element-plus/icons-vue'
import statisticsApi from '@/api/statistics'

const router = useRouter()

// 统计数据
const statistics = reactive({
  totalBooks: 0,
  newBooksThisMonth: 0,
  totalUsers: 0,
  newUsersThisMonth: 0,
  activeBorrows: 0,
  borrowRate: 0,
  overdueBooks: 0,
  totalFines: 0
})

// 用户统计
const userStats = reactive({
  admins: 0,
  teachers: 0,
  students: 0
})

// 图书统计
const bookStats = reactive({
  available: 0,
  borrowed: 0,
  overdue: 0
})

// 系统统计
const systemStats = reactive({
  onlineUsers: 0
})

// 待处理任务
const urgentTasks = ref([])

const normalTasks = ref([])

// 处理任务
const handleTask = (task) => {
  switch(task.type) {
    case 'overdue':
      router.push('/borrow/overdue')
      break
    case 'user':
      router.push('/users/list')
      break
    case 'book':
      router.push('/books')
      break
    case 'security':
      router.push('/users/list')
      break
    case 'system':
      router.push('/statistics')
      break
    case 'report':
      router.push('/statistics')
      break
  }
}

// 获取统计数据
const fetchStatistics = async () => {
  try {
    console.log('AdminDashboard: 开始获取统计数据...')
    const response = await statisticsApi.getDashboardStats()
    console.log('AdminDashboard: API返回:', response)
    
    if (response.code === 200 && response.data) {
      const data = response.data
      console.log('AdminDashboard: 解析data:', data)
      
      // 后端返回的是OverviewResponse，包含metrics对象
      if (data.metrics) {
        console.log('AdminDashboard: metrics数据:', data.metrics)
        statistics.totalBooks = data.metrics.totalBooks || 0
        statistics.newBooksThisMonth = data.metrics.booksGrowth || 0
        statistics.totalUsers = data.metrics.totalUsers || 0
        statistics.newUsersThisMonth = data.metrics.usersGrowth || 0
        statistics.activeBorrows = data.metrics.currentBorrows || 0
        statistics.borrowRate = statistics.totalBooks > 0 ? statistics.activeBorrows / statistics.totalBooks : 0
        statistics.overdueBooks = 0 // 需要单独接口
        statistics.totalFines = 0 // 需要单独接口
        
        console.log('AdminDashboard: 更新后的statistics:', statistics)
      } else {
        console.error('AdminDashboard: metrics数据为空')
      }
      
      // 更新用户统计 - 从userActivity获取
      if (data.userActivity && data.userActivity.userTypeStats) {
        const userTypes = data.userActivity.userTypeStats
        userStats.admins = userTypes.find(t => t.userType === 'ADMIN')?.count || 0
        userStats.teachers = userTypes.find(t => t.userType === 'TEACHER')?.count || 0
        userStats.students = userTypes.find(t => t.userType === 'STUDENT')?.count || 0
        console.log('AdminDashboard: 用户统计:', userStats)
      }
      
      // 更新图书统计
      if (data.metrics) {
        bookStats.available = (data.metrics.totalBooks || 0) - (data.metrics.currentBorrows || 0)
        bookStats.borrowed = data.metrics.currentBorrows || 0
        bookStats.overdue = 0 // 需要单独接口
        console.log('AdminDashboard: 图书统计:', bookStats)
      }
      
      // 系统统计 - 暂时使用默认值
      systemStats.onlineUsers = 0
      
      // 待处理任务 - 暂时使用空数组
      urgentTasks.value = []
      normalTasks.value = []
    } else {
      console.error('AdminDashboard: API返回错误:', response)
    }
  } catch (error) {
    console.error('AdminDashboard: 获取统计数据失败:', error)
    // 使用默认值
    statistics.totalBooks = 0
    statistics.totalUsers = 0
    statistics.activeBorrows = 0
    statistics.overdueBooks = 0
  }
}

onMounted(() => {
  fetchStatistics()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.admin-dashboard {
  padding: $spacing-lg;
  
  .dashboard-header {
    text-align: center;
    margin-bottom: $spacing-xl;
    
    .dashboard-title {
      font-size: 32px;
      font-weight: 700;
      background: $primary-gradient;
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
  
  .stats-grid {
    margin-bottom: $spacing-xl;
    
    .stat-card {
      background: $glass-background;
      backdrop-filter: $glass-backdrop;
      border: 1px solid $glass-border;
      border-radius: 16px;
      padding: $spacing-lg;
      display: flex;
      align-items: center;
      transition: all 0.3s ease;
      height: 120px;
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: $shadow-xl;
      }
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: $spacing-lg;
        
        .el-icon {
          font-size: 28px;
        }
      }
      
      .stat-content {
        flex: 1;
        
        .stat-number {
          font-size: 32px;
          font-weight: 700;
          line-height: 1;
          margin-bottom: 4px;
        }
        
        .stat-label {
          font-size: 14px;
          color: $text-color-secondary;
          margin-bottom: 4px;
        }
        
        .stat-change {
          font-size: 12px;
          
          .increase { color: $success-color; }
          .decrease { color: $danger-color; }
          .neutral { color: $text-color-secondary; }
        }
      }
      
      &.total-books {
        .stat-icon {
          background: rgba($primary-color, 0.15);
          color: $primary-color;
        }
        .stat-number { color: $primary-color; }
      }
      
      &.total-users {
        .stat-icon {
          background: rgba($success-color, 0.15);
          color: $success-color;
        }
        .stat-number { color: $success-color; }
      }
      
      &.active-borrows {
        .stat-icon {
          background: rgba($warning-color, 0.15);
          color: $warning-color;
        }
        .stat-number { color: $warning-color; }
      }
      
      &.overdue-books {
        .stat-icon {
          background: rgba($danger-color, 0.15);
          color: $danger-color;
        }
        .stat-number { color: $danger-color; }
      }
    }
  }
  
  .management-section {
    margin-bottom: $spacing-xl;
    
    .management-card {
      @include card-style;
      
      .card-header {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        font-weight: 600;
      }
      
      .management-content {
        .quick-stats {
          display: flex;
          justify-content: space-between;
          margin-bottom: $spacing-lg;
          
          .quick-stat {
            text-align: center;
            
            .label {
              display: block;
              font-size: 12px;
              color: $text-color-secondary;
              margin-bottom: 4px;
            }
            
            .value {
              display: block;
              font-size: 20px;
              font-weight: 600;
              color: $primary-color;
              
              &.text-danger { color: $danger-color; }
              &.text-success { color: $success-color; }
            }
          }
        }
        
        .system-info {
          .info-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: $spacing-sm 0;
            border-bottom: 1px solid $border-color-extra-light;
            
            &:last-child {
              border-bottom: none;
            }
            
            .label {
              font-size: 14px;
              color: $text-color-secondary;
            }
            
            .value {
              font-weight: 500;
              
              &.text-success { color: $success-color; }
            }
          }
        }
        
        .action-buttons {
          text-align: center;
          
          .el-button {
            width: 100%;
            height: 40px;
            border-radius: 8px;
          }
        }
      }
    }
  }
  
  .pending-tasks-card {
    @include card-style;
    
    .card-header {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      font-weight: 600;
    }
    
    .pending-tasks {
      .task-list {
        h4 {
          margin: 0 0 $spacing-md 0;
          font-size: 16px;
          color: $text-color-primary;
        }
        
        .task-item {
          display: flex;
          align-items: center;
          padding: $spacing-md;
          margin-bottom: $spacing-sm;
          border-radius: 8px;
          transition: all 0.2s ease;
          
          &:hover {
            transform: translateX(4px);
          }
          
          .el-icon {
            margin-right: $spacing-sm;
            font-size: 16px;
          }
          
          span {
            flex: 1;
            font-size: 14px;
            line-height: 1.4;
          }
          
          .el-button {
            margin-left: $spacing-sm;
          }
          
          &.urgent {
            background: rgba($danger-color, 0.08);
            border-left: 4px solid $danger-color;
            
            .el-icon {
              color: $danger-color;
            }
          }
          
          &.normal {
            background: rgba($info-color, 0.08);
            border-left: 4px solid $info-color;
            
            .el-icon {
              color: $info-color;
            }
          }
        }
      }
    }
  }
}
</style>
