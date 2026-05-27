<template>
  <el-dialog
    v-model="visible" 
    title="修改密码"
    width="500px"
    :before-close="handleClose"
  >
    <el-form 
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="当前密码" prop="oldPassword">
        <el-input 
          v-model="form.oldPassword" 
          type="password"
          placeholder="请输入当前密码"
          show-password
        />
      </el-form-item>
      
      <el-form-item label="新密码" prop="newPassword">
        <el-input 
          v-model="form.newPassword" 
          type="password"
          placeholder="请输入新密码"
          show-password
        />
      </el-form-item>
      
      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input 
          v-model="form.confirmPassword" 
          type="password"
          placeholder="请再次输入新密码"
          show-password
        />
      </el-form-item>
      
      <el-alert
        title="密码安全提示"
        type="info"
        :closable="false"
        show-icon
        class="password-tips"
      >
        <template #default>
          <ul>
            <li>密码长度至少6位</li>
            <li>建议包含大小写字母、数字和特殊字符</li>
            <li>不要使用简单的连续数字或字母</li>
            <li>定期更换密码以确保账户安全</li>
          </ul>
        </template>
      </el-alert>
    </el-form>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          :loading="loading"
          @click="handleSubmit"
        >
          修改密码
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, defineEmits, defineProps, defineExpose } from 'vue'
import { ElMessage } from 'element-plus'
import userApi from '@/api/users'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = ref(false)
const loading = ref(false)
const formRef = ref()

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== form.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  try {
    loading.value = true
    
    const userStore = useUserStore()
    const response = await userApi.changePassword(userStore.userInfo?.id, {
      oldPassword: form.oldPassword,
      newPassword: form.newPassword
    })
    
    if (response.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      handleClose()
      emit('success')
      
      // 延迟跳转到登录页面
      setTimeout(() => {
        window.location.href = '/login'
      }, 1500)
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (error) {
    console.error('密码修改失败:', error)
    ElMessage.error('密码修改失败')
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
  
  // 清空数据
  form.oldPassword = ''
  form.newPassword = ''
  form.confirmPassword = ''
}

// 打开弹框
const open = () => {
  visible.value = true
}

// 暴露方法
defineExpose({
  open
})

// 监听props变化
watch(() => props.modelValue, (val) => {
  visible.value = val
}, { immediate: true })
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: $spacing-sm;
}

.password-tips {
  margin-top: $spacing-md;
  
  ul {
    margin: 0;
    padding-left: $spacing-lg;
    
    li {
      margin-bottom: $spacing-xs;
      color: $text-color-secondary;
      font-size: 13px;
      
      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}
</style>
