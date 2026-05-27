<template>
  <el-dialog
    v-model="visible" 
    title="修改头像"
    width="500px"
    :before-close="handleClose"
  >
    <div class="avatar-upload-container">
      <div class="current-avatar">
        <h4>当前头像</h4>
        <el-avatar :size="120" :src="currentAvatar">
          <el-icon><User /></el-icon>
        </el-avatar>
      </div>
      
      <el-divider />
      
      <div class="upload-section">
        <h4>上传新头像</h4>
        <el-upload
          ref="uploadRef"
          class="avatar-uploader"
          :action="uploadUrl"
          :headers="uploadHeaders"
          :show-file-list="false"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          :before-upload="beforeUpload"
          :on-progress="handleProgress"
          accept=".jpg,.jpeg,.png,.gif"
        >
          <div class="upload-area">
            <div v-if="uploading" class="uploading">
              <el-icon class="is-loading"><Loading /></el-icon>
              <div class="uploading-text">上传中... {{ uploadProgress }}%</div>
            </div>
            <div v-else-if="newAvatar" class="preview">
              <el-avatar :size="120" :src="newAvatar" />
              <div class="preview-actions">
                <el-button @click="clearPreview" size="small" type="info">重新选择</el-button>
              </div>
            </div>
            <div v-else class="upload-placeholder">
              <el-icon class="upload-icon"><Plus /></el-icon>
              <div class="upload-text">点击上传头像</div>
              <div class="upload-hint">支持 jpg, png, gif 格式，文件大小不超过 2MB</div>
            </div>
          </div>
        </el-upload>
      </div>
      
      <el-divider />
      
      <div class="preset-avatars">
        <h4>或选择预设头像</h4>
        <div class="avatar-grid">
          <div 
            v-for="(avatar, index) in presetAvatars" 
            :key="index"
            class="preset-item"
            :class="{ active: selectedPreset === avatar }"
            @click="selectPreset(avatar)"
          >
            <el-avatar :size="60" :src="avatar" />
          </div>
        </div>
      </div>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          :loading="loading"
          :disabled="!newAvatar && !selectedPreset"
          @click="handleSubmit"
        >
          确认修改
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, defineEmits, defineProps, defineExpose } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Loading, Plus } from '@element-plus/icons-vue'
import userApi from '@/api/users'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const userStore = useUserStore()
const visible = ref(false)
const loading = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadRef = ref()

const newAvatar = ref('')
const selectedPreset = ref('')

const currentAvatar = computed(() => {
  return userStore.userInfo?.avatarUrl || '/images/avatars/default.jpg'
})

const uploadUrl = computed(() => {
  return `${import.meta.env.VITE_API_BASE_URL || '/api'}/users/upload-avatar`
})

const uploadHeaders = computed(() => {
  return {
    'Authorization': `Bearer ${userStore.token}`
  }
})

// 预设头像
const presetAvatars = ref([
  '/images/avatars/preset1.jpg',
  '/images/avatars/preset2.jpg',
  '/images/avatars/preset3.jpg',
  '/images/avatars/preset4.jpg',
  '/images/avatars/preset5.jpg',
  '/images/avatars/preset6.jpg',
  '/images/avatars/preset7.jpg',
  '/images/avatars/preset8.jpg'
])

// 上传前检查
const beforeUpload = (file) => {
  const isValidType = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif'].includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isValidType) {
    ElMessage.error('头像只能是 JPG, PNG, GIF 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像文件大小不能超过 2MB!')
    return false
  }
  
  uploading.value = true
  uploadProgress.value = 0
  selectedPreset.value = '' // 清除预设选择
  
  return true
}

// 上传进度
const handleProgress = (event) => {
  uploadProgress.value = Math.round(event.percent)
}

// 上传成功
const handleUploadSuccess = (response) => {
  uploading.value = false
  
  if (response.code === 200) {
    newAvatar.value = response.data.url
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

// 上传失败
const handleUploadError = (error) => {
  uploading.value = false
  console.error('头像上传失败:', error)
  ElMessage.error('头像上传失败')
}

// 清除预览
const clearPreview = () => {
  newAvatar.value = ''
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
}

// 选择预设头像
const selectPreset = (avatar) => {
  selectedPreset.value = avatar
  newAvatar.value = '' // 清除上传的头像
}

// 提交修改
const handleSubmit = async () => {
  const avatarUrl = newAvatar.value || selectedPreset.value
  
  if (!avatarUrl) {
    ElMessage.warning('请选择头像')
    return
  }
  
  try {
    loading.value = true
    
    const response = await userApi.updateAvatar({
      avatarUrl: avatarUrl
    })
    
    if (response.code === 200) {
      ElMessage.success('头像修改成功')
      
      // 更新用户信息
      userStore.setUserInfo({
        ...userStore.userInfo,
        avatarUrl: avatarUrl
      })
      
      handleClose()
      emit('success')
    } else {
      ElMessage.error(response.message || '头像修改失败')
    }
  } catch (error) {
    console.error('头像修改失败:', error)
    ElMessage.error('头像修改失败')
  } finally {
    loading.value = false
  }
}

// 关闭弹框
const handleClose = () => {
  visible.value = false
  emit('update:modelValue', false)
  
  // 重置数据
  newAvatar.value = ''
  selectedPreset.value = ''
  uploading.value = false
  uploadProgress.value = 0
  
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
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

.avatar-upload-container {
  .current-avatar {
    text-align: center;
    
    h4 {
      margin-bottom: $spacing-md;
      color: $text-color-primary;
    }
  }
  
  .upload-section {
    text-align: center;
    
    h4 {
      margin-bottom: $spacing-md;
      color: $text-color-primary;
    }
    
    .avatar-uploader {
      .upload-area {
        width: 200px;
        height: 200px;
        border: 2px dashed $border-color-light;
        border-radius: $border-radius-base;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        transition: all 0.3s ease;
        margin: 0 auto;
        
        &:hover {
          border-color: $primary-color;
          background-color: rgba($primary-color, 0.05);
        }
        
        .uploading {
          text-align: center;
          
          .is-loading {
            font-size: 24px;
            color: $primary-color;
            margin-bottom: $spacing-sm;
          }
          
          .uploading-text {
            color: $text-color-secondary;
            font-size: 14px;
          }
        }
        
        .preview {
          text-align: center;
          
          .preview-actions {
            margin-top: $spacing-md;
          }
        }
        
        .upload-placeholder {
          text-align: center;
          
          .upload-icon {
            font-size: 40px;
            color: $text-color-placeholder;
            margin-bottom: $spacing-sm;
          }
          
          .upload-text {
            font-size: 16px;
            color: $text-color-secondary;
            margin-bottom: $spacing-xs;
          }
          
          .upload-hint {
            font-size: 12px;
            color: $text-color-placeholder;
          }
        }
      }
    }
  }
  
  .preset-avatars {
    h4 {
      margin-bottom: $spacing-md;
      color: $text-color-primary;
    }
    
    .avatar-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: $spacing-md;
      
      .preset-item {
        text-align: center;
        padding: $spacing-sm;
        border: 2px solid transparent;
        border-radius: $border-radius-base;
        cursor: pointer;
        transition: all 0.3s ease;
        
        &:hover {
          border-color: $border-color-light;
          background-color: $background-color-light;
        }
        
        &.active {
          border-color: $primary-color;
          background-color: rgba($primary-color, 0.1);
        }
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: $spacing-sm;
}

:deep(.el-upload) {
  display: block;
  width: 100%;
}
</style>
