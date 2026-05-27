<template>
  <el-dialog
    v-model="dialogVisible"
    title="批量导入图书"
    width="600px"
    :close-on-click-modal="false"
    class="import-dialog"
  >
    <div class="import-content">
      <!-- 导入步骤 -->
      <el-steps :active="currentStep" align-center class="import-steps">
        <el-step title="下载模板" icon="Download" />
        <el-step title="上传文件" icon="Upload" />
        <el-step title="数据预览" icon="View" />
        <el-step title="导入完成" icon="Check" />
      </el-steps>
      
      <!-- 步骤内容 -->
      <div class="step-content">
        <!-- 步骤1: 下载模板 -->
        <div v-show="currentStep === 0" class="step-panel">
          <div class="template-info">
            <el-icon class="info-icon"><InfoFilled /></el-icon>
            <div class="info-content">
              <h3>下载导入模板</h3>
              <p>请先下载标准模板，按照模板格式填写图书信息</p>
            </div>
          </div>
          
          <div class="template-rules">
            <h4>填写要求：</h4>
            <ul>
              <li>必填字段：图书标题、作者、出版社、图书分类、总数量</li>
              <li>ISBN格式：13位数字，如 9787111689637</li>
              <li>价格格式：数字，如 128.00</li>
              <li>出版日期格式：YYYY-MM-DD，如 2023-01-01</li>
              <li>图书状态：1-正常，0-停用，2-维护中</li>
            </ul>
          </div>
          
          <div class="template-actions">
            <el-button type="primary" @click="downloadTemplate">
              <el-icon><Download /></el-icon>
              下载模板文件
            </el-button>
            <el-button @click="downloadSample">
              <el-icon><Document /></el-icon>
              下载示例数据
            </el-button>
          </div>
        </div>
        
        <!-- 步骤2: 上传文件 -->
        <div v-show="currentStep === 1" class="step-panel">
          <div class="upload-area">
            <el-upload
              ref="uploadRef"
              class="upload-demo"
              drag
              :action="uploadAction"
              :headers="uploadHeaders"
              :before-upload="beforeUpload"
              :on-success="onUploadSuccess"
              :on-error="onUploadError"
              :on-progress="onUploadProgress"
              :auto-upload="false"
              :limit="1"
              accept=".xlsx,.xls"
            >
              <div class="upload-content">
                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                <div class="el-upload__text">
                  将文件拖到此处，或<em>点击上传</em>
                </div>
                <div class="el-upload__tip">
                  只能上传 Excel 文件，且不超过 10MB
                </div>
              </div>
            </el-upload>
            
            <div v-if="uploadProgress > 0 && uploadProgress < 100" class="upload-progress">
              <el-progress :percentage="uploadProgress" :show-text="true" />
            </div>
          </div>
        </div>
        
        <!-- 步骤3: 数据预览 -->
        <div v-show="currentStep === 2" class="step-panel">
          <div class="preview-info">
            <el-alert
              :title="`共解析到 ${previewData.length} 条数据记录`"
              type="info"
              show-icon
              :closable="false"
            />
          </div>
          
          <div class="preview-table">
            <el-table
              :data="previewData"
              max-height="300"
              border
              stripe
            >
              <el-table-column type="index" label="序号" width="60" />
              <el-table-column prop="title" label="图书标题" min-width="150" show-overflow-tooltip />
              <el-table-column prop="author" label="作者" width="100" show-overflow-tooltip />
              <el-table-column prop="publisher" label="出版社" width="120" show-overflow-tooltip />
              <el-table-column prop="isbn" label="ISBN" width="120" />
              <el-table-column prop="categoryName" label="分类" width="100" />
              <el-table-column prop="totalQuantity" label="数量" width="80" align="center" />
              <el-table-column prop="price" label="价格" width="80" align="center">
                <template #default="{ row }">
                  ¥{{ row.price }}
                </template>
              </el-table-column>
              <el-table-column label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)" size="small">
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
          
          <div v-if="validationErrors.length > 0" class="validation-errors">
            <el-alert
              title="数据验证错误"
              type="error"
              show-icon
              :closable="false"
            >
              <template #default>
                <div class="error-list">
                  <div v-for="error in validationErrors" :key="error.row" class="error-item">
                    第{{ error.row }}行：{{ error.message }}
                  </div>
                </div>
              </template>
            </el-alert>
          </div>
        </div>
        
        <!-- 步骤4: 导入完成 -->
        <div v-show="currentStep === 3" class="step-panel">
          <div class="result-content">
            <div class="result-icon">
              <el-icon :size="60" :color="importResult.success ? '#67C23A' : '#F56C6C'">
                <component :is="importResult.success ? 'SuccessFilled' : 'CircleCloseFilled'" />
              </el-icon>
            </div>
            
            <div class="result-info">
              <h3 v-if="importResult.success">导入成功！</h3>
              <h3 v-else>导入失败！</h3>
              
              <div class="result-stats">
                <div class="stat-item success">
                  <span class="stat-label">成功导入：</span>
                  <span class="stat-value">{{ importResult.successCount || 0 }}条</span>
                </div>
                <div class="stat-item error" v-if="importResult.failCount > 0">
                  <span class="stat-label">导入失败：</span>
                  <span class="stat-value">{{ importResult.failCount }}条</span>
                </div>
              </div>
              
              <div v-if="importResult.errors && importResult.errors.length > 0" class="error-details">
                <el-collapse>
                  <el-collapse-item title="查看失败详情" name="errors">
                    <div class="error-list">
                      <div
                        v-for="(error, index) in importResult.errors"
                        :key="index"
                        class="error-item"
                      >
                        {{ error }}
                      </div>
                    </div>
                  </el-collapse-item>
                </el-collapse>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button v-if="currentStep > 0 && currentStep < 3" @click="prevStep">上一步</el-button>
        <el-button
          v-if="currentStep === 0"
          type="primary"
          @click="nextStep"
        >
          下一步
        </el-button>
        <el-button
          v-if="currentStep === 1"
          type="primary"
          @click="handleUpload"
          :disabled="!hasUploadFile"
        >
          上传并解析
        </el-button>
        <el-button
          v-if="currentStep === 2"
          type="primary"
          @click="handleImport"
          :loading="importing"
          :disabled="validationErrors.length > 0"
        >
          开始导入
        </el-button>
        <el-button
          v-if="currentStep === 3"
          type="primary"
          @click="handleComplete"
        >
          完成
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import bookApi from '@/api/books'
import {
  Download,
  Upload,
  View,
  Check,
  InfoFilled,
  Document,
  UploadFilled,
  SuccessFilled,
  CircleCloseFilled
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

// Emits
const emits = defineEmits(['update:modelValue', 'success'])

// 响应式数据
const currentStep = ref(0)
const uploadRef = ref()
const uploadProgress = ref(0)
const importing = ref(false)
const hasUploadFile = ref(false)
const previewData = ref([])
const validationErrors = ref([])
const importResult = ref({
  success: false,
  successCount: 0,
  failCount: 0,
  errors: []
})

// 计算属性
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emits('update:modelValue', value)
})

