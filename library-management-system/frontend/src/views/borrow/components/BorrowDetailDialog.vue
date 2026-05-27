<template>
  <el-dialog
    v-model="dialogVisible"
    title="借阅记录详情"
    width="700px"
    :close-on-click-modal="false"
    class="borrow-detail-dialog"
  >
    <div v-if="record" class="borrow-detail-content">
      <!-- 基本信息 -->
      <div class="info-section">
        <h3 class="section-title">
          <el-icon><User /></el-icon>
          借阅信息
        </h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">记录ID：</span>
            <span class="value">{{ record.id }}</span>
          </div>
          <div class="info-item">
            <span class="label">借阅状态：</span>
            <el-tag :type="getStatusType(record.status)" effect="plain">
              {{ getStatusText(record.status) }}
            </el-tag>
          </div>
          <div class="info-item">
            <span class="label">借阅时间：</span>
            <span class="value">{{ formatDateTime(record.borrowDate) }}</span>
          </div>
          <div class="info-item">
            <span class="label">应还时间：</span>
            <span class="value" :class="{ 'overdue': isOverdue() }">
              {{ formatDateTime(record.dueDate) }}
            </span>
          </div>
          <div class="info-item" v-if="record.returnDate">
            <span class="label">实际归还：</span>
            <span class="value">{{ formatDateTime(record.returnDate) }}</span>
          </div>
          <div class="info-item">
            <span class="label">续借次数：</span>
            <span class="value">{{ record.renewTimes || 0 }} 次</span>
          </div>
          <div class="info-item" v-if="record.fineAmount > 0">
            <span class="label">罚金：</span>
            <span class="value fine-amount">¥{{ record.fineAmount }}</span>
          </div>
        </div>
      </div>

      <!-- 用户信息 -->
      <el-divider />
      <div class="info-section">
        <h3 class="section-title">
          <el-icon><Avatar /></el-icon>
          用户信息
        </h3>
        <div class="user-card">
          <div class="user-avatar">
            <el-avatar :size="60" class="avatar">
              {{ record.userRealName ? record.userRealName.charAt(0) : record.userName.charAt(0) }}
            </el-avatar>
          </div>
          <div class="user-info">
            <div class="user-name">{{ record.userRealName || record.userName }}</div>
            <div class="user-meta">
              <el-tag :type="getRoleType(record.userRole)" size="small" effect="plain">
                {{ getRoleText(record.userRole) }}
              </el-tag>
              <span class="user-account">{{ record.userName }}</span>
            </div>
            <div class="contact-info" v-if="record.userEmail || record.userPhone">
              <span v-if="record.userEmail" class="contact-item">
                <el-icon><Message /></el-icon>
                {{ record.userEmail }}
              </span>
              <span v-if="record.userPhone" class="contact-item">
                <el-icon><Phone /></el-icon>
                {{ record.userPhone }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 图书信息 -->
      <el-divider />
      <div class="info-section">
        <h3 class="section-title">
          <el-icon><Reading /></el-icon>
          图书信息
        </h3>
        <div class="book-card">
          <div class="book-cover">
            <el-image
              :src="record.bookCoverUrl || '/default-book-cover.png'"
              :alt="record.bookTitle"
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
          <div class="book-details">
            <div class="book-title">{{ record.bookTitle }}</div>
            <div class="book-meta">
              <div class="meta-item">
                <span class="meta-label">作者：</span>
                <span class="meta-value">{{ record.bookAuthor }}</span>
              </div>
              <div class="meta-item" v-if="record.bookPublisher">
                <span class="meta-label">出版社：</span>
                <span class="meta-value">{{ record.bookPublisher }}</span>
              </div>
              <div class="meta-item" v-if="record.bookIsbn">
                <span class="meta-label">ISBN：</span>
                <span class="meta-value">{{ record.bookIsbn }}</span>
              </div>
              <div class="meta-item" v-if="record.bookLocation">
                <span class="meta-label">位置：</span>
                <span class="meta-value">{{ record.bookLocation }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 借阅历史（如果有续借记录） -->
      <template v-if="record.renewRecords && record.renewRecords.length > 0">
        <el-divider />
        <div class="info-section">
          <h3 class="section-title">
            <el-icon><Clock /></el-icon>
            续借记录
          </h3>
          <el-timeline class="renew-timeline">
            <el-timeline-item
              v-for="(renew, index) in record.renewRecords"
              :key="index"
              :timestamp="formatDateTime(renew.renewDate)"
              placement="top"
            >
              <div class="timeline-content">
                <div class="timeline-title">第{{ index + 1 }}次续借</div>
                <div class="timeline-desc">
                  新的应还时间：{{ formatDateTime(renew.newDueDate) }}
                </div>
                <div class="timeline-operator" v-if="renew.operatorName">
                  操作员：{{ renew.operatorName }}
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </template>

      <!-- 备注信息 -->
      <template v-if="record.notes">
        <el-divider />
        <div class="info-section">
          <h3 class="section-title">
            <el-icon><EditPen /></el-icon>
            备注信息
          </h3>
          <div class="notes-content">
            {{ record.notes }}
          </div>
        </div>
      </template>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
        <el-button
          v-if="canReturn() && userStore.hasPermission('borrow:write')"
          type="success"
          @click="handleReturn"
        >
          <el-icon><Check /></el-icon>
          归还图书
        </el-button>
        <el-button
          v-if="canRenew() && userStore.hasPermission('borrow:write')"
          type="primary"
          @click="handleRenew"
        >
          <el-icon><Refresh /></el-icon>
          续借图书
        </el-button>
        <el-button
          v-if="canEditNotes() && userStore.hasPermission('borrow:write')"
          @click="handleEditNotes"
        >
          <el-icon><Edit /></el-icon>
          编辑备注
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import borrowApi from '@/api/borrow'
import { useUserStore } from '@/stores/user'
import {
  User,
  Avatar,
  Reading,
  Clock,
  EditPen,
  Picture,
  Message,
  Phone,
  Check,
  Refresh,
  Edit
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  record: {
    type: Object,
    default: null
  }
})

// Emits
const emits = defineEmits(['update:modelValue', 'refresh', 'return', 'renew'])

// 计算属性
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emits('update:modelValue', value)
})

