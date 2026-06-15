import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/components/Layout.vue'),
      children: [
        { path: '', redirect: '/home' },
        { path: 'home', name: 'Home', component: () => import('@/views/goods/GoodsList.vue') },
        { path: 'goods/:id', name: 'GoodsDetail', component: () => import('@/views/goods/GoodsDetail.vue') },
        {
          path: 'publish',
          name: 'Publish',
          component: () => import('@/views/goods/GoodsPublish.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'order',
          name: 'Order',
          component: () => import('@/views/order/OrderList.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'order/:id',
          name: 'OrderDetail',
          component: () => import('@/views/order/OrderDetail.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'message',
          name: 'Message',
          component: () => import('@/views/message/MessageList.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'message/:sessionId',
          name: 'MessageChat',
          component: () => import('@/views/message/ChatWindow.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'notifications',
          name: 'Notifications',
          component: () => import('@/views/message/NotificationList.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'following',
          name: 'Following',
          component: () => import('@/views/user/FollowList.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'followers',
          name: 'Followers',
          component: () => import('@/views/user/FollowList.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'notify-settings',
          name: 'NotifySettings',
          component: () => import('@/views/user/NotifySettings.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/user/Profile.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'user/profile/:id',
          name: 'SellerProfile',
          component: () => import('@/views/user/SellerProfile.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'my-goods',
          name: 'MyGoods',
          component: () => import('@/views/goods/MyGoods.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'my-reports',
          name: 'MyReports',
          component: () => import('@/views/user/MyReports.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'announcements',
          name: 'Announcements',
          component: () => import('@/views/Announcements.vue'),
        },
        {
          path: 'report/:id',
          name: 'ReportDetail',
          component: () => import('@/views/user/ReportDetail.vue'),
          meta: { requiresAuth: true },
        },
      ],
    },
    {
      path: '/admin',
      component: () => import('@/components/AdminSidebar.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        { path: '', name: 'AdminDashboard', component: () => import('@/views/admin/AdminDashboard.vue') },
        { path: 'reports', name: 'AdminReports', component: () => import('@/views/admin/AdminReports.vue') },
        { path: 'announcements', name: 'AdminAnnouncements', component: () => import('@/views/admin/AdminAnnouncements.vue') },
        { path: 'featured', name: 'AdminFeatured', component: () => import('@/views/admin/AdminFeatured.vue') },
        { path: 'users', name: 'AdminUsers', component: () => import('@/views/admin/AdminUsers.vue') },
        { path: 'goods', name: 'AdminGoods', component: () => import('@/views/admin/AdminGoods.vue') },
      ],
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/user/Login.vue'),
      beforeEnter: () => {
        const userStore = useUserStore()
        if (userStore.isLogin) return { path: '/home' }
      },
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/user/Register.vue'),
      beforeEnter: () => {
        const userStore = useUserStore()
        if (userStore.isLogin) return { path: '/home' }
      },
    },
    { path: '/:pathMatch(.*)*', redirect: '/home' },
  ],
})

// 全局路由守卫
router.beforeEach((to) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    return { path: '/home' }
  }
})

export default router
