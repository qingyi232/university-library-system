<template>
  <div class="borrow-records-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <h2><el-icon><Document /></el-icon>借阅记录管理</h2>
          <div class="header-actions">
            <el-button type="primary" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出记录
            </el-button>
          </div>
        </div>
      </template>
      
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
          <el-form-item label="借阅状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="借阅中" value="BORROWED" />
              <el-option label="已归还" value="RETURNED" />
              <el-option label="已逾期" value="OVERDUE" />
            </el-select>
          </el-form-item>
          <el-form-item label="借阅日期">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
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
      
      <!-- 借阅记录列表 -->
      <div class="table-section">
        <el-table 
          :data="recordList" 
          v-loading="loading"
          stripe
          border
        >
          <el-table-column prop="id" label="记录编号" width="100" />
          <el-table-column prop="bookTitle" label="图书信息" width="220">
            <template #default="scope">
              <div class="book-info">
                <div class="book-title">{{ scope.row.bookTitle || '-' }}</div>
                <div class="book-author">作者：{{ scope.row.bookAuthor || '-' }}</div>
                <div class="book-isbn">ISBN：{{ scope.row.bookIsbn || '-' }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="userName" label="借阅用户" width="140">
            <template #default="scope">
              <div class="user-info">
                <div class="username">{{ scope.row.userName || '-' }}</div>
                <div class="real-name">{{ scope.row.userRealName || '-' }}</div>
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
              {{ formatDate(scope.row.dueDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="returnDate" label="归还日期" width="120">
            <template #default="scope">
              {{ scope.row.returnDate ? formatDate(scope.row.returnDate) : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="fineAmount" label="罚金" width="100">
            <template #default="scope">
              <span v-if="scope.row.fineAmount > 0" class="fine-amount">
                ¥{{ scope.row.fineAmount }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                详情
              </el-button>
              <el-button 
                v-if="scope.row.status === 'BORROWED'" 
                type="success" 
                size="small" 
                @click="handleReturn(scope.row)"
              >
                归还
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

    <!-- 借阅详情弹窗 -->
    <el-dialog v-model="detailVisible" title="借阅详情" width="500px">
      <template v-if="currentRecord">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="图书名称">{{ currentRecord.bookTitle }}</el-descriptions-item>
          <el-descriptions-item label="借阅人">{{ currentRecord.userRealName }} ({{ currentRecord.username }})</el-descriptions-item>
          <el-descriptions-item label="角色">{{ getRoleText(currentRecord.userRole) }}</el-descriptions-item>
          <el-descriptions-item label="借阅日期">{{ currentRecord.borrowDate }}</el-descriptions-item>
          <el-descriptions-item label="应还日期">{{ currentRecord.dueDate }}</el-descriptions-item>
          <el-descriptions-item label="归还日期">{{ currentRecord.returnDate || '未归还' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentRecord.status === 'RETURNED' ? 'success' : currentRecord.status === 'OVERDUE' ? 'danger' : 'primary'">
              {{ currentRecord.status === 'BORROWED' ? '借阅中' : currentRecord.status === 'RETURNED' ? '已归还' : currentRecord.status === 'OVERDUE' ? '已逾期' : currentRecord.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentRecord.notes || '无' }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Download, Search } from '@element-plus/icons-vue'
import borrowApi from '@/api/borrow'
import dayjs from 'dayjs'

const loading = ref(false)
const recordList = ref([])

const searchForm = reactive({
  bookTitle: '',
  username: '',
  status: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const fetchRecordList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.page,  // 后端使用current而不是page
      size: pagination.size
    }
    
    // 只添加非空的搜索条件
    if (searchForm.bookTitle) {
      params.bookTitle = searchForm.bookTitle
    }
    if (searchForm.username) {
      params.userName = searchForm.username  // 后端使用userName
    }
    if (searchForm.status) {
      params.status = searchForm.status
    }
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.borrowStartDate = searchForm.dateRange[0]
      params.borrowEndDate = searchForm.dateRange[1]
    }
    
    console.log('请求借阅记录，参数:', params)
    const response = await borrowApi.getBorrowRecords(params)
    console.log('借阅记录API返回:', response)
    
    if (response.code === 200) {
      // 处理MyBatis Plus的IPage返回结构
      const data = response.data
      if (data.records) {
        // IPage结构: {records: [], total: 0, size: 0, current: 0}
        recordList.value = data.records
        pagination.total = data.total || 0
      } else if (Array.isArray(data)) {
        // 直接返回数组
        recordList.value = data
        pagination.total = data.length
      } else {
        // 其他结构
        recordList.value = data.list || []
        pagination.total = data.total || 0
      }
      
      console.log('借阅记录数据:', recordList.value)
      console.log('总数:', pagination.total)
      
      // 打印第一条记录的详细信息
      if (recordList.value.length > 0) {
        console.log('第一条记录详情:', recordList.value[0])
      }
      
      if (recordList.value.length === 0) {
        ElMessage.info('暂无借阅记录')
      }
    } else {
      ElMessage.error(response.message || '获取借阅记录失败')
    }
  } catch (error) {
    console.error('获取借阅记录失败:', error)
    ElMessage.error('获取借阅记录失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchRecordList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    bookTitle: '',
    username: '',
    status: '',
    dateRange: []
  })
  pagination.page = 1
  fetchRecordList()
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchRecordList()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchRecordList()
}

const detailVisible = ref(false)
const currentRecord = ref(null)

const handleView = (record) => {
  currentRecord.value = record
  detailVisible.value = true
}

const handleReturn = async (record) => {
  try {
    await ElMessageBox.confirm(`确定要为用户 "${record.userRealName}" 归还图书《${record.bookTitle}》吗？`, '归还确认')
    
    const response = await borrowApi.returnBook({
      borrowRecordIds: [record.id]
    })
    
    if (response.code === 200) {
      ElMessage.success('图书归还成功')
      fetchRecordList()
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

const handleExport = async () => {
  try {
    const params = { ...searchForm }
    const response = await borrowApi.getBorrowRecords({ ...params, export: true })
    if (response instanceof Blob || (response && response.data instanceof Blob)) {
      const blob = response instanceof Blob ? response : response.data
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `借阅记录_${dayjs().format('YYYYMMDD')}.xlsx`
      a.click()
      URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    } else {
      // 后端不支持导出时，生成CSV导出
      const csvContent = recordList.value.map(r => 
        `${r.bookTitle},${r.userRealName},${r.borrowDate},${r.dueDate},${r.status}`
      ).join('\n')
      const header = '图书名称,借阅人,借阅日期,应还日期,状态\n'
      const blob = new Blob([header + csvContent], { type: 'text/csv;charset=utf-8;' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `借阅记录_${dayjs().format('YYYYMMDD')}.csv`
      a.click()
      URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    }
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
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
    'BORROWED': 'primary',
    'RETURNED': 'success',
    'OVERDUE': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'BORROWED': '借阅中',
    'RETURNED': '已归还',
    'OVERDUE': '已逾期'
  }
  return texts[status] || status
}

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD')
}

onMounted(() => {
  fetchRecordList()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.borrow-records-container {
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

.fine-amount {
  color: $danger-color;
  font-weight: 600;
}
</style>
