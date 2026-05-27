<template>
  <div class="borrow-rules-container">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <h2><el-icon><Setting /></el-icon>借阅规则设置</h2>
          <div class="header-actions">
            <el-button type="primary" :loading="saving" @click="handleSave">
              <el-icon><Check /></el-icon>
              保存设置
            </el-button>
            <el-button @click="handleReset">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="rules-content">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="140px"
          size="large"
        >
          <div class="section">
            <h3 class="section-title">
              <el-icon><Reading /></el-icon>
              借阅数量与期限
            </h3>
            <el-row :gutter="40">
              <el-col :span="12">
                <el-form-item label="最大借阅册数" prop="maxBorrowBooks">
                  <el-input-number
                    v-model="form.maxBorrowBooks"
                    :min="1"
                    :max="50"
                    controls-position="right"
                    style="width: 100%"
                  />
                  <div class="form-tip">每位读者同时可借阅的最大图书数量</div>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="借阅天数" prop="borrowDays">
                  <el-input-number
                    v-model="form.borrowDays"
                    :min="1"
                    :max="365"
                    controls-position="right"
                    style="width: 100%"
                  />
                  <div class="form-tip">每次借阅的默认天数（天）</div>
                </el-form-item>
              </el-col>
            </el-row>
          </div>

          <el-divider />

          <div class="section">
            <h3 class="section-title">
              <el-icon><Refresh /></el-icon>
              续借规则
            </h3>
            <el-row :gutter="40">
              <el-col :span="12">
                <el-form-item label="最大续借次数" prop="renewTimes">
                  <el-input-number
                    v-model="form.renewTimes"
                    :min="0"
                    :max="10"
                    controls-position="right"
                    style="width: 100%"
                  />
                  <div class="form-tip">每本图书允许续借的最大次数，0 表示不允许续借</div>
                </el-form-item>
              </el-col>
            </el-row>
          </div>

          <el-divider />

          <div class="section">
            <h3 class="section-title">
              <el-icon><Money /></el-icon>
              逾期罚金
            </h3>
            <el-row :gutter="40">
              <el-col :span="12">
                <el-form-item label="每日罚金（元）" prop="finePerDay">
                  <el-input-number
                    v-model="form.finePerDay"
                    :min="0"
                    :max="100"
                    :precision="2"
                    :step="0.1"
                    controls-position="right"
                    style="width: 100%"
                  />
                  <div class="form-tip">逾期后每天收取的罚金金额（元）</div>
                </el-form-item>
              </el-col>
            </el-row>
          </div>
        </el-form>

        <div class="preview-section">
          <el-alert type="info" :closable="false" show-icon>
            <template #title>
              <span class="preview-title">当前规则预览</span>
            </template>
            <div class="preview-content">
              每位读者最多可同时借阅 <strong>{{ form.maxBorrowBooks }}</strong> 册图书，
              每次借阅期限为 <strong>{{ form.borrowDays }}</strong> 天，
              最多可续借 <strong>{{ form.renewTimes }}</strong> 次。
              逾期后每天收取 <strong>¥{{ form.finePerDay?.toFixed(2) || '0.00' }}</strong> 罚金。
            </div>
          </el-alert>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Setting, Check, RefreshLeft, Reading, Refresh, Money } from '@element-plus/icons-vue'
import systemApi from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const formRef = ref()

const form = reactive({
  maxBorrowBooks: 5,
  borrowDays: 30,
  renewTimes: 2,
  finePerDay: 1.0
})

let originalForm = {}

const rules = {
  maxBorrowBooks: [{ required: true, message: '请输入最大借阅册数', trigger: 'blur' }],
  borrowDays: [{ required: true, message: '请输入借阅天数', trigger: 'blur' }],
  renewTimes: [{ required: true, message: '请输入最大续借次数', trigger: 'blur' }],
  finePerDay: [{ required: true, message: '请输入每日罚金', trigger: 'blur' }]
}

const fetchSettings = async () => {
  loading.value = true
  try {
    const res = await systemApi.getSettings()
    if (res.data) {
      form.maxBorrowBooks = res.data.maxBorrowBooks ?? 5
      form.borrowDays = res.data.borrowDays ?? 30
      form.renewTimes = res.data.renewTimes ?? 2
      form.finePerDay = res.data.finePerDay ?? 1.0
      originalForm = { ...form }
    }
  } catch (e) {
    ElMessage.error('获取借阅规则失败')
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await systemApi.updateSettings({
        maxBorrowBooks: form.maxBorrowBooks,
        borrowDays: form.borrowDays,
        renewTimes: form.renewTimes,
        finePerDay: form.finePerDay
      })
      ElMessage.success('借阅规则保存成功')
      originalForm = { ...form }
    } catch (e) {
      ElMessage.error('保存失败')
    } finally {
      saving.value = false
    }
  })
}

const handleReset = () => {
  Object.assign(form, originalForm)
  ElMessage.info('已重置为上次保存的设置')
}

onMounted(() => {
  fetchSettings()
})
</script>

<style lang="scss" scoped>
.borrow-rules-container {
  .page-card {
    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h2 {
        display: flex;
        align-items: center;
        gap: 8px;
        margin: 0;
        font-size: 18px;
      }

      .header-actions {
        display: flex;
        gap: 10px;
      }
    }
  }

  .rules-content {
    padding: 10px 20px;
  }

  .section {
    .section-title {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 20px;
    }
  }

  .form-tip {
    color: #909399;
    font-size: 12px;
    margin-top: 4px;
    line-height: 1.4;
  }

  .preview-section {
    margin-top: 30px;

    .preview-title {
      font-weight: 600;
    }

    .preview-content {
      margin-top: 6px;
      line-height: 1.8;
      color: #606266;

      strong {
        color: #409eff;
        font-size: 15px;
      }
    }
  }
}
</style>
