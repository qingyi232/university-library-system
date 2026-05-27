<template>
  <div class="app-container">
    <el-container class="layout-container">
      <!-- 侧边栏 -->
      <el-aside :width="sidebarWidth" class="sidebar-container">
        <div class="sidebar-header">
          <div class="logo-container" @click="goHome">
            <el-icon :size="32" class="logo-icon">
              <Reading />
            </el-icon>
            <h1 v-show="!isCollapse" class="logo-title">图书馆</h1>
          </div>
        </div>
        
        <el-scrollbar class="sidebar-scrollbar">
          <el-menu
            :default-active="activeMenuIndex"
            :collapse="isCollapse"
            :unique-opened="false"
            class="sidebar-menu"
            @select="handleMenuSelect"
          >
            <template v-for="route in menuRoutes">
              <!-- 单级菜单 -->
              <el-menu-item
                v-if="!route.children || route.children.length === 0"
                :key="route.path + '_single'"
                :index="route.path"
                class="menu-item"
              >
                <el-icon v-if="route.meta?.icon">
                  <component :is="route.meta.icon" />
                </el-icon>
                <template #title>{{ route.meta?.title }}</template>
              </el-menu-item>
              
              <!-- 多级菜单 -->
              <el-sub-menu
                v-else
                :key="route.path + '_multi'"
                :index="route.path"
                class="submenu-item"
              >
                <template #title>
                  <el-icon v-if="route.meta?.icon">
                    <component :is="route.meta.icon" />
                  </el-icon>
                  <span>{{ route.meta?.title }}</span>
                </template>
                
                <el-menu-item
                  v-for="child in route.children"
                  :key="child.path"
                  :index="getFullPath(route.path, child.path)"
                  class="submenu-child"
                >
                  <el-icon v-if="child.meta?.icon">
                    <component :is="child.meta.icon" />
                  </el-icon>
                  <template #title>{{ child.meta?.title }}</template>
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </el-scrollbar>
      </el-aside>
      
      <!-- 主要内容区 -->
      <el-container class="main-container">
        <!-- 顶部导航栏 -->
        <el-header height="60px" class="header-container">
          <div class="header-left">
            <!-- 折叠按钮 -->
            <el-button
              :icon="isCollapse ? Expand : Fold"
              class="collapse-btn"
              @click="toggleSidebar"
            />
            
            <!-- 面包屑导航 -->
            <el-breadcrumb separator="/" class="breadcrumb">
              <el-breadcrumb-item
                v-for="item in breadcrumbList"
                :key="item.path"
                :to="item.path"
              >
                {{ item.title }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          
          <div class="header-right">
            <!-- 搜索框 -->
            <div class="search-container">
              <el-input
                v-model="searchQuery"
                placeholder="搜索图书..."
                :prefix-icon="Search"
                class="search-input"
                @keyup.enter="handleSearch"
              />
            </div>
            
            <!-- 通知 -->
            <el-dropdown trigger="click" class="notification-dropdown">
              <el-badge :value="notificationCount" :max="99">
                <el-button :icon="Bell" circle class="notification-btn" />
              </el-badge>
              <template #dropdown>
                <el-dropdown-menu class="notification-menu">
                  <div class="notification-header">
                    <span>通知消息</span>
                    <el-link type="primary" @click="markAllAsRead">全部已读</el-link>
                  </div>
                  <el-scrollbar max-height="300px">
                    <div
                      v-for="notification in notifications"
                      :key="notification.id"
                      class="notification-item"
                      :class="{ unread: !notification.read }"
                      @click="handleNotificationClick(notification)"
                    >
                      <div class="notification-content">
                        <div class="notification-title">{{ notification.title }}</div>
                        <div class="notification-desc">{{ notification.message }}</div>
                        <div class="notification-time">{{ formatTime(notification.createdTime) }}</div>
                      </div>
                    </div>
                  </el-scrollbar>
                  <div class="notification-footer">
                    <el-link type="primary" @click="viewAllNotifications">查看全部</el-link>
                  </div>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            
            <!-- 用户信息 -->
            <el-dropdown trigger="click" class="user-dropdown">
              <div class="user-info">
                <el-avatar :size="36" class="user-avatar">
                  {{ userInitial }}
                </el-avatar>
                <span v-show="!isCollapse" class="user-name">{{ userStore.userName }}</span>
                <el-icon class="dropdown-icon">
                  <ArrowDown />
                </el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="goToProfile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="changePassword">
                    <el-icon><Lock /></el-icon>
                    修改密码
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <!-- 主要内容 -->
        <el-main class="main-content">
          <div class="content-wrapper">
            <router-view v-slot="{ Component, route }">
              <transition name="fade-transform" mode="out-in">
                <component :is="Component" :key="route.path" />
              </transition>
            </router-view>
          </div>
        </el-main>
      </el-container>
    </el-container>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px" align-center>
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="80px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePasswordChange">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import userApi from '@/api/users'
import {
  Reading,
  Expand,
  Fold,
  Search,
  Bell,
  User,
  Lock,
  SwitchButton,
  ArrowDown,
  DataAnalysis,
  Document,
  TrendCharts,
  Avatar,
  Notebook
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 响应式数据
const isCollapse = ref(false)
const searchQuery = ref('')
const notificationCount = ref(3)
const notifications = ref([
  {
    id: 1,
    title: '图书到期提醒',
    message: '您借阅的《算法导论》将于明天到期，请及时归还',
    createdTime: new Date(),
    read: false
  },
  {
    id: 2,
    title: '预约通知',
    message: '您预约的《深入理解计算机系统》已可借阅',
    createdTime: new Date(Date.now() - 3600000),
    read: false
  },
  {
    id: 3,
    title: '系统通知',
    message: '图书馆将于本周末进行系统维护',
    createdTime: new Date(Date.now() - 7200000),
    read: true
  }
])

const passwordDialogVisible = ref(false)
const passwordFormRef = ref()
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 计算属性
const sidebarWidth = computed(() => isCollapse.value ? '64px' : '250px')

const userInitial = computed(() => {
  return userStore.userName ? userStore.userName.charAt(0).toUpperCase() : 'U'
})

const activeMenuIndex = computed(() => {
  return route.path
})

const breadcrumbList = computed(() => {
  // 与侧栏一致：隐藏路由（如 /books/edit/:id）不出现在面包屑，避免误点进入错误路径
  const matched = route.matched.filter(
    (item) => item.meta && item.meta.title && !item.meta.hidden
  )
  return matched.map((item) => ({
    title: item.meta.title,
    path: item.path
  }))
})

// 根据用户角色过滤菜单
const menuRoutes = computed(() => {
  const routes = router.getRoutes()
  const mainLayoutRoute = routes.find(route => route.path === '/')
  
  if (!mainLayoutRoute || !mainLayoutRoute.children) {
    return []
  }
  
  return mainLayoutRoute.children
    .filter(route => {
      if (!route.meta || !route.meta.title) {
        return false
      }
      if (route.meta.hidden) {
        return false
      }
      if (route.meta.roles && route.meta.roles.length > 0) {
        if (!route.meta.roles.includes(userStore.userRole)) {
          return false
        }
      }
      return true
    })
    .map(route => ({
      ...route,
      path: route.path.startsWith('/') ? route.path : '/' + route.path,
      children: route.children
        ? route.children
            .filter(child => !child.meta?.hidden)
            .map(child => ({
              ...child,
              path: child.path.startsWith('/') ? child.path : child.path
            }))
        : undefined
    }))
})

// 密码表单验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 方法
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
  localStorage.setItem('sidebarCollapse', isCollapse.value.toString())
}

const handleMenuSelect = (index) => {
  if (index !== route.path) {
    router.push(index)
  }
}

const getFullPath = (parentPath, childPath) => {
  if (childPath.startsWith('/')) {
    return childPath
  }
  return `${parentPath}/${childPath}`
}

const goHome = () => {
  const target = userStore.userRole === 'STUDENT' ? '/portal' : '/dashboard'
  router.push(target)
}

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    router.push({
      path: '/search',
      query: { keyword: searchQuery.value.trim() }
    })
  }
}

