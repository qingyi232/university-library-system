<template>
  <div class="not-found-container">
    <div class="not-found-content">
      <!-- 404 动画图标 -->
      <div class="not-found-animation">
        <div class="number-404">
          <div class="number">4</div>
          <div class="number zero">
            <el-icon :size="120" class="zero-icon">
              <QuestionFilled />
            </el-icon>
          </div>
          <div class="number">4</div>
        </div>
        <div class="floating-icons">
          <el-icon class="float-icon icon-1"><Reading /></el-icon>
          <el-icon class="float-icon icon-2"><Document /></el-icon>
          <el-icon class="float-icon icon-3"><Folder /></el-icon>
          <el-icon class="float-icon icon-4"><Star /></el-icon>
        </div>
      </div>
      
      <!-- 错误信息 -->
      <div class="error-info">
        <h1 class="error-title">页面走丢了</h1>
        <p class="error-description">
          抱歉，您访问的页面不存在或已被删除<br>
          可能是网址输入错误，或者页面已经搬家了
        </p>
      </div>
      
      <!-- 操作按钮 -->
      <div class="error-actions">
        <el-button type="primary" size="large" @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
        <el-button size="large" @click="goBack">
          <el-icon><Back /></el-icon>
          返回上页
        </el-button>
        <el-button size="large" @click="refresh">
          <el-icon><Refresh /></el-icon>
          刷新页面
        </el-button>
      </div>
      
      <!-- 建议链接 -->
      <div class="suggestions">
        <h3>您可能在寻找：</h3>
        <div class="suggestion-links">
          <el-link type="primary" :underline="false" @click="$router.push(userStore.userRole === 'STUDENT' ? '/portal/search' : '/search')">
            <el-icon><Search /></el-icon>
            图书检索
          </el-link>
          <el-link type="primary" :underline="false" @click="goHome()">
            <el-icon><DataAnalysis /></el-icon>
            系统首页
          </el-link>
          <el-link type="primary" :underline="false" @click="$router.push('/profile')" v-if="userStore.isLoggedIn">
            <el-icon><User /></el-icon>
            个人中心
          </el-link>
          <el-link type="primary" :underline="false" @click="$router.push('/books/list')" v-if="userStore.isAdmin || userStore.isLibrarian">
            <el-icon><Reading /></el-icon>
            图书管理
          </el-link>
        </div>
      </div>
    </div>
    
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
      <div class="bg-shape shape-4"></div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  QuestionFilled,
  Reading,
  Document,
  Folder,
  Star,
  HomeFilled,
  Back,
  Refresh,
  Search,
  DataAnalysis,
  User
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 方法
const goHome = () => {
  const target = userStore.userRole === 'STUDENT' ? '/portal' : '/dashboard'
  router.push(target)
}

const goBack = () => {
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    const target = userStore.userRole === 'STUDENT' ? '/portal' : '/dashboard'
    router.push(target)
  }
}

