import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

import Login from '../pages/Login.vue'
import Register from '../pages/Register.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import StudentLayout from '../layouts/StudentLayout.vue'

import AdminBanks from '../pages/admin/BankManage.vue'
import AdminAudio from '../pages/admin/AudioManage.vue'
import AdminPapers from '../pages/admin/PaperBind.vue'
import AdminAnnouncements from '../pages/admin/AnnouncementManage.vue'
import AdminUsers from '../pages/admin/UserManage.vue'

import StudentPractice from '../pages/student/Practice.vue'
import StudentMock from '../pages/student/Mock.vue'
import StudentAttempt from '../pages/student/Attempt.vue'
import StudentWrong from '../pages/student/WrongPractice.vue'
import StudentStats from '../pages/student/Stats.vue'
import StudentProfile from '../pages/student/Profile.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/register', component: Register },

  {
    path: '/admin',
    component: AdminLayout,
    children: [
      { path: '', redirect: '/admin/banks' },
      { path: 'banks', component: AdminBanks },
      { path: 'audio', component: AdminAudio },
      { path: 'papers', component: AdminPapers },
      { path: 'announcements', component: AdminAnnouncements },
      { path: 'users', component: AdminUsers }
    ]
  },

  {
    path: '/student',
    component: StudentLayout,
    children: [
      { path: '', redirect: '/student/practice' },
      { path: 'home', redirect: '/student/practice' },
      { path: 'practice', component: StudentPractice },
      { path: 'mock', component: StudentMock },
      { path: 'attempt/:attemptId', component: StudentAttempt, props: true },
      { path: 'wrong', component: StudentWrong },
      { path: 'stats', component: StudentStats },
      { path: 'profile', component: StudentProfile }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.path === '/login' || to.path === '/register') return true
  if (!auth.token) return '/login'

  if (to.path.startsWith('/admin') && auth.role !== 'ADMIN') return '/student/practice'
  if (to.path.startsWith('/student') && auth.role !== 'STUDENT' && auth.role !== 'ADMIN') return '/login'

  return true
})

export default router
