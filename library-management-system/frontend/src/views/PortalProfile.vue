<template>
  <div class="portal-profile">
    <!-- 顶部导航栏 -->
    <header class="portal-header">
      <div class="header-container">
        <div class="logo-section" @click="router.push('/portal')">
          <el-icon :size="32" class="logo-icon"><Reading /></el-icon>
          <span class="logo-text">高校图书馆</span>
        </div>
        
        <nav class="nav-menu">
          <a href="javascript:void(0)" class="nav-item" @click.prevent="router.push('/portal')">首页</a>
          <a href="javascript:void(0)" class="nav-item" @click.prevent="router.push('/portal/books')">图书检索</a>
          <a href="javascript:void(0)" class="nav-item" @click.prevent="router.push('/portal/my-books')">我的图书</a>
          <a href="javascript:void(0)" class="nav-item active">个人中心</a>
        </nav>
        
        <div class="user-section">
          <el-badge :value="3" class="notification-badge">
            <el-icon :size="20"><Bell /></el-icon>
          </el-badge>
          <el-dropdown>
            <div class="user-info">
              <el-avatar :size="36" :src="userStore.avatar">
                {{ userStore.realName?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.realName }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/portal')">返回首页</el-dropdown-item>
                <el-dropdown-item @click="router.push('/portal/my-books')">我的借阅</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <main class="profile-main">
      <div class="profile-container">
        <!-- 个人信息卡片 -->
        <div class="profile-card">
          <div class="profile-header">
            <div class="avatar-section">
              <el-avatar :size="120" :src="userStore.avatar">
                {{ userStore.realName?.charAt(0) }}
              </el-avatar>
              <el-button type="primary" size="small" class="change-avatar-btn">
                <el-icon><Camera /></el-icon>
                更换头像
              </el-button>
            </div>
            <div class="user-basic-info">
              <h2 class="user-name">{{ userInfo.realName }}</h2>
              <div class="user-tags">
                <el-tag :type="userInfo.role === 'STUDENT' ? 'primary' : 'success'">
                  {{ userInfo.role === 'STUDENT' ? '学生' : '教师' }}
                </el-tag>
                <el-tag type="info">{{ userInfo.username }}</el-tag>
              </div>
              <div class="user-stats">
                <div class="stat-item">
                  <div class="stat-value">{{ borrowStats.borrowed }}</div>
                  <div class="stat-label">当前借阅</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ borrowStats.reserved }}</div>
                  <div class="stat-label">预约中</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ borrowStats.total }}</div>
                  <div class="stat-label">累计借阅</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 详细信息 -->
        <div class="info-section">
          <el-tabs v-model="activeTab" class="profile-tabs">
            <!-- 基本信息 -->
            <el-tab-pane label="基本信息" name="basic">
              <el-form :model="userInfo" label-width="100px" class="info-form">
                <el-form-item label="用户名">
                  <el-input v-model="userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="真实姓名">
                  <el-input v-model="userInfo.realName" :disabled="!isEditing" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="userInfo.email" :disabled="!isEditing" />
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="userInfo.phone" :disabled="!isEditing" />
                </el-form-item>
                <el-form-item label="用户类型">
                  <el-input :value="userInfo.role === 'STUDENT' ? '学生' : '教师'" disabled />
                </el-form-item>
                <el-form-item label="注册时间">
                  <el-input :value="userInfo.createdTime" disabled />
                </el-form-item>
                <el-form-item label="最后登录">
                  <el-input :value="userInfo.lastLoginTime" disabled />
                </el-form-item>
                <el-form-item>
                  <el-button v-if="!isEditing" type="primary" @click="isEditing = true">
                    <el-icon><Edit /></el-icon>
                    编辑信息
                  </el-button>
                  <template v-else>
                    <el-button type="primary" @click="handleSave">
                      <el-icon><Check /></el-icon>
                      保存
                    </el-button>
                    <el-button @click="handleCancel">
                      <el-icon><Close /></el-icon>
                      取消
                    </el-button>
                  </template>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" class="info-form">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleChangePassword">
                    <el-icon><Lock /></el-icon>
                    修改密码
                  </el-button>
                  <el-button @click="resetPasswordForm">
                    <el-icon><RefreshLeft /></el-icon>
                    重置
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 借阅记录 -->
            <el-tab-pane label="借阅记录" name="borrow">
              <div class="borrow-records">
                <el-empty v-if="borrowRecords.length === 0" description="暂无借阅记录" />
                <div v-else class="record-list">
                  <div v-for="record in borrowRecords" :key="record.id" class="record-item">
                    <div class="book-cover">
                      <img :src="record.bookCover" :alt="record.bookTitle" @error="handleImageError" />
                    </div>
                    <div class="record-info">
                      <h4 class="book-title">{{ record.bookTitle }}</h4>
                      <p class="book-author">{{ record.bookAuthor }}</p>
                      <div class="record-meta">
                        <span>借阅时间：{{ record.borrowDate }}</span>
                        <span v-if="record.returnDate">归还时间：{{ record.returnDate }}</span>
                        <el-tag v-else :type="record.isOverdue ? 'danger' : 'warning'">
                          {{ record.isOverdue ? '已逾期' : '借阅中' }}
                        </el-tag>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </main>

    <!-- 底部 -->
    <footer class="portal-footer">
      <div class="footer-container">
        <p>© 2025 高校图书馆管理系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'