const uploadAction = computed(() => {
  return `/api/books/import`
})

const uploadHeaders = computed(() => {
  return {
    'Authorization': `Bearer ${userStore.token}`
  }
})

// 方法
const downloadTemplate = () => {
  // 下载模板文件
  const url = `/api/books/download-template`
  
  // 使用fetch下载文件
  fetch(url, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${userStore.token}`
    }
  })
  .then(response => {
    if (!response.ok) {
      throw new Error('下载失败')
    }
    return response.blob()
  })
  .then(blob => {
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '图书导入模板.xlsx'
    document.body.appendChild(a)
    a.click()
    window.URL.revokeObjectURL(url)
    document.body.removeChild(a)
    ElMessage.success('模板下载成功')
  })
  .catch(error => {
    console.error('下载模板失败:', error)
    ElMessage.error('模板下载失败: ' + error.message)
  })
}

const downloadSample = () => {
  // 下载示例数据
  const url = `/api/books/download-sample`
  
  fetch(url, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${userStore.token}`
    }
  })
  .then(response => {
    if (!response.ok) {
      throw new Error('下载失败')
    }
    return response.blob()
  })
  .then(blob => {
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '图书示例数据.xlsx'
    document.body.appendChild(a)
    a.click()
    window.URL.revokeObjectURL(url)
    document.body.removeChild(a)
    ElMessage.success('示例数据下载成功')
  })
  .catch(error => {
    console.error('下载示例数据失败:', error)
    ElMessage.error('示例数据下载失败: ' + error.message)
  })
}

