<template>
  <el-dialog
    v-model="dialogVisible"
    title="图书详情"
    width="800px"
    :close-on-click-modal="false"
    class="book-detail-dialog"
  >
    <div v-if="book" class="book-detail-content">
      <!-- 图书基本信息 -->
      <div class="book-basic-info">
        <div class="book-cover">
          <el-image
            :src="book.coverUrl || '/default-book-cover.png'"
            :alt="book.title"
            fit="cover"
            class="cover-image"
          >
            <template #error>
              <div class="cover-placeholder">
                <el-icon :size="60"><Picture /></el-icon>
                <div>暂无封面</div>
              </div>
            </template>
          </el-image>
        </div>
        
        <div class="book-info">
          <h2 class="book-title">{{ book.title }}</h2>
          <div v-if="book.subtitle" class="book-subtitle">{{ book.subtitle }}</div>
          
          <div class="info-grid">
            <div class="info-item">
              <span class="label">作者：</span>
              <span class="value">{{ book.author }}</span>
            </div>
            <div class="info-item" v-if="book.translator">
              <span class="label">译者：</span>
              <span class="value">{{ book.translator }}</span>
            </div>
            <div class="info-item">
              <span class="label">出版社：</span>
              <span class="value">{{ book.publisher }}</span>
            </div>
            <div class="info-item" v-if="book.publishDate">
              <span class="label">出版日期：</span>
              <span class="value">{{ formatDate(book.publishDate) }}</span>
            </div>
            <div class="info-item">
              <span class="label">ISBN：</span>
              <span class="value">{{ book.isbn || '暂无' }}</span>
            </div>
            <div class="info-item" v-if="book.pages">
              <span class="label">页数：</span>
              <span class="value">{{ book.pages }}页</span>
            </div>
            <div class="info-item" v-if="book.price">
              <span class="label">价格：</span>
              <span class="value">¥{{ book.price }}</span>
            </div>
            <div class="info-item" v-if="book.language">
              <span class="label">语言：</span>
              <span class="value">{{ book.language }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 馆藏信息 -->
      <el-divider content-position="left">馆藏信息</el-divider>
      
      <div class="collection-info">
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="stat-card total">
              <div class="stat-icon">
                <el-icon><Collection /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ book.totalQuantity }}</div>
                <div class="stat-label">馆藏总数</div>
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-card available">
              <div class="stat-icon">
                <el-icon><Check /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ book.availableQuantity }}</div>
                <div class="stat-label">可借数量</div>
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-card borrowed">
              <div class="stat-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ book.borrowedQuantity }}</div>
                <div class="stat-label">借出数量</div>
              </div>
            </div>
          </el-col>
        </el-row>
        
        <div class="location-info">
          <div class="location-item">
            <el-icon><Location /></el-icon>
            <span class="location-text">馆藏位置：{{ book.location || '未设置' }}</span>
          </div>
          <div class="location-item">
            <el-icon><Files /></el-icon>
            <span class="location-text">索书号：{{ book.callNumber || '未设置' }}</span>
          </div>
          <div class="location-item">
            <el-icon><Folder /></el-icon>
            <span class="location-text">图书分类：{{ book.categoryName || '未分类' }}</span>
          </div>
        </div>
      </div>
      
      <!-- 内容简介 -->
      <el-divider content-position="left">内容简介</el-divider>
      
      <div class="book-summary">
        <p v-if="book.summary" class="summary-text">{{ book.summary }}</p>
        <div v-else class="no-summary">
          <el-icon><Warning /></el-icon>
          <span>暂无内容简介</span>
        </div>
      </div>
      
      <!-- 关键词 -->
      <div v-if="book.keywords" class="book-keywords">
        <el-divider content-position="left">关键词</el-divider>
        <div class="keywords-container">
          <el-tag
            v-for="keyword in getKeywords(book.keywords)"
            :key="keyword"
            class="keyword-tag"
            type="info"
            effect="plain"
          >
            {{ keyword }}
          </el-tag>
        </div>
      </div>
      
      <!-- 状态信息 -->
      <el-divider content-position="left">状态信息</el-divider>
      
      <div class="status-info">
        <div class="status-item">
          <span class="status-label">当前状态：</span>
          <el-tag :type="getStatusType(book.status)" effect="plain">
            {{ getStatusText(book.status) }}
          </el-tag>
        </div>
        <div class="status-item">
          <span class="status-label">创建时间：</span>
          <span class="status-value">{{ formatDateTime(book.createdTime) }}</span>
        </div>
        <div class="status-item">
          <span class="status-label">更新时间：</span>
          <span class="status-value">{{ formatDateTime(book.updatedTime) }}</span>
        </div>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
        <el-button type="primary" @click="handleEdit" v-if="userStore.hasPermission('book:write')">
          <el-icon><Edit /></el-icon>
          编辑图书
        </el-button>
        <el-button type="success" @click="handleViewHistory">
          <el-icon><Clock /></el-icon>
          借阅历史
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Picture,
  Collection,
  Check,
  Document,
  Location,
  Files,
  Folder,
  Warning,
  Edit,
  Clock
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  book: {
    type: Object,
    default: null
  }
})