import userApi from '@/api/users'
import {
  Reading,
  Bell,
  Camera,
  Edit,
  Check,
  Close,
  Lock,
  RefreshLeft
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 当前标签页
const activeTab = ref('basic')

// 是否编辑模式
const isEditing = ref(false)

// 用户信息
const userInfo = reactive({
  username: '',
  realName: '',
  email: '',
  phone: '',
  role: '',
  createdTime: '',
  lastLoginTime: ''
})

// 原始用户信息（用于取消编辑）
const originalUserInfo = reactive({})

// 借阅统计
const borrowStats = reactive({
  borrowed: 0,
  reserved: 0,
  total: 0
})

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordFormRef = ref(null)

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 借阅记录
const borrowRecords = ref([])

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

// 保存用户信息
const handleSave = async () => {
  try {
    const userId = userStore.userInfo?.id
    if (!userId) return
    const response = await userApi.updateUserProfile(userId, { ...userInfo })
    if (response.code === 200) {
      ElMessage.success('个人信息已更新')
      Object.assign(originalUserInfo, userInfo)
      userStore.setUserInfo({ ...userStore.userInfo, ...userInfo })
      isEditing.value = false
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 取消编辑
const handleCancel = () => {
  Object.assign(userInfo, originalUserInfo)
  isEditing.value = false
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const userId = userStore.userInfo?.id
        if (!userId) return
        const response = await userApi.changePassword(userId, {
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        if (response.code === 200) {
          ElMessage.success('密码修改成功，请重新登录')
          setTimeout(() => {
            userStore.logout()
            router.push('/login')
          }, 1500)
        } else {
          ElMessage.error(response.message || '密码修改失败')
        }
      } catch (error) {
        ElMessage.error('密码修改失败')
      }
    }
  })
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate()
}

// 处理图片加载错误
const handleImageError = (e) => {
  e.target.src = '/images/default-book.svg'
}

// 加载用户信息
const loadUserInfo = () => {
  // 从store获取用户信息
  const storeUserInfo = userStore.userInfo
  
  if (storeUserInfo) {
    userInfo.username = storeUserInfo.username || ''
    userInfo.realName = storeUserInfo.realName || ''
    userInfo.email = storeUserInfo.email || ''
    userInfo.phone = storeUserInfo.phone || ''
    userInfo.role = storeUserInfo.role || ''
    userInfo.createdTime = storeUserInfo.createdTime || ''
    userInfo.lastLoginTime = storeUserInfo.lastLoginTime || ''
  } else {
    console.warn('用户信息不存在，请重新登录')
  }
  
  // 保存原始信息
  Object.assign(originalUserInfo, userInfo)
}

// 加载借阅统计
const loadBorrowStats = async () => {
  try {
    const userId = userStore.userId
    if (!userId) {
      console.warn('用户ID不存在')
      return
    }
    
    // 获取当前借阅
    const borrowedRes = await request({
      url: '/borrow/my-borrowed',
      method: 'get'
    })
    
    // 获取借阅历史
    const historyRes = await request({
      url: '/borrow/my-history',
      method: 'get'
    })
    
    if (borrowedRes.code === 200) {
      borrowStats.borrowed = borrowedRes.data?.length || 0
    }
    
    if (historyRes.code === 200) {
      borrowStats.total = (borrowedRes.data?.length || 0) + (historyRes.data?.length || 0)
    }
    
    // 获取预约数量
    try {
      const reserveRes = await request({ url: '/reservations', method: 'get', params: { userId, status: 'ACTIVE' } })
      if (reserveRes.code === 200 && reserveRes.data) {
        borrowStats.reserved = reserveRes.data.total || reserveRes.data?.length || 0
      }
    } catch (e) {
      borrowStats.reserved = 0
    }
  } catch (error) {
    console.error('加载借阅统计失败:', error)
  }
}

// 加载借阅记录
const loadBorrowRecords = async () => {
  try {
    // 获取当前借阅
    const borrowedRes = await request({
      url: '/borrow/my-borrowed',
      method: 'get'
    })
    
    // 获取借阅历史
    const historyRes = await request({
      url: '/borrow/my-history',
      method: 'get'
    })
    
    const allRecords = []
    
    // 处理当前借阅
    if (borrowedRes.code === 200 && borrowedRes.data) {
      borrowedRes.data.forEach(record => {
        allRecords.push({
          id: record.id,
          bookTitle: record.bookTitle || '未知书名',
          bookAuthor: record.bookAuthor || '未知作者',
          bookCover: record.bookCover || '/images/default-book.svg',
          borrowDate: record.borrowDate,
          returnDate: null,
          isOverdue: record.status === 'OVERDUE'
        })
      })
    }
    
    // 处理借阅历史（只显示最近5条）
    if (historyRes.code === 200 && historyRes.data) {
      historyRes.data.slice(0, 5).forEach(record => {
        allRecords.push({
          id: record.id,
          bookTitle: record.bookTitle || '未知书名',
          bookAuthor: record.bookAuthor || '未知作者',
          bookCover: record.bookCover || '/images/default-book.svg',
          borrowDate: record.borrowDate,
          returnDate: record.returnDate,
          isOverdue: false
        })
      })
    }
    
    borrowRecords.value = allRecords
  } catch (error) {
    console.error('加载借阅记录失败:', error)
    ElMessage.error('加载借阅记录失败，请重新登录')
  }
}

onMounted(() => {
  loadUserInfo()
  loadBorrowStats()
  loadBorrowRecords()
})
</script>

<style lang="scss" scoped>
.portal-profile {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

// 顶部导航
.portal-header {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  
  .header-container {
    max-width: 1400px;
    margin: 0 auto;
    padding: 0 24px;
    height: 70px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  
  .logo-section {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    
    .logo-icon {
      color: #D4AF37;
    }
    
    .logo-text {
      font-size: 20px;
      font-weight: 700;
      background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .nav-menu {
    display: flex;
    gap: 32px;
    
    .nav-item {
      color: rgba(255, 255, 255, 0.7);
      text-decoration: none;
      font-size: 15px;
      transition: all 0.3s;
      position: relative;
      
      &:hover, &.active {
        color: #D4AF37;
      }
      
      &.active::after {
        content: '';
        position: absolute;
        bottom: -8px;
        left: 0;
        right: 0;
        height: 2px;
        background: #D4AF37;
      }
    }
  }
  
  .user-section {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .notification-badge {
      cursor: pointer;
      color: rgba(255, 255, 255, 0.8);
      
      &:hover {
        color: #D4AF37;
      }
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;
      
      .username {
        color: #fff;
        font-size: 14px;
      }
    }
  }
}

// 主要内容
.profile-main {
  flex: 1;
  padding: 40px 24px;
}

.profile-container {
  max-width: 1200px;
  margin: 0 auto;
}

// 个人信息卡片
.profile-card {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  border-radius: 16px;
  padding: 40px;
  margin-bottom: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(212, 175, 55, 0.1) 0%, transparent 70%);
    animation: pulse 8s ease-in-out infinite;
  }
  
  @keyframes pulse {
    0%, 100% {
      transform: scale(1);
      opacity: 0.5;
    }
    50% {
      transform: scale(1.1);
      opacity: 0.8;
    }
  }
}

.profile-header {
  display: flex;
  gap: 40px;
  align-items: center;
  position: relative;
  z-index: 1;
}

.avatar-section {
  position: relative;
  
  :deep(.el-avatar) {
    border: 4px solid rgba(212, 175, 55, 0.3);
    box-shadow: 0 8px 24px rgba(212, 175, 55, 0.2);
  }
  
  .change-avatar-btn {
    position: absolute;
    bottom: -10px;
    left: 50%;
    transform: translateX(-50%);
    background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
    border: none;
    color: #1a1a2e;
    font-weight: 600;
    opacity: 0;
    transition: all 0.3s;
    box-shadow: 0 4px 12px rgba(212, 175, 55, 0.3);
    
    &:hover {
      transform: translateX(-50%) translateY(-2px);
      box-shadow: 0 6px 16px rgba(212, 175, 55, 0.4);
    }
  }
  
  &:hover .change-avatar-btn {
    opacity: 1;
    bottom: 0;
  }
}

.user-basic-info {
  flex: 1;
  color: #fff;
}

.user-name {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 12px;
  background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.user-tags {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  
  :deep(.el-tag) {
    background: rgba(212, 175, 55, 0.15);
    border-color: rgba(212, 175, 55, 0.3);
    color: #D4AF37;
    font-weight: 500;
  }
}

.user-stats {
  display: flex;
  gap: 48px;
}

.stat-item {
  text-align: center;
  padding: 16px 24px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(212, 175, 55, 0.2);
  transition: all 0.3s;
  
  &:hover {
    background: rgba(212, 175, 55, 0.1);
    border-color: rgba(212, 175, 55, 0.4);
    transform: translateY(-2px);
  }
  
  .stat-value {
    font-size: 28px;
    font-weight: 700;
    margin-bottom: 4px;
    color: #D4AF37;
  }
  
  .stat-label {
    font-size: 14px;
    opacity: 0.9;
    color: rgba(255, 255, 255, 0.8);
  }
}

// 详细信息区域
.info-section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.profile-tabs {
  :deep(.el-tabs__item) {
    font-size: 16px;
    font-weight: 600;
    
    &.is-active {
      color: #D4AF37;
    }
    
    &:hover {
      color: #D4AF37;
    }
  }
  
  :deep(.el-tabs__active-bar) {
    background-color: #D4AF37;
  }
  
  :deep(.el-tabs__nav-wrap::after) {
    background-color: #e4e7ed;
  }
}

.info-form {
  max-width: 600px;
  margin-top: 24px;
  
  :deep(.el-button--primary) {
    background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
    border: none;
    color: #1a1a2e;
    font-weight: 600;
    
    &:hover {
      background: linear-gradient(135deg, #F4D03F 0%, #D4AF37 100%);
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(212, 175, 55, 0.3);
    }
  }
}

// 借阅记录
.borrow-records {
  margin-top: 24px;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.record-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 1px solid transparent;
  transition: all 0.3s;
  
  &:hover {
    background: #fff;
    box-shadow: 0 4px 12px rgba(212, 175, 55, 0.1);
    border-color: rgba(212, 175, 55, 0.2);
    transform: translateX(4px);
  }
}

.book-cover {
  width: 80px;
  height: 100px;
  flex-shrink: 0;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
}

.record-info {
  flex: 1;
}

.book-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 4px;
  
  &:hover {
    color: #D4AF37;
  }
}

.book-author {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.record-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #606266;
  
  :deep(.el-tag) {
    &.el-tag--warning {
      background: rgba(212, 175, 55, 0.1);
      border-color: rgba(212, 175, 55, 0.3);
      color: #D4AF37;
    }
  }
}

// 底部
.portal-footer {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  color: rgba(255, 255, 255, 0.7);
  padding: 24px;
  text-align: center;
  
  .footer-container {
    max-width: 1400px;
    margin: 0 auto;
    
    p {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .nav-menu {
    display: none;
  }
  
  .profile-header {
    flex-direction: column;
    text-align: center;
  }
  
  .user-stats {
    justify-content: center;
  }
}
</style>
