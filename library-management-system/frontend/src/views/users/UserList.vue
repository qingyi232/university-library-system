<template>
  <div class="user-list-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <h2><el-icon><UserFilled /></el-icon>用户管理</h2>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加用户
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-form :model="searchForm" :inline="true">
          <el-form-item label="用户名">
            <el-input 
              v-model="searchForm.username" 
              placeholder="请输入用户名"
              @keyup.enter="handleSearch"
              clearable
            />
          </el-form-item>
          <el-form-item label="姓名">
            <el-input 
              v-model="searchForm.realName" 
              placeholder="请输入真实姓名"
              @keyup.enter="handleSearch"
              clearable
            />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="searchForm.role" placeholder="请选择角色" clearable>
              <el-option label="管理员" value="ADMIN" />
              <el-option label="图书馆员" value="LIBRARIAN" />
              <el-option label="教师" value="TEACHER" />
              <el-option label="学生" value="STUDENT" />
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
      
      <!-- 用户列表 -->
      <div class="table-section">
        <el-table 
          :data="userList" 
          v-loading="loading"
          stripe
          border
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="50" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="realName" label="真实姓名" width="100" />
          <el-table-column prop="email" label="邮箱" width="180" />
          <el-table-column prop="phone" label="电话" width="120" />
          <el-table-column prop="role" label="角色" width="100">
            <template #default="scope">
              <el-tag :type="getRoleTagType(scope.row.role)">
                {{ getRoleText(scope.row.role) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="department" label="部门/学院" width="150" />
          <el-table-column prop="studentId" label="学号/工号" width="120" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.status ? 'success' : 'danger'">
                {{ scope.row.status ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdTime" label="创建时间" width="160">
            <template #default="scope">
              {{ formatDate(scope.row.createdTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button type="warning" size="small" @click="handleEdit(scope.row)">
                编辑
              </el-button>
              <el-button 
                :type="scope.row.status ? 'danger' : 'success'" 
                size="small" 
                @click="handleToggleStatus(scope.row)"
              >
                {{ scope.row.status ? '禁用' : '启用' }}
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
      <div class="batch-actions" v-if="selectedUsers.length > 0">
        <el-alert 
          :title="`已选择 ${selectedUsers.length} 个用户`" 
          type="info" 
          show-icon
          :closable="false"
        >
          <template #default>
            <el-button type="danger" size="small" @click="handleBatchDelete">
              批量删除
            </el-button>
            <el-button type="warning" size="small" @click="handleBatchDisable">
              批量禁用
            </el-button>
            <el-button type="success" size="small" @click="handleBatchEnable">
              批量启用
            </el-button>
          </template>
        </el-alert>
      </div>
    </el-card>
    
    <!-- 用户详情/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="2" border v-if="currentUser">
        <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ currentUser.realName }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentUser.email }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentUser.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="getRoleTagType(currentUser.role)">
            {{ getRoleText(currentUser.role) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.status ? 'success' : 'danger'">
            {{ currentUser.status ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="部门/学院">{{ currentUser.department || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学号/工号">{{ currentUser.studentId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="最大借阅数">{{ currentUser.maxBorrowBooks || 5 }}</el-descriptions-item>
        <el-descriptions-item label="借阅天数">{{ currentUser.borrowDays || 30 }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDate(currentUser.createdTime) }}</el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleEdit(currentUser)" v-if="dialogMode === 'view'">
          编辑
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled, Plus, Search } from '@element-plus/icons-vue'
import userApi from '@/api/users'
import dayjs from 'dayjs'

// 响应式数据
const loading = ref(false)
const userList = ref([])
const selectedUsers = ref([])
const dialogVisible = ref(false)
const currentUser = ref(null)
const dialogMode = ref('add') // add, edit, view

// 对话框标题
const dialogTitle = computed(() => {
  const titles = {
    'add': '添加用户',
    'edit': '编辑用户',
    'view': '用户详情'
  }
  return titles[dialogMode.value] || '用户信息'
})

// 搜索表单
const searchForm = reactive({
  username: '',
  realName: '',
  role: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 获取用户列表
const fetchUserList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    console.log('请求用户列表，参数:', params)
    const response = await userApi.getUsers(params)
    console.log('用户列表API返回:', response)
    
    if (response.code === 200) {
      // MyBatis Plus返回的IPage对象结构：{records: [], total: 0, size: 0, current: 0}
      const data = response.data
      userList.value = data.records || data.list || []
      pagination.total = data.total || 0
      
      console.log('用户列表数据:', userList.value)
      console.log('总数:', pagination.total)
    } else {
      ElMessage.error(response.message || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchUserList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    realName: '',
    role: ''
  })
  pagination.page = 1
  fetchUserList()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchUserList()
}

// 页码改变
const handlePageChange = (page) => {
  pagination.page = page
  fetchUserList()
}

// 选择改变
const handleSelectionChange = (selection) => {
  selectedUsers.value = selection
}

// 添加用户
const handleAdd = () => {
  currentUser.value = null
  dialogMode.value = 'add'
  dialogVisible.value = true
}

// 查看用户
const handleView = (user) => {
  currentUser.value = user
  dialogMode.value = 'view'
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (user) => {
  currentUser.value = user
  dialogMode.value = 'edit'
  dialogVisible.value = true
}

// 切换用户状态
const handleToggleStatus = async (user) => {
  const action = user.status ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户 "${user.realName}" 吗？`, '确认操作', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    console.log('切换用户状态:', user.id, !user.status)
    const response = await userApi.toggleUserStatus(user.id, !user.status)
    console.log('切换状态响应:', response)
    
    if (response.code === 200) {
      ElMessage.success(`${action}成功`)
      fetchUserList()
    } else {
      ElMessage.error(response.message || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}用户失败:`, error)
      ElMessage.error(`${action}用户失败: ` + error.message)
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedUsers.value.length} 个用户吗？`, '确认删除')
    
    const ids = selectedUsers.value.map(user => user.id)
    const response = await userApi.batchDeleteUsers(ids)
    
    if (response.code === 200) {
      ElMessage.success('批量删除成功')
      fetchUserList()
    } else {
      ElMessage.error(response.message || '批量删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 批量禁用
const handleBatchDisable = async () => {
  try {
    await ElMessageBox.confirm(`确定要禁用选中的 ${selectedUsers.value.length} 个用户吗？`, '确认禁用')
    
    for (const user of selectedUsers.value) {
      if (user.status) {
        await userApi.toggleUserStatus(user.id, false)
      }
    }
    
    ElMessage.success('批量禁用成功')
    fetchUserList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量禁用失败:', error)
      ElMessage.error('批量禁用失败')
    }
  }
}

// 批量启用
const handleBatchEnable = async () => {
  try {
    await ElMessageBox.confirm(`确定要启用选中的 ${selectedUsers.value.length} 个用户吗？`, '确认启用')
    
    for (const user of selectedUsers.value) {
      if (!user.status) {
        await userApi.toggleUserStatus(user.id, true)
      }
    }
    
    ElMessage.success('批量启用成功')
    fetchUserList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量启用失败:', error)
      ElMessage.error('批量启用失败')
    }
  }
}

// 对话框成功回调
const handleDialogSuccess = () => {
  fetchUserList()
}

// 获取角色标签类型
const getRoleTagType = (role) => {
  const roleTypes = {
    'ADMIN': 'danger',
    'LIBRARIAN': 'warning',
    'TEACHER': 'success',
    'STUDENT': 'info'
  }
  return roleTypes[role] || 'info'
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

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 初始化
onMounted(() => {
  fetchUserList()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.user-list-container {
  padding: $spacing-lg;
}

.page-card {
  @include card-style;
  
  :deep(.el-card__header) {
    background: linear-gradient(135deg, $primary-color 0%, $primary-color-light 100%);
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
        background-color: rgba($primary-color, 0.05);
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: $spacing-lg;
  }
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
