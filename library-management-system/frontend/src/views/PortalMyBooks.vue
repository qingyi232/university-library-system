<template>
  <div class="portal-my-books">
    <!-- 顶部导航 -->
    <header class="portal-header">
      <div class="header-container">
        <div class="logo-section" @click="router.push('/portal')">
          <el-icon :size="32"><Reading /></el-icon>
          <span class="logo-text">高校图书馆</span>
        </div>
        <h1 class="page-title">我的图书</h1>
      </div>
    </header>

    <!-- 主要内容 -->
    <div class="main-content">
      <div class="content-container">
        <!-- 标签页 -->
        <el-tabs v-model="activeTab" class="books-tabs">
          <!-- 待审批 -->
          <el-tab-pane name="pending">
            <template #label>
              <span>
                待审批
                <el-badge v-if="pendingBooks.length > 0" :value="pendingBooks.length" class="tab-badge" />
              </span>
            </template>
            <div class="books-list" v-loading="loading">
              <el-empty v-if="pendingBooks.length === 0" description="暂无待审批的借阅申请" />
              <div v-else class="book-cards">
                <el-card v-for="record in pendingBooks" :key="record.id" class="book-card pending-card">
                  <div class="card-content">
                    <img :src="record.book?.coverUrl || '/images/default-book.svg'" class="book-cover" />
                    <div class="book-info">
                      <h3 class="book-title">{{ record.book?.title || record.bookTitle }}</h3>
                      <p class="book-author">{{ record.book?.author || record.bookAuthor }}</p>
                      <div class="borrow-info">
                        <div class="info-item">
                          <span class="label">申请时间：</span>
                          <span class="value">{{ formatDate(record.createdTime) }}</span>
                        </div>
                        <div class="info-item">
                          <span class="label">申请状态：</span>
                          <el-tag type="warning" size="small">待审批</el-tag>
                        </div>
                      </div>
                      <p class="pending-tip">您的借阅申请正在等待管理员审批，请耐心等待...</p>
                    </div>
                  </div>
                </el-card>
              </div>
            </div>
          </el-tab-pane>

          <!-- 当前借阅 -->
          <el-tab-pane label="当前借阅" name="borrowed">
            <div class="books-list" v-loading="loading">
              <el-empty v-if="borrowedBooks.length === 0" description="暂无借阅图书" />
              <div v-else class="book-cards">
                <el-card v-for="record in borrowedBooks" :key="record.id" class="book-card">
                  <div class="card-content">
                    <img :src="record.book?.coverUrl || '/images/default-book.svg'" class="book-cover" />
                    <div class="book-info">
                      <h3 class="book-title">{{ record.book?.title || record.bookTitle }}</h3>
                      <p class="book-author">{{ record.book?.author || record.bookAuthor }}</p>
                      <div class="borrow-info">
                        <div class="info-item">
                          <span class="label">借阅日期：</span>
                          <span class="value">{{ formatDate(record.borrowDate) }}</span>
                        </div>
                        <div class="info-item">
                          <span class="label">应还日期：</span>
                          <span class="value" :class="{ 'overdue': isOverdue(record.dueDate) }">
                            {{ formatDate(record.dueDate) }}
                          </span>
                        </div>
                        <div class="info-item" v-if="record.renewTimes > 0">
                          <span class="label">续借次数：</span>
                          <span class="value">{{ record.renewTimes }} 次</span>
                        </div>
                      </div>
                      <div class="book-actions">
                        <el-button type="primary" size="small" @click="handleReturn(record)">
                          归还
                        </el-button>
                        <el-button size="small" @click="handleRenew(record)" :disabled="record.renewTimes >= 2">
                          续借
                        </el-button>
                      </div>
                    </div>
                  </div>
                </el-card>
              </div>
            </div>
          </el-tab-pane>

          <!-- 借阅历史 -->
          <el-tab-pane label="借阅历史" name="history">
            <div class="books-list" v-loading="loading">
              <el-empty v-if="historyBooks.length === 0" description="暂无借阅历史" />
              <div v-else class="history-list">
                <el-timeline>
                  <el-timeline-item
                    v-for="record in historyBooks"
                    :key="record.id"
                    :timestamp="formatDate(record.returnDate)"
                    placement="top"
                    :type="record.status === 'REJECTED' ? 'danger' : 'success'"
                  >
                    <el-card class="history-card">
                      <div class="history-content">
                        <img :src="record.book?.coverUrl || '/images/default-book.svg'" class="history-cover" />
                        <div class="history-info">
                          <h4>{{ record.book?.title || record.bookTitle }}</h4>
                          <p>{{ record.book?.author || record.bookAuthor }}</p>
                          <div class="history-meta">
                            <span v-if="record.status === 'REJECTED'">
                              <el-tag type="danger" size="small">已拒绝</el-tag>
                              {{ record.notes }}
                            </span>
                            <template v-else>
                              <span>借阅：{{ formatDate(record.borrowDate) }}</span>
                              <span>归还：{{ formatDate(record.returnDate) }}</span>
                            </template>
                          </div>
                        </div>
                      </div>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading } from '@element-plus/icons-vue'
import request from '@/api/request'

const router = useRouter()

const activeTab = ref('pending')
const loading = ref(false)
const pendingBooks = ref([])
const borrowedBooks = ref([])
const historyBooks = ref([])

