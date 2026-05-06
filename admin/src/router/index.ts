import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/LoginView.vue')
  },
  {
    path: '/',
    component: () => import('../components/layout/AppLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/dashboard/DashboardView.vue'), meta: { title: '仪表盘' } },
      { path: 'users', name: 'UserList', component: () => import('../views/user/UserListView.vue'), meta: { title: '用户管理' } },
      { path: 'users/:id/detail', name: 'UserDetail', component: () => import('../views/user/UserDetailView.vue'), meta: { title: '用户详情' } },
      { path: 'words', name: 'WordList', component: () => import('../views/word/WordListView.vue'), meta: { title: '单词管理' } },
      { path: 'words/create', name: 'WordCreate', component: () => import('../views/word/WordFormView.vue'), meta: { title: '创建单词' } },
      { path: 'words/:id/edit', name: 'WordEdit', component: () => import('../views/word/WordFormView.vue'), meta: { title: '编辑单词' } },
      { path: 'wordbooks', name: 'BookList', component: () => import('../views/wordbook/BookListView.vue'), meta: { title: '词书管理' } },
      { path: 'wordbooks/create', name: 'BookCreate', component: () => import('../views/wordbook/BookFormView.vue'), meta: { title: '创建词书' } },
      { path: 'wordbooks/:id/edit', name: 'BookEdit', component: () => import('../views/wordbook/BookFormView.vue'), meta: { title: '编辑词书' } },
      { path: 'wordbooks/:id/words', name: 'BookWords', component: () => import('../views/wordbook/BookWordsView.vue'), meta: { title: '管理词书内容' } },
      { path: 'feedback', name: 'Feedback', component: () => import('../views/feedback/FeedbackListView.vue'), meta: { title: '反馈管理' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/profile/ProfileView.vue'), meta: { title: '个人中心' } },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  if (to.path === '/login') {
    next()
    return
  }
  const authStore = useAuthStore()
  if (!authStore.token) {
    next('/login')
    return
  }
  next()
})

export default router