const beforeUpload = (file) => {
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
                  file.type === 'application/vnd.ms-excel'
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isExcel) {
    ElMessage.error('只能上传 Excel 文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB!')
    return false
  }

  hasUploadFile.value = true
  return true
}

const onUploadProgress = (event) => {
  uploadProgress.value = Math.round((event.loaded / event.total) * 100)
}

const onUploadSuccess = (response) => {
  uploadProgress.value = 100
  
  if (response.code === 200) {
    previewData.value = response.data.previewData || []
    validationErrors.value = response.data.errors || []
    
    ElMessage.success('文件解析成功')
    nextStep()
  } else {
    ElMessage.error(response.message || '文件解析失败')
  }
}

const onUploadError = () => {
  ElMessage.error('文件上传失败')
  uploadProgress.value = 0
}

const handleUpload = () => {
  if (!hasUploadFile.value) {
    ElMessage.warning('请先选择要上传的文件')
    return
  }
  
  uploadRef.value?.submit()
}

const handleImport = async () => {
  if (validationErrors.value.length > 0) {
    ElMessage.error('请先修复数据验证错误')
    return
  }
  
  importing.value = true
  
  try {
    const formData = new FormData()
    formData.append('file', uploadedFile.value.raw || uploadedFile.value)
    const response = await bookApi.importBooks(formData)
    if (response.code === 200 && response.data) {
      importResult.value = {
        success: true,
        successCount: response.data.successCount || previewData.value.length,
        failCount: response.data.failCount || 0,
        errors: response.data.errors || []
      }
      ElMessage.success('图书导入成功')
    } else {
      importResult.value = {
        success: false,
        successCount: 0,
        failCount: previewData.value.length,
        errors: [response.message || '导入失败']
      }
      ElMessage.error(response.message || '图书导入失败')
    }
    nextStep()
  } catch (error) {
    importResult.value = {
      success: false,
      successCount: 0,
      failCount: previewData.value.length,
      errors: [error.message || '导入失败']
    }
    
    ElMessage.error('图书导入失败')
    nextStep()
  } finally {
    importing.value = false
  }
}

const getStatusType = (status) => {
  const statusMap = {
    0: 'info',
    1: 'success',
    2: 'warning'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '停用',
    1: '正常',
    2: '维护中'
  }
  return statusMap[status] || '未知'
}

const nextStep = () => {
  if (currentStep.value < 3) {
    currentStep.value++
  }
}

const prevStep = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

const handleClose = () => {
  resetDialog()
  dialogVisible.value = false
}

const handleComplete = () => {
  if (importResult.value.success && importResult.value.successCount > 0) {
    emits('success')
  }
  
  handleClose()
}