const refresh = () => {
  window.location.reload()
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.not-found-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  @include vertical-center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  
  .not-found-content {
    text-align: center;
    z-index: 2;
    position: relative;
    max-width: 600px;
    padding: $spacing-xl;
    
    // 404动画区域
    .not-found-animation {
      position: relative;
      margin-bottom: $spacing-xl;
      
      .number-404 {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: $spacing-lg;
        margin-bottom: $spacing-lg;
        
        .number {
          font-size: 120px;
          font-weight: 900;
          text-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
          animation: bounce 2s infinite;
          
          &:first-child {
            animation-delay: 0s;
          }
          
          &:last-child {
            animation-delay: 0.4s;
          }
          
          &.zero {
            position: relative;
            font-size: 0;
            
            .zero-icon {
              color: rgba(255, 255, 255, 0.9);
              animation: rotate 3s linear infinite;
            }
          }
        }
      }
      
      .floating-icons {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        pointer-events: none;
        
        .float-icon {
          position: absolute;
          font-size: 24px;
          color: rgba(255, 255, 255, 0.6);
          animation: float 6s ease-in-out infinite;
          
          &.icon-1 {
            top: 20%;
            left: 10%;
            animation-delay: 0s;
          }
          
          &.icon-2 {
            top: 30%;
            right: 15%;
            animation-delay: 1.5s;
          }
          
          &.icon-3 {
            bottom: 30%;
            left: 20%;
            animation-delay: 3s;
          }
          
          &.icon-4 {
            bottom: 20%;
            right: 10%;
            animation-delay: 4.5s;
          }
        }
      }
    }
    
    // 错误信息
    .error-info {
      margin-bottom: $spacing-xl;
      
      .error-title {
        font-size: $font-size-extra-large + 8px;
        font-weight: 700;
        margin-bottom: $spacing-md;
        text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
      }
      
      .error-description {
        font-size: $font-size-medium;
        line-height: 1.6;
        margin-bottom: 0;
        opacity: 0.9;
        color: rgba(255, 255, 255, 0.8);
      }
    }
    
    // 操作按钮
    .error-actions {
      display: flex;
      justify-content: center;
      gap: $spacing-md;
      margin-bottom: $spacing-xl;
      flex-wrap: wrap;
      
      :deep(.el-button) {
        border-radius: $border-radius-round;
        padding: 12px 24px;
        font-weight: 500;
      }
      
      :deep(.el-button--primary) {
        background: rgba(255, 255, 255, 0.2);
        border: 1px solid rgba(255, 255, 255, 0.3);
        color: white;
        
        &:hover {
          background: rgba(255, 255, 255, 0.3);
          border-color: rgba(255, 255, 255, 0.5);
          transform: translateY(-2px);
        }
      }
      
      :deep(.el-button:not(.el-button--primary)) {
        background: transparent;
        border: 1px solid rgba(255, 255, 255, 0.3);
        color: white;
        
        &:hover {
          background: rgba(255, 255, 255, 0.1);
          border-color: rgba(255, 255, 255, 0.5);
          transform: translateY(-2px);
        }
      }
      
      .el-icon {
        margin-right: 6px;
      }
    }
    
    // 建议链接
    .suggestions {
      h3 {
        font-size: $font-size-medium;
        margin-bottom: $spacing-md;
        color: rgba(255, 255, 255, 0.8);
        font-weight: 500;
      }
      
      .suggestion-links {
        display: flex;
        justify-content: center;
        gap: $spacing-lg;
        flex-wrap: wrap;
        
        :deep(.el-link) {
          color: rgba(255, 255, 255, 0.8);
          font-size: $font-size-base;
          padding: $spacing-xs $spacing-sm;
          border-radius: $border-radius-base;
          transition: $transition-base;
          
          &:hover {
            background: rgba(255, 255, 255, 0.1);
            color: white;
            transform: translateY(-1px);
          }
          
          .el-icon {
            margin-right: 4px;
            font-size: 16px;
          }
        }
      }
    }
  }
  
  // 背景装饰
  .background-decoration {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 1;
    overflow: hidden;
    
    .bg-shape {
      position: absolute;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.05);
      
      &.shape-1 {
        width: 200px;
        height: 200px;
        top: 10%;
        left: -100px;
        animation: float 8s ease-in-out infinite;
      }
      
      &.shape-2 {
        width: 150px;
        height: 150px;
        top: 60%;
        right: -75px;
        animation: float 10s ease-in-out infinite reverse;
      }
      
      &.shape-3 {
        width: 100px;
        height: 100px;
        bottom: 20%;
        left: 20%;
        animation: float 6s ease-in-out infinite;
        animation-delay: 2s;
      }
      
      &.shape-4 {
        width: 120px;
        height: 120px;
        top: 40%;
        left: -60px;
        animation: float 12s ease-in-out infinite reverse;
        animation-delay: 4s;
      }
    }
  }
}

// 动画
@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
  }
  33% {
    transform: translateY(-20px) rotate(120deg);
  }
  66% {
    transform: translateY(20px) rotate(240deg);
  }
}

// 响应式适配
@include respond-to(mobile) {
  .not-found-container {
    .not-found-content {
      padding: $spacing-lg;
      
      .not-found-animation {
        .number-404 {
          .number {
            font-size: 80px;
          }
          
          &.zero .zero-icon {
            font-size: 80px;
          }
        }
      }
      
      .error-info {
        .error-title {
          font-size: $font-size-large + 4px;
        }
        
        .error-description {
          font-size: $font-size-base;
        }
      }
      
      .error-actions {
        flex-direction: column;
        align-items: center;
        
        :deep(.el-button) {
          width: 200px;
        }
      }
      
      .suggestions {
        .suggestion-links {
          flex-direction: column;
          gap: $spacing-sm;
        }
      }
    }
  }
}
</style>
