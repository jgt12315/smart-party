<template>
  <div style="display:flex;height:100vh">
    <el-menu :default-active="active" router style="width:220px">
      <el-menu-item index="/">概览</el-menu-item>
      <el-sub-menu index="materials">
        <template #title>党建材料</template>
        <el-menu-item index="/materials/upload">用户上传</el-menu-item>
        <el-menu-item index="/materials/history">历史上传记录</el-menu-item>
        <el-menu-item v-if="role==='ADMIN'" index="/materials/audit">管理员审核</el-menu-item>
        <el-menu-item v-if="role==='ADMIN'" index="/records/admin">上传记录管理</el-menu-item>
      </el-sub-menu>
      <el-menu-item index="/account/settings">账号设置</el-menu-item>
      <el-menu-item index="/profile/edit">信息修改</el-menu-item>
      <el-menu-item v-if="role==='ADMIN'" index="/party/branch">党支部管理</el-menu-item>
      <el-menu-item v-if="role==='ADMIN'" index="/personnel">人员管理</el-menu-item>
      <el-sub-menu index="notices">
        <template #title>信息发布</template>
        <el-menu-item v-if="role==='ADMIN'" index="/notices/publish">发布通知</el-menu-item>
        <el-menu-item index="/notices/list">通知列表</el-menu-item>
      </el-sub-menu>
      <el-menu-item index="/analytics">学生画像</el-menu-item>
    </el-menu>
    <div style="flex:1;display:flex;flex-direction:column">
      <div style="height:56px;display:flex;align-items:center;justify-content:space-between;padding:0 16px;border-bottom:1px solid #ebeef5">
        <div>智慧党建系统</div>
        <div>
          <el-tag type="success" style="margin-right:8px">{{ role }}</el-tag>
          <el-tag>{{ username }}</el-tag>
          <el-button type="text" @click="logout">退出</el-button>
        </div>
      </div>
      <div style="flex:1;overflow:auto;padding:16px">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const active = computed(() => route.path)
const role = sessionStorage.getItem('role') || ''
const username = sessionStorage.getItem('username') || ''
const logout = () => {
  sessionStorage.removeItem('token')
  sessionStorage.removeItem('username')
  sessionStorage.removeItem('role')
  sessionStorage.removeItem('userId')
  router.push('/login')
}
</script>
