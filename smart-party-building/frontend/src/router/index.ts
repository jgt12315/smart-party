import { createRouter, createWebHistory } from 'vue-router'
import Login from '../pages/Login.vue'
import MainLayout from '../layouts/MainLayout.vue'
import Dashboard from '../pages/Dashboard.vue'
import UserUpload from '../pages/materials/UserUpload.vue'
import AdminAudit from '../pages/materials/AdminAudit.vue'
import History from '../pages/materials/History.vue'
import AdminRecords from '../pages/materials/AdminRecords.vue'
import PartyBranch from '../pages/admin/PartyBranch.vue'
import Profile from '../pages/Profile.vue'
import ProfileEdit from '../pages/ProfileEdit.vue'
import AccountSettings from '../pages/AccountSettings.vue'
import Personnel from '../pages/personnel/Personnel.vue'
import NoticePublish from '../pages/notices/NoticePublish.vue'
import NoticeList from '../pages/notices/NoticeList.vue'
import Analytics from '../pages/analytics/Analytics.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login },
    { path: '/register', component: () => import('../pages/Register.vue') },
    {
      path: '/',
      component: MainLayout,
      children: [
        { path: '', component: Dashboard },
        { path: 'materials/upload', component: UserUpload },
        { path: 'materials/history', component: History },
        { path: 'materials/audit', component: AdminAudit, meta: { role: 'ADMIN' } },
        { path: 'records/admin', component: AdminRecords, meta: { role: 'ADMIN' } },
        { path: 'party/branch', component: PartyBranch, meta: { role: 'ADMIN' } },
        { path: 'profile', component: Profile },
        { path: 'profile/edit', component: ProfileEdit },
        { path: 'account/settings', component: AccountSettings },
        { path: 'personnel', component: Personnel, meta: { role: 'ADMIN' } },
        { path: 'notices/publish', component: NoticePublish, meta: { role: 'ADMIN' } },
        { path: 'notices/list', component: NoticeList },
        { path: 'analytics', component: Analytics }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const token = sessionStorage.getItem('token')
  if (to.path !== '/login' && to.path !== '/register' && !token) {
    next('/login')
  } else {
    const role = sessionStorage.getItem('role')
    if (to.meta && to.meta.role && to.meta.role !== role) {
      next('/')
    } else {
      const completed = sessionStorage.getItem('profileCompleted')
      if (completed === 'false' && to.path !== '/profile') next('/profile')
      else next()
    }
  }
})

export default router
