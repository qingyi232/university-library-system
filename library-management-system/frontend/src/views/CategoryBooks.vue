<template>
  <div class="category-books-page">
    <el-page-header @back="goBack" :content="categoryName + ' - 图书列表'" />
    
    <div class="books-container">
      <el-row :gutter="20">
        <el-col :span="6" v-for="book in books" :key="book.id">
          <el-card class="book-card" shadow="hover">
            <img :src="book.coverUrl || '/images/default-book.svg'" class="book-image" />
            <div class="book-info">
              <h3>{{ book.title }}</h3>
              <p>{{ book.author }}</p>
              <el-button type="primary" size="small">借阅</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import bookApi from '@/api/books'

const route = useRoute()
const router = useRouter()

const categoryId = ref(route.query.category)
const categoryName = ref(route.query.name || '图书分类')
const books = ref([])
const loading = ref(false)

const goBack = () => {
  router.back()
}

const fetchCategoryBooks = async () => {
  if (!categoryId.value) return
  loading.value = true
  try {
    const response = await bookApi.getBooks({
      categoryId: categoryId.value,
      page: 1,
      size: 50
    })
    if (response.code === 200 && response.data) {
      books.value = response.data.list || response.data.records || []
    } else {
      ElMessage.error(response.message || '获取图书列表失败')
    }
  } catch (error) {
    console.error('获取分类图书失败:', error)
    ElMessage.error('获取图书列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCategoryBooks()
})
</script>

<style scoped>
.category-books-page {
  padding: 20px;
}

.books-container {
  margin-top: 20px;
}

.book-card {
  margin-bottom: 20px;
}

.book-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.book-info {
  padding: 10px;
}
</style>