const handleNotificationClick = (notification) => {
  // 标记为已读
  notification.read = true
  updateNotificationCount()
  
  // 根据通知类型跳转到相应页面
  if (notification.title.includes('到期')) {
    router.push('/my-books/borrowed')
  } else if (notification.title.includes('预约')) {
    router.push('/my-books/reserved')
  }
}

const markAllAsRead = () => {
  notifications.value.forEach(notification => {
    notification.read = true
  })
  updateNotificationCount()
}

const updateNotificationCount = () => {
  notificationCount.value = notifications.value.filter(n => !n.read).length
}

const viewAllNotifications = () => {
  notifications.value.forEach(n => n.read = true)
  notificationCount.value = 0
  ElMessage.success('所有通知已标记为已读')
}

const formatTime = (time) => {
  const now = new Date()
  const diff = now.getTime() - time.getTime()
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 60) {
    return `${minutes}分钟前`
  } else if (hours < 24) {
    return `${hours}小时前`
  } else {
    return `${days}天前`
  }
}

const goToProfile = () => {
  // 根据用户角色跳转到不同的个人中心
  const userRole = userStore.userRole
  if (userRole === 'STUDENT') {
    router.push('/portal/profile')
  } else {
    router.push('/profile')
  }
}

const changePassword = () => {
  passwordDialogVisible.value = true
}

