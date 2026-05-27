<template>
  <el-dialog
    v-model="visible" 
    title="续借图书"
    width="600px"
    :before-close="handleClose"
  >
    <div v-if="borrowInfo" class="renew-info">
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
        
        <el-descriptions-item label="当前到期日期">
          <span :class="{ 'overdue-date': isCurrentlyOverdue }">
            {{ formatDate(borrowInfo.dueDate) }}
          </span>
        </el-descriptions-item>
        
        <el-descriptions-item label="已续借次数">
          {{ borrowInfo.renewCount || 0 }} / {{ maxRenewCount }} 次
        </el-descriptions-item>
        
        <el-descriptions-item label="借阅状态">
          <el-tag v-if="!isCurrentlyOverdue" type="success">正常</el-tag>
          <el-tag v-else type="danger">超期 {{ currentOverdueDays }} 天</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-alert
        v-if="!canRenew"
        :title="renewErrorMessage"
        type="error"
        :closable="false"
        show-icon
        class="renew-error"
      />
      
      <el-alert
        v-else-if="isCurrentlyOverdue"
        title="注意：该图书已超期，续借后需支付超期罚金"
        type="warning"
        :closable="false"
        show-icon
        class="renew-warning"
      />
      
      <el-divider />
      
      <el-form 
        v-if="canRenew"
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="续借天数" prop="renewDays">
              <el-input-number
                v-model="form.renewDays"
                :min="1"
                :max="maxRenewDays"
                :step="1"
                placeholder="请输入续借天数"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="新到期日期">
              <el-input
                :value="newDueDate"
                readonly
                placeholder="自动计算"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item v-if="renewFine > 0" label="续借费用">
          <div class="fine-info">
            <div class="fine-item">
              <span>超期罚金：</span>
              <span>{{ currentOverdueDays }} 天 × ¥{{ overdueRate }}/天 = ¥{{ renewFine }}</span>
            </div>
            <div class="fine-note">
              <el-icon><InfoFilled /></el-icon>
              <span>续借时需支付到当前日期的超期罚金</span>
            </div>
          </div>
        </el-form-item>
        
        <el-form-item label="续借理由" prop="reason">
          <el-select v-model="form.reason" placeholder="请选择续借理由" style="width: 100%">
            <el-option label="学习需要" value="STUDY" />
            <el-option label="研究项目" value="RESEARCH" />
            <el-option label="论文写作" value="THESIS" />
            <el-option label="教学准备" value="TEACHING" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        
        <el-form-item v-if="form.reason === 'OTHER'" label="详细理由">
          <el-input
            v-model="form.customReason"
            placeholder="请详细说明续借理由"
          />
        </el-form-item>
        
        <el-form-item label="续借备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入续借备注信息（可选）"
          />
        </el-form-item>
      </el-form>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          v-if="canRenew"
          type="primary" 
          :loading="loading"
          @click="handleSubmit"
        >
          确认续借
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, defineEmits, defineProps, defineExpose } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { InfoFilled } from '@element-plus/icons-vue'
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
  renewDays: 14,
  reason: '',
  customReason: '',
  remark: ''
})

const rules = {
  renewDays: [
    { required: true, message: '请输入续借天数', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请选择续借理由', trigger: 'change' }
  ]
}

const roleMap = {
  'ADMIN': '管理员',
  'LIBRARIAN': '图书馆员',
  'TEACHER': '教师',
  'STUDENT': '学生'
}

// 续借规则配置
const maxRenewCount = ref(2) // 最大续借次数
const maxRenewDays = ref(30) // 单次最大续借天数
const overdueRate = ref(1.0) // 每天1元超期罚金

// 计算属性
const isCurrentlyOverdue = computed(() => {
  if (!borrowInfo.value) return false
  const dueDate = dayjs(borrowInfo.value.dueDate)
  const now = dayjs()
  return now.isAfter(dueDate)
})

const currentOverdueDays = computed(() => {
  if (!isCurrentlyOverdue.value || !borrowInfo.value) return 0
  const dueDate = dayjs(borrowInfo.value.dueDate)
  const now = dayjs()
  return now.diff(dueDate, 'day')
})

const renewFine = computed(() => {
  return currentOverdueDays.value * overdueRate.value
})

const canRenew = computed(() => {
  if (!borrowInfo.value) return false
  
  const renewCount = borrowInfo.value.renewCount || 0
  if (renewCount >= maxRenewCount.value) {
    return false
  }
  
  // 检查是否超期太久（超过30天不允许续借）
  if (currentOverdueDays.value > 30) {
    return false
  }
  
  return true
})

const renewErrorMessage = computed(() => {
  if (!borrowInfo.value) return ''
  
  const renewCount = borrowInfo.value.renewCount || 0
  if (renewCount >= maxRenewCount.value) {
    return `该图书已达到最大续借次数（${maxRenewCount.value}次），无法继续续借`
  }
  
  if (currentOverdueDays.value > 30) {
    return '该图书超期超过30天，无法续借，请尽快归还'
  }
  
  return '该图书无法续借'
})

const newDueDate = computed(() => {
  if (!borrowInfo.value || !form.renewDays) return ''
  
  const currentDueDate = dayjs(borrowInfo.value.dueDate)
  const baseDate = isCurrentlyOverdue.value ? dayjs() : currentDueDate
  
  return baseDate.add(form.renewDays, 'day').format('YYYY-MM-DD HH:mm:ss')
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 提交续借
const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  // 如果有罚金，确认是否继续
  if (renewFine.value > 0) {
    try {
      await ElMessageBox.confirm(
        `续借需支付超期罚金 ¥${renewFine.value}，是否确认续借？`,
        '确认续借',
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
    
    const response = await borrowApi.renewBook({
      borrowRecordIds: [borrowInfo.value.id],
      renewDays: form.renewDays,
      notes: form.reason === 'other' ? form.customReason : form.reason
    })
    
    if (response.code === 200) {
      ElMessage.success('图书续借成功')
      handleClose()
      emit('success')
    } else {
      ElMessage.error(response.message || '图书续借失败')
    }
  } catch (error) {
    console.error('图书续借失败:', error)
    ElMessage.error('图书续借失败')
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
  form.renewDays = 14
  form.reason = ''
  form.customReason = ''
  form.remark = ''
  
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 打开弹框
const open = (record) => {
  visible.value = true
  borrowInfo.value = record
  form.renewDays = 14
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

.renew-info {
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
  
  .renew-error {
    margin: $spacing-lg 0;
  }
  
  .renew-warning {
    margin: $spacing-lg 0;
  }
  
  .fine-info {
    background: $background-color-light;
    padding: $spacing-md;
    border-radius: $border-radius-base;
    
    .fine-item {
      display: flex;
      justify-content: space-between;
      margin-bottom: $spacing-sm;
      font-size: 14px;
      font-weight: bold;
      color: $danger-color;
    }
    
    .fine-note {
      display: flex;
      align-items: center;
      gap: $spacing-xs;
      font-size: 12px;
      color: $text-color-secondary;
      
      .el-icon {
        color: $warning-color;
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

:deep(.el-input-number) {
  width: 100%;
  
  .el-input__inner {
    text-align: left;
  }
}
</style>
