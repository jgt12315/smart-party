// index.js
import { createRouter, createWebHistory } from 'vue-router'
import LoginRegister from '@/views/LoginRegister.vue'
import IndexAdministrer from '@/views/IndexAdministrer.vue'
import IndexUser from '@/views/IndexUser.vue'
import MaterialAudit from '@/views/administer/MaterialAudit.vue'
import MemberManagement from '@/views/administer/MemberManagement.vue'
import InfoPublish from '@/views/administer/InfoPublish.vue'
import StudentProfile from '@/views/administer/StudentProfile.vue'
import MaterialSubmit from '@/views/user/MaterialSubmit.vue'
import UserMemberInfo from '@/views/user/UserMemberInfo.vue'
import UserModifyApplications from '@/views/user/UserModifyApplications.vue'
import InfoView from '@/views/user/InfoView.vue'
import UserProfile from '@/views/user/UserProfile.vue'  
import History from '@/views/user/History.vue'
import AdminRecords from '@/views/administer/AdminRecords.vue'
import AdminUsers from '@/views/administer/AdminUsers.vue'
import AiManagement from '@/views/administer/AiManagement.vue'
import MemberApplicationAudit from '@/views/administer/MemberApplicationAudit.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'LoginRegister',
    component: LoginRegister
  },
  {
    path: '/indexAdministrer',
    name: 'IndexAdministrer',
    component: IndexAdministrer
  },
  {
    path: '/indexUser',
    name: 'IndexUser',  
    component: IndexUser
  },
  {
    path: '/material-audit',
    name: 'MaterialAudit',
    component: MaterialAudit
  },
  {
    path: '/member-management',
    name: 'MemberManagement',
    component: MemberManagement
  },
  {
    path: '/info-publish',
    name: 'InfoPublish',
    component: InfoPublish
  },
  {
    path: '/student-profile',
    name: 'StudentProfile',
    component: StudentProfile
  },
  {
    path: '/material-submit',
    name: 'MaterialSubmit',
    component: MaterialSubmit
  },
  {
    path: '/user-member-info',
    name: 'UserMemberInfo',
    component: UserMemberInfo
  },
  {
    path: '/user-modify-applications',
    name: 'UserModifyApplications',
    component: UserModifyApplications
  },
  {
    path: '/info-view',
    name: 'InfoView',
    component: InfoView
  },
  {
    path: '/user-profile',
    name: 'UserProfile',
    component: UserProfile
  },
  {
    path: '/history',
    name: 'History',
    component: History
  },
  {
    path: '/admin-records',
    name: 'AdminRecords',
    component: AdminRecords
  },
  {
    path: '/admin-users',
    name: 'AdminUsers',
    component: AdminUsers
  },
  {
    path: '/ai-management',
    name: 'AiManagement',
    component: AiManagement
  },
  {
    path: '/member-application-audit',
    name: 'MemberApplicationAudit',
    component: MemberApplicationAudit
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = '智慧党建系统'
  next()
})

export default router
