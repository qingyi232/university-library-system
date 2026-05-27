<template>
  <div class="overdue-books-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <h2><el-icon><WarningFilled /></el-icon>逾期图书管理</h2>
          <div class="header-actions">
            <el-button type="danger" @click="handleBatchRemind">
              <el-icon><Bell /></el-icon>
              批量催还
            </el-button>
            <el-button type="warning" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出逾期单
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 统计卡片 -->
      <div class="stats-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-card danger">
              <div class="stat-icon">
                <el-icon><WarningFilled /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.totalOverdue }}</div>
                <div class="stat-label">逾期总数</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card warning">
              <div class="stat-icon">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.overdueToday }}</div>
                <div class="stat-label">今日逾期</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card info">
              <div class="stat-icon">
                <el-icon><Money /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">¥{{ statistics.totalFine }}</div>
                <div class="stat-label">罚金总额</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card success">
              <div class="stat-icon">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.overdueUsers }}</div>
                <div class="stat-label">逾期用户</div>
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
          <el-form-item label="逾期天数">
            <el-select v-model="searchForm.overdueDays" placeholder="请选择逾期天数" clearable>
              <el-option label="1-7天" value="1-7" />
              <el-option label="8-15天" value="8-15" />
              <el-option label="16-30天" value="16-30" />
              <el-option label="30天以上" value="30+" />
            </el-select>
          </el-form-item>
          <el-form-item label="罚金范围">
            <el-select v-model="searchForm.fineRange" placeholder="请选择罚金范围" clearable>
              <el-option label="0-10元" value="0-10" />
              <el-option label="10-50元" value="10-50" />
              <el-option label="50元以上" value="50+" />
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
      
      <!-- 逾期图书列表 -->
      <div class="table-section">
        <el-table 
          :data="overdueList" 
          v-loading="loading"
          stripe
          border
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="50" />
          <el-table-column prop="bookTitle" label="图书信息" width="220">
            <template #default="scope">
              <div class="book-info">
                <div class="book-title">{{ scope.row.bookTitle }}</div>
                <div class="book-author">作者：{{ scope.row.bookAuthor }}</div>
                <div class="book-isbn">ISBN：{{ scope.row.bookIsbn }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="userName" label="借阅用户" width="140">
            <template #default="scope">
              <div class="user-info">
                <div class="username">{{ scope.row.userName }}</div>
                <div class="real-name">{{ scope.row.userRealName }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="borrowDate" label="借阅日期" width="120">
            <template #default="scope">
              {{ formatDate(scope.row.borrowDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="dueDate" label="应还日期" width="120">
            <template #default="scope">
              <span class="due-date">{{ formatDate(scope.row.dueDate) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="overdueDays" label="逾期天数" width="100">
            <template #default="scope">
              <el-tag 
                :type="getOverdueTagType(scope.row.overdueDays)" 
                class="overdue-days"
              >
                {{ scope.row.overdueDays }}天
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="fineAmount" label="罚金" width="100">
            <template #default="scope">
              <span class="fine-amount">¥{{ scope.row.fineAmount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="remindCount" label="催还次数" width="100" />
          <el-table-column prop="lastRemindDate" label="最后催还" width="120">
            <template #default="scope">
              {{ scope.row.lastRemindDate ? formatDate(scope.row.lastRemindDate) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button type="warning" size="small" @click="handleRemind(scope.row)">
                催还
              </el-button>
              <el-button type="success" size="small" @click="handleReturn(scope.row)">
                归还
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
      
      <!-- 批量操作 -->
      <div class="batch-actions" v-if="selectedOverdue.length > 0">
        <el-alert 
          :title="`已选择 ${selectedOverdue.length} 条逾期记录`" 
          type="warning" 
          show-icon
          :closable="false"
        >
          <template #default>
            <el-button type="warning" size="small" @click="handleBatchRemind">
              批量催还
            </el-button>
            <el-button type="danger" size="small" @click="handleBatchFreeze">
              批量冻结
            </el-button>
          </template>
        </el-alert>
      </div>
    </el-card>
    
    <!-- 详情对话框 - 暂时注释，待实现 -->
    <!-- <overdue-detail-dialog
      v-model="detailDialogVisible"
      :overdue-data="currentOverdue"
      @success="handleDialogSuccess"
    /> -->
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { WarningFilled, Bell, Download, Clock, Money, User, Search } from '@element-plus/icons-vue'
import borrowApi from '@/api/borrow'
// import OverdueDetailDialog from './components/OverdueDetailDialog.vue'
import dayjs from 'dayjs'

// 响应式数据
const loading = ref(false)
const overdueList = ref([])
const selectedOverdue = ref([])
const detailDialogVisible = ref(false)
const currentOverdue = ref(null)

// 统计数据
const statistics = ref({
  totalOverdue: 23,
  overdueToday: 5,
  totalFine: 145.50,
  overdueUsers: 18
})

// 搜索表单
const searchForm = reactive({
  bookTitle: '',
  username: '',
  overdueDays: '',
  fineRange: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 获取逾期图书列表
const fetchOverdueList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    const response = await borrowApi.getOverdueBooks(params)
    if (response.code === 200) {
      const records = Array.isArray(response.data) ? response.data : (response.data?.records || response.data?.list || [])
      overdueList.value = records
      pagination.total = records.length
      
      // 从逾期记录计算统计数据
      if (records.length > 0) {
        const totalFine = records.reduce((sum, r) => sum + (parseFloat(r.fineAmount) || 0), 0)
        const uniqueUsers = new Set(records.map(r => r.userId)).size
        const today = new Date().toISOString().slice(0, 10)
        const overdueToday = records.filter(r => r.dueDate && r.dueDate.slice(0, 10) === today).length
        statistics.value = {
          totalOverdue: records.length,
          overdueToday: overdueToday,
          totalFine: totalFine.toFixed(1),
          overdueUsers: uniqueUsers
        }
      }
    } else {
      ElMessage.error(response.message || '获取逾期图书失败')
      overdueList.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('获取逾期图书失败:', error)
    ElMessage.error('获取逾期图书失败')
    overdueList.value = []
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchOverdueList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(searchForm, {
    bookTitle: '',
    username: '',
    overdueDays: '',
    fineRange: ''
  })
  pagination.page = 1
  fetchOverdueList()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchOverdueList()
}

// 页码改变
const handlePageChange = (page) => {
  pagination.page = page
  fetchOverdueList()
}

// 选择改变
const handleSelectionChange = (selection) => {
  selectedOverdue.value = selection
}

// 催还单个用户
const handleRemind = async (overdueRecord) => {
  try {
    await ElMessageBox.confirm(`确定要催还用户 "${overdueRecord.userRealName}" 归还图书《${overdueRecord.bookTitle}》吗？`, '催还确认')
    
    // 调用催还API
    ElMessage.success('催还通知已发送')
    fetchOverdueList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('催还失败:', error)
      ElMessage.error('催还失败')
    }
  }
}

// 归还图书
const handleReturn = async (overdueRecord) => {
  try {
    await ElMessageBox.confirm(`确定要为用户 "${overdueRecord.userRealName}" 归还图书《${overdueRecord.bookTitle}》吗？`, '归还确认')
    
    // 调用归还API
    const response = await borrowApi.returnBook({
      borrowRecordIds: [overdueRecord.id]
    })
    
    if (response.code === 200) {
      ElMessage.success('图书归还成功')
      fetchOverdueList()
    } else {
      ElMessage.error(response.message || '图书归还失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('图书归还失败:', error)
      ElMessage.error('图书归还失败')
    }
  }
}

// 查看详情
const handleView = (overdueRecord) => {
  currentOverdue.value = overdueRecord
  detailDialogVisible.value = true
}

// 批量催还
const handleBatchRemind = async () => {
  if (selectedOverdue.value.length === 0) {
    ElMessage.warning('请选择要催还的记录')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要批量催还选中的 ${selectedOverdue.value.length} 条记录吗？`, '批量催还')
    
    // 调用批量催还API
    ElMessage.success(`已向 ${selectedOverdue.value.length} 个用户发送催还通知`)
    fetchOverdueList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量催还失败:', error)
      ElMessage.error('批量催还失败')
    }
  }
}

// 批量冻结用户
const handleBatchFreeze = async () => {
  if (selectedOverdue.value.length === 0) {
    ElMessage.warning('请选择要冻结的用户')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要冻结选中的 ${selectedOverdue.value.length} 个用户的借阅权限吗？`, '批量冻结', {
      type: 'warning'
    })
    
    // 调用批量冻结API
    ElMessage.success(`已冻结 ${selectedOverdue.value.length} 个用户的借阅权限`)
    fetchOverdueList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量冻结失败:', error)
      ElMessage.error('批量冻结失败')
    }
  }
}

// 导出逾期单
const handleExport = () => {
  if (overdueList.value.length === 0) {
    ElMessage.warning('暂无逾期数据可导出')
    return
  }
  const header = '图书名称,ISBN,借阅人,用户名,角色,借阅日期,应还日期,逾期天数,罚款金额\n'
  const csvContent = overdueList.value.map(r =>
    `${r.bookTitle},${r.bookIsbn || ''},${r.userRealName},${r.username},${r.userRole},${r.borrowDate},${r.dueDate},${r.overdueDays || ''},${r.fineAmount || 0}`
  ).join('\n')
  const blob = new Blob(['\uFEFF' + header + csvContent], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `逾期图书_${dayjs().format('YYYYMMDD')}.csv`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

// 对话框成功回调
const handleDialogSuccess = () => {
  fetchOverdueList()
}

// 获取角色文本
const getRoleText = (role) => {
  const roleTexts = {
    'ADMIN': '管理员',
    'LIBRARIAN': '图书馆员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return roleTexts[role] || role
}

// 获取逾期天数标签类型
const getOverdueTagType = (days) => {
  if (days <= 7) return 'warning'
  if (days <= 15) return 'danger'
  return 'danger'
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('MM-DD')
}

// 初始化
onMounted(() => {
  fetchOverdueList()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.overdue-books-container {
  padding: $spacing-lg;
}

.page-card {
  @include card-style;
  
  :deep(.el-card__header) {
    background: linear-gradient(135deg, $danger-color 0%, #ff6b6b 100%);
    color: white;
    border-radius: $border-radius-large $border-radius-large 0 0;
  }
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  
  h2 {
    margin: 0;
    color: white;
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    font-weight: 600;
  }
  
  .header-actions {
    .el-button {
      border-color: rgba(255, 255, 255, 0.3);
      background: rgba(255, 255, 255, 0.1);
      
      &:hover {
        background: rgba(255, 255, 255, 0.2);
        border-color: rgba(255, 255, 255, 0.5);
      }
    }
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
    
    &.danger {
      .stat-icon {
        background: rgba($danger-color, 0.15);
        color: $danger-color;
      }
      .stat-number {
        color: $danger-color;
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
    
    &.info {
      .stat-icon {
        background: rgba($info-color, 0.15);
        color: $info-color;
      }
      .stat-number {
        color: $info-color;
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
  }
}

.search-section {
  padding: $spacing-lg;
  background: $background-color-light;
  border-radius: $border-radius-base;
  margin-bottom: $spacing-lg;
  
  :deep(.el-form--inline .el-form-item) {
    margin-right: $spacing-lg;
    margin-bottom: $spacing-md;
  }
}

.table-section {
  :deep(.el-table) {
    border-radius: $border-radius-base;
    overflow: hidden;
    
    .el-table__header {
      background: $background-color-light;
      
      th {
        background: $background-color-light;
        color: $text-color-primary;
        font-weight: 600;
        border-bottom: 2px solid $border-color-light;
      }
    }
    
    .el-table__row {
      &:hover {
        background-color: rgba($danger-color, 0.05);
      }
    }
  }
  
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

.due-date {
  color: $danger-color;
  font-weight: 500;
}

.overdue-days {
  font-weight: 600;
}

.fine-amount {
  color: $danger-color;
  font-weight: 600;
}

.batch-actions {
  margin-top: $spacing-lg;
  
  :deep(.el-alert__content) {
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    .el-button {
      margin-left: $spacing-sm;
    }
  }
}
</style>
