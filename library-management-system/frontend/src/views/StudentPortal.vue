<template>
  <div class="student-portal">
    <!-- 顶部导航栏 -->
    <header class="portal-header">
      <div class="header-container">
        <div class="logo-section">
          <el-icon :size="32" class="logo-icon"><Reading /></el-icon>
          <span class="logo-text">高校图书馆</span>
        </div>
        
        <nav class="nav-menu">
          <a href="javascript:void(0)" class="nav-item active" @click.prevent="scrollToSection('home')">首页</a>
          <a href="javascript:void(0)" class="nav-item" @click.prevent="scrollToSection('books')">图书检索</a>
          <a href="javascript:void(0)" class="nav-item" @click.prevent="scrollToSection('categories')">分类浏览</a>
          <a href="javascript:void(0)" class="nav-item" @click.prevent="goToMyBooks">我的图书</a>
          <a href="javascript:void(0)" class="nav-item" @click.prevent="scrollToSection('about')">关于我们</a>
        </nav>
        
        <div class="user-section">
          <el-badge :value="3" class="notification-badge">
            <el-icon :size="20"><Bell /></el-icon>
          </el-badge>
          <el-dropdown>
            <div class="user-info">
              <el-avatar :size="36" :src="userStore.avatar">
                {{ userStore.realName?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.realName }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToProfile">个人中心</el-dropdown-item>
                <el-dropdown-item @click="goToMyBooks">我的借阅</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主要内容区 -->
    <main class="portal-main">
      <!-- Hero Banner 轮播 -->
      <section class="hero-section">
        <el-carousel height="500px" :interval="5000" arrow="always">
          <el-carousel-item v-for="(banner, index) in banners" :key="index">
            <div class="banner-item" :style="{ backgroundImage: `url(${banner.image})` }">
              <div class="banner-overlay"></div>
              <div class="banner-content">
                <h1 class="banner-title">{{ banner.title }}</h1>
                <p class="banner-subtitle">{{ banner.subtitle }}</p>
                <el-button type="primary" size="large" class="banner-btn" @click="handleBannerAction(banner.action)">
                  {{ banner.buttonText }}
                </el-button>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </section>

      <!-- 搜索栏 -->
      <section class="search-section">
        <div class="search-container">
          <h2 class="search-title">探索知识的海洋</h2>
          <div class="search-box">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索图书、作者、ISBN..."
              size="large"
              class="search-input"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
              <template #append>
                <el-button type="primary" @click="handleSearch">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
              </template>
            </el-input>
          </div>
          <div class="hot-keywords">
            <span class="keyword-label">热门搜索：</span>
            <el-tag
              v-for="keyword in hotKeywords"
              :key="keyword"
              class="keyword-tag"
              @click="searchByKeyword(keyword)"
            >
              {{ keyword }}
            </el-tag>
          </div>
        </div>
      </section>

      <!-- 快速统计 -->
      <section class="stats-section">
        <div class="stats-container">
          <div class="stat-card" v-for="stat in statistics" :key="stat.label">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="32"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </section>

      <!-- 图书分类 -->
      <section class="categories-section">
        <div class="section-container">
          <div class="section-header">
            <h2 class="section-title">图书分类</h2>
            <el-link type="primary" :underline="false" @click="router.push('/portal/books')">查看全部 →</el-link>
          </div>
          <div class="categories-grid">
            <div
              v-for="category in categories"
              :key="category.id"
              class="category-card"
              @click="goToCategory(category.id)"
            >
              <div class="category-icon">
                <el-icon :size="40"><component :is="category.icon" /></el-icon>
              </div>
              <div class="category-name">{{ category.name }}</div>
              <div class="category-count">{{ category.count }} 本</div>
            </div>
          </div>
        </div>
      </section>

      <!-- 热门图书 -->
      <section class="books-section">
        <div class="section-container">
          <div class="section-header">
            <h2 class="section-title">热门图书</h2>
            <div class="section-tabs">
              <span
                v-for="tab in bookTabs"
                :key="tab.value"
                class="tab-item"
                :class="{ active: activeTab === tab.value }"
                @click="handleTabChange(tab.value)"
              >
                {{ tab.label }}
              </span>
            </div>
          </div>
          <div class="books-grid">
            <div v-for="book in popularBooks" :key="book.id" class="book-card">
              <div class="book-cover">
                <img :src="book.cover" :alt="book.title" @error="handleImageError" />
                <div class="book-overlay">
                  <el-button type="primary" size="small" @click="viewBookDetail(book.id)">
                    查看详情
                  </el-button>
                  <el-button size="small" @click="borrowBook(book.id)">
                    立即借阅
                  </el-button>
                </div>
              </div>
              <div class="book-info">
                <h3 class="book-title">{{ book.title }}</h3>
                <p class="book-author">{{ book.author }}</p>
                <div class="book-meta">
                  <el-tag size="small" type="success">可借</el-tag>
                  <span class="book-available">剩余 {{ book.available }} 本</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 最新资讯 -->
      <section class="news-section">
        <div class="section-container">
          <div class="section-header">
            <h2 class="section-title">最新资讯</h2>
            <el-link type="primary" :underline="false">更多资讯 →</el-link>
          </div>
          <div class="news-list">
            <div v-for="news in newsList" :key="news.id" class="news-item">
              <div class="news-date">
                <div class="date-day">{{ news.day }}</div>
                <div class="date-month">{{ news.month }}</div>
              </div>
              <div class="news-content">
                <h3 class="news-title">{{ news.title }}</h3>
                <p class="news-summary">{{ news.summary }}</p>
                <div class="news-meta">
                  <el-tag size="small">{{ news.category }}</el-tag>
                  <span class="news-views">{{ news.views }} 次浏览</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- 底部 -->
    <footer class="portal-footer">
      <div class="footer-container">
        <div class="footer-section">
          <h3>关于我们</h3>
          <p>高校图书馆致力于为师生提供优质的图书资源和服务</p>
        </div>
        <div class="footer-section">
          <h3>快速链接</h3>
          <a href="#">图书检索</a>
          <a href="#">借阅规则</a>
          <a href="#">常见问题</a>
        </div>
        <div class="footer-section">
          <h3>联系我们</h3>
          <p><el-icon style="margin-right: 8px;"><Phone /></el-icon>电话：010-12345678</p>
          <p><el-icon style="margin-right: 8px;"><Message /></el-icon>邮箱：library@university.edu.cn</p>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2025 高校图书馆管理系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'
import {
  getPortalStatistics,
  getCategoriesWithCount,
  getPopularBooks,
  getNewBooks,
  getRecommendedBooks
} from '@/api/portal'
import {
  Reading,
  Bell,
  Search,
  Document,
  User,
  TrendCharts,
  Clock,
  Monitor,
  Notebook,
  Picture,
  MagicStick,
  DataAnalysis,
  FirstAidKit,
  Phone,
  Message
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 搜索关键词
const searchKeyword = ref('')

// 热门关键词
const hotKeywords = ref(['Java', '算法', '数据库', '人工智能', '机器学习'])

// Banner数据
const banners = ref([
  {
    title: '探索知识的无限可能',
    subtitle: '海量图书资源，助力学术研究',
    buttonText: '开始探索',
    image: 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=1200',
    action: 'explore'
  },
  {
    title: '数字化阅读新体验',
    subtitle: '随时随地，畅享阅读',
    buttonText: '了解更多',
    image: 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=1200',
    action: 'learn'
  },
  {
    title: '学术资源一站式服务',
    subtitle: '专业文献，精准检索',
    buttonText: '立即体验',
    image: 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=1200',
    action: 'experience'
  }
])

// 统计数据
const statistics = ref([
  { label: '馆藏图书', value: '加载中...', icon: 'Document', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { label: '在线用户', value: '加载中...', icon: 'User', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { label: '今日借阅', value: '加载中...', icon: 'TrendCharts', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { label: '开放时间', value: '加载中...', icon: 'Clock', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])

// 图书分类
const categories = ref([])

// 图书标签
const bookTabs = ref([
  { label: '最新上架', value: 'new' },
  { label: '热门借阅', value: 'hot' },
  { label: '推荐阅读', value: 'recommend' }
])

const activeTab = ref('hot')

// 热门图书
const popularBooks = ref([])

// 最新资讯
const newsList = ref([
  {
    id: 1,
    title: '图书馆寒假开放时间调整通知',
    summary: '为方便广大师生假期学习，图书馆寒假期间将调整开放时间...',
    category: '通知公告',
    views: 1234,
    day: '15',
    month: '01月'
  },
  {
    id: 2,
    title: '新书推荐：2025年度精选图书',
    summary: '本月图书馆新增多本优质图书，涵盖计算机、文学、历史等多个领域...',
    category: '新书推荐',
    views: 856,
    day: '12',
    month: '01月'
  },
  {
    id: 3,
    title: '数字资源使用培训讲座',
    summary: '为帮助师生更好地利用图书馆数字资源，特举办专题培训讲座...',
    category: '活动预告',
    views: 642,
    day: '08',
    month: '01月'
  }
])

// Banner按钮点击处理
const handleBannerAction = (action) => {
  switch (action) {
    case 'explore':
      // 开始探索 - 跳转到图书浏览页面
      router.push('/portal/books')
      break
    case 'learn':
      // 了解更多 - 滚动到关于我们区域
      scrollToSection('about')
      break
    case 'experience':
      // 立即体验 - 跳转到图书检索区域
      scrollToSection('books')
      break
    default:
      router.push('/portal/books')
  }
}

// 搜索处理
const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push({ path: '/portal/search', query: { keyword: searchKeyword.value } })
}

const searchByKeyword = (keyword) => {
  searchKeyword.value = keyword
  handleSearch()
}

// 跳转到分类
const goToCategory = (categoryId) => {
  // 跳转到门户图书浏览页面
  router.push({ path: '/portal/books', query: { category: categoryId } })
}

// 查看图书详情
const viewBookDetail = (bookId) => {
  router.push({ path: '/portal/book-detail', query: { id: bookId } })
}

// 借阅图书 - 真实调用后端API
const borrowBook = async (bookId) => {
  const book = popularBooks.value.find(b => b.id === bookId)
  
  if (!book) {
    ElMessage.error('图书信息不存在')
    return
  }
  
  if (book.available <= 0) {
    ElMessage.warning('该图书暂无可借库存')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要借阅《${book.title}》吗？`,
      '确认借阅',
      {
        confirmButtonText: '确定借阅',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    // 调用后端借阅API
    const res = await request({
      url: '/borrow/borrow',
      method: 'post',
      data: {
        userId: userStore.userId,
        bookIds: [bookId]
      }
    })
    
    if (res.code === 200) {
      ElMessage.success(`《${book.title}》借阅申请已提交，请等待管理员审批`)
      // 不更新图书可借数量，因为还未审批通过
    } else {
      ElMessage.error(res.message || '借阅失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('借阅失败:', error)
      ElMessage.error(error.message || '借阅失败，请稍后重试')
    }
  }
}

// 跳转到个人中心
const goToProfile = () => {
  router.push('/portal/profile')
}

// 跳转到我的图书
const goToMyBooks = () => {
  router.push('/portal/my-books')
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

// 滚动到指定区域
const scrollToSection = (sectionId) => {
  const sections = {
    'home': 0,
    'books': 600,
    'categories': 1200,
    'about': 2400
  }
  
  window.scrollTo({
    top: sections[sectionId] || 0,
    behavior: 'smooth'
  })
}

// 处理标签切换
const handleTabChange = (tabValue) => {
  activeTab.value = tabValue
  loadBooks(tabValue)
}

// 处理图片加载错误
const handleImageError = (e) => {
  e.target.src = '/images/default-book.svg'
}

onMounted(() => {
  // 加载统计数据
  loadStatistics()
  // 加载分类数据
  loadCategories()
  // 加载热门图书
  loadBooks('hot')
})

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await getPortalStatistics()
    if (res.code === 200) {
      const data = res.data
      statistics.value[0].value = data.totalBooks >= 10000 ? `${(data.totalBooks / 10000).toFixed(1)}万+` : `${data.totalBooks}`
      statistics.value[1].value = data.activeUsers >= 10000 ? `${(data.activeUsers / 10000).toFixed(1)}万` : `${data.activeUsers}`
      statistics.value[2].value = `${data.todayBorrows}`
      statistics.value[3].value = data.openingHours
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载分类数据
const loadCategories = async () => {
  try {
    const res = await getCategoriesWithCount()
    if (res.code === 200) {
      // 映射图标
      const iconMap = {
        'T': 'Monitor',      // 工业技术
        'I': 'Reading',      // 文学
        'K': 'Notebook',     // 历史
        'F': 'TrendCharts',  // 经济
        'J': 'Picture',      // 艺术
        'B': 'MagicStick',   // 哲学
        'N': 'DataAnalysis', // 自然科学
        'R': 'FirstAidKit'   // 医药
      }
      
      categories.value = res.data.slice(0, 8).map(cat => ({
        ...cat,
        icon: iconMap[cat.code] || 'Reading'
      }))
    }
  } catch (error) {
    console.error('加载分类数据失败:', error)
  }
}

// 加载图书数据
const loadBooks = async (type) => {
  try {
    let res
    if (type === 'hot') {
      res = await getPopularBooks(8)
    } else if (type === 'new') {
      res = await getNewBooks(8)
    } else {
      res = await getRecommendedBooks(8)
    }
    
    if (res.code === 200) {
      popularBooks.value = res.data.map(book => ({
        id: book.id,
        title: book.title,
        author: book.author,
        cover: book.coverUrl || '/images/default-book.svg',
        available: book.availableQuantity
      }))
    }
  } catch (error) {
    console.error('加载图书数据失败:', error)
  }
}
</script>

<style lang="scss" scoped>
.student-portal {
  min-height: 100vh;
  background: #f5f7fa;
}

// 顶部导航
.portal-header {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  
  .header-container {
    max-width: 1400px;
    margin: 0 auto;
    padding: 0 24px;
    height: 70px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  
  .logo-section {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .logo-icon {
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
  
  .nav-menu {
    display: flex;
    gap: 32px;
    
    .nav-item {
      color: rgba(255, 255, 255, 0.7);
      text-decoration: none;
      font-size: 15px;
      transition: all 0.3s;
      position: relative;
      
      &:hover, &.active {
        color: #D4AF37;
      }
      
      &.active::after {
        content: '';
        position: absolute;
        bottom: -8px;
        left: 0;
        right: 0;
        height: 2px;
        background: #D4AF37;
      }
    }
  }
  
  .user-section {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .notification-badge {
      cursor: pointer;
      color: rgba(255, 255, 255, 0.8);
      
      &:hover {
        color: #D4AF37;
      }
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;
      
      .username {
        color: #fff;
        font-size: 14px;
      }
    }
  }
}

// Hero Banner
.hero-section {
  .banner-item {
    height: 500px;
    background-size: cover;
    background-position: center;
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .banner-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, rgba(26, 26, 46, 0.7) 0%, rgba(15, 52, 96, 0.7) 100%);
  }
  
  .banner-content {
    position: relative;
    z-index: 1;
    text-align: center;
    color: #fff;
  }
  
  .banner-title {
    font-size: 48px;
    font-weight: 700;
    margin-bottom: 16px;
    background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  
  .banner-subtitle {
    font-size: 20px;
    margin-bottom: 32px;
    color: rgba(255, 255, 255, 0.9);
  }
  
  .banner-btn {
    height: 50px;
    padding: 0 40px;
    font-size: 16px;
    background: linear-gradient(135deg, #D4AF37 0%, #F4D03F 100%);
    border: none;
    color: #1a1a2e;
    font-weight: 600;
  }
}

// 搜索区域
.search-section {
  background: #fff;
  padding: 60px 24px;
  
  .search-container {
    max-width: 900px;
    margin: 0 auto;
    text-align: center;
  }
  
  .search-title {
    font-size: 32px;
    font-weight: 700;
    color: #1a1a2e;
    margin-bottom: 32px;
  }
  
  .search-box {
    margin-bottom: 20px;
    
    .search-input {
      :deep(.el-input__wrapper) {
        height: 56px;
        border-radius: 28px;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
      }
    }
  }
  
  .hot-keywords {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    flex-wrap: wrap;
    
    .keyword-label {
      color: #909399;
      font-size: 14px;
    }
    
    .keyword-tag {
      cursor: pointer;
      
      &:hover {
        background: #D4AF37;
        color: #fff;
        border-color: #D4AF37;
      }
    }
  }
}

// 统计区域
.stats-section {
  padding: 60px 24px;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  
  .stats-container {
    max-width: 1400px;
    margin: 0 auto;
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 24px;
  }
  
  .stat-card {
    background: rgba(255, 255, 255, 0.05);
    backdrop-filter: blur(10px);
    border: 1px solid rgba(212, 175, 55, 0.2);
    border-radius: 16px;
    padding: 32px;
    display: flex;
    align-items: center;
    gap: 20px;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 8px 24px rgba(212, 175, 55, 0.2);
    }
  }
  
  .stat-icon {
    width: 64px;
    height: 64px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
  }
  
  .stat-info {
    flex: 1;
  }
  
  .stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #D4AF37;
    margin-bottom: 4px;
  }
  
  .stat-label {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.7);
  }
}

// 通用区域样式
.section-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.section-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
}

// 分类区域
.categories-section {
  padding: 60px 24px;
  background: #fff;
  
  .categories-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 20px;
  }
  
  .category-card {
    background: linear-gradient(145deg, #f8f9fa, #fff);
    border: 1px solid #e9ecef;
    border-radius: 12px;
    padding: 24px;
    text-align: center;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 8px 24px rgba(212, 175, 55, 0.15);
      border-color: #D4AF37;
    }
  }
  
  .category-icon {
    font-size: 48px;
    margin-bottom: 12px;
    color: #D4AF37;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .category-name {
    font-size: 16px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 4px;
  }
  
  .category-count {
    font-size: 13px;
    color: #909399;
  }
}

// 图书区域
.books-section {
  padding: 60px 24px;
  
  .section-tabs {
    display: flex;
    gap: 24px;
    
    .tab-item {
      font-size: 15px;
      color: #606266;
      cursor: pointer;
      padding-bottom: 8px;
      border-bottom: 2px solid transparent;
      transition: all 0.3s;
      
      &:hover, &.active {
        color: #D4AF37;
        border-bottom-color: #D4AF37;
      }
    }
  }
  
  .books-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 24px;
  }
  
  .book-card {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
      
      .book-overlay {
        opacity: 1;
      }
    }
  }
  
  .book-cover {
    position: relative;
    height: 320px;
    overflow: hidden;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
  
  .book-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(26, 26, 46, 0.9);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
    opacity: 0;
    transition: all 0.3s;
  }
  
  .book-info {
    padding: 16px;
  }
  
  .book-title {
    font-size: 16px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .book-author {
    font-size: 14px;
    color: #909399;
    margin-bottom: 12px;
  }
  
  .book-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .book-available {
    font-size: 13px;
    color: #606266;
  }
}

// 资讯区域
.news-section {
  padding: 60px 24px;
  background: #fff;
  
  .news-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .news-item {
    display: flex;
    gap: 24px;
    padding: 24px;
    background: #f8f9fa;
    border-radius: 12px;
    transition: all 0.3s;
    cursor: pointer;
    
    &:hover {
      background: #fff;
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
      transform: translateX(8px);
    }
  }
  
  .news-date {
    width: 60px;
    text-align: center;
    
    .date-day {
      font-size: 28px;
      font-weight: 700;
      color: #D4AF37;
      line-height: 1;
    }
    
    .date-month {
      font-size: 13px;
      color: #909399;
      margin-top: 4px;
    }
  }
  
  .news-content {
    flex: 1;
  }
  
  .news-title {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 8px;
  }
  
  .news-summary {
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
    margin-bottom: 12px;
  }
  
  .news-meta {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .news-views {
      font-size: 13px;
      color: #909399;
    }
  }
}

// 底部
.portal-footer {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  color: rgba(255, 255, 255, 0.7);
  padding: 60px 24px 24px;
  
  .footer-container {
    max-width: 1400px;
    margin: 0 auto;
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 40px;
    margin-bottom: 40px;
  }
  
  .footer-section {
    h3 {
      color: #D4AF37;
      font-size: 18px;
      margin-bottom: 16px;
    }
    
    p, a {
      font-size: 14px;
      line-height: 2;
      color: rgba(255, 255, 255, 0.6);
      text-decoration: none;
      display: block;
      
      &:hover {
        color: #D4AF37;
      }
    }
  }
  
  .footer-bottom {
    max-width: 1400px;
    margin: 0 auto;
    padding-top: 24px;
    border-top: 1px solid rgba(212, 175, 55, 0.2);
    text-align: center;
    
    p {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .nav-menu {
    display: none;
  }
  
  .banner-title {
    font-size: 32px !important;
  }
  
  .banner-subtitle {
    font-size: 16px !important;
  }
  
  .search-title {
    font-size: 24px !important;
  }
  
  .section-title {
    font-size: 22px !important;
  }
  
  .books-grid,
  .categories-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)) !important;
  }
}
</style>