// 方法
const formatDateTime = (dateTime) => {
  if (!dateTime) return '--'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const getStatusType = (status) => {
  const statusMap = {
    'BORROWED': 'success',
    'RETURNED': 'info',
    'OVERDUE': 'danger',
    'LOST': 'warning'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    'BORROWED': '借出',
    'RETURNED': '已归还',
    'OVERDUE': '逾期',
    'LOST': '丢失'
  }
  return statusMap[status] || '未知'
}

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

const isOverdue = () => {
  if (!props.record || props.record.status !== 'BORROWED') return false
  return new Date() > new Date(props.record.dueDate)
}

const canReturn = () => {
  if (!props.record) return false
  return ['BORROWED', 'OVERDUE'].includes(props.record.status)
}

const canRenew = () => {
  if (!props.record) return false
  return props.record.status === 'BORROWED' && (props.record.renewTimes || 0) < 2
}

const canEditNotes = () => {
  return props.record && ['BORROWED', 'OVERDUE'].includes(props.record.status)
}

const handleClose = () => {
  dialogVisible.value = false
}

const handleReturn = () => {
  emits('return', props.record)
  handleClose()
}

const handleRenew = () => {
  emits('renew', props.record)
  handleClose()
}

const handleEditNotes = async () => {
  if (!props.record) return
  try {
    const { value: notes } = await ElMessageBox.prompt('请输入备注内容', '编辑备注', {
      confirmButtonText: '保存',
      cancelButtonText: '取消',
      inputValue: props.record.notes || '',
      inputType: 'textarea'
    })
    const response = await borrowApi.getBorrowRecords({ id: props.record.id, notes })
    ElMessage.success('备注已更新')
    props.record.notes = notes
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error('更新备注失败')
    }
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.borrow-detail-dialog {
  :deep(.el-dialog__body) {
    padding: $spacing-lg;
    max-height: 70vh;
    overflow-y: auto;
    @include element-scrollbar;
  }
}

.borrow-detail-content {
  .info-section {
    margin-bottom: $spacing-lg;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      margin: 0 0 $spacing-md 0;
      font-size: $font-size-medium;
      font-weight: 600;
      color: $text-color-primary;
      
      .el-icon {
        color: $primary-color;
      }
    }
    
    // 信息网格布局
    .info-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: $spacing-md;
      
      .info-item {
        display: flex;
        align-items: center;
        
        .label {
          font-weight: 500;
          color: $text-color-secondary;
          min-width: 80px;
          margin-right: $spacing-sm;
        }
        
        .value {
          color: $text-color-primary;
          flex: 1;
          
          &.overdue {
            color: $danger-color;
            font-weight: 500;
          }
          
          &.fine-amount {
            color: $danger-color;
            font-weight: 600;
            font-size: $font-size-medium;
          }
        }
      }
    }
    
    // 用户卡片
    .user-card {
      display: flex;
      gap: $spacing-md;
      padding: $spacing-lg;
      background: $background-color-light;
      border-radius: $border-radius-large;
      
      .user-avatar {
        .avatar {
          background: $primary-gradient;
          color: white;
          font-weight: 700;
          font-size: 24px;
        }
      }
      
      .user-info {
        flex: 1;
        
        .user-name {
          font-size: $font-size-large;
          font-weight: 600;
          color: $text-color-primary;
          margin-bottom: $spacing-xs;
        }
        
        .user-meta {
          display: flex;
          align-items: center;
          gap: $spacing-sm;
          margin-bottom: $spacing-sm;
          
          .user-account {
            color: $text-color-secondary;
            font-size: $font-size-small;
          }
        }
        
        .contact-info {
          display: flex;
          gap: $spacing-md;
          
          .contact-item {
            display: flex;
            align-items: center;
            gap: $spacing-xs;
            color: $text-color-secondary;
            font-size: $font-size-small;
            
            .el-icon {
              color: $primary-color;
            }
          }
        }
      }
    }
    
    // 图书卡片
    .book-card {
      display: flex;
      gap: $spacing-md;
      padding: $spacing-lg;
      background: $background-color-light;
      border-radius: $border-radius-large;
      
      .book-cover {
        flex-shrink: 0;
        width: 80px;
        height: 110px;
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
      }
      
      .book-details {
        flex: 1;
        
        .book-title {
          font-size: $font-size-large;
          font-weight: 600;
          color: $text-color-primary;
          margin-bottom: $spacing-md;
          line-height: 1.4;
        }
        
        .book-meta {
          .meta-item {
            display: flex;
            margin-bottom: $spacing-xs;
            
            &:last-child {
              margin-bottom: 0;
            }
            
            .meta-label {
              font-weight: 500;
              color: $text-color-secondary;
              min-width: 60px;
              margin-right: $spacing-sm;
            }
            
            .meta-value {
              color: $text-color-primary;
              flex: 1;
            }
          }
        }
      }
    }
    
    // 续借时间线
    .renew-timeline {
      :deep(.el-timeline-item__wrapper) {
        padding-left: 24px;
      }
      
      .timeline-content {
        .timeline-title {
          font-weight: 600;
          color: $text-color-primary;
          margin-bottom: $spacing-xs;
        }
        
        .timeline-desc {
          color: $text-color-regular;
          margin-bottom: $spacing-xs;
          font-size: $font-size-small;
        }
        
        .timeline-operator {
          color: $text-color-secondary;
          font-size: $font-size-small;
        }
      }
    }
    
    // 备注内容
    .notes-content {
      padding: $spacing-md;
      background: $background-color-light;
      border-radius: $border-radius-base;
      color: $text-color-primary;
      line-height: 1.6;
      border-left: 4px solid $primary-color;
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
  .info-grid {
    grid-template-columns: 1fr !important;
  }
  
  .user-card,
  .book-card {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .book-cover {
    margin-bottom: $spacing-md;
  }
}
</style>
