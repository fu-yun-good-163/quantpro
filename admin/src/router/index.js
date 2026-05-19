import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    meta: { title: '概览', icon: 'HomeFilled' },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '主控台', icon: 'HomeFilled' }
      }
    ]
  },
  {
    path: '/user',
    component: Layout,
    meta: { title: '用户运营', icon: 'User' },
    children: [
      {
        path: 'list',
        name: 'UserList',
        component: () => import('@/views/user/list.vue'),
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'kyc',
        name: 'KycList',
        component: () => import('@/views/user/kyc.vue'),
        meta: { title: '实名审核', icon: 'Postcard' }
      },
      {
        path: 'vip',
        name: 'VipList',
        component: () => import('@/views/user/vip.vue'),
        meta: { title: 'VIP管理', icon: 'Medal' }
      }
    ]
  },
  {
    path: '/trade',
    component: Layout,
    meta: { title: '交易管理', icon: 'Money' },
    children: [
      {
        path: 'apikey',
        name: 'ApiKeyList',
        component: () => import('@/views/trade/apikey.vue'),
        meta: { title: 'API Key 管理', icon: 'Key' }
      },
      {
        path: 'strategy',
        name: 'StrategyList',
        component: () => import('@/views/trade/strategy.vue'),
        meta: { title: '策略管理', icon: 'TrendCharts' }
      },
      {
        path: 'orders',
        name: 'OrderList',
        component: () => import('@/views/trade/orders.vue'),
        meta: { title: '交易记录', icon: 'Document' }
      }
    ]
  },
  {
    path: '/finance',
    component: Layout,
    meta: { title: '财务', icon: 'Wallet' },
    children: [
      {
        path: 'recharge',
        name: 'RechargeList',
        component: () => import('@/views/finance/recharge.vue'),
        meta: { title: '充值记录', icon: 'CreditCard' }
      },
      {
        path: 'withdraw',
        name: 'WithdrawList',
        component: () => import('@/views/finance/withdraw.vue'),
        meta: { title: '提现管理', icon: 'CreditCard' }
      }
    ]
  },
  {
    path: '/content',
    component: Layout,
    meta: { title: '内容运营', icon: 'Management' },
    children: [
      {
        path: 'notice',
        name: 'NoticeList',
        component: () => import('@/views/content/notice.vue'),
        meta: { title: '公告管理', icon: 'Bell' }
      },
      {
        path: 'faq',
        name: 'FaqList',
        component: () => import('@/views/content/faq.vue'),
        meta: { title: 'FAQ 管理', icon: 'QuestionFilled' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    meta: { title: '系统', icon: 'Setting' },
    children: [
      {
        path: 'config',
        name: 'SysConfig',
        component: () => import('@/views/system/config.vue'),
        meta: { title: '系统配置', icon: 'Tools' }
      },
      {
        path: 'admin',
        name: 'AdminList',
        component: () => import('@/views/system/admin.vue'),
        meta: { title: '管理员账号', icon: 'Avatar' }
      },
      {
        path: 'logs',
        name: 'LogList',
        component: () => import('@/views/system/logs.vue'),
        meta: { title: '操作日志', icon: 'Notebook' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
    hidden: true
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

function getValidToken() {
  const token = localStorage.getItem('admin_token')
  if (!token || token === 'undefined' || token === 'null') {
    return ''
  }
  return token
}

router.beforeEach((to, from, next) => {
  const token = getValidToken()
  if (to.path === '/login') {
    if (token) {
      next({ path: '/dashboard', replace: true })
    } else {
      next()
    }
  } else if (token) {
    next()
  } else {
    next({ path: '/login', replace: true })
  }
})

export default router
