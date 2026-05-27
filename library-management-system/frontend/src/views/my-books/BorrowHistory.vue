<template>
  <div class="borrow-history-page">
    <el-card class="page-card">
      <template #header>
        <div class="header-content">
          <div class="header-left">
            <el-icon class="header-icon"><Clock /></el-icon>
            <h2>借阅历史</h2>
          </div>
          <div class="header-right">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索图书..."
              :prefix-icon="Search"
              clearable
              style="width: 200px"
              @input="handleSearch"
            />
          </div>
        </div>
      </template>
      
      <div class="content" v-loading="loading">
        <!-- 空状态 -->
        <div v-if="historyBooks.length === 0" class="empty-state">
          <el-empty description="暂无借阅历史" />
        </div>
        
        <!-- 历史列表 -->
        <div v-else>
          <el-table :data="historyBooks" stripe style="width: 100%">
            <el-table-column prop="bookTitle" label="图书名称" min-width="200">
              <template #default="{ row }">
                <div class="book-cell">
                  <el-image
                    :src="row.coverUrl || (row.book && row.book.coverUrl) || '/placeholder-book.svg'"
                    :alt="row.bookTitle || row.title"
                    style="width: 40px; height: 56px; border-radius: 4px; margin-right: 12px"
                    fit="cover"
                  />
                  <div>
                    <div class="book-title">{{ row.bookTitle || row.title || '未知图书' }}</div>
                    <div class="book-author">{{ row.bookAuthor || row.author || '-' }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column prop="borrowDate" label="借阅日期" width="120">
              <template #default="{ row }">
                {{ formatDate(row.borrowDate) }}
              </template>
            </el-table-column>
            
            <el-table-column prop="returnDate" label="归还日期" width="120">
              <template #default="{ row }">
                {{ formatDate(row.returnDate) }}
              </template>
            </el-table-column>
            
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            
            <el-table-column prop="renewTimes" label="续借次数" width="100" align="center" />
            
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleBorrowAgain(row)">
                  再次借阅
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :total="pagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Clock, Search } from '@element-plus/icons-vue'
import borrowApi from '@/api/borrow'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const searchKeyword = ref('')
const historyBooks = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 获取借阅历史
const fetchHistory = async () => {
  try {
    loading.value = true
    const response = await borrowApi.getMyHistory({
      current: pagination.page,
      size: pagination.size,
      keyword: searchKeyword.value || undefined
    })
    if (response.code === 200 && response.data) {
      historyBooks.value = response.data.records || response.data || []
      pagination.total = response.data.total || historyBooks.value.length
    } else {
      ElMessage.error(response.message || '获取借阅历史失败')
    }
  } catch (error) {
    console.error('获取借阅历史失败:', error)
    historyBooks.value = []
  } finally {
    loading.value = false
  }
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD')
}

const getStatusType = (status) => {
  const map = {
    'RETURNED': 'success',
    'OVERDUE': 'danger',
    'LOST': 'warning'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'RETURNED': '已归还',
    'OVERDUE': '逾期归还',
    'LOST': '丢失'
  }
  return map[status] || status
}

const handleSearch = () => {
  // 实现搜索逻辑
  fetchHistory()
}

const handleSizeChange = () => {
  fetchHistory()
}

const handlePageChange = () => {
  fetchHistory()
}

const handleBorrowAgain = (book) => {
  const userStore = useUserStore()
  if (userStore.userRole === 'STUDENT') {
    router.push({ path: '/portal/book-detail', query: { id: book.bookId } })
  } else {
    router.push({ path: '/search', query: { keyword: book.bookTitle } })
  }
}

onMounted(() => {
  fetchHistory()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.borrow-history-page {
  padding: $spacing-lg;
  
  .page-card {
    @include card-style;
    border-radius: $border-radius-large;
    
    .header-content {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .header-left {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        
        .header-icon {
          font-size: 24px;
          color: $info-color;
        }
        
        h2 {
          margin: 0;
          color: $text-color-primary;
          font-size: $font-size-large;
        }
      }
    }
    
    .content {
      min-height: 400px;
      
      .empty-state {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 400px;
      }
      
      .book-cell {
        display: flex;
        align-items: center;
        
        .book-title {
          font-weight: 600;
          color: $text-color-primary;
          margin-bottom: 4px;
        }
        
        .book-author {
          font-size: $font-size-small;
          color: $text-color-secondary;
        }
      }
      
      .pagination {
        margin-top: $spacing-lg;
        display: flex;
        justify-content: flex-end;
      }
    }
  }
}
</style>
