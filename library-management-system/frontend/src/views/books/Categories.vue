<template>
  <div class="categories-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon><Folder /></el-icon>
          图书分类管理
        </h1>
        <p class="page-subtitle">管理图书分类层级结构和分类属性</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd" v-if="userStore.hasPermission('category:write')">
          <el-icon><Plus /></el-icon>
          添加分类
        </el-button>
        <el-button @click="handleExpandAll">
          <el-icon><Expand /></el-icon>
          {{ expandAll ? '收起全部' : '展开全部' }}
        </el-button>
        <el-button @click="fetchCategories">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <el-table
        v-loading="loading"
        :data="categoryTree"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="expandAll"
        class="category-table"
      >
        <el-table-column label="分类名称" min-width="200">
          <template #default="{ row }">
            <div class="category-name">
              <el-icon class="category-icon">
                <Folder />
              </el-icon>
              <span class="name-text">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="code" label="分类编码" width="120" />
        
        <el-table-column label="层级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)" size="small" effect="plain">
              {{ row.level }}级
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="bookCount" label="图书数量" width="100" align="center">
          <template #default="{ row }">
            <span class="book-count">{{ row.bookCount || 0 }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button
                v-if="userStore.hasPermission('category:write')"
                type="primary"
                link
                size="small"
                @click="handleEdit(row)"
              >
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button
                v-if="userStore.hasPermission('category:write')"
                type="primary"
                link
                size="small"
                @click="handleAddChild(row)"
              >
                <el-icon><Plus /></el-icon>
                添加子级
              </el-button>
              <el-button
                v-if="userStore.hasPermission('category:delete') && row.canDelete"
                type="danger"
                link
                size="small"
                @click="handleDelete(row)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="100px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input
            v-model="categoryForm.name"
            placeholder="请输入分类名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="分类编码" prop="code">
          <el-input
            v-model="categoryForm.code"
            placeholder="请输入分类编码（大写字母和数字）"
            maxlength="20"
            style="text-transform: uppercase"
          />
        </el-form-item>
        
        <el-form-item label="上级分类" prop="parentId">
          <el-tree-select
            v-model="categoryForm.parentId"
            :data="parentCategoryOptions"
            placeholder="请选择上级分类（根分类请留空）"
            :render-after-expand="false"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="排序" prop="sort">
          <el-input-number
            v-model="categoryForm.sort"
            :min="0"
            :max="999"
            placeholder="数值越小越靠前"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import bookApi from '@/api/books'
import {
  Folder,
  Plus,
  Expand,
  Refresh,
  Edit,
  Delete
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const expandAll = ref(false)
const categoryTree = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const categoryFormRef = ref()

// 表单数据
const categoryForm = reactive({
  id: null,
  name: '',
  code: '',
  parentId: null,
  sort: 0,
  description: ''
})

// 计算属性
const dialogTitle = computed(() => {
  return categoryForm.id ? '编辑分类' : '添加分类'
})

const parentCategoryOptions = computed(() => {
  const options = []
  
  const convertToOptions = (categories, level = 0) => {
    categories.forEach(category => {
      // 编辑时不能选择自己和自己的子级
      if (categoryForm.id && (category.id === categoryForm.id || isChildOf(category, categoryForm.id))) {
        return
      }
      
      options.push({
        value: category.id,
        label: '　'.repeat(level) + category.name,
        disabled: level >= 4 // 最多5级，所以第4级不能再添加子级
      })
      
      if (category.children && category.children.length > 0) {
        convertToOptions(category.children, level + 1)
      }
    })
  }
  
  convertToOptions(categoryTree.value)
  return options
})

// 表单验证规则
const categoryRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 100, message: '分类名称长度在2-100个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入分类编码', trigger: 'blur' },
    { min: 1, max: 20, message: '分类编码长度在1-20个字符', trigger: 'blur' },
    { pattern: /^[A-Z0-9]+$/, message: '分类编码只能包含大写字母和数字', trigger: 'blur' }
  ]
}

