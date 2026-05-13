import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册', noAuth: true }
  },
  {
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    meta: { roles: ['admin'] },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: () => import('@/views/admin/role/index.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'category',
        name: 'CategoryManage',
        component: () => import('@/views/admin/category/index.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'question',
        name: 'QuestionManage',
        component: () => import('@/views/admin/question/index.vue'),
        meta: { title: '题库管理' }
      },
      {
        path: 'paper',
        name: 'PaperManage',
        component: () => import('@/views/admin/paper/index.vue'),
        meta: { title: '试卷管理' }
      },
      {
        path: 'paper/edit/:id?',
        name: 'PaperEdit',
        component: () => import('@/views/admin/paper/edit.vue'),
        meta: { title: '试卷编辑' }
      },
      {
        path: 'exam',
        name: 'ExamManage',
        component: () => import('@/views/admin/exam/index.vue'),
        meta: { title: '考试管理' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/admin/statistics/index.vue'),
        meta: { title: '统计分析' }
      }
    ]
  },
  {
    path: '/student',
    component: () => import('@/layout/StudentLayout.vue'),
    meta: { roles: ['student'] },
    redirect: '/student/home',
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('@/views/student/exam/list.vue'),
        meta: { title: '我的考试' }
      },
      {
        path: 'exam/:id',
        name: 'ExamDetail',
        component: () => import('@/views/student/exam/detail.vue'),
        meta: { title: '考试详情' }
      },
      {
        path: 'answer/:id',
        name: 'ExamAnswer',
        component: () => import('@/views/student/answer/index.vue'),
        meta: { title: '在线答题' }
      },
      {
        path: 'score',
        name: 'MyScore',
        component: () => import('@/views/student/score/index.vue'),
        meta: { title: '我的成绩' }
      },
      {
        path: 'score/:recordId',
        name: 'ScoreDetail',
        component: () => import('@/views/student/score/detail.vue'),
        meta: { title: '成绩详情' }
      }
    ]
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/404/index.vue'),
    meta: { title: '404', noAuth: true }
  },
  { path: '/:pathMatch(.*)*', redirect: '/404' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const whiteList = ['/login', '/register', '/404']

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '在线考试系统'
  const token = getToken()
  if (whiteList.includes(to.path)) {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router