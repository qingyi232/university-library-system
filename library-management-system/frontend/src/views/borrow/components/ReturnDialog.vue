<template>
  <el-dialog
    v-model="visible" 
    title="归还图书"
    width="600px"
    :before-close="handleClose"
  >
    <div v-if="borrowInfo" class="return-info">
      <el-descriptions title="借阅信息" :column="2" border>
        <el-descriptions-item label="图书信息">
          <div class="book-info">
            <strong>{{ borrowInfo.bookTitle }}</strong>
            <div class="book-meta">
              作者：{{ borrowInfo.bookAuthor }} | ISBN：{{ borrowInfo.bookIsbn }}
            </div>
          </div>
        </el-descriptions-item>
        
        <el-descriptions-item label="借阅用户">
          <div class="user-info">
            <strong>{{ borrowInfo.userRealName }}</strong>
            <div class="user-meta">
              用户名：{{ borrowInfo.username }} | 角色：{{ roleMap[borrowInfo.userRole] }}
            </div>
          </div>
        </el-descriptions-item>
        
        <el-descriptions-item label="借阅日期">
          {{ formatDate(borrowInfo.borrowDate) }}
        </el-descriptions-item>
        
        <el-descriptions-item label="应还日期">
          <span :class="{ 'overdue-date': isOverdue }">
            {{ formatDate(borrowInfo.dueDate) }}
          </span>
        </el-descriptions-item>
        
        <el-descriptions-item label="借阅天数">
          {{ borrowDays }} 天
        </el-descriptions-item>
        
        <el-descriptions-item label="超期状态">
          <el-tag v-if="!isOverdue" type="success">正常</el-tag>
          <el-tag v-else type="danger">超期 {{ overdueDays }} 天</el-tag>
        </el-descriptions-item>
        
        <el-descriptions-item label="续借次数">
          {{ borrowInfo.renewCount || 0 }} 次
        </el-descriptions-item>
        
        <el-descriptions-item label="当前罚金">
          <span class="fine-amount">¥ {{ borrowInfo.fineAmount || 0 }}</span>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider />
      
      <el-form 
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="归还日期" prop="returnDate">
              <el-date-picker
                v-model="form.returnDate"
                type="datetime"
                placeholder="选择归还日期时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="图书状态" prop="bookCondition">
              <el-select v-model="form.bookCondition" placeholder="请选择图书状态" style="width: 100%">
                <el-option label="完好" value="GOOD" />
                <el-option label="轻微损坏" value="SLIGHTLY_DAMAGED" />
                <el-option label="严重损坏" value="SEVERELY_DAMAGED" />
                <el-option label="遗失" value="LOST" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item v-if="isOverdue || form.bookCondition !== 'GOOD'" label="罚金计算">
          <div class="fine-calculation">
            <div v-if="isOverdue" class="fine-item">
              <span>超期罚金：</span>
              <span>{{ overdueDays }} 天 × ¥{{ overdueRate }}/天 = ¥{{ overdueFine }}</span>
            </div>
            <div v-if="damageFineFine > 0" class="fine-item">
              <span>损坏罚金：</span>
              <span>¥{{ damageFine }}</span>
            </div>
            <div class="fine-total">
              <strong>总罚金：¥{{ totalFine }}</strong>
            </div>
          </div>
        </el-form-item>
        
        <el-form-item label="归还备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入归还备注信息"
          />
        </el-form-item>
      </el-form>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          :loading="loading"
          @click="handleSubmit"
        >
          确认归还
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, defineEmits, defineProps, defineExpose } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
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
const formRef = ref()
const borrowInfo = ref(null)

const form = reactive({
  returnDate: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  bookCondition: 'GOOD',
  remark: ''
})

const rules = {
  returnDate: [
    { required: true, message: '请选择归还日期', trigger: 'change' }
  ],
  bookCondition: [
    { required: true, message: '请选择图书状态', trigger: 'change' }
  ]
}

const roleMap = {
  'ADMIN': '管理员',
  'LIBRARIAN': '图书馆员',
  'TEACHER': '教师',
  'STUDENT': '学生'
}

// 罚金费率
const overdueRate = ref(1.0) // 每天1元
const damageFineMap = {
  'GOOD': 0,
  'SLIGHTLY_DAMAGED': 10,
  'SEVERELY_DAMAGED': 50,
  'LOST': 100
}

// 计算属性
const isOverdue = computed(() => {
  if (!borrowInfo.value) return false
  const dueDate = dayjs(borrowInfo.value.dueDate)
  const returnDate = dayjs(form.returnDate)
  return returnDate.isAfter(dueDate)
})

const borrowDays = computed(() => {
  if (!borrowInfo.value) return 0
  const borrowDate = dayjs(borrowInfo.value.borrowDate)
  const dueDate = dayjs(borrowInfo.value.dueDate)
  return dueDate.diff(borrowDate, 'day')
})

const overdueDays = computed(() => {
  if (!isOverdue.value || !borrowInfo.value) return 0
  const dueDate = dayjs(borrowInfo.value.dueDate)
  const returnDate = dayjs(form.returnDate)
  return returnDate.diff(dueDate, 'day')
})

const overdueFine = computed(() => {
  return overdueDays.value * overdueRate.value
})

const damageFine = computed(() => {
  return damageFineMap[form.bookCondition] || 0
})

const totalFine = computed(() => {
  return overdueFine.value + damageFine.value
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 提交归还
const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  // 如果有罚金，确认是否继续
  if (totalFine.value > 0) {
    try {
      await ElMessageBox.confirm(
        `本次归还产生罚金 ¥${totalFine.value}，是否确认归还？`,
        '确认归还',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
    } catch {
      return
    }
  }
  
  try {
    loading.value = true
    
    const response = await borrowApi.returnBook({
      borrowRecordIds: [borrowInfo.value.id],
      bookCondition: form.bookCondition,
      notes: form.remark
    })
    
    if (response.code === 200) {
      ElMessage.success('图书归还成功')
      handleClose()
      emit('success')
    } else {
      ElMessage.error(response.message || '图书归还失败')
    }
  } catch (error) {
    console.error('图书归还失败:', error)
    ElMessage.error('图书归还失败')
  } finally {
    loading.value = false
  }
}

// 关闭弹框
const handleClose = () => {
  visible.value = false
  emit('update:modelValue', false)
  
  // 重置数据
  borrowInfo.value = null
  form.returnDate = dayjs().format('YYYY-MM-DD HH:mm:ss')
  form.bookCondition = 'GOOD'
  form.remark = ''
  
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 打开弹框
const open = (record) => {
  visible.value = true
  borrowInfo.value = record
  form.returnDate = dayjs().format('YYYY-MM-DD HH:mm:ss')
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

.return-info {
  .book-info {
    .book-meta {
      font-size: 12px;
      color: $text-color-secondary;
      margin-top: 2px;
    }
  }
  
  .user-info {
    .user-meta {
      font-size: 12px;
      color: $text-color-secondary;
      margin-top: 2px;
    }
  }
  
  .overdue-date {
    color: $danger-color;
    font-weight: bold;
  }
  
  .fine-amount {
    color: $danger-color;
    font-weight: bold;
  }
  
  .fine-calculation {
    background: $background-color-light;
    padding: $spacing-md;
    border-radius: $border-radius-base;
    
    .fine-item {
      display: flex;
      justify-content: space-between;
      margin-bottom: $spacing-xs;
      font-size: 14px;
    }
    
    .fine-total {
      border-top: 1px solid $border-color-lighter;
      padding-top: $spacing-xs;
      margin-top: $spacing-sm;
      display: flex;
      justify-content: space-between;
      font-size: 16px;
      
      strong {
        color: $danger-color;
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: $spacing-sm;
}

:deep(.el-descriptions) {
  .el-descriptions__title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: $spacing-md;
  }
}
</style>
