<template>
  <div style="display:flex;align-items:center;justify-content:center;height:100vh;background:#f5f7fa">
    <el-card style="width:360px">
      <h2 style="text-align:center;margin-bottom:20px">智慧党建登录</h2>
      <el-form :model="form" @submit.prevent="onSubmit">
        <el-form-item label="学号">
          <el-input v-model="form.username" placeholder="请输入学号或输入 admin" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="管理员请输入 admin123，普通用户可留空" size="large" />
        </el-form-item>
        <el-form-item>
          <el-popover v-model:visible="showPop" placement="top" :width="240">
            <template #default>{{ popMsg }}</template>
            <template #reference>
              <el-button type="primary" :loading="loading" :disabled="loading" style="width:100%" size="large" @click="onSubmit">登录</el-button>
            </template>
          </el-popover>
        </el-form-item>
        <div style="display:flex;justify-content:space-between;gap:8px;flex-wrap:wrap">
          <el-button type="success" plain :disabled="loading" style="flex:1;min-width:140px" @click="goRegister">立即注册</el-button>
          <el-link :underline="false" type="primary" style="align-self:center" @click="showForget=true">忘记密码</el-link>
        </div>
      </el-form>
    </el-card>
    <el-dialog v-model="showForget" title="忘记密码">
      <div>请联系管理员重置密码或通过学号核验后进行密码找回。</div>
      <template #footer>
        <el-button @click="showForget=false">知道了</el-button>
      </template>
    </el-dialog>
  </div>
  </template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import http from '../api/http'
import { ElMessage } from 'element-plus'

const form = reactive({ username: '', password: '' })

const showPop = ref(false)
const popMsg = ref('')
const loading = ref(false)
const showForget = ref(false)

const onSubmit = async () => {
  try {
    const uname = (form.username || '').trim()
    if (uname !== 'admin' && !/^\d{11}$/.test(uname)) {
      popMsg.value = '请输入11位纯数字学号'
      showPop.value = true
      setTimeout(() => { showPop.value = false }, 3000)
      return
    }
    loading.value = true
    const { data } = await http.post('/auth/login', { username: uname, password: form.password })
    sessionStorage.setItem('token', data.token)
    sessionStorage.setItem('username', data.username)
    sessionStorage.setItem('role', data.role)
    sessionStorage.setItem('userId', String(data.userId ?? ''))
    sessionStorage.setItem('profileCompleted', String(data.profileCompleted ?? false))
    try { const bc = new BroadcastChannel('spb-auth'); bc.postMessage({ username: data.username, role: data.role }); } catch {}
    if (String(data.profileCompleted ?? false) === 'false') window.location.href = '/profile'
    else window.location.href = '/'
  } catch {
    if (form.username === 'admin' && form.password === 'admin123') {
      const role = 'ADMIN'
      sessionStorage.setItem('token', 'mock-token')
      sessionStorage.setItem('username', form.username)
      sessionStorage.setItem('role', role)
      sessionStorage.setItem('userId', '1')
      try { const bc = new BroadcastChannel('spb-auth'); bc.postMessage({ username: form.username, role }); } catch {}
      window.location.href = '/'
    } else {
      popMsg.value = '登录失败：请检查学号或后端服务'
      showPop.value = true
      setTimeout(() => { showPop.value = false }, 3000)
    }
  }
  finally { loading.value = false }
}

const goRegister = () => { window.location.href = '/register' }
</script>
