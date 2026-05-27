<template>
  <div class="users-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <h2><el-icon><User /></el-icon>用户管理</h2>
        </div>
      </template>
      
      <div class="content">
        <el-tabs v-model="activeTab" class="tabs">
          <el-tab-pane label="用户列表" name="list">
            <user-list />
          </el-tab-pane>
          <el-tab-pane label="用户权限" name="permissions">
            <user-permissions />
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { User } from '@element-plus/icons-vue'
import UserList from './UserList.vue'
import UserPermissions from './UserPermissions.vue'

const activeTab = ref('list')
</script>

<style scoped>
.users-container {
  padding: 20px;
}

.page-card {
  border-radius: 10px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
}

.header-content h2 {
  margin: 0;
  color: #409EFF;
  display: flex;
  align-items: center;
  gap: 8px;
}

.content {
  min-height: 400px;
}

.tabs {
  height: 100%;
}
</style>
