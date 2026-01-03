import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@views/HomeView.vue'),
    meta: {
      title: '首页',
      requiresAuth: false
    }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@views/AboutView.vue'),
    meta: {
      title: '关于',
      requiresAuth: false
    }
  },
  {
    path: '/webhook-clients',
    name: 'WebhookClients',
    component: () => import('@views/webhook/WebhookClientListView.vue'),
    meta: {
      title: 'Webhook 客户端',
      requiresAuth: true
    }
  },
  {
    path: '/webhook-clients/:id',
    name: 'WebhookClientDetail',
    component: () => import('@views/webhook/WebhookClientDetailView.vue'),
    meta: {
      title: 'Webhook 客户端详情',
      requiresAuth: true
    }
  },
  {
    path: '/webhook-clients/:id/edit',
    name: 'WebhookClientEdit',
    component: () => import('@views/webhook/WebhookClientEditView.vue'),
    meta: {
      title: '编辑 Webhook 客户端',
      requiresAuth: true
    }
  },
  {
    path: '/webhook-clients/new',
    name: 'WebhookClientNew',
    component: () => import('@views/webhook/WebhookClientEditView.vue'),
    meta: {
      title: '新建 Webhook 客户端',
      requiresAuth: true
    }
  },
  {
      path: '/webhook-simulations',
      name: 'WebhookSimulations',
      component: () => import('@views/WebhookSimulationView.vue'),
      meta: {
        title: 'Webhook 模拟',
        requiresAuth: true
      }
    },
    {
      path: '/webhook-simulations/:id',
      name: 'WebhookSimulationDetail',
      component: () => import('@views/WebhookSimulationDetailView.vue'),
      meta: {
        title: 'Webhook 模拟详情',
        requiresAuth: true
      }
    },
  {
    path: '/call-records',
    name: 'CallRecords',
    component: () => import('@views/call/CallRecordListView.vue'),
    meta: {
      title: '调用记录',
      requiresAuth: true
    }
  },
  {
    path: '/call-records/:id',
    name: 'CallRecordDetail',
    component: () => import('@views/call/CallRecordDetailView.vue'),
    meta: {
      title: '调用记录详情',
      requiresAuth: true
    }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@views/SettingsView.vue'),
    meta: {
      title: '设置',
      requiresAuth: true
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@views/auth/LoginView.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@views/NotFoundView.vue'),
    meta: {
      title: '页面不存在',
      requiresAuth: false
    }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  }
})

// 路由守卫：设置页面标题
router.beforeEach((to, from, next) => {
  const appTitle = import.meta.env.VITE_APP_TITLE || 'Webhook Service'
  if (to.meta.title) {
    document.title = `${to.meta.title} | ${appTitle}`
  } else {
    document.title = appTitle
  }
  next()
})

// 路由守卫：身份验证检查
router.beforeEach((to, from, next) => {
  // TODO: 实现身份验证逻辑
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const isAuthenticated = true // TODO: 从 store 获取认证状态

  if (requiresAuth && !isAuthenticated) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
