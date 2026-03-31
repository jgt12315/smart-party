<template>
  <div style="padding:24px">
    <el-card>
      <template #header>
        <div>欢迎</div>
      </template>
      <div>欢迎：{{ username }}（{{ role }}）</div>
      <el-divider />
      <el-button type="primary" @click="go">进入系统</el-button>
    </el-card>
  </div>
  </template>

<script lang="ts" setup>
import { useRouter } from 'vue-router'
const username = localStorage.getItem('username') || ''
const role = localStorage.getItem('role') || ''
const router = useRouter()
const go = () => router.push('/')
</script>
