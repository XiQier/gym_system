import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

import AuthLayout from '../layouts/AuthLayout.vue'
import AppLayout from '../layouts/AppLayout.vue'
import { getStoredToken } from '../lib/authStorage'

const routes: RouteRecordRaw[] = [
  {
    path: '/auth',
    component: AuthLayout,
    children: [
      { path: 'login', name: 'login', component: () => import('../views/auth/LoginView.vue') },
      { path: 'register', name: 'register', component: () => import('../views/auth/RegisterView.vue') },
      { path: 'forgot', name: 'forgot', component: () => import('../views/auth/ForgotPasswordView.vue') },
      { path: '', redirect: { name: 'login' } }
    ]
  },
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '', name: 'dashboard', component: () => import('../views/DashboardView.vue') },
      { path: 'members', name: 'members', component: () => import('../views/members/MemberListView.vue') },
      { path: 'members/:id', name: 'member-detail', component: () => import('../views/members/MemberDetailView.vue') },
      { path: 'measurements', name: 'measurements', component: () => import('../views/measurements/MeasurementListView.vue') },
      { path: 'plans', name: 'plans', component: () => import('../views/plans/PlanListView.vue') },
      { path: 'reports', name: 'reports', component: () => import('../views/reports/ReportView.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: { name: 'dashboard' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const token = getStoredToken()
  const isAuthRoute = to.path.startsWith('/auth')

  if (!token && !isAuthRoute) {
    return { name: 'login' }
  }

  if (token && isAuthRoute) {
    return { name: 'dashboard' }
  }
})

export default router