// 加载待审批申请
const loadPendingBooks = async () => {
  loading.value = true
  try {
    console.log('=== 开始加载待审批申请 ===')
    const res = await request({
      url: '/borrow/my-pending',
      method: 'get'
    })

    console.log('待审批申请响应:', res)
    if (res.code === 200) {
      pendingBooks.value = res.data || []
      console.log('待审批申请数量:', pendingBooks.value.length)
    }
  } catch (error) {
    console.error('加载待审批申请失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载当前借阅
const loadBorrowedBooks = async () => {
  loading.value = true
  try {
    console.log('=== 开始加载当前借阅 ===')
    const res = await request({
      url: '/borrow/my-borrowed',
      method: 'get'
    })

    console.log('当前借阅响应:', res)
    if (res.code === 200) {
      borrowedBooks.value = res.data || []
      console.log('当前借阅数量:', borrowedBooks.value.length)
    }
  } catch (error) {
    console.error('加载借阅图书失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载借阅历史
const loadHistoryBooks = async () => {
  loading.value = true
  try {
    console.log('=== 开始加载借阅历史 ===')
    const res = await request({
      url: '/borrow/my-history',
      method: 'get'
    })

    console.log('借阅历史响应:', res)
    if (res.code === 200) {
      historyBooks.value = res.data || []
      console.log('借阅历史数量:', historyBooks.value.length)
    }
  } catch (error) {
    console.error('加载借阅历史失败:', error)
  } finally {
    loading.value = false
  }
}

// 归还图书
const handleReturn = async (record) => {
  try {
    await ElMessageBox.confirm(
      `确定要归还《${record.book?.title}》吗？`,
      '确认归还',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await request({
      url: '/borrow/return',
      method: 'post',
      data: {
        borrowRecordIds: [record.id]
      }
    })

    if (res.code === 200) {
      ElMessage.success('归还成功')
      loadBorrowedBooks()
      loadHistoryBooks()  // 同时刷新历史记录
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('归还失败:', error)
      ElMessage.error('归还失败')
    }
  }
}

// 续借图书
const handleRenew = async (record) => {
  try {
    const res = await request({
      url: '/borrow/renew',
      method: 'post',
      data: {
        borrowRecordIds: [record.id]
      }
    })

    if (res.code === 200) {
      ElMessage.success('续借成功')
      loadBorrowedBooks()
    }
  } catch (error) {
    console.error('续借失败:', error)
    ElMessage.error('续借失败')
  }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

// 判断是否逾期
const isOverdue = (dueDate) => {
  if (!dueDate) return false
  return new Date(dueDate) < new Date()
}

onMounted(() => {
  loadPendingBooks()
  loadBorrowedBooks()
  loadHistoryBooks()
})
</script>

<style lang="scss" scoped>
.portal-my-books {
  min-height: 100vh;
  background: #f5f7fa;
}

.portal-header {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  
  .header-container {
    max-width: 1400px;
    margin: 0 auto;
    padding: 20px 24px;
    display: flex;
    align-items: center;
    gap: 40px;
  }
  
  .logo-section {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    
    .el-icon {
      color: #D4AF37;
    }
    
    .logo-text {
      font-size: 20px;
      font-weight: 700;
      background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #fff;
  }
}

.main-content {
  padding: 40px 24px;
  
  .content-container {
    max-width: 1400px;
    margin: 0 auto;
  }
}

.books-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.books-list {
  min-height: 400px;
}

.book-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(600px, 1fr));
  gap: 20px;
}

.book-card {
  .card-content {
    display: flex;
    gap: 20px;
  }
  
  .book-cover {
    width: 120px;
    height: 160px;
    object-fit: cover;
    border-radius: 4px;
    flex-shrink: 0;
  }
  
  .book-info {
    flex: 1;
  }
  
  .book-title {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 8px;
  }
  
  .book-author {
    font-size: 14px;
    color: #909399;
    margin-bottom: 16px;
  }
  
  .borrow-info {
    margin-bottom: 16px;
    
    .info-item {
      display: flex;
      margin-bottom: 8px;
      font-size: 14px;
      
      .label {
        color: #909399;
        min-width: 80px;
      }
      
      .value {
        color: #303133;
        
        &.overdue {
          color: #f56c6c;
          font-weight: 600;
        }
      }
    }
  }
  
  .book-actions {
    display: flex;
    gap: 12px;
  }
  
  .pending-tip {
    font-size: 13px;
    color: #e6a23c;
    margin-top: 12px;
    padding: 8px 12px;
    background: #fdf6ec;
    border-radius: 4px;
  }
}

.pending-card {
  border-left: 4px solid #e6a23c;
}

.tab-badge {
  margin-left: 8px;
}

.history-list {
  padding: 20px 0;
}

.history-card {
  .history-content {
    display: flex;
    gap: 16px;
  }
  
  .history-cover {
    width: 80px;
    height: 100px;
    object-fit: cover;
    border-radius: 4px;
    flex-shrink: 0;
  }
  
  .history-info {
    flex: 1;
    
    h4 {
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 4px;
    }
    
    p {
      font-size: 14px;
      color: #909399;
      margin-bottom: 12px;
    }
    
    .history-meta {
      display: flex;
      gap: 20px;
      font-size: 13px;
      color: #606266;
    }
  }
}
</style>
