import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('./views/HomeView.vue'), meta: { title: '抗战记忆与和平志愿者平台' } },
  { path: '/history', name: 'history', component: () => import('./views/HistoryView.vue'), meta: { title: '抗战历程｜抗战记忆' } },
  { path: '/nanjing', name: 'nanjing', component: () => import('./views/NanjingView.vue'), meta: { title: '南京大屠杀史料专题｜抗战记忆' } },
  { path: '/victory', name: 'victory', component: () => import('./views/VictoryView.vue'), meta: { title: '抗战胜利与日本投降｜抗战记忆' } },
  { path: '/activities', name: 'activities', component: () => import('./views/ActivitiesView.vue'), meta: { title: '志愿者活动与和平行动' } },
  { path: '/activities/:id', name: 'activity-detail', component: () => import('./views/ActivityDetailView.vue'), meta: { title: '志愿活动详情' } },
  { path: '/login', name: 'login', component: () => import('./views/LoginView.vue'), meta: { title: '登录｜抗战记忆' } },
  { path: '/register', name: 'register', component: () => import('./views/RegisterView.vue'), meta: { title: '注册志愿者｜抗战记忆' } },
  { path: '/dashboard', name: 'dashboard', component: () => import('./views/DashboardView.vue'), meta: { title: '协作中心｜抗战记忆' } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) {
      return { el: to.hash, top: 92, behavior: 'smooth' }
    }
    return { top: 0, behavior: 'smooth' }
  }
})

router.afterEach((to) => {
  document.title = to.meta.title || '抗战记忆与和平志愿者平台'
})

export default router
