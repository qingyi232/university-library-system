<template>
  <el-dialog
    v-model="visible" 
    title="快速借阅"
    width="500px"
    :before-close="handleClose"
  >
    <el-form 
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="图书" prop="bookId">
        <el-select
          v-model="form.bookId"
          placeholder="请选择图书"
          filterable
          remote
          :remote-method="searchBooks"
          :loading="searchLoading"
          style="width: 100%"
        >
          <el-option
            v-for="book in bookList"
            :key="book.id"
            :label="`${book.title} - ${book.author}`"
            :value="book.id"
          />
        </el-select>
      </el-form-item>
      
      <el-form-item label="用户" prop="userId">
        <el-select
          v-model="form.userId"
          placeholder="请选择用户"
          filterable
          remote
          :remote-method="searchUsers"
          :loading="searchLoading"
          style="width: 100%"
        >
          <el-option
            v-for="user in userList"
            :key="user.id"
            :label="`${user.username} - ${user.realName}`"
            :value="user.id"
          />
        </el-select>
      </el-form-item>
      
      <el-form-item label="借阅天数" prop="borrowDays">
        <el-input-number
          v-model="form.borrowDays"
          :min="1"
          :max="30"
          :step="1"
          placeholder="请输入借阅天数"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item label="备注">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入备注信息"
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
          确认借阅
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, defineEmits, defineProps, defineExpose } from 'vue'
import { ElMessage } from 'element-plus'
import bookApi from '@/api/books'
import userApi from '@/api/users'
import borrowApi from '@/api/borrow'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = ref(false)
const loading = ref(false)
const searchLoading = ref(false)
const formRef = ref()

const form = reactive({
  bookId: '',
  userId: '',
  borrowDays: 14,
  remark: ''
})

const bookList = ref([])
const userList = ref([])

const rules = {
  bookId: [
    { required: true, message: '请选择图书', trigger: 'change' }
  ],
  userId: [
    { required: true, message: '请选择用户', trigger: 'change' }
  ],
  borrowDays: [
    { required: true, message: '请输入借阅天数', trigger: 'blur' }
  ]
}

// 搜索图书
const searchBooks = async (query) => {
  if (!query) {
    bookList.value = []
    return
  }
  
  try {
    searchLoading.value = true
    const response = await bookApi.searchBooks({
      keyword: query,
      page: 1,
      size: 20
    })
    
    if (response.code === 200) {
      bookList.value = response.data.list || []
    }
  } catch (error) {
    console.error('搜索图书失败:', error)
    ElMessage.error('搜索图书失败')
  } finally {
    searchLoading.value = false
  }
}

// 搜索用户
const searchUsers = async (query) => {
  if (!query) {
    userList.value = []
    return
  }
  
  try {
    searchLoading.value = true
    const response = await userApi.getUsers({
      keyword: query,
      page: 1,
      size: 20
    })
    
    if (response.code === 200) {
      userList.value = response.data.list || []
    }
  } catch (error) {
    console.error('搜索用户失败:', error)
    ElMessage.error('搜索用户失败')
  } finally {
    searchLoading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  try {
    loading.value = true
    
    const response = await borrowApi.borrowBook({
      bookIds: [form.bookId],
      userId: form.userId,
      borrowDays: form.borrowDays,
      notes: form.remark
    })
    
    if (response.code === 200) {
      ElMessage.success('借阅成功')
      handleClose()
      emit('success')
    } else {
      ElMessage.error(response.message || '借阅失败')
    }
  } catch (error) {
    console.error('借阅失败:', error)
    ElMessage.error('借阅失败')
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
  form.bookId = ''
  form.userId = ''
  form.borrowDays = 14
  form.remark = ''
  bookList.value = []
  userList.value = []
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

:deep(.el-select) {
  width: 100%;
}

:deep(.el-input-number) {
  width: 100%;
  
  .el-input__inner {
    text-align: left;
  }
}
</style>
