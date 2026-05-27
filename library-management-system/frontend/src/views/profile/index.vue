<template>
  <div class="profile-container">
    <!-- 用户信息头部 -->
    <div class="profile-header">
      <div class="header-background"></div>
      <div class="header-content">
        <div class="user-avatar-section">
          <el-avatar :size="120" class="user-avatar">
            <img v-if="userInfo.avatar" :src="userInfo.avatar" alt="用户头像" />
            <span v-else>{{ userInfo.realName ? userInfo.realName.charAt(0) : userInfo.username.charAt(0) }}</span>
          </el-avatar>
          <el-button
            v-if="canEdit"
            class="change-avatar-btn"
            type="primary"
            size="small"
            circle
            @click="handleChangeAvatar"
          >
            <el-icon><Camera /></el-icon>
          </el-button>
        </div>
        
        <div class="user-basic-info">
          <h2 class="user-name">{{ userInfo.realName || userInfo.username }}</h2>
          <div class="user-meta">
            <el-tag :type="getRoleType(userInfo.role)" effect="plain" size="large">
              {{ getRoleText(userInfo.role) }}
            </el-tag>
            <span class="user-id">ID: {{ userInfo.id }}</span>
          </div>
          <div class="user-stats">
            <div class="stat-item">
              <div class="stat-number">{{ userStats.totalBorrows }}</div>
              <div class="stat-label">{{ isAdmin ? '图书总数' : '累计借阅' }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ userStats.currentBorrows }}</div>
              <div class="stat-label">{{ isAdmin ? '用户总数' : '在借图书' }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ userStats.favoriteBooks }}</div>
              <div class="stat-label">{{ isAdmin ? '待审批' : '收藏图书' }}</div>
            </div>
          </div>
        </div>
        
        <div class="header-actions">
          <el-button v-if="canEdit" type="primary" @click="handleEditProfile">
            <el-icon><Edit /></el-icon>
            编辑资料
          </el-button>
          <el-button @click="handleChangePassword">
            <el-icon><Lock /></el-icon>
            修改密码
          </el-button>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="profile-content">
      <el-row :gutter="20">
        <!-- 左侧信息区域 -->
        <el-col :span="8">
          <!-- 个人信息卡片 -->
          <div class="info-card">
            <div class="card-header">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </div>
            <div class="card-content">
              <div class="info-list">
                <div class="info-item">
                  <span class="label">用户名：</span>
                  <span class="value">{{ userInfo.username }}</span>
                </div>
                <div class="info-item">
                  <span class="label">真实姓名：</span>
                  <span class="value">{{ userInfo.realName || '--' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">邮箱：</span>
                  <span class="value">{{ userInfo.email || '--' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">手机号：</span>
                  <span class="value">{{ userInfo.phone || '--' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">用户类型：</span>
                  <el-tag :type="getRoleType(userInfo.role)" size="small" effect="plain">
                    {{ getRoleText(userInfo.role) }}
                  </el-tag>
                </div>
                <div class="info-item">
                  <span class="label">注册时间：</span>
                  <span class="value">{{ formatDateTime(userInfo.createdTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="label">最后登录：</span>
                  <span class="value">{{ formatDateTime(userInfo.lastLoginTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="label">账户状态：</span>
                  <el-tag :type="userInfo.status === 1 ? 'success' : 'danger'" size="small">
                    {{ userInfo.status === 1 ? '正常' : '禁用' }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>

          <!-- 快捷操作卡片 -->
          <div class="info-card">
            <div class="card-header">
              <el-icon><Operation /></el-icon>
              <span>快捷操作</span>
            </div>
            <div class="card-content">
              <div class="quick-actions">
                <el-button v-if="isStudentOrTeacher" class="action-btn" @click="goToMyBooks">
                  <el-icon><Reading /></el-icon>
                  <span>我的借阅</span>
                </el-button>
                <el-button v-if="isStudentOrTeacher" class="action-btn" @click="goToSearch">
                  <el-icon><Search /></el-icon>
                  <span>搜索图书</span>
                </el-button>
                <el-button v-if="isStudentOrTeacher" class="action-btn" @click="goToFavorites">
                  <el-icon><Star /></el-icon>
                  <span>我的收藏</span>
                </el-button>
                <el-button v-if="isStudentOrTeacher" class="action-btn" @click="goToHistory">
                  <el-icon><Clock /></el-icon>
                  <span>借阅历史</span>
                </el-button>
                
                <el-button v-if="isAdmin" class="action-btn" @click="goToBooks">
                  <el-icon><Reading /></el-icon>
                  <span>图书管理</span>
                </el-button>
                <el-button v-if="isAdmin" class="action-btn" @click="goToUsers">
                  <el-icon><User /></el-icon>
                  <span>用户管理</span>
                </el-button>
                <el-button v-if="isAdmin" class="action-btn" @click="goToBorrow">
                  <el-icon><Document /></el-icon>
                  <span>借阅管理</span>
                </el-button>
                <el-button v-if="isAdmin" class="action-btn" @click="goToStatistics">
                  <el-icon><TrendCharts /></el-icon>
                  <span>统计分析</span>
                </el-button>
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧动态区域 -->
        <el-col :span="16">
          <el-tabs v-model="activeTab" class="profile-tabs">
            <!-- 借阅动态 - 仅学生和教师显示 -->
            <el-tab-pane v-if="isStudentOrTeacher" label="借阅动态" name="activities">
              <div class="tab-content">
                <div class="activities-list" v-loading="loading.activities">
                  <div v-if="activities.length === 0" class="empty-state">
                    <el-icon :size="60"><Document /></el-icon>
                    <div class="empty-text">暂无借阅动态</div>
                  </div>
                  <el-timeline v-else>
                    <el-timeline-item
                      v-for="activity in activities"
                      :key="activity.id"
                      :timestamp="formatDateTime(activity.time)"
                      :type="getActivityType(activity.type)"
                    >
                      <div class="timeline-content">
                        <div class="activity-title">{{ activity.title }}</div>
                        <div class="activity-desc">{{ activity.description }}</div>
                        <div class="book-info" v-if="activity.bookTitle">
                          图书：《{{ activity.bookTitle }}》
                        </div>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                </div>
              </div>
            </el-tab-pane>

            <!-- 当前借阅 - 仅学生和教师显示 -->
            <el-tab-pane v-if="isStudentOrTeacher" label="当前借阅" name="current">
              <div class="tab-content">
                <div class="current-books" v-loading="loading.currentBooks">
                  <div v-if="currentBooks.length === 0" class="empty-state">
                    <el-icon :size="60"><Reading /></el-icon>
                    <div class="empty-text">当前没有借阅的图书</div>
                    <el-button type="primary" @click="goToSearch">
                      <el-icon><Search /></el-icon>
                      去借阅图书
                    </el-button>
                  </div>
                  <div v-else class="books-grid">
                    <div
                      v-for="book in currentBooks"
                      :key="book.id"
                      class="book-card"
                    >
                      <div class="book-cover">
                        <el-image
                          :src="book.coverUrl || '/default-book-cover.png'"
                          :alt="book.title"
                          fit="cover"
                          class="cover-image"
                        >
                          <template #error>
                            <div class="cover-placeholder">
                              <el-icon><Picture /></el-icon>
                            </div>
                          </template>
                        </el-image>
                      </div>
                      <div class="book-info">
                        <div class="book-title" :title="book.title">{{ book.title }}</div>
                        <div class="book-author">{{ book.author }}</div>
                        <div class="borrow-info">
                          <div class="borrow-date">
                            借阅：{{ formatDate(book.borrowDate) }}
                          </div>
                          <div class="due-date" :class="{ 'overdue': isOverdue(book) }">
                            应还：{{ formatDate(book.dueDate) }}
                          </div>
                        </div>
                      </div>
                      <div class="book-actions">
                        <el-button size="small" @click="handleRenewBook(book)">
                          <el-icon><Refresh /></el-icon>
                          续借
                        </el-button>
                        <el-button type="success" size="small" @click="handleReturnBook(book)">
                          <el-icon><Check /></el-icon>
                          归还
                        </el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <!-- 收藏图书 - 仅学生和教师显示 -->
            <el-tab-pane v-if="isStudentOrTeacher" label="收藏图书" name="favorites">
              <div class="tab-content">
                <div class="favorite-books" v-loading="loading.favorites">
                  <div v-if="favoriteBooks.length === 0" class="empty-state">
                    <el-icon :size="60"><Star /></el-icon>
                    <div class="empty-text">还没有收藏任何图书</div>
                    <el-button type="primary" @click="goToSearch">
                      <el-icon><Search /></el-icon>
                      去发现图书
                    </el-button>
                  </div>
                  <div v-else class="books-grid">
                    <div
                      v-for="book in favoriteBooks"
                      :key="book.id"
                      class="book-card favorite"
                    >
                      <div class="book-cover">
                        <el-image
                          :src="book.coverUrl || '/default-book-cover.png'"
                          :alt="book.title"
                          fit="cover"
                          class="cover-image"
                        >
                          <template #error>
                            <div class="cover-placeholder">
                              <el-icon><Picture /></el-icon>
                            </div>
                          </template>
                        </el-image>
                        <div class="favorite-badge">
                          <el-icon><Star /></el-icon>
                        </div>
                      </div>
                      <div class="book-info">
                        <div class="book-title" :title="book.title">{{ book.title }}</div>
                        <div class="book-author">{{ book.author }}</div>
                        <div class="favorite-date">
                          收藏于：{{ formatDate(book.favoriteDate) }}
                        </div>
                      </div>
                      <div class="book-actions">
                        <el-button size="small" @click="handleBorrowBook(book)">
                          <el-icon><Plus /></el-icon>
                          借阅
                        </el-button>
                        <el-button type="danger" size="small" @click="handleRemoveFavorite(book)">
                          <el-icon><Delete /></el-icon>
                          移除
                        </el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <!-- 管理统计 - 仅管理员显示 -->
            <el-tab-pane v-if="isAdmin" label="管理统计" name="admin-stats">
              <div class="tab-content">
                <div class="admin-stats">
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <div class="stat-card">
                        <div class="stat-icon" style="background: rgba(64, 158, 255, 0.1);">
                          <el-icon :size="32" color="#409EFF"><Reading /></el-icon>
                        </div>
                        <div class="stat-info">
                          <div class="stat-value">{{ adminStats.totalBooks }}</div>
                          <div class="stat-label">图书总数</div>
                        </div>
                      </div>
                    </el-col>
                    <el-col :span="8">
                      <div class="stat-card">
                        <div class="stat-icon" style="background: rgba(103, 194, 58, 0.1);">
                          <el-icon :size="32" color="#67C23A"><User /></el-icon>
                        </div>
                        <div class="stat-info">
                          <div class="stat-value">{{ adminStats.totalUsers }}</div>
                          <div class="stat-label">用户总数</div>
                        </div>
                      </div>
                    </el-col>
                    <el-col :span="8">
                      <div class="stat-card">
                        <div class="stat-icon" style="background: rgba(230, 162, 60, 0.1);">
                          <el-icon :size="32" color="#E6A23C"><Document /></el-icon>
                        </div>
                        <div class="stat-info">
                          <div class="stat-value">{{ adminStats.pendingApprovals }}</div>
                          <div class="stat-label">待审批</div>
                        </div>
                      </div>
                    </el-col>
                  </el-row>
                  
                  <div class="recent-activities">
                    <h3>最近操作</h3>
                    <div v-if="adminActivities.length === 0" class="empty-state" style="padding: 20px 0;">
                      <el-icon :size="40"><Document /></el-icon>
                      <div class="empty-text">暂无操作记录</div>
                    </div>
                    <el-timeline v-else>
                      <el-timeline-item
                        v-for="item in adminActivities"
                        :key="item.id"
                        :timestamp="formatDateTime(item.time)"
                        :type="getAdminActivityType(item.action)"
                      >
                        {{ item.userRealName || item.userName }} {{ item.action }} 《{{ item.bookTitle }}》
                      </el-timeline-item>
                    </el-timeline>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <!-- 系统设置 - 仅管理员显示 -->
            <el-tab-pane v-if="isAdmin" label="系统设置" name="settings">
              <div class="tab-content">
                <div class="settings-panel">
                  <el-form label-width="120px">
                    <el-form-item label="借阅期限">
                      <el-input-number v-model="settings.borrowDays" :min="1" :max="90" />
                      <span class="form-tip">天</span>
                    </el-form-item>
                    <el-form-item label="续借次数">
                      <el-input-number v-model="settings.renewTimes" :min="0" :max="5" />
                      <span class="form-tip">次</span>
                    </el-form-item>
                    <el-form-item label="最大借阅数">
                      <el-input-number v-model="settings.maxBorrows" :min="1" :max="20" />
                      <span class="form-tip">本</span>
                    </el-form-item>
                    <el-form-item label="逾期罚金">
                      <el-input-number v-model="settings.overdueFine" :min="0" :max="10" :step="0.1" />
                      <span class="form-tip">元/天</span>
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="handleSaveSettings">
                        <el-icon><Check /></el-icon>
                        保存设置
                      </el-button>
                      <el-button @click="handleResetSettings">
                        <el-icon><Refresh /></el-icon>
                        重置
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-col>
      </el-row>
    </div>

    <!-- 编辑资料对话框 -->
    <ProfileEditDialog
      v-model="editDialogVisible"
      :user="userInfo"
      @success="handleEditSuccess"
    />

    <!-- 修改密码对话框 -->
    <PasswordChangeDialog
      v-model="passwordDialogVisible"
      @success="handlePasswordSuccess"
    />

    <!-- 头像上传对话框 -->
    <AvatarUploadDialog
      v-model="avatarDialogVisible"
      @success="handleAvatarSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import statisticsApi from '@/api/statistics'
import borrowApi from '@/api/borrow'
import ProfileEditDialog from './components/ProfileEditDialog.vue'
import PasswordChangeDialog from './components/PasswordChangeDialog.vue'
import AvatarUploadDialog from './components/AvatarUploadDialog.vue'
import {
  Camera,
  Edit,
  Lock,
  User,
  Operation,
  Reading,
  Search,
  Star,
  Clock,
  Document,
  Picture,
  Refresh,
  Check,
  Plus,
  Delete,
  TrendCharts
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const activeTab = ref('activities')
const editDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const avatarDialogVisible = ref(false)

// 加载状态
const loading = reactive({
  activities: false,
  currentBooks: false,
  favorites: false
})

// 用户信息 - 从store获取
const userInfo = computed(() => {
  return {
    id: userStore.userInfo?.id || 0,
    username: userStore.userInfo?.username || '',
    realName: userStore.userInfo?.realName || userStore.userInfo?.username || '',
    email: userStore.userInfo?.email || '',
    phone: userStore.userInfo?.phone || '',
    role: userStore.userInfo?.role || 'STUDENT',
    status: userStore.userInfo?.status || 1,
    avatar: userStore.userInfo?.avatar || '',
    createdTime: userStore.userInfo?.createdTime || new Date(),
    lastLoginTime: userStore.userInfo?.lastLoginTime || new Date()
  }
})

// 用户统计
const userStats = ref({
  totalBorrows: 0,
  currentBorrows: 0,
  favoriteBooks: 0
})

// 获取用户统计数据
const fetchUserStats = async () => {
  try {
    if (isAdmin.value) {
      // 管理员获取系统统计
      const response = await statisticsApi.getCoreMetrics()
      if (response.code === 200 && response.data) {
        userStats.value = {
          totalBorrows: response.data.totalBooks || 0,      // 图书总数
          currentBorrows: response.data.totalUsers || 0,    // 用户总数
          favoriteBooks: response.data.pendingApprovals || 0 // 待审批数
        }
      }
    } else {
      // 学生和教师获取个人统计
      const userId = userStore.userInfo?.id
      if (userId) {
        const response = await borrowApi.getUserBorrowStats(userId)
        if (response.code === 200 && response.data) {
          userStats.value = {
            totalBorrows: response.data.totalBorrows || 0,
            currentBorrows: response.data.currentBorrows || 0,
            favoriteBooks: response.data.favoriteBooks || 0
          }
        }
      }
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 借阅动态
const activities = ref([])

// 当前借阅
const currentBooks = ref([])

// 收藏图书
const favoriteBooks = ref([])

// 系统设置（仅管理员）
const settings = ref({
  borrowDays: 30,
  renewTimes: 2,
  maxBorrows: 5,
  overdueFine: 0.5
})

// 管理员统计数据
const adminStats = ref({
  totalBooks: 0,
  totalUsers: 0,
  pendingApprovals: 0
})

// 管理员最近操作记录
const adminActivities = ref([])

// 获取管理员统计数据
const fetchAdminStats = async () => {
  try {
    const response = await statisticsApi.getCoreMetrics()
    if (response.code === 200 && response.data) {
      adminStats.value = {
        totalBooks: response.data.totalBooks || 0,
        totalUsers: response.data.totalUsers || 0,
        pendingApprovals: response.data.pendingApprovals || 0
      }
    }
  } catch (error) {
    console.error('获取管理员统计数据失败:', error)
  }

  try {
    const actRes = await statisticsApi.getRecentActivities(10)
    if (actRes.code === 200 && actRes.data) {
      adminActivities.value = actRes.data
    }
  } catch (error) {
    console.error('获取最近操作记录失败:', error)
  }
}

// 计算属性
const canEdit = computed(() => {
  return userStore.userInfo?.id === userInfo.value.id || userStore.hasPermission('user:write')
})

// 判断是否为学生或教师
const isStudentOrTeacher = computed(() => {
  return userInfo.value.role === 'STUDENT' || userInfo.value.role === 'TEACHER'
})

// 判断是否为管理员
const isAdmin = computed(() => {
  return userInfo.value.role === 'ADMIN'
})

// 方法
const getRoleType = (role) => {
  const roleMap = {
    'STUDENT': 'primary',
    'TEACHER': 'success',
    'ADMIN': 'warning'
  }
  return roleMap[role] || 'info'
}

const getRoleText = (role) => {
  const roleMap = {
    'STUDENT': '学生',
    'TEACHER': '教师',
    'ADMIN': '管理员'
  }
  return roleMap[role] || '未知'
}

const getActivityType = (type) => {
  const typeMap = {
    'borrow': 'primary',
    'return': 'success',
    'renew': 'warning',
    'overdue': 'danger',
    'reject': 'danger'
  }
  return typeMap[type] || 'info'
}

const getAdminActivityType = (action) => {
  if (!action) return 'info'
  if (action.includes('拒绝')) return 'danger'
  if (action.includes('逾期')) return 'warning'
  if (action.includes('归还')) return 'success'
  if (action.includes('借阅') || action.includes('申请')) return 'primary'
  return 'info'
}

const formatDateTime = (date) => {
  if (!date) return '--'
  return new Date(date).toLocaleString('zh-CN')
}

const formatDate = (date) => {
  if (!date) return '--'
  return new Date(date).toLocaleDateString('zh-CN')
}

const isOverdue = (book) => {
  return new Date() > new Date(book.dueDate)
}

const handleChangeAvatar = () => {
  avatarDialogVisible.value = true
}

const handleEditProfile = () => {
  editDialogVisible.value = true
}

const handleChangePassword = () => {
  passwordDialogVisible.value = true
}

const handleEditSuccess = () => {
  ElMessage.success('资料更新成功')
  // 重新获取用户信息
}

const handlePasswordSuccess = () => {
  ElMessage.success('密码修改成功')
}

const handleAvatarSuccess = (avatarUrl) => {
  userInfo.value.avatar = avatarUrl
  ElMessage.success('头像更新成功')
}

const handleRenewBook = (book) => {
  ElMessage.success(`《${book.title}》续借成功`)
}

const handleReturnBook = (book) => {
  ElMessage.success(`《${book.title}》归还成功`)
  // 从当前借阅中移除
  const index = currentBooks.value.findIndex(b => b.id === book.id)
  if (index > -1) {
    currentBooks.value.splice(index, 1)
  }
}

const handleBorrowBook = (book) => {
  ElMessage.success(`《${book.title}》借阅成功`)
}

const handleRemoveFavorite = (book) => {
  ElMessage.success(`《${book.title}》已从收藏中移除`)
  // 从收藏中移除
  const index = favoriteBooks.value.findIndex(b => b.id === book.id)
  if (index > -1) {
    favoriteBooks.value.splice(index, 1)
  }
}

// 导航方法
const goToMyBooks = () => {
  router.push('/my-books')
}

const goToSearch = () => {
  router.push('/search')
}

const goToFavorites = () => {
  activeTab.value = 'favorites'
}

const goToHistory = () => {
  router.push('/my-books/history')
}

// 管理员导航方法
const goToBooks = () => {
  router.push('/books/list')
}

const goToUsers = () => {
  router.push('/users/list')
}

const goToBorrow = () => {
  router.push('/borrow/records')
}

const goToStatistics = () => {
  router.push('/statistics/overview')
}

// 系统设置方法（仅管理员）
const handleSaveSettings = () => {
  ElMessage.success('系统设置已保存')
}

const handleResetSettings = () => {
  settings.value = {
    borrowDays: 30,
    renewTimes: 2,
    maxBorrows: 5,
    overdueFine: 0.5
  }
  ElMessage.info('已重置为默认设置')
}

// 获取借阅动态（学生/教师）
const fetchActivities = async () => {
  loading.activities = true
  try {
    const statusMap = {
      BORROWED: { title: '借阅图书', type: 'borrow' },
      RETURNED: { title: '归还图书', type: 'return' },
      OVERDUE: { title: '图书逾期', type: 'overdue' },
      PENDING: { title: '申请借阅', type: 'borrow' },
      REJECTED: { title: '借阅被拒', type: 'reject' }
    }

    const allRecords = []

    const [borrowRes, historyRes] = await Promise.allSettled([
      borrowApi.getMyBorrows({}),
      borrowApi.getMyHistory({})
    ])

    if (borrowRes.status === 'fulfilled' && borrowRes.value.code === 200 && borrowRes.value.data) {
      const records = borrowRes.value.data.records || borrowRes.value.data || []
      allRecords.push(...records)
    }

    if (historyRes.status === 'fulfilled' && historyRes.value.code === 200 && historyRes.value.data) {
      const records = historyRes.value.data.records || historyRes.value.data || []
      allRecords.push(...records)
    }

    const existingIds = new Set()
    const uniqueRecords = allRecords.filter(r => {
      if (existingIds.has(r.id)) return false
      existingIds.add(r.id)
      return true
    })

    activities.value = uniqueRecords
      .sort((a, b) => new Date(b.updatedTime || b.borrowDate) - new Date(a.updatedTime || a.borrowDate))
      .slice(0, 20)
      .map(record => {
        const status = record.status || 'BORROWED'
        const info = statusMap[status] || { title: '借阅操作', type: 'borrow' }
        return {
          id: record.id,
          title: info.title,
          description: `${record.bookTitle || '未知图书'}`,
          type: info.type,
          time: record.updatedTime || record.borrowDate,
          bookTitle: record.bookTitle
        }
      })
  } catch (error) {
    console.error('获取借阅动态失败:', error)
  } finally {
    loading.activities = false
  }
}

// 页面初始化
onMounted(() => {
  // 根据用户角色设置默认标签页
  if (isAdmin.value) {
    activeTab.value = 'admin-stats'
    fetchAdminStats()
  } else {
    activeTab.value = 'activities'
    fetchActivities()
  }
  fetchUserStats()
  if (!isAdmin.value) {
    fetchCurrentBooks()
  }
})

const fetchCurrentBooks = async () => {
  loading.currentBooks = true
  try {
    const response = await borrowApi.getMyBorrows({ status: 'BORROWED' })
    if (response.code === 200 && response.data) {
      const records = response.data.records || response.data || []
      currentBooks.value = records.map(record => ({
        ...record,
        title: record.bookTitle || record.book?.title || '未知图书',
        author: record.bookAuthor || record.book?.author || '未知作者',
        coverUrl: record.book?.coverUrl || ''
      }))
    }
  } catch (error) {
    console.error('获取当前借阅失败:', error)
  } finally {
    loading.currentBooks = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.profile-container {
  min-height: 100vh;
  background: $background-color-page;
}

// 用户信息头部
.profile-header {
  position: relative;
  background: white;
  border-radius: 0 0 $border-radius-large $border-radius-large;
  overflow: hidden;
  margin-bottom: $spacing-lg;
  @include card-style;
  
  .header-background {
    height: 200px;
    background: $primary-gradient;
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
  }
  
  .header-content {
    position: relative;
    padding: $spacing-xl;
    display: flex;
    align-items: flex-end;
    gap: $spacing-xl;
    
    .user-avatar-section {
      position: relative;
      
      .user-avatar {
        background: white;
        border: 4px solid white;
        box-shadow: $box-shadow-base;
        
        :deep(.el-avatar__inner) {
          font-size: 48px;
          font-weight: 700;
          background: $primary-gradient;
          color: white;
        }
      }
      
      .change-avatar-btn {
        position: absolute;
        bottom: 8px;
        right: 8px;
        width: 32px;
        height: 32px;
        box-shadow: $box-shadow-base;
      }
    }
    
    .user-basic-info {
      flex: 1;
      color: white;
      
      .user-name {
        margin: 0 0 $spacing-sm 0;
        font-size: 32px;
        font-weight: 700;
        color: white;
        text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
      }
      
      .user-meta {
        display: flex;
        align-items: center;
        gap: $spacing-md;
        margin-bottom: $spacing-lg;
        
        .user-id {
          color: rgba(255, 255, 255, 0.8);
          font-size: $font-size-small;
        }
      }
      
      .user-stats {
        display: flex;
        gap: $spacing-xl;
        
        .stat-item {
          text-align: center;
          
          .stat-number {
            font-size: 28px;
            font-weight: 700;
            color: white;
            line-height: 1;
          }
          
          .stat-label {
            font-size: $font-size-small;
            color: rgba(255, 255, 255, 0.8);
            margin-top: 4px;
          }
        }
      }
    }
    
    .header-actions {
      display: flex;
      flex-direction: column;
      gap: $spacing-sm;
      
      :deep(.el-button) {
        @include button-hover;
      }
    }
  }
}

// 主要内容区域
.profile-content {
  padding: 0 $spacing-lg;
  
  // 信息卡片
  .info-card {
    background: white;
    border-radius: $border-radius-large;
    @include card-style;
    margin-bottom: $spacing-lg;
    
    .card-header {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      padding: $spacing-lg $spacing-lg 0;
      font-size: $font-size-medium;
      font-weight: 600;
      color: $text-color-primary;
      
      .el-icon {
        color: $primary-color;
      }
    }
    
    .card-content {
      padding: $spacing-lg;
      
      // 信息列表
      .info-list {
        .info-item {
          display: flex;
          align-items: center;
          padding: $spacing-sm 0;
          border-bottom: 1px solid $border-color-extra-light;
          
          &:last-child {
            border-bottom: none;
          }
          
          .label {
            font-weight: 500;
            color: $text-color-secondary;
            min-width: 80px;
            margin-right: $spacing-md;
          }
          
          .value {
            color: $text-color-primary;
            flex: 1;
          }
        }
      }
      
      // 快捷操作
      .quick-actions {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: $spacing-md;
        
        .action-btn {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: $spacing-xs;
          padding: $spacing-lg;
          height: auto;
          border-radius: $border-radius-large;
          @include button-hover;
          
          .el-icon {
            font-size: 24px;
          }
          
          span {
            font-size: $font-size-small;
          }
        }
      }
    }
  }
  
  // 标签页样式
  .profile-tabs {
    background: white;
    border-radius: $border-radius-large;
    @include card-style;
    
    :deep(.el-tabs__header) {
      margin: 0;
      padding: 0 $spacing-lg;
      border-bottom: 1px solid $border-color-extra-light;
    }
    
    :deep(.el-tabs__content) {
      padding: $spacing-lg;
    }
    
    .tab-content {
      min-height: 400px;
      
      // 空状态
      .empty-state {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: 300px;
        color: $text-color-placeholder;
        
        .el-icon {
          margin-bottom: $spacing-lg;
          color: $text-color-placeholder;
        }
        
        .empty-text {
          font-size: $font-size-medium;
          margin-bottom: $spacing-lg;
        }
      }
      
      // 活动时间线
      .activities-list {
        .timeline-content {
          .activity-title {
            font-weight: 600;
            color: $text-color-primary;
            margin-bottom: $spacing-xs;
          }
          
          .activity-desc {
            color: $text-color-regular;
            margin-bottom: $spacing-xs;
          }
          
          .book-info {
            font-size: $font-size-small;
            color: $text-color-secondary;
          }
        }
      }
      
      // 图书网格
      .books-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: $spacing-lg;
        
        .book-card {
          background: $background-color-light;
          border-radius: $border-radius-large;
          padding: $spacing-lg;
          transition: $transition-base;
          position: relative;
          
          &:hover {
            @include shadow-level(1);
            transform: translateY(-2px);
          }
          
          .book-cover {
            position: relative;
            width: 80px;
            height: 110px;
            margin: 0 auto $spacing-md;
            border-radius: $border-radius-base;
            overflow: hidden;
            box-shadow: $box-shadow-base;
            
            .cover-image {
              width: 100%;
              height: 100%;
            }
            
            .cover-placeholder {
              width: 100%;
              height: 100%;
              background: white;
              @include vertical-center;
              color: $text-color-placeholder;
            }
            
            .favorite-badge {
              position: absolute;
              top: -8px;
              right: -8px;
              width: 24px;
              height: 24px;
              background: $warning-color;
              color: white;
              border-radius: 50%;
              @include vertical-center;
              font-size: 12px;
            }
          }
          
          .book-info {
            text-align: center;
            margin-bottom: $spacing-md;
            
            .book-title {
              font-weight: 600;
              color: $text-color-primary;
              margin-bottom: $spacing-xs;
              @include ellipsis;
            }
            
            .book-author {
              font-size: $font-size-small;
              color: $text-color-secondary;
              margin-bottom: $spacing-sm;
              @include ellipsis;
            }
            
            .borrow-info,
            .favorite-date {
              font-size: $font-size-small;
              color: $text-color-placeholder;
              
              .borrow-date,
              .due-date {
                margin-bottom: 2px;
              }
              
              .due-date.overdue {
                color: $danger-color;
                font-weight: 500;
              }
            }
          }
          
          .book-actions {
            display: flex;
            gap: $spacing-sm;
            justify-content: center;
          }
        }
      }
    }
  }
}

// 管理员统计样式
.admin-stats {
  .stat-card {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    padding: $spacing-lg;
    background: white;
    border-radius: $border-radius-large;
    box-shadow: $box-shadow-base;
    transition: $transition-base;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: $shadow-lg;
    }
    
    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: $border-radius-large;
      @include vertical-center;
    }
    
    .stat-info {
      flex: 1;
      
      .stat-value {
        font-size: 28px;
        font-weight: 700;
        color: $text-color-primary;
        line-height: 1;
        margin-bottom: 4px;
      }
      
      .stat-label {
        font-size: $font-size-small;
        color: $text-color-secondary;
      }
    }
  }
  
  .recent-activities {
    margin-top: $spacing-xl;
    padding: $spacing-lg;
    background: white;
    border-radius: $border-radius-large;
    box-shadow: $box-shadow-base;
    
    h3 {
      margin: 0 0 $spacing-lg 0;
      font-size: $font-size-medium;
      color: $text-color-primary;
    }
  }
}

// 系统设置样式
.settings-panel {
  padding: $spacing-lg;
  background: white;
  border-radius: $border-radius-large;
  box-shadow: $box-shadow-base;
  
  .form-tip {
    margin-left: $spacing-sm;
    color: $text-color-secondary;
    font-size: $font-size-small;
  }
}

// 响应式适配
@include respond-to(tablet) {
  .profile-header {
    .header-content {
      flex-direction: column;
      text-align: center;
      gap: $spacing-lg;
      
      .user-basic-info {
        .user-stats {
          justify-content: center;
        }
      }
      
      .header-actions {
        flex-direction: row;
        justify-content: center;
      }
    }
  }
  
  .books-grid {
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)) !important;
  }
}

@include respond-to(mobile) {
  .profile-content {
    padding: 0 $spacing-md;
  }
  
  .quick-actions {
    grid-template-columns: 1fr !important;
  }
  
  .books-grid {
    grid-template-columns: 1fr !important;
  }
  
  .book-actions {
    flex-direction: column !important;
  }
}
</style>
