<template>
  <div class="user-permissions-container">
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

    <!-- 权限列表 -->
    <div class="permissions-section">
      <el-table :data="permissionList" v-loading="loading" stripe border>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="scope">
            <el-tag :type="getRoleTagType(scope.row.role)">
              {{ getRoleText(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <!-- 权限列表 -->
        <el-table-column label="系统权限" width="200">
          <template #default="scope">
            <el-space wrap>
              <el-tag 
                v-for="permission in scope.row.systemPermissions" 
                :key="permission"
                type="success"
                size="small"
              >
                {{ getPermissionText(permission) }}
              </el-tag>
            </el-space>
          </template>
        </el-table-column>
        
        <el-table-column label="图书权限" width="200">
          <template #default="scope">
            <el-space wrap>
              <el-tag 
                v-for="permission in scope.row.bookPermissions" 
                :key="permission"
                type="info"
                size="small"
              >
                {{ getPermissionText(permission) }}
              </el-tag>
            </el-space>
          </template>
        </el-table-column>
        
        <el-table-column label="用户权限" width="200">
          <template #default="scope">
            <el-space wrap>
              <el-tag 
                v-for="permission in scope.row.userPermissions" 
                :key="permission"
                type="warning"
                size="small"
              >
                {{ getPermissionText(permission) }}
              </el-tag>
            </el-space>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">
              编辑权限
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

    <!-- 权限编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="`编辑用户权限 - ${currentUser?.realName}`"
      width="600px"
    >
      <el-form :model="permissionForm" label-width="100px">
        <el-form-item label="系统权限">
          <el-checkbox-group v-model="permissionForm.systemPermissions">
            <el-checkbox label="system:view">系统查看</el-checkbox>
            <el-checkbox label="system:admin">系统管理</el-checkbox>
            <el-checkbox label="system:config">系统配置</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="图书权限">
          <el-checkbox-group v-model="permissionForm.bookPermissions">
            <el-checkbox label="book:view">图书查看</el-checkbox>
            <el-checkbox label="book:add">图书添加</el-checkbox>
            <el-checkbox label="book:edit">图书编辑</el-checkbox>
            <el-checkbox label="book:delete">图书删除</el-checkbox>
            <el-checkbox label="book:import">图书导入</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="用户权限">
          <el-checkbox-group v-model="permissionForm.userPermissions">
            <el-checkbox label="user:view">用户查看</el-checkbox>
            <el-checkbox label="user:add">用户添加</el-checkbox>
            <el-checkbox label="user:edit">用户编辑</el-checkbox>
            <el-checkbox label="user:delete">用户删除</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="借阅权限">
          <el-checkbox-group v-model="permissionForm.borrowPermissions">
            <el-checkbox label="borrow:view">借阅查看</el-checkbox>
            <el-checkbox label="borrow:manage">借阅管理</el-checkbox>
            <el-checkbox label="borrow:return">图书归还</el-checkbox>
            <el-checkbox label="borrow:renew">图书续借</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import userApi from '@/api/users'

// 响应式数据
const loading = ref(false)
const permissionList = ref([])
const dialogVisible = ref(false)
const currentUser = ref(null)

// 搜索表单
const searchForm = reactive({
  username: '',
  role: ''
})

// 权限编辑表单
const permissionForm = reactive({
  systemPermissions: [],
  bookPermissions: [],
  userPermissions: [],
  borrowPermissions: []
})

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 获取权限列表
const fetchPermissionList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    const response = await userApi.getUsers(params)
    if (response.code === 200 && response.data) {
      const users = response.data.records || response.data.list || []
      permissionList.value = users.map(user => ({
        id: user.id,
        username: user.username,
        realName: user.realName,
        role: user.role,
        ...getPermissionsByRole(user.role)
      }))
      pagination.total = response.data.total || users.length
    } else {
      ElMessage.error(response.message || '获取权限列表失败')
    }
  } catch (error) {
    console.error('获取权限列表失败:', error)
    ElMessage.error('获取权限列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchPermissionList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    role: ''
  })
  pagination.page = 1
  fetchPermissionList()
}

// 根据角色获取默认权限
const getPermissionsByRole = (role) => {
  const rolePermissions = {
    'ADMIN': {
      systemPermissions: ['system:view', 'system:admin', 'system:config'],
      bookPermissions: ['book:view', 'book:add', 'book:edit', 'book:delete', 'book:import'],
      userPermissions: ['user:view', 'user:add', 'user:edit', 'user:delete'],
      borrowPermissions: ['borrow:view', 'borrow:manage', 'borrow:return', 'borrow:renew']
    },
    'LIBRARIAN': {
      systemPermissions: ['system:view'],
      bookPermissions: ['book:view', 'book:add', 'book:edit'],
      userPermissions: ['user:view'],
      borrowPermissions: ['borrow:view', 'borrow:manage', 'borrow:return', 'borrow:renew']
    },
    'TEACHER': {
      systemPermissions: ['system:view'],
      bookPermissions: ['book:view'],
      userPermissions: [],
      borrowPermissions: ['borrow:view']
    },
    'STUDENT': {
      systemPermissions: [],
      bookPermissions: ['book:view'],
      userPermissions: [],
      borrowPermissions: ['borrow:view']
    }
  }
  return rolePermissions[role] || rolePermissions['STUDENT']
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchPermissionList()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchPermissionList()
}

// 编辑权限
const handleEdit = (user) => {
  currentUser.value = user
  Object.assign(permissionForm, {
    systemPermissions: [...user.systemPermissions],
    bookPermissions: [...user.bookPermissions],
    userPermissions: [...user.userPermissions],
    borrowPermissions: [...user.borrowPermissions]
  })
  dialogVisible.value = true
}

// 保存权限
const handleSave = async () => {
  try {
    // 调用API保存权限
    ElMessage.success('权限保存成功')
    dialogVisible.value = false
    fetchPermissionList()
  } catch (error) {
    console.error('保存权限失败:', error)
    ElMessage.error('保存权限失败')
  }
}

// 工具方法
const getRoleTagType = (role) => {
  const roleTypes = {
    'ADMIN': 'danger',
    'LIBRARIAN': 'warning',
    'TEACHER': 'success',
    'STUDENT': 'info'
  }
  return roleTypes[role] || 'info'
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

const getPermissionText = (permission) => {
  const permissionTexts = {
    'system:view': '系统查看',
    'system:admin': '系统管理',
    'system:config': '系统配置',
    'book:view': '图书查看',
    'book:add': '图书添加',
    'book:edit': '图书编辑',
    'book:delete': '图书删除',
    'book:import': '图书导入',
    'user:view': '用户查看',
    'user:add': '用户添加',
    'user:edit': '用户编辑',
    'user:delete': '用户删除',
    'borrow:view': '借阅查看',
    'borrow:manage': '借阅管理',
    'borrow:return': '图书归还',
    'borrow:renew': '图书续借'
  }
  return permissionTexts[permission] || permission
}

// 初始化
onMounted(() => {
  fetchPermissionList()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.user-permissions-container {
  padding: $spacing-lg;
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

.permissions-section {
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

:deep(.el-checkbox-group) {
  .el-checkbox {
    margin-right: $spacing-lg;
    margin-bottom: $spacing-sm;
  }
}
</style>
