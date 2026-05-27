<template>
  <div class="book-form-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon><Reading /></el-icon>
          {{ isEdit ? '编辑图书' : '添加图书' }}
        </h1>
        <p class="page-subtitle">{{ isEdit ? '修改图书基本信息' : '录入新图书的详细信息' }}</p>
      </div>
      <div class="header-actions">
        <el-button @click="handleBack">
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <!-- 表单区域 -->
    <div class="form-section">
      <el-form
        ref="bookFormRef"
        :model="bookForm"
        :rules="bookRules"
        label-width="120px"
        class="book-form"
      >
        <!-- 基本信息 -->
        <el-card class="form-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon><Document /></el-icon>
              <span>基本信息</span>
            </div>
          </template>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="图书标题" prop="title">
                <el-input v-model="bookForm.title" placeholder="请输入图书标题" maxlength="255" show-word-limit />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="副标题" prop="subtitle">
                <el-input v-model="bookForm.subtitle" placeholder="请输入副标题（可选）" maxlength="255" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="作者" prop="author">
                <el-input v-model="bookForm.author" placeholder="请输入作者姓名" maxlength="255" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="译者" prop="translator">
                <el-input v-model="bookForm.translator" placeholder="请输入译者姓名（可选）" maxlength="255" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="出版社" prop="publisher">
                <el-input v-model="bookForm.publisher" placeholder="请输入出版社名称" maxlength="100" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="出版日期" prop="publishDate">
                <el-date-picker
                  v-model="bookForm.publishDate"
                  type="date"
                  placeholder="选择出版日期"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="ISBN" prop="isbn">
                <el-input v-model="bookForm.isbn" placeholder="请输入ISBN号" maxlength="20" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="页数" prop="pages">
                <el-input-number
                  v-model="bookForm.pages"
                  :min="1"
                  :max="9999"
                  placeholder="请输入页数"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="价格" prop="price">
                <el-input-number
                  v-model="bookForm.price"
                  :min="0"
                  :precision="2"
                  placeholder="请输入价格"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="装帧" prop="binding">
                <el-select v-model="bookForm.binding" placeholder="请选择装帧类型" style="width: 100%">
                  <el-option label="平装" value="平装" />
                  <el-option label="精装" value="精装" />
                  <el-option label="线装" value="线装" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="语言" prop="language">
                <el-select v-model="bookForm.language" placeholder="请选择语言" style="width: 100%">
                  <el-option label="中文" value="中文" />
                  <el-option label="英文" value="英文" />
                  <el-option label="日文" value="日文" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <!-- 馆藏信息 -->
        <el-card class="form-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon><Collection /></el-icon>
              <span>馆藏信息</span>
            </div>
          </template>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="图书分类" prop="categoryId">
                <el-select
                  v-model="bookForm.categoryId"
                  placeholder="请选择图书分类"
                  style="width: 100%"
                  filterable
                >
                  <el-option
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :value="category.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="馆藏位置" prop="location">
                <el-input v-model="bookForm.location" placeholder="如：A区1楼" maxlength="100" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="索书号" prop="callNumber">
                <el-input v-model="bookForm.callNumber" placeholder="请输入索书号" maxlength="50">
                  <template #suffix>
                    <el-button link @click="generateCallNumber" :loading="generating">
                      生成
                    </el-button>
                  </template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="总数量" prop="totalQuantity">
                <el-input-number
                  v-model="bookForm.totalQuantity"
                  :min="1"
                  :max="999"
                  placeholder="请输入总数量"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="图书状态" prop="status">
                <el-select v-model="bookForm.status" placeholder="请选择状态" style="width: 100%">
                  <el-option label="正常" :value="1" />
                  <el-option label="停用" :value="0" />
                  <el-option label="维护中" :value="2" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="封面图片" prop="coverUrl">
                <el-upload
                  class="cover-uploader"
                  :action="uploadAction"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :before-upload="beforeCoverUpload"
                  :on-success="handleCoverSuccess"
                  accept="image/*"
                >
                  <img v-if="bookForm.coverUrl" :src="bookForm.coverUrl" class="cover-image" />
                  <el-icon v-else class="cover-uploader-icon">
                    <Plus />
                  </el-icon>
                </el-upload>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <!-- 详细信息 -->
        <el-card class="form-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon><List /></el-icon>
              <span>详细信息</span>
            </div>
          </template>
          
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="内容简介" prop="summary">
                <el-input
                  v-model="bookForm.summary"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入图书内容简介"
                  maxlength="2000"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="关键词" prop="keywords">
                <el-input
                  v-model="bookForm.keywords"
                  placeholder="请输入关键词，用英文逗号分隔"
                  maxlength="255"
                >
                  <template #suffix>
                    <el-tooltip content="多个关键词用英文逗号分隔，如：计算机,编程,Java">
                      <el-icon><QuestionFilled /></el-icon>
                    </el-tooltip>
                  </template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="handleBack">取消</el-button>
          <el-button type="primary" @click="handleSave" :loading="saving">
            <el-icon><Check /></el-icon>
            {{ isEdit ? '保存修改' : '保存图书' }}
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import bookApi from '@/api/books'
import {
  Reading,
  Back,
  Document,
  Collection,
  List,
  Plus,
  Check,
  QuestionFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 响应式数据
const bookFormRef = ref()
const saving = ref(false)
const generating = ref(false)
const categories = ref([])

// 计算属性
const isEdit = computed(() => !!route.params.id)

const uploadAction = computed(() => {
  return `${import.meta.env.VITE_API_BASE_URL}/upload/image`
})

const uploadHeaders = computed(() => {
  return {
    'Authorization': `Bearer ${userStore.token}`
  }
})

// 表单数据
const bookForm = reactive({
  title: '',
  subtitle: '',
  author: '',
  translator: '',
  publisher: '',
  publishDate: null,
  isbn: '',
  pages: null,
  price: null,
  binding: '平装',
  language: '中文',
  categoryId: null,
  location: '',
  callNumber: '',
  totalQuantity: 1,
  status: 1,
  coverUrl: '',
  summary: '',
  keywords: ''
})

// 表单验证规则
const bookRules = {
  title: [
    { required: true, message: '请输入图书标题', trigger: 'blur' },
    { min: 2, max: 255, message: '标题长度在2-255个字符', trigger: 'blur' }
  ],
  author: [
    { required: true, message: '请输入作者姓名', trigger: 'blur' },
    { max: 255, message: '作者长度不能超过255个字符', trigger: 'blur' }
  ],
  publisher: [
    { required: true, message: '请输入出版社名称', trigger: 'blur' },
    { max: 100, message: '出版社长度不能超过100个字符', trigger: 'blur' }
  ],
  isbn: [
    { pattern: /^[\d\-X]+$/, message: 'ISBN只能包含数字、连字符和字母X', trigger: 'blur' },
    { min: 10, max: 20, message: 'ISBN长度应在10-20个字符之间', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择图书分类', trigger: 'change' }
  ],
  totalQuantity: [
    { required: true, message: '请输入总数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '数量必须大于0', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择图书状态', trigger: 'change' }
  ]
}

// 方法
const fetchCategories = async () => {
  try {
    const response = await bookApi.getCategories()
    if (response.code === 200 && response.data) {
      categories.value = response.data
    }
  } catch (error) {
    console.error('获取分类列表失败:', error)
    ElMessage.error('获取分类列表失败')
  }
}

const fetchBookDetail = async (id) => {
  try {
    const response = await bookApi.getBookDetail(id)
    if (response.code === 200 && response.data) {
      // 将数据填充到表单
      Object.keys(bookForm).forEach(key => {
        if (response.data[key] !== undefined) {
          bookForm[key] = response.data[key]
        }
      })
      
      // 处理日期格式
      if (response.data.publishDate) {
        bookForm.publishDate = new Date(response.data.publishDate)
      }
    }
  } catch (error) {
    console.error('获取图书详情失败:', error)
    ElMessage.error('获取图书详情失败')
    handleBack()
  }
}

const generateCallNumber = async () => {
  if (!bookForm.categoryId) {
    ElMessage.warning('请先选择图书分类')
    return
  }
  
  generating.value = true
  
  try {
    const response = await bookApi.generateCallNumber(bookForm.categoryId)
    if (response.code === 200 && response.data) {
      bookForm.callNumber = response.data
      ElMessage.success('索书号生成成功')
    } else {
      ElMessage.error(response.message || '生成索书号失败')
    }
  } catch (error) {
    ElMessage.error('生成索书号失败')
  } finally {
    generating.value = false
  }
}

const beforeCoverUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleCoverSuccess = (response) => {
  if (response.code === 200) {
    bookForm.coverUrl = response.data.url
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.message || '封面上传失败')
  }
}

const handleSave = async () => {
  if (!bookFormRef.value) return
  
  await bookFormRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.error('请填写必填字段')
      return
    }
    
    saving.value = true
    
    try {
      // 准备提交数据
      const submitData = { ...bookForm }
      
      // 处理日期格式
      if (submitData.publishDate) {
        submitData.publishDate = submitData.publishDate.toISOString().split('T')[0]
      }
      
      // 调用保存API
      if (isEdit.value) {
        // 更新图书
        const response = await bookApi.updateBook(route.params.id, submitData)
        if (response.code === 200) {
          ElMessage.success('图书信息更新成功')
          handleBack()
        } else {
          ElMessage.error(response.message || '更新失败')
        }
      } else {
        // 创建图书
        const response = await bookApi.createBook(submitData)
        if (response.code === 200) {
          ElMessage.success('图书添加成功')
          handleBack()
        } else {
          ElMessage.error(response.message || '添加失败')
        }
      }
      
    } catch (error) {
      console.error('保存图书失败:', error)
      ElMessage.error(error.message || '保存失败')
    } finally {
      saving.value = false
    }
  })
}

