import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/login',
            name: 'Login',
            component: () => import('@/views/Login.vue')
        },
        {
            path: '/register',
            name: 'Register',
            component: () => import('@/views/Register.vue')
        },
        {
            path: '/',
            name: 'Home',
            component: () => import('@/views/Home.vue')
        },
        {
            path: '/forum',
            name: 'Forum',
            component: () => import('@/views/Forum.vue')
        },
        {
            path: '/forum/post/:id',
            name: 'ForumPost',
            component: () => import('@/views/ForumPost.vue')  // 或 PostDetail.vue
        },
        {
            path: '/matches',
            name: 'Matches',
            component: () => import('@/views/Matches.vue')
        },
        {
            path: '/matches/:id',
            name: 'MatchDetail',
            component: () => import('@/views/Matches.vue')
        },
        {
            path: '/cards',
            name: 'Cards',
            component: () => import('@/views/Cards.vue'),
            meta: { requiresAuth: true }  // 需要登录
        },
        {
            path: '/ai',
            name: 'AI',
            component: () => import('@/views/AI.vue')
        },
        {
            path: '/profile',
            name: 'Profile',
            component: () => import('@/views/Profile.vue'),
            meta: { requiresAuth: true }  // 需要登录
        },
        {
            path: '/points',
            name: 'Points',
            component: () => import('@/views/Points.vue'),
            meta: { requiresAuth: true }  // 需要登录
        },
        {
            path: '/admin',
            name: 'Admin',
            component: () => import('@/views/Admin.vue'),
            meta: { requiresAuth: true, requiresAdmin: true }  // 需要登录+管理员
        },
        {
            path: '/predict',
            name: 'Predict',
            component: () => import('@/views/Predict.vue'),
            meta: { requiresAuth: true }
        }
    ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    const whiteList = ['/login', '/register']

    // 白名单直接放行
    if (whiteList.includes(to.path)) {
        next()
        return
    }

    // 检查是否需要登录

    if (to.meta.requiresAuth && !userStore.isLoggedIn()) {
        next('/login')
        return
    }

    // 检查管理员权限
    if (to.meta.requiresAdmin && userStore.role !== 'admin') {
        next('/')
        return
    }

    next()
})

export default router