// 方法
const fetchCategories = async () => {
  loading.value = true
  try {
    const response = await bookApi.getCategories()
    if (response.code === 200 && response.data) {
      categoryTree.value = buildTree(response.data)
    } else {
      ElMessage.error(response.message || '获取分类列表失败')
    }
  } catch (error) {
    console.error('获取分类列表失败:', error)
    ElMessage.error('获取分类列表失败')
  } finally {
    loading.value = false
  }
}

const buildTree = (list) => {
  const map = {}
  const tree = []
  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })
  list.forEach(item => {
    if (item.parentId && map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    } else {
      tree.push(map[item.id])
    }
  })
  return tree
}

const handleExpandAll = () => {
  expandAll.value = !expandAll.value
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  resetForm()
  categoryForm.parentId = row.id
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.keys(categoryForm).forEach(key => {
    if (row[key] !== undefined) {
      categoryForm[key] = row[key]
    }
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  if (!row.canDelete) {
    ElMessage.warning('该分类下存在图书或子分类，无法删除')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要删除分类"${row.name}"吗？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await bookApi.deleteCategory(row.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
    } else {
      ElMessage.error(response.message || '删除失败')
    }
    fetchCategories()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!categoryFormRef.value) return
  
  await categoryFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    
    try {
      if (categoryForm.id) {
        const response = await bookApi.updateCategory(categoryForm.id, { ...categoryForm })
        if (response.code === 200) {
          ElMessage.success('分类更新成功')
        } else {
          ElMessage.error(response.message || '更新失败')
          return
        }
      } else {
        const response = await bookApi.createCategory({ ...categoryForm })
        if (response.code === 200) {
          ElMessage.success('分类添加成功')
        } else {
          ElMessage.error(response.message || '添加失败')
          return
        }
      }
      
      dialogVisible.value = false
      fetchCategories()
    } catch (error) {
      ElMessage.error('保存失败')
    } finally {
      submitting.value = false
    }
  })
}

const resetForm = () => {
  categoryForm.id = null
  categoryForm.name = ''
  categoryForm.code = ''
  categoryForm.parentId = null
  categoryForm.sort = 0
  categoryForm.description = ''
  
  if (categoryFormRef.value) {
    categoryFormRef.value.clearValidate()
  }
}

const getLevelType = (level) => {
  const types = ['', 'primary', 'success', 'warning', 'danger', 'info']
  return types[level] || 'info'
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '--'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const isChildOf = (category, parentId) => {
  if (category.parentId === parentId) {
    return true
  }
  
  if (category.children) {
    return category.children.some(child => isChildOf(child, parentId))
  }
  
  return false
}

// 页面初始化
onMounted(() => {
  fetchCategories()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';
@import '@/styles/mixins.scss';

.categories-container {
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
    display: flex;
    gap: $spacing-sm;
    
    :deep(.el-button) {
      @include button-hover;
    }
  }
}

// 表格区域
.table-section {
  flex: 1;
  background: white;
  border-radius: $border-radius-large;
  @include card-style(0, $border-radius-large);
  padding: $spacing-lg;
  
  .category-table {
    width: 100%;
    
    .category-name {
      display: flex;
      align-items: center;
      gap: $spacing-xs;
      
      .category-icon {
        color: $primary-color;
        font-size: 16px;
      }
      
      .name-text {
        font-weight: 500;
        color: $text-color-primary;
      }
    }
    
    .book-count {
      color: $primary-color;
      font-weight: 500;
    }
    
    .action-buttons {
      display: flex;
      gap: $spacing-xs;
      flex-wrap: wrap;
    }
  }
}

// 对话框内容样式
:deep(.el-dialog__body) {
  padding: $spacing-lg;
}

// 响应式适配
@include respond-to(tablet) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: $spacing-md;
  }
  
  .action-buttons {
    flex-direction: column;
    gap: 2px;
  }
}

@include respond-to(mobile) {
  .category-table {
    :deep(.el-table__body-wrapper) {
      overflow-x: auto;
    }
  }
}
</style>
