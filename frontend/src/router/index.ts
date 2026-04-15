import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHashHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/catalog' },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/LoginView.vue'),
    },
    {
      path: '/catalog',
      component: () => import('@/layouts/CatalogLayout.vue'),
      children: [
        {
          path: '',
          name: 'catalog',
          component: () => import('@/views/catalog/CatalogView.vue'),
        },
      ],
    },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: { name: 'admin-categories' } },
        {
          path: 'categories',
          name: 'admin-categories',
          component: () => import('@/views/admin/CategoryManage.vue'),
        },
        {
          path: 'products',
          name: 'admin-products',
          component: () => import('@/views/admin/ProductManage.vue'),
        },
        {
          path: 'users',
          name: 'admin-users',
          component: () => import('@/views/admin/UserManage.vue'),
        },
        {
          path: 'site-config',
          name: 'admin-site-config',
          component: () => import('@/views/admin/SiteConfigManage.vue'),
        },
      ],
    },
  ],
})

router.beforeEach((to, _from, next) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.token) {
    next({ name: 'login', query: { redirect: to.fullPath } })
    return
  }
  if (to.meta.requiresAuth && !auth.admin) {
    next({ name: 'catalog' })
    return
  }
  if (to.name === 'login' && auth.token) {
    next(auth.admin ? { name: 'admin-categories' } : { name: 'catalog' })
    return
  }
  next()
})

export default router