// Emits
const emits = defineEmits(['update:modelValue', 'refresh'])

// 计算属性
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emits('update:modelValue', value)
})

// 方法
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatDateTime = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const getKeywords = (keywords) => {
  if (!keywords) return []
  return keywords.split(',').map(k => k.trim()).filter(k => k)
}

const getStatusType = (status) => {
  const statusMap = {
    0: 'info',
    1: 'success',
    2: 'warning'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '停用',
    1: '正常',
    2: '维护中'
  }
  return statusMap[status] || '未知'
}

const handleClose = () => {
  dialogVisible.value = false
}

const handleEdit = () => {
  if (props.book && props.book.id) {
    router.push(`/books/edit/${props.book.id}`)
    handleClose()
  }
}

const handleViewHistory = () => {
  if (props.book && props.book.id) {
    router.push({ path: '/borrow/records', query: { bookId: props.book.id } })
    handleClose()
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.book-detail-dialog {
  :deep(.el-dialog__body) {
    padding: $spacing-lg;
    max-height: 70vh;
    overflow-y: auto;
    @include element-scrollbar;
  }
}

.book-detail-content {
  // 基本信息区域
  .book-basic-info {
    display: flex;
    gap: $spacing-lg;
    margin-bottom: $spacing-lg;
    
    .book-cover {
      flex-shrink: 0;
      width: 160px;
      height: 220px;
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
        background: $background-color-light;
        @include vertical-center;
        flex-direction: column;
        color: $text-color-placeholder;
        gap: $spacing-sm;
      }
    }
    
    .book-info {
      flex: 1;
      
      .book-title {
        margin: 0 0 $spacing-xs 0;
        font-size: $font-size-extra-large;
        font-weight: 600;
        color: $text-color-primary;
        line-height: 1.4;
      }
      
      .book-subtitle {
        margin-bottom: $spacing-md;
        font-size: $font-size-medium;
        color: $text-color-secondary;
        font-style: italic;
      }
      
      .info-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: $spacing-sm;
        
        .info-item {
          display: flex;
          
          .label {
            font-weight: 500;
            color: $text-color-secondary;
            min-width: 80px;
          }
          
          .value {
            color: $text-color-primary;
            flex: 1;
          }
        }
      }
    }
  }
  
  // 馆藏信息区域
  .collection-info {
    .stat-card {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      padding: $spacing-lg;
      border-radius: $border-radius-large;
      box-shadow: $box-shadow-base;
      transition: $transition-base;
      
      &:hover {
        @include shadow-level(2);
      }
      
      .stat-icon {
        width: 48px;
        height: 48px;
        border-radius: 50%;
        @include vertical-center;
        color: white;
        font-size: 20px;
      }
      
      .stat-content {
        .stat-number {
          font-size: 28px;
          font-weight: 700;
          color: $text-color-primary;
          line-height: 1;
        }
        
        .stat-label {
          font-size: $font-size-small;
          color: $text-color-secondary;
          margin-top: 2px;
        }
      }
      
      &.total .stat-icon {
        background: $primary-color;
      }
      
      &.available .stat-icon {
        background: $success-color;
      }
      
      &.borrowed .stat-icon {
        background: $warning-color;
      }
    }
    
    .location-info {
      margin-top: $spacing-lg;
      
      .location-item {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        padding: $spacing-sm 0;
        border-bottom: 1px solid $border-color-extra-light;
        
        &:last-child {
          border-bottom: none;
        }
        
        .el-icon {
          color: $text-color-secondary;
        }
        
        .location-text {
          color: $text-color-primary;
          font-size: $font-size-base;
        }
      }
    }
  }
  
  // 内容简介区域
  .book-summary {
    .summary-text {
      line-height: 1.8;
      color: $text-color-primary;
      margin: 0;
      text-align: justify;
    }
    
    .no-summary {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: $spacing-sm;
      color: $text-color-placeholder;
      padding: $spacing-lg 0;
    }
  }
  
  // 关键词区域
  .book-keywords {
    .keywords-container {
      display: flex;
      flex-wrap: wrap;
      gap: $spacing-sm;
      
      .keyword-tag {
        cursor: default;
      }
    }
  }
  
  // 状态信息区域
  .status-info {
    display: flex;
    flex-direction: column;
    gap: $spacing-sm;
    
    .status-item {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      
      .status-label {
        font-weight: 500;
        color: $text-color-secondary;
        min-width: 80px;
      }
      
      .status-value {
        color: $text-color-primary;
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: $spacing-sm;
}

// 响应式适配
@include respond-to(tablet) {
  .book-basic-info {
    flex-direction: column;
    align-items: center;
    
    .book-cover {
      width: 120px;
      height: 160px;
    }
    
    .book-info {
      text-align: center;
      
      .info-grid {
        grid-template-columns: 1fr;
      }
    }
  }
  
  .collection-info {
    .stat-card {
      flex-direction: column;
      text-align: center;
      
      .stat-icon {
        margin-bottom: $spacing-sm;
      }
    }
  }
}
</style>