const resetDialog = () => {
  currentStep.value = 0
  uploadProgress.value = 0
  importing.value = false
  hasUploadFile.value = false
  previewData.value = []
  validationErrors.value = []
  importResult.value = {
    success: false,
    successCount: 0,
    failCount: 0,
    errors: []
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.import-dialog {
  :deep(.el-dialog__body) {
    padding: $spacing-lg;
    min-height: 400px;
  }
}

.import-content {
  .import-steps {
    margin-bottom: $spacing-xl;
    
    :deep(.el-step__title) {
      font-size: $font-size-base;
    }
  }
  
  .step-content {
    min-height: 300px;
    
    .step-panel {
      // 步骤1样式
      .template-info {
        display: flex;
        align-items: flex-start;
        gap: $spacing-md;
        padding: $spacing-lg;
        background: rgba($primary-color, 0.05);
        border-radius: $border-radius-base;
        margin-bottom: $spacing-lg;
        
        .info-icon {
          color: $primary-color;
          font-size: 24px;
          margin-top: 2px;
        }
        
        .info-content {
          h3 {
            margin: 0 0 $spacing-xs;
            color: $text-color-primary;
            font-size: $font-size-medium;
          }
          
          p {
            margin: 0;
            color: $text-color-secondary;
          }
        }
      }
      
      .template-rules {
        margin-bottom: $spacing-lg;
        
        h4 {
          margin: 0 0 $spacing-sm;
          color: $text-color-primary;
        }
        
        ul {
          margin: 0;
          padding-left: 20px;
          
          li {
            color: $text-color-regular;
            line-height: 1.6;
            margin-bottom: 4px;
          }
        }
      }
      
      .template-actions {
        display: flex;
        gap: $spacing-md;
        justify-content: center;
      }
      
      // 步骤2样式
      .upload-area {
        .upload-demo {
          :deep(.el-upload) {
            width: 100%;
          }
          
          :deep(.el-upload-dragger) {
            width: 100%;
            height: 200px;
            @include vertical-center;
            flex-direction: column;
            
            .upload-content {
              text-align: center;
              
              .el-icon--upload {
                font-size: 60px;
                color: $text-color-placeholder;
                margin-bottom: $spacing-md;
              }
              
              .el-upload__text {
                color: $text-color-regular;
                font-size: $font-size-base;
                margin-bottom: $spacing-sm;
                
                em {
                  color: $primary-color;
                  font-style: normal;
                }
              }
              
              .el-upload__tip {
                color: $text-color-placeholder;
                font-size: $font-size-small;
              }
            }
          }
        }
        
        .upload-progress {
          margin-top: $spacing-md;
        }
      }
      
      // 步骤3样式
      .preview-info {
        margin-bottom: $spacing-md;
      }
      
      .preview-table {
        margin-bottom: $spacing-md;
        border-radius: $border-radius-base;
        overflow: hidden;
      }
      
      .validation-errors {
        .error-list {
          max-height: 150px;
          overflow-y: auto;
          @include element-scrollbar;
          
          .error-item {
            color: $danger-color;
            margin-bottom: 4px;
            font-size: $font-size-small;
          }
        }
      }
      
      // 步骤4样式
      .result-content {
        text-align: center;
        padding: $spacing-xl 0;
        
        .result-icon {
          margin-bottom: $spacing-lg;
        }
        
        .result-info {
          h3 {
            margin: 0 0 $spacing-lg;
            font-size: $font-size-large;
          }
          
          .result-stats {
            display: flex;
            justify-content: center;
            gap: $spacing-xl;
            margin-bottom: $spacing-lg;
            
            .stat-item {
              .stat-label {
                color: $text-color-secondary;
                margin-right: $spacing-xs;
              }
              
              .stat-value {
                font-weight: 600;
                font-size: $font-size-medium;
              }
              
              &.success .stat-value {
                color: $success-color;
              }
              
              &.error .stat-value {
                color: $danger-color;
              }
            }
          }
          
          .error-details {
            text-align: left;
            
            .error-list {
              max-height: 200px;
              overflow-y: auto;
              @include element-scrollbar;
              
              .error-item {
                color: $danger-color;
                margin-bottom: 8px;
                padding: $spacing-xs 0;
                border-bottom: 1px solid $border-color-extra-light;
                font-size: $font-size-small;
                
                &:last-child {
                  border-bottom: none;
                }
              }
            }
          }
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
</style>
