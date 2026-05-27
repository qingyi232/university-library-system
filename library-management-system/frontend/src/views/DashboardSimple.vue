<template>
  <div class="role-based-dashboard">
    <!-- 系统管理员仪表板 -->
    <AdminDashboard v-if="userStore.isAdmin" />
    
    <!-- 图书管理员仪表板（与管理员共用） -->
    <AdminDashboard v-else-if="userStore.isLibrarian" />
    
    <!-- 教师仪表板 -->
    <TeacherDashboard v-else-if="userStore.isTeacher" />
    
    <!-- 学生仪表板 -->
    <StudentDashboard v-else-if="userStore.isStudent" />
    
    <!-- 未知角色的备选仪表板 -->
    <div v-else class="fallback-dashboard">
      <el-result 
        icon="warning" 
        title="角色未识别" 
        sub-title="请联系管理员确认您的用户角色权限"
      >
        <template #extra>
          <el-button type="primary" @click="logout">重新登录</el-button>
        </template>
      </el-result>
    </div>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import AdminDashboard from './dashboard/AdminDashboard.vue'
import TeacherDashboard from './dashboard/TeacherDashboard.vue'
import StudentDashboard from './dashboard/StudentDashboard.vue'

const userStore = useUserStore()
const router = useRouter()

const logout = async () => {
  await userStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.role-based-dashboard {
  width: 100%;
  height: 100%;
  
  .fallback-dashboard {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 400px;
    padding: $spacing-xl;
  }
}
</style>
