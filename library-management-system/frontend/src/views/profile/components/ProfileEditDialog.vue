<template>
  <el-dialog
    v-model="visible" 
    title="编辑个人信息"
    width="600px"
    :before-close="handleClose"
  >
    <el-form 
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="用户名" prop="username">
            <el-input 
              v-model="form.username" 
              placeholder="请输入用户名"
              disabled
            />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="真实姓名" prop="realName">
            <el-input 
              v-model="form.realName" 
              placeholder="请输入真实姓名"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="邮箱" prop="email">
            <el-input 
              v-model="form.email" 
              placeholder="请输入邮箱"
              type="email"
            />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input 
              v-model="form.phone" 
              placeholder="请输入手机号"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%">
              <el-option label="男" value="M" />
              <el-option label="女" value="F" />
            </el-select>
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="出生日期" prop="birthDate">
            <el-date-picker
              v-model="form.birthDate"
              type="date"
              placeholder="请选择出生日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="学号/工号" prop="studentId">
            <el-input 
              v-model="form.studentId" 
              placeholder="请输入学号或工号"
            />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="角色" prop="role">
            <el-select v-model="form.role" placeholder="请选择角色" disabled style="width: 100%">
              <el-option label="管理员" value="ADMIN" />
              <el-option label="图书馆员" value="LIBRARIAN" />
              <el-option label="教师" value="TEACHER" />
              <el-option label="学生" value="STUDENT" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="学院/部门" prop="department">
            <el-input 
              v-model="form.department" 
              placeholder="请输入学院或部门"
            />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="专业/职位" prop="major">
            <el-input 
              v-model="form.major" 
              placeholder="请输入专业或职位"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="地址">
        <el-input 
          v-model="form.address" 
          placeholder="请输入详细地址"
        />
      </el-form-item>
      
      <el-form-item label="个人简介">
        <el-input
          v-model="form.bio"
          type="textarea"
          :rows="3"
          placeholder="请输入个人简介"
        />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          :loading="loading"
          @click="handleSubmit"
        >
          保存修改
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, defineEmits, defineProps, defineExpose, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import userApi from '@/api/users'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  userData: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const userStore = useUserStore()
const visible = ref(false)
const loading = ref(false)
const formRef = ref()

const form = reactive({
  id: '',
  username: '',
  realName: '',
  email: '',
  phone: '',
  gender: '',
  birthDate: '',
  studentId: '',
  role: '',
  department: '',
  major: '',
  address: '',
  bio: ''
})

const rules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ]
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  try {
    loading.value = true
    
    const response = await userApi.updateUserProfile(form.id || userStore.userInfo?.id, {
      ...form
    })
    
    if (response.code === 200) {
      ElMessage.success('保存成功')
      
      // 如果修改的是当前用户，更新用户信息
      if (form.id === userStore.userInfo?.id) {
        userStore.setUserInfo({
          ...userStore.userInfo,
          ...form
        })
      }
      
      handleClose()
      emit('success')
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    loading.value = false
  }
}

// 关闭弹框
const handleClose = () => {
  visible.value = false
  emit('update:modelValue', false)
  
  // 重置表单
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 打开弹框
const open = (userData = {}) => {
  visible.value = true
  
  nextTick(() => {
    // 填充表单数据
    Object.keys(form).forEach(key => {
      form[key] = userData[key] || ''
    })
  })
}

// 暴露方法
defineExpose({
  open
})

// 监听props变化
watch(() => props.modelValue, (val) => {
  visible.value = val
}, { immediate: true })

watch(() => props.userData, (val) => {
  if (val && Object.keys(val).length > 0) {
    Object.keys(form).forEach(key => {
      form[key] = val[key] || ''
    })
  }
}, { immediate: true, deep: true })
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: $spacing-sm;
}

:deep(.el-form-item) {
  margin-bottom: $spacing-lg;
}

:deep(.el-input.is-disabled .el-input__inner) {
  color: $text-color-secondary;
  background-color: $background-color-light;
}
</style>
