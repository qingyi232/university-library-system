<template>
  <div class="reservations-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <h2><el-icon><Calendar /></el-icon>预约管理</h2>
          <div class="header-actions">
            <el-button type="primary" @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 统计卡片 -->
      <div class="stats-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-card primary">
              <div class="stat-icon">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.pending }}</div>
                <div class="stat-label">待处理</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card success">
              <div class="stat-icon">
                <el-icon><Check /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.approved }}</div>
                <div class="stat-label">已通过</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card warning">
              <div class="stat-icon">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.expired }}</div>
                <div class="stat-label">已过期</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card danger">
              <div class="stat-icon">
                <el-icon><Close /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.cancelled }}</div>
                <div class="stat-label">已取消</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-form :model="searchForm" :inline="true">
          <el-form-item label="图书名称">
            <el-input 
              v-model="searchForm.bookTitle" 
              placeholder="请输入图书名称"
              @keyup.enter="handleSearch"
              clearable
            />
          </el-form-item>
          <el-form-item label="用户名">
            <el-input 
              v-model="searchForm.username" 
              placeholder="请输入用户名"
              @keyup.enter="handleSearch"
              clearable
            />
          </el-form-item>
          <el-form-item label="预约状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="有效/待处理" value="ACTIVE" />
              <el-option label="已履行" value="FULFILLED" />
              <el-option label="已取消" value="CANCELLED" />
              <el-option label="已过期" value="EXPIRED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 预约列表 -->
      <div class="table-section">
        <el-table 
          :data="reservationList" 
          v-loading="loading"
          stripe
          border
        >
          <el-table-column prop="id" label="预约编号" width="100" />
          <el-table-column prop="bookTitle" label="图书信息" width="220">
            <template #default="scope">
              <div class="book-info">
                <div class="book-title">{{ scope.row.bookTitle }}</div>
                <div class="book-author">作者：{{ scope.row.bookAuthor }}</div>
                <div class="book-isbn">ISBN：{{ scope.row.bookIsbn }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="预约用户" width="140">
            <template #default="scope">
              <div class="user-info">
                <div class="username">{{ scope.row.username }}</div>
                <div class="real-name">{{ scope.row.userRealName }}</div>
                <div class="user-role">{{ getRoleText(scope.row.userRole) }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="reservationDate" label="预约时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.reservationDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="expiryDate" label="过期时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.expiryDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button 
                v-if="scope.row.status === 'ACTIVE' || scope.row.status === 'PENDING'" 
                type="success" 
                size="small" 
                @click="handleApprove(scope.row)"
              >
                通过
              </el-button>
              <el-button 
                v-if="scope.row.status === 'ACTIVE' || scope.row.status === 'PENDING'" 
                type="danger" 
                size="small" 
                @click="handleCancel(scope.row)"
              >
                取消
              </el-button>
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 分页 -->
        <el-pagination
          :current-page="pagination.page"
          :page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          class="pagination"
        />
      </div>
    </el-card>

    <!-- 预约详情弹窗 -->
    <el-dialog v-model="detailVisible" title="预约详情" width="500px">
      <template v-if="currentReservation">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="图书名称">{{ currentReservation.bookTitle }}</el-descriptions-item>
          <el-descriptions-item label="预约人">{{ currentReservation.userRealName }} ({{ currentReservation.username }})</el-descriptions-item>
          <el-descriptions-item label="角色">{{ getRoleText(currentReservation.userRole) }}</el-descriptions-item>
          <el-descriptions-item label="预约时间">{{ currentReservation.reserveDate || currentReservation.createdTime }}</el-descriptions-item>
          <el-descriptions-item label="过期时间">{{ currentReservation.expireDate || '--' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentReservation.status)">{{ getStatusText(currentReservation.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentReservation.notes || '无' }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Refresh, Search, Clock, Check, Warning, Close } from '@element-plus/icons-vue'
import borrowApi from '@/api/borrow'
import dayjs from 'dayjs'

const loading = ref(false)
const reservationList = ref([])

const statistics = ref({
  pending: 0,
  approved: 0,
  expired: 0,
  cancelled: 0
})

const searchForm = reactive({
  bookTitle: '',
  username: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const fetchReservationList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.page,
      size: pagination.size,
      keyword: searchForm.bookTitle || searchForm.username || undefined,
      status: searchForm.status || undefined
    }
    
    const response = await borrowApi.getReservationRecords(params)
    if (response.code === 200) {
      reservationList.value = response.data.records || response.data.list || response.data || []
      pagination.total = response.data.total || reservationList.value.length
      
      const list = reservationList.value
      statistics.value = {
        pending: list.filter(r => r.status === 'ACTIVE' || r.status === 'PENDING').length,
        approved: list.filter(r => r.status === 'FULFILLED' || r.status === 'APPROVED').length,
        expired: list.filter(r => r.status === 'EXPIRED').length,
        cancelled: list.filter(r => r.status === 'CANCELLED').length
      }
    } else {
      ElMessage.error(response.message || '获取预约记录失败')
    }
  } catch (error) {
    console.error('获取预约记录失败:', error)
    ElMessage.error('获取预约记录失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchReservationList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    bookTitle: '',
    username: '',
    status: ''
  })
  pagination.page = 1
  fetchReservationList()
}

const handleRefresh = () => {
  fetchReservationList()
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchReservationList()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchReservationList()
}

const handleApprove = async (reservation) => {
  try {
    await ElMessageBox.confirm(`确定要通过用户 "${reservation.userRealName}" 的预约申请吗？`, '通过确认')
    
    const response = await borrowApi.processReservation(reservation.id, {
      action: 'APPROVE'
    })
    
    if (response.code === 200) {
      ElMessage.success('预约已通过')
      fetchReservationList()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('通过预约失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const handleCancel = async (reservation) => {
  try {
    await ElMessageBox.confirm(`确定要取消用户 "${reservation.userRealName}" 的预约申请吗？`, '取消确认', {
      type: 'warning'
    })
    
    const response = await borrowApi.cancelReservation(reservation.id)
    
    if (response.code === 200) {
      ElMessage.success('预约已取消')
      fetchReservationList()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预约失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const detailVisible = ref(false)
const currentReservation = ref(null)

const handleView = (reservation) => {
  currentReservation.value = reservation
  detailVisible.value = true
}

const getRoleText = (role) => {
  const roleTexts = {
    'ADMIN': '管理员',
    'LIBRARIAN': '图书馆员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return roleTexts[role] || role
}

const getStatusType = (status) => {
  const types = {
    'ACTIVE': 'warning',
    'PENDING': 'warning',
    'FULFILLED': 'success',
    'APPROVED': 'success',
    'CANCELLED': 'danger',
    'EXPIRED': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'ACTIVE': '有效',
    'PENDING': '待处理',
    'FULFILLED': '已履行',
    'APPROVED': '已通过',
    'CANCELLED': '已取消',
    'EXPIRED': '已过期'
  }
  return texts[status] || status
}

const formatDateTime = (datetime) => {
  return dayjs(datetime).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  fetchReservationList()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.reservations-container {
  padding: $spacing-lg;
}

.page-card {
  @include card-style;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  
  h2 {
    margin: 0;
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    font-weight: 600;
  }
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
    
    &.primary {
      .stat-icon {
        background: rgba($primary-color, 0.15);
        color: $primary-color;
      }
      .stat-number {
        color: $primary-color;
      }
    }
    
    &.success {
      .stat-icon {
        background: rgba($success-color, 0.15);
        color: $success-color;
      }
      .stat-number {
        color: $success-color;
      }
    }
    
    &.warning {
      .stat-icon {
        background: rgba($warning-color, 0.15);
        color: $warning-color;
      }
      .stat-number {
        color: $warning-color;
      }
    }
    
    &.danger {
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

.search-section {
  padding: $spacing-lg;
  background: $background-color-light;
  border-radius: $border-radius-base;
  margin-bottom: $spacing-lg;
}

.table-section {
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: $spacing-lg;
  }
}

.book-info {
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
  
  .book-isbn {
    color: $text-color-placeholder;
    font-size: $font-size-extra-small;
    @include ellipsis;
  }
}

.user-info {
  .username {
    font-weight: 500;
    color: $text-color-primary;
    margin-bottom: 2px;
    @include ellipsis;
  }
  
  .real-name {
    color: $text-color-secondary;
    font-size: $font-size-small;
    margin-bottom: 2px;
    @include ellipsis;
  }
  
  .user-role {
    color: $text-color-placeholder;
    font-size: $font-size-extra-small;
    @include ellipsis;
  }
}
</style>
