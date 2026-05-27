import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

// 配置 NProgress
NProgress.configure({ 
  showSpinner: false,
  trickleSpeed: 200,
  minimum: 0.3
})

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 登录页面
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { 
        title: '用户登录',
        requiresAuth: false 
      }
    },
    
    // 学生门户首页（独立布局）
    {
      path: '/portal',
      name: 'StudentPortal',
      component: () => import('@/views/StudentPortal.vue'),
      meta: { 
        title: '图书馆门户',
        requiresAuth: true,
        roles: ['STUDENT', 'TEACHER']
      }
    },
    
    // 学生图书浏览（独立布局）
    {
      path: '/portal/books',
      name: 'PortalBooks',
      component: () => import('@/views/PortalBookList.vue'),
      meta: { 
        title: '图书浏览',
        requiresAuth: true,
        roles: ['STUDENT', 'TEACHER']
      }
    },
    
    // 学生图书搜索（独立布局）
    {
      path: '/portal/search',
      name: 'PortalSearch',
      component: () => import('@/views/PortalSearch.vue'),
      meta: { 
        title: '图书检索',
        requiresAuth: true,
        roles: ['STUDENT', 'TEACHER']
      }
    },
    
    // 学生图书详情（独立布局）
    {
      path: '/portal/book-detail',
      name: 'PortalBookDetail',
      component: () => import('@/views/PortalBookDetail.vue'),
      meta: { 
        title: '图书详情',
        requiresAuth: true,
        roles: ['STUDENT', 'TEACHER']
      }
    },
    
    // 学生我的图书（独立布局）
    {
      path: '/portal/my-books',
      name: 'PortalMyBooks',
      component: () => import('@/views/PortalMyBooks.vue'),
      meta: { 
        title: '我的图书',
        requiresAuth: true,
        roles: ['STUDENT', 'TEACHER']
      }
    },
    
    // 学生个人中心（独立布局）
    {
      path: '/portal/profile',
      name: 'PortalProfile',
      component: () => import('@/views/PortalProfile.vue'),
      meta: { 
        title: '个人中心',
        requiresAuth: true,
        roles: ['STUDENT', 'TEACHER']
      }
    },
    
    // 主布局
    {
      path: '/',
      component: () => import('@/layout/index.vue'),
      redirect: () => {
        try {
          const userStore = useUserStore()
          const userRole = userStore.userRole
          if (!userStore.isLoggedIn) {
            return '/login'
          }
          if (userRole === 'STUDENT') {
            return '/portal'
          }
          return '/dashboard'
        } catch {
          return '/login'
        }
      },
      children: [
        // 仪表板
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/DashboardSimple.vue'),
          meta: { 
            title: '仪表板',
            icon: 'DataAnalysis',
            requiresAuth: true,
            roles: ['TEACHER', 'ADMIN', 'LIBRARIAN']
          }
        },
        
        // 图书检索（教师和学生在后台系统中使用）
        {
          path: 'search',
          name: 'BookSearch',
          component: () => import('@/views/search/BookSearch.vue'),
          meta: { 
            title: '图书检索',
            icon: 'Search',
            requiresAuth: true,
            roles: ['TEACHER', 'STUDENT', 'ADMIN', 'LIBRARIAN']
          }
        },
        
        // 我的图书（教师和学生专用）
        {
          path: 'my-books',
          name: 'MyBooks',
          component: () => import('@/views/my-books/index.vue'),
          redirect: '/my-books/borrowed',
          meta: { 
            title: '我的图书',
            icon: 'Notebook',
            requiresAuth: true,
            roles: ['STUDENT', 'TEACHER']
          },
          children: [
            {
              path: '/my-books/borrowed',
              name: 'MyBorrowedBooks',
              component: () => import('@/views/my-books/BorrowedBooks.vue'),
              meta: { title: '当前借阅', requiresAuth: true }
            },
            {
              path: '/my-books/reserved',
              name: 'MyReservedBooks',
              component: () => import('@/views/my-books/ReservedBooks.vue'),
              meta: { title: '我的预约', requiresAuth: true }
            },
            {
              path: '/my-books/history',
              name: 'MyBorrowHistory',
              component: () => import('@/views/my-books/BorrowHistory.vue'),
              meta: { title: '借阅历史', requiresAuth: true }
            }
          ]
        },
        
        // 图书管理（仅管理员和图书管理员）
        {
          path: 'books',
          name: 'Books',
          component: () => import('@/views/books/index.vue'),
          redirect: '/books/list',
          meta: { 
            title: '图书管理',
            icon: 'Reading',
            requiresAuth: true,
            roles: ['ADMIN', 'LIBRARIAN']
          },
          children: [
            {
              path: '/books/list',
              name: 'BookList',
              component: () => import('@/views/books/BookList.vue'),
              meta: { title: '图书列表', requiresAuth: true }
            },
            {
              path: '/books/categories',
              name: 'BookCategories',
              component: () => import('@/views/books/Categories.vue'),
              meta: { title: '图书分类', requiresAuth: true }
            },
            {
              path: '/books/add',
              name: 'BookAdd',
              component: () => import('@/views/books/BookForm.vue'),
              meta: { title: '添加图书', requiresAuth: true }
            },
            {
              path: '/books/edit/:id',
              name: 'BookEdit',
              component: () => import('@/views/books/BookForm.vue'),
              meta: { title: '编辑图书', requiresAuth: true, hidden: true }
            }
          ]
        },
        
        // 借阅管理（仅管理员和图书管理员）
        {
          path: 'borrow',
          name: 'Borrow',
          component: () => import('@/views/borrow/index.vue'),
          redirect: '/borrow/records',
          meta: { 
            title: '借阅管理',
            icon: 'Document',
            requiresAuth: true,
            roles: ['ADMIN', 'LIBRARIAN']
          },
          children: [
            {
              path: '/borrow/approval',
              name: 'BorrowApproval',
              component: () => import('@/views/BorrowApproval.vue'),
              meta: { title: '借阅审批', requiresAuth: true, roles: ['ADMIN', 'LIBRARIAN'] }
            },
            {
              path: '/borrow/records',
              name: 'BorrowRecords',
              component: () => import('@/views/borrow/BorrowRecords.vue'),
              meta: { title: '借阅记录', requiresAuth: true }
            },
            {
              path: '/borrow/reservations',
              name: 'Reservations',
              component: () => import('@/views/borrow/Reservations.vue'),
              meta: { title: '预约管理', requiresAuth: true }
            },
            {
              path: '/borrow/overdue',
              name: 'OverdueBooks',
              component: () => import('@/views/borrow/OverdueBooks.vue'),
              meta: { title: '逾期管理', requiresAuth: true, roles: ['ADMIN', 'LIBRARIAN'] }
            },
            {
              path: '/borrow/rules',
              name: 'BorrowRules',
              component: () => import('@/views/borrow/BorrowRules.vue'),
              meta: { title: '借阅规则', requiresAuth: true, roles: ['ADMIN', 'LIBRARIAN'] }
            }
          ]
        },
        
        // 用户管理
        {
          path: 'users',
          name: 'Users',
          component: () => import('@/views/users/index.vue'),
          redirect: '/users/list',
          meta: { 
            title: '用户管理',
            icon: 'User',
            requiresAuth: true,
            roles: ['ADMIN', 'LIBRARIAN']
          },
          children: [
            {
              path: '/users/list',
              name: 'UserList',
              component: () => import('@/views/users/UserList.vue'),
              meta: { title: '用户列表', requiresAuth: true }
            }
          ]
        },
        
        // 统计分析
        {
          path: 'statistics',
          name: 'Statistics',
          component: () => import('@/views/statistics/index.vue'),
          redirect: '/statistics/overview',
          meta: { 
            title: '统计分析',
            icon: 'TrendCharts',
            requiresAuth: true,
            roles: ['ADMIN', 'LIBRARIAN']
          },
          children: [
            {
              path: '/statistics/overview',
              name: 'StatisticsOverview',
              component: () => import('@/views/statistics/Overview.vue'),
              meta: { title: '数据概览', requiresAuth: true }
            },
            {
              path: '/statistics/books',
              name: 'BookStatistics',
              component: () => import('@/views/statistics/BookStatistics.vue'),
              meta: { title: '图书统计', requiresAuth: true }
            }
          ]
        },
        
        // 个人中心
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/profile/index.vue'),
          meta: { 
            title: '个人中心',
            icon: 'Avatar',
            requiresAuth: true,
            roles: ['TEACHER', 'STUDENT', 'ADMIN', 'LIBRARIAN']
          }
        }
      ]
    },
    
    // 404页面
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/404.vue'),
      meta: { title: '页面不存在' }
    }
  ],
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  try {
    // 开始进度条
    NProgress.start()
    
    const userStore = useUserStore()
    
    // 设置页面标题
    document.title = to.meta.title ? `${to.meta.title} - 图书馆管理系统` : '图书馆管理系统'
    
    // 检查是否需要登录
    if (to.meta.requiresAuth) {
      if (!userStore.isLoggedIn) {
        next({
          path: '/login',
          query: { redirect: to.fullPath }
        })
        return
      }
      
      // 检查角色权限
      if (to.meta.roles && to.meta.roles.length > 0) {
        const userRole = userStore.userRole
        if (!userRole || !to.meta.roles.includes(userRole)) {
          const fallback = userRole === 'STUDENT' ? '/portal' : '/dashboard'
          if (to.path === fallback || to.path === '/') {
            next(false)
            NProgress.done()
          } else {
            next(fallback)
          }
          return
        }
      }
    }
    
    // 如果已登录，访问登录页面则跳转到首页
    if (to.path === '/login' && userStore.isLoggedIn) {
      const userRole = userStore.userRole
      const defaultPage = userRole === 'STUDENT' ? '/portal' : '/dashboard'
      const redirect = to.query.redirect
      
      if (redirect && typeof redirect === 'string' && redirect !== '/login') {
        const targetRoute = router.resolve(redirect)
        const targetRoles = targetRoute?.meta?.roles
        if (!targetRoles || targetRoles.length === 0 || targetRoles.includes(userRole)) {
          next(redirect)
        } else {
          next(defaultPage)
        }
      } else {
        next(defaultPage)
      }
      return
    }
    
    next()
  } catch (error) {
    console.error('路由守卫执行错误:', error)
    // 出错时清除可能有问题的数据并跳转到登录页
    localStorage.clear()
    next('/login')
  }
})

// 全局后置钩子
router.afterEach(() => {
  // 完成进度条
  NProgress.done()
})

export default router