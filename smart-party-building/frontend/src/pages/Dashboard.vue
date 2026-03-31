<template>
  <div>
    <el-card style="margin-bottom:16px">
      <div style="display:flex;flex-wrap:wrap;gap:8px;align-items:center">
        <el-tag type="success">学号：{{ profile.username }}</el-tag>
        <el-tag>姓名：{{ profile.name || '-' }}</el-tag>
        <el-tag>专业：{{ profile.major || '-' }}</el-tag>
        <el-tag>班级：{{ profile.className || '-' }}</el-tag>
        <el-tag type="info">党支部：{{ profile.branch || '-' }}</el-tag>
        <el-tag type="warning">政治面貌：{{ profile.politic || '-' }}</el-tag>
      </div>
    </el-card>
    <el-row :gutter="16">
      <el-col :span="6">
        <el-card @click="go('/materials/upload')" style="cursor:pointer">
          <div>党建材料上传</div>
          <div style="color:#909399">用户提交申请书/思想汇报/自传</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card @click="go('/materials/audit')" style="cursor:pointer">
          <div>管理员审核材料</div>
          <div style="color:#909399">状态与打分</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card @click="go('/personnel')" style="cursor:pointer">
          <div>入党人员信息管理</div>
          <div style="color:#909399">申请审核与库管理</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card @click="go('/notices/list')" style="cursor:pointer">
          <div>党建信息发布</div>
          <div style="color:#909399">通知列表与发布</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:16px">
      <div>快速入口</div>
      <el-button type="primary" style="margin-right:8px" @click="go('/analytics')">学生画像</el-button>
      <el-button @click="go('/notices/publish')">发布通知</el-button>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router'
import http from '../api/http'
import { onMounted, reactive } from 'vue'
const router = useRouter()
const go = (path: string) => router.push(path)
const profile = reactive<any>({})
onMounted(async () => { try { const { data } = await http.get('/profile/me'); Object.assign(profile, data) } catch {} })
</script>