const handlePasswordChange = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const userId = userStore.userInfo?.id
        if (!userId) return
        const response = await userApi.changePassword(userId, {
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword
        })
        if (response.code === 200) {
          ElMessage.success('密码修改成功，请重新登录')
          passwordDialogVisible.value = false
          Object.keys(passwordForm.value).forEach(key => {
            passwordForm.value[key] = ''
          })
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

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    userStore.logout()
    router.push('/login')
    ElMessage.success('已安全退出')
    
  } catch (error) {
    // 用户取消退出
  }
}

// 监听路由变化
watch(route, () => {
  searchQuery.value = route.query.keyword || ''
})

// 组件挂载时的处理
onMounted(() => {
  // 恢复侧边栏状态
  const savedCollapse = localStorage.getItem('sidebarCollapse')
  if (savedCollapse !== null) {
    isCollapse.value = savedCollapse === 'true'
  }
  
  // 初始化搜索query
  searchQuery.value = route.query.keyword || ''
  
  // 更新通知数量
  updateNotificationCount()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.app-container {
  height: 100vh;
  background: $background-color-base;
}

.layout-container {
  height: 100%;
}

// 现代化侧边栏样式
.sidebar-container {
  background: linear-gradient(180deg, rgba(31, 41, 55, 0.95) 0%, rgba(17, 24, 39, 0.95) 100%);
  backdrop-filter: blur(20px);
  box-shadow: $shadow-xl;
  border-right: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1001;
  
  .sidebar-header {
    height: 60px;
    @include vertical-center;
    padding: 0 $spacing-md;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    
    .logo-container {
      display: flex;
      align-items: center;
      cursor: pointer;
      color: white;
      
      .logo-icon {
        margin-right: $spacing-sm;
        transition: $transition-base;
      }
      
      .logo-title {
        font-size: $font-size-large;
        font-weight: 600;
        margin: 0;
        white-space: nowrap;
        transition: $transition-base;
      }
      
      &:hover {
        .logo-icon {
          transform: scale(1.1);
        }
      }
    }
  }
  
  .sidebar-scrollbar {
    height: calc(100vh - 60px);
    
    .sidebar-menu {
      border: none;
      background: transparent;
      
      :deep(.el-menu-item) {
        color: rgba(255, 255, 255, 0.95);
        background: transparent;
        border-right: 3px solid transparent;
        font-weight: 500;
        
        &:hover {
          background: rgba(255, 255, 255, 0.15);
          color: white;
        }
        
        &.is-active {
          background: rgba(255, 255, 255, 0.2);
          color: white;
          border-right-color: #64b5f6;
        }
        
        .el-icon {
          margin-right: $spacing-sm;
        }
      }
      
      :deep(.el-sub-menu) {
        .el-sub-menu__title {
          color: rgba(255, 255, 255, 0.95);
          background: transparent;
          font-weight: 500;
          
          &:hover {
            background: rgba(255, 255, 255, 0.15);
            color: white;
          }
          
          .el-icon {
            margin-right: $spacing-sm;
          }
        }
        
        .el-menu {
          background: rgba(0, 0, 0, 0.2);
          
          .el-menu-item {
            background: transparent;
            min-height: 40px;
            color: rgba(255, 255, 255, 0.9);
            font-weight: 500;
            
            &:hover {
              background: rgba(255, 255, 255, 0.1);
              color: white;
            }
            
            &.is-active {
              background: rgba(255, 255, 255, 0.1);
              border-right-color: rgba(255, 255, 255, 0.5);
            }
          }
        }
      }
    }
  }
}

// 主要内容区样式
.main-container {
  height: 100%;
  overflow: hidden;
}

.header-container {
  background: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 $spacing-lg;
  position: relative;
  z-index: 1000;
  
  .header-left {
    display: flex;
    align-items: center;
    flex: 1;
    
    .collapse-btn {
      margin-right: $spacing-lg;
      border: none;
      background: transparent;
      color: $text-color-regular;
      
      &:hover,
      &:focus {
        background: $background-color-light;
        color: $primary-color;
      }
    }
    
    .breadcrumb {
      :deep(.el-breadcrumb__item) {
        .el-breadcrumb__inner {
          color: $text-color-regular;
          font-weight: 400;
          
          &:hover {
            color: $primary-color;
          }
        }
        
        &:last-child {
          .el-breadcrumb__inner {
            color: $text-color-primary;
            font-weight: 500;
          }
        }
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    
    .search-container {
      .search-input {
        width: 250px;
        
        :deep(.el-input__wrapper) {
          border-radius: 20px;
          transition: $transition-base;
          
          &:hover,
          &.is-focus {
            box-shadow: 0 2px 8px rgba($primary-color, 0.2);
          }
        }
      }
    }
    
    .notification-dropdown {
      .notification-btn {
        border: none;
        background: transparent;
        color: $text-color-regular;
        
        &:hover,
        &:focus {
          background: $background-color-light;
          color: $primary-color;
        }
      }
      
      :deep(.el-badge__content) {
        background: $danger-color;
        border: none;
      }
    }
    
    .user-dropdown {
      .user-info {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        padding: $spacing-xs $spacing-sm;
        border-radius: $border-radius-round;
        cursor: pointer;
        transition: $transition-base;
        
        &:hover {
          background: $background-color-light;
        }
        
        .user-avatar {
          background: $primary-gradient;
          color: white;
          font-weight: 600;
        }
        
        .user-name {
          color: $text-color-primary;
          font-weight: 500;
          max-width: 100px;
          @include ellipsis;
        }
        
        .dropdown-icon {
          color: $text-color-secondary;
          transition: $transition-base;
        }
        
        &:hover .dropdown-icon {
          color: $text-color-primary;
        }
      }
    }
  }
}

// 通知菜单样式
:deep(.notification-menu) {
  width: 350px;
  padding: 0;
  
  .notification-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: $spacing-md $spacing-lg;
    border-bottom: 1px solid $border-color-lighter;
    font-weight: 600;
  }
  
  .notification-item {
    padding: $spacing-md $spacing-lg;
    border-bottom: 1px solid $border-color-extra-light;
    cursor: pointer;
    transition: $transition-base;
    
    &:hover {
      background: $background-color-light;
    }
    
    &.unread {
      background: rgba($primary-color, 0.05);
      border-left: 3px solid $primary-color;
    }
    
    .notification-content {
      .notification-title {
        font-weight: 500;
        color: $text-color-primary;
        margin-bottom: 4px;
        @include ellipsis;
      }
      
      .notification-desc {
        color: $text-color-secondary;
        font-size: $font-size-small;
        margin-bottom: 4px;
        @include ellipsis(2);
      }
      
      .notification-time {
        color: $text-color-placeholder;
        font-size: $font-size-extra-small;
      }
    }
  }
  
  .notification-footer {
    padding: $spacing-sm $spacing-lg;
    text-align: center;
    border-top: 1px solid $border-color-lighter;
  }
}

// 现代化主内容区样式
.main-content {
  height: calc(100vh - 60px);
  padding: 0;
  overflow: hidden;
  background: rgba(248, 250, 252, 0.8);
  
  .content-wrapper {
    height: 100%;
    padding: $spacing-lg;
    overflow-y: auto;
    @include element-scrollbar;
    
    // 内容页面卡片样式增强
    :deep(.el-card) {
      background: $glass-background;
      backdrop-filter: $glass-backdrop;
      border: 1px solid $glass-border;
      box-shadow: $shadow-lg;
      border-radius: 16px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: $shadow-xl;
      }
      
      .el-card__header {
        background: rgba(255, 255, 255, 0.1);
        backdrop-filter: blur(10px);
        border-bottom: 1px solid rgba(255, 255, 255, 0.1);
        border-radius: 16px 16px 0 0;
        
        h2, h3 {
          background: $primary-gradient;
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          background-clip: text;
          font-weight: 600;
        }
      }
    }
  }
}

// 页面切换动画
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

// 响应式适配
@include respond-to(tablet) {
  .header-right {
    .search-container {
      display: none;
    }
  }
}

@include respond-to(mobile) {
  .sidebar-container {
    position: fixed;
    top: 0;
    left: 0;
    height: 100vh;
    z-index: 1002;
    transform: translateX(-100%);
    
    &.mobile-show {
      transform: translateX(0);
    }
  }
  
  .header-left {
    .breadcrumb {
      display: none;
    }
  }
  
  .header-right {
    gap: $spacing-sm;
    
    .user-info {
      .user-name {
        display: none;
      }
    }
  }
}

// 自定义滚动条
@include custom-scrollbar;
</style>
