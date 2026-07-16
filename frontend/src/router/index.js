import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'chat',
        name: 'Chat',
        component: () => import('@/views/chat/ChatRoom.vue'),
        meta: { title: 'AI咨询' }
      },
      {
        path: 'diary',
        name: 'Diary',
        component: () => import('@/views/diary/Index.vue'),
        meta: { title: '心情日记' }
      },
      {
        path: 'assessment',
        name: 'Assessment',
        component: () => import('@/views/assessment/Index.vue'),
        meta: { title: '心理测评' }
      },
      {
        path: 'assessment/detail/:id',
        name: 'AssessmentDetail',
        component: () => import('@/views/assessment/Detail.vue'),
        meta: { title: '测评详情' }
      },
      {
        path: 'article',
        name: 'Article',
        component: () => import('@/views/assessment/Articles.vue'),
        meta: { title: '心理知识' }
      },
      {
        path: 'relaxation',
        name: 'Relaxation',
        component: () => import('@/views/relaxation/Index.vue'),
        meta: { title: '放松训练' }
      },
      {
        path: 'notification',
        name: 'Notification',
        component: () => import('@/views/notification/Index.vue'),
        meta: { title: '消息通知' }
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/admin/Index.vue'),
        meta: { title: '管理中心', admin: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/auth/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (!to.meta.noAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.meta.admin && !userStore.isAdmin) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
