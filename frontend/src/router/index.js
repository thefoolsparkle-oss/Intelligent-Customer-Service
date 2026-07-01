import { createRouter, createWebHashHistory } from 'vue-router'
import { useAdminStore } from '../stores/admin'
import { useTracking } from '@/composables/useTracking'
import { useTokenStore } from '@/stores/token'
import { useUserStore } from '@/stores/user'

const routes = [
  // ---- Admin routes ----
  {
    path: '/admin/login',
    name: 'adminLogin',
    component: () => import('../pages/admin/Login.vue')
  },
  {
    path: '/admin',
    component: () => import('../pages/admin/Layout.vue'),
    redirect: '/admin/index',
    children: [
      {
        path: 'index',
        name: 'adminIndex',
        component: () => import('../pages/admin/subpages/Index.vue')
      },
      {
        path: 'category',
        name: 'adminCategory',
        component: () => import('../pages/admin/subpages/Category.vue')
      },
      {
        path: 'goods',
        name: 'adminGoods',
        component: () => import('../pages/admin/subpages/Goods.vue')
      },
      {
        path: 'event-track',
        name: 'adminEventTrack',
        component: () => import('../pages/admin/subpages/EventTrack.vue')
      },
      {
        path: 'user-profile',
        name: 'adminUserProfile',
        component: () => import('../pages/admin/subpages/UserProfile.vue')
      },
      {
        path: 'dashboard',
        name: 'adminDashboard',
        component: () => import('../pages/admin/subpages/Dashboard.vue')
      },
      {
        path: 'recommend',
        name: 'adminRecommend',
        component: () => import('../pages/admin/subpages/Recommend.vue')
      },
      {
        path: 'setting',
        name: 'adminSetting',
        component: () => import('../pages/admin/subpages/Setting.vue')
      },
      {
        path: 'chat-log',
        name: 'adminChatLog',
        component: () => import('../pages/admin/subpages/ChatLog.vue')
      },
      {
        path: 'knowledge',
        name: 'adminKnowledge',
        component: () => import('../pages/admin/subpages/KnowledgeBase.vue')
      }
    ]
  },

  // ---- Home (storefront) routes ----
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'home',
    component: () => import('../pages/home/Home.vue')
  },
  {
    path: '/category',
    name: 'homeCategory',
    component: () => import('../pages/home/Category.vue')
  },
  {
    path: '/message',
    name: 'message',
    component: () => import('../pages/home/Message.vue')
  },
  {
    path: '/cart',
    name: 'cart',
    component: () => import('../pages/home/Cart.vue')
  },
  {
    path: '/orders',
    name: 'orders',
    component: () => import('../pages/home/Orders.vue')
  },
  {
    path: '/user',
    name: 'user',
    component: () => import('../pages/home/User.vue')
  },
  {
    path: '/login',
    name: 'userLogin',
    component: () => import('../pages/home/Login.vue')
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../pages/home/Register.vue')
  },
  {
    path: '/goodslist',
    name: 'goodslist',
    component: () => import('../pages/home/GoodsList.vue')
  },
  {
    path: '/goodsDetail',
    name: 'goodsDetail',
    component: () => import('../pages/home/GoodsDetail.vue')
  },
  {
    path: '/chat',
    name: 'chat',
    component: () => import('../pages/home/Chat.vue')
  },
  {
    path: '/coldstart/category',
    name: 'coldstartCategory',
    component: () => import('../pages/home/ColdstartCategory.vue')
  },
  {
    path: '/coldstart/recommend',
    name: 'coldstartRecommend',
    component: () => import('../pages/home/ColdstartRecommend.vue')
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// ---- Auth guard: only admin routes require login ----
const adminRouteNames = ['adminLogin', 'adminIndex', 'adminCategory', 'adminGoods', 'adminSetting', 'adminEventTrack', 'adminUserProfile', 'adminDashboard', 'adminRecommend', 'adminChatLog', 'adminKnowledge']

router.beforeEach((to, from, next) => {
  document.title = (to.meta?.title || '微商城') + ' - 微商城'

  if (adminRouteNames.includes(to.name)) {
    const store = useAdminStore()
    if (to.name !== 'adminLogin' && !store.isLoggedIn) {
      next({ name: 'adminLogin' })
    } else {
      next()
    }
  } else {
    // Coldstart guard: redirect new users to onboarding
    const tokenStore = useTokenStore()
    const userStore = useUserStore()
    if (tokenStore.token && !userStore.coldstartDone &&
        !to.path.startsWith('/coldstart') &&
        to.name !== 'userLogin' && to.name !== 'register') {
      next({ name: 'coldstartCategory' })
      return
    }
    next()
  }
})

router.afterEach((to) => {
  if (to.path.startsWith('/home')) {
    const { trackEvent } = useTracking()
    trackEvent('page_view', { page: to.path, title: to.meta?.title })
  }
})

export default router