const handleReset = () => {
  if (isEdit.value) {
    // 编辑模式：重新获取原始数据
    fetchBookDetail(route.params.id)
  } else {
    // 新增模式：重置表单
    bookFormRef.value?.resetFields()
  }
}

const handleBack = () => {
  router.push('/books/list')
}

// 页面初始化
onMounted(async () => {
  await fetchCategories()
  
  if (isEdit.value) {
    await fetchBookDetail(route.params.id)
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.book-form-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

// 页面标题
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: $spacing-lg;
  padding: $spacing-lg;
  background: white;
  border-radius: $border-radius-large;
  @include card-style(0, $border-radius-large);
  
  .header-content {
    .page-title {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      margin: 0 0 $spacing-xs 0;
      font-size: $font-size-extra-large;
      font-weight: 600;
      color: $text-color-primary;
      
      .el-icon {
        color: $primary-color;
      }
    }
    
    .page-subtitle {
      margin: 0;
      color: $text-color-secondary;
      font-size: $font-size-base;
    }
  }
  
  .header-actions {
    :deep(.el-button) {
      @include button-hover;
    }
  }
}

// 表单区域
.form-section {
  flex: 1;
  
  .book-form {
    .form-card {
      margin-bottom: $spacing-lg;
      border-radius: $border-radius-large;
      
      :deep(.el-card__header) {
        background: $background-color-light;
        
        .card-header {
          display: flex;
          align-items: center;
          gap: $spacing-sm;
          font-weight: 600;
          color: $text-color-primary;
          
          .el-icon {
            color: $primary-color;
          }
        }
      }
      
      :deep(.el-card__body) {
        padding: $spacing-lg;
      }
      
      // 封面上传样式
      .cover-uploader {
        :deep(.el-upload) {
          border: 1px dashed $border-color-base;
          border-radius: $border-radius-base;
          cursor: pointer;
          position: relative;
          overflow: hidden;
          transition: $transition-base;
          width: 100px;
          height: 140px;
          
          &:hover {
            border-color: $primary-color;
          }
        }
        
        .cover-uploader-icon {
          font-size: 28px;
          color: $text-color-placeholder;
          width: 100px;
          height: 140px;
          @include vertical-center;
          text-align: center;
        }
        
        .cover-image {
          width: 100px;
          height: 140px;
          display: block;
          object-fit: cover;
        }
      }
    }
    
    // 操作按钮
    .form-actions {
      display: flex;
      justify-content: center;
      gap: $spacing-md;
      padding: $spacing-xl 0;
      
      :deep(.el-button) {
        min-width: 120px;
        @include button-hover;
      }
    }
  }
}

// 响应式适配
@include respond-to(tablet) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: $spacing-md;
  }
  
  .book-form {
    :deep(.el-col) {
      margin-bottom: $spacing-md;
    }
  }
}

@include respond-to(mobile) {
  .form-actions {
    flex-direction: column;
    align-items: center;
    
    :deep(.el-button) {
      width: 200px;
    }
  }
}
</style>
