<template>
  <div class="borrow-approval-container">
    <el-card class="header-card">
      <div class="header-content">
        <div>
          <h2>📋 借阅审批管理</h2>
          <p class="subtitle">审核用户的借阅申请</p>
        </div>
        <el-badge :value="pendingCount" :max="99" class="badge">
          <el-button type="primary" @click="loadPendingRequests" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新列表
          </el-button>
        </el-badge>
      </div>
    </el-card>

    <el-card class="table-card">
      <el-table
        :data="borrowRequests"
        v-loading="loading"
        style="width: 100%"
        :default-sort="{prop: 'createdTime', order: 'ascending'}"
      >
        <el-table-column type="expand">
          <template #default="props">
            <div class="expand-content">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="申请人">
                  {{ props.row.userRealName }} ({{ props.row.userName }})
                </el-descriptions-item>
                <el-descriptions-item label="申请时间">
                  {{ formatDateTime(props.row.createdTime) }}
                </el-descriptions-item>
                <el-descriptions-item label="图书ISBN">
                  {{ props.row.bookIsbn || '无' }}
                </el-descriptions-item>
                <el-descriptions-item label="借阅天数">
                  {{ calculateBorrowDays(props.row.borrowDate, props.row.dueDate) }} 天
                </el-descriptions-item>
                <el-descriptions-item label="备注" :span="2">
                  {{ props.row.notes || '无' }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="申请编号" prop="id" width="100" />
        
        <el-table-column label="申请人" width="150">
          <template #default="scope">
            <div>
              <div>{{ scope.row.userRealName }}</div>
              <div class="text-secondary">{{ scope.row.userName }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="图书信息" min-width="250">
          <template #default="scope">
            <div class="book-info">
              <div class="book-title">{{ scope.row.bookTitle }}</div>
              <div class="book-author">作者: {{ scope.row.bookAuthor }}</div>
              <div class="book-stock">
                <el-tag size="small" :type="scope.row.book && scope.row.book.availableQuantity > 0 ? 'success' : 'danger'">
                  库存: {{ scope.row.book ? scope.row.book.availableQuantity : 0 }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="申请时间" width="180" prop="createdTime" sortable>
          <template #default="scope">
            {{ formatDateTime(scope.row.createdTime) }}
          </template>
        </el-table-column>

        <el-table-column label="应还日期" width="120">
          <template #default="scope">
            {{ formatDate(scope.row.dueDate) }}
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag type="warning">待审批</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              type="success"
              size="small"
              @click="handleApprove(scope.row)"
              :disabled="!canApprove(scope.row)"
            >
              <el-icon><Check /></el-icon>
              通过
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleReject(scope.row)"
            >
              <el-icon><Close /></el-icon>
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="borrowRequests.length === 0 && !loading" class="empty-state">
        <i class="el-icon-document-checked"></i>
        <p>暂无待审批的借阅申请</p>
      </div>
    </el-card>

    <!-- 审批通过对话框 -->
    <el-dialog
      title="审批通过"
      v-model="approveDialogVisible"
      width="500px"
    >
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="申请人">
          <span>{{ currentRequest.userRealName }}</span>
        </el-form-item>
        <el-form-item label="图书">
          <span>{{ currentRequest.bookTitle }}</span>
        </el-form-item>
        <el-form-item label="审批备注">
          <el-input
            v-model="approveForm.notes"
            type="textarea"
            :rows="3"
            placeholder="可选，输入审批备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="success" @click="confirmApprove" :loading="submitting">
          确认通过
        </el-button>
      </template>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog
      title="拒绝申请"
      v-model="rejectDialogVisible"
      width="500px"
    >
      <el-form :model="rejectFormData" :rules="rejectRules" ref="rejectForm" label-width="100px">
        <el-form-item label="申请人">
          <span>{{ currentRequest.userRealName }}</span>
        </el-form-item>
        <el-form-item label="图书">
          <span>{{ currentRequest.bookTitle }}</span>
        </el-form-item>
        <el-form-item label="拒绝原因" prop="reason">
          <el-input
            v-model="rejectFormData.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject" :loading="submitting">
          确认拒绝
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Close, Refresh } from '@element-plus/icons-vue'
import { getPendingBorrowRequests, approveBorrowRequest, rejectBorrowRequest } from '@/api/borrow'

const borrowRequests = ref([])
const loading = ref(false)
const submitting = ref(false)
const approveDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const currentRequest = ref({})
const rejectForm = ref(null)

const approveForm = ref({
  notes: ''
})

const rejectFormData = ref({
  reason: ''
})

const rejectRules = {
  reason: [
    { required: true, message: '请输入拒绝原因', trigger: 'blur' },
    { min: 5, message: '拒绝原因至少5个字符', trigger: 'blur' }
  ]
}

const pendingCount = computed(() => {
  return borrowRequests.value.length
})

const loadPendingRequests = async () => {
  loading.value = true
  try {
    const response = await getPendingBorrowRequests()
    if (response.code === 200) {
      borrowRequests.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载失败')
    }
  } catch (error) {
    console.error('加载待审批申请失败:', error)
    ElMessage.error('加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const canApprove = (row) => {
  return row.book && row.book.availableQuantity > 0
}

const handleApprove = (row) => {
  if (!canApprove(row)) {
    ElMessage.warning('该图书库存不足，无法审批通过')
    return
  }
  currentRequest.value = row
  approveForm.value.notes = ''
  approveDialogVisible.value = true
}

const confirmApprove = async () => {
  submitting.value = true
  try {
    const response = await approveBorrowRequest(currentRequest.value.id, {
      notes: approveForm.value.notes
    })
    if (response.code === 200) {
      ElMessage.success('审批通过成功')
      approveDialogVisible.value = false
      loadPendingRequests()
    } else {
      ElMessage.error(response.message || '审批失败')
    }
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const handleReject = (row) => {
  currentRequest.value = row
  rejectFormData.value.reason = ''
  rejectDialogVisible.value = true
}

const confirmReject = () => {
  rejectForm.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const response = await rejectBorrowRequest(currentRequest.value.id, {
        reason: rejectFormData.value.reason
      })
      if (response.code === 200) {
        ElMessage.success('已拒绝该申请')
        rejectDialogVisible.value = false
        loadPendingRequests()
      } else {
        ElMessage.error(response.message || '操作失败')
      }
    } catch (error) {
      console.error('拒绝失败:', error)
      ElMessage.error('操作失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}

const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  const date = new Date(datetime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN')
}

const calculateBorrowDays = (borrowDate, dueDate) => {
  if (!borrowDate || !dueDate) return 0
  const start = new Date(borrowDate)
  const end = new Date(dueDate)
  return Math.ceil((end - start) / (1000 * 60 * 60 * 24))
}

onMounted(() => {
  loadPendingRequests()
})
</script>

<style scoped>
.borrow-approval-container {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #303133;
}

.subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.badge {
  margin-left: 20px;
}

.table-card {
  min-height: 400px;
}

.book-info {
  padding: 5px 0;
}

.book-title {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.book-author {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.book-stock {
  margin-top: 4px;
}

.text-secondary {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.expand-content {
  padding: 20px;
  background-color: #f5f7fa;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.empty-state i {
  font-size: 64px;
  margin-bottom: 20px;
  display: block;
}

.empty-state p {
  font-size: 16px;
  margin: 0;
}
</style>
