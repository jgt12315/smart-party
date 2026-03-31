<template>
  <div style="display:flex;align-items:center;justify-content:center;height:100vh;background:#f5f7fa">
    <el-card style="width:420px">
      <h2 style="text-align:center;margin-bottom:20px">学生注册</h2>
      <el-alert v-if="showAlert" type="error" :closable="true" @close="showAlert=false" show-icon :title="alertMsg" style="margin-bottom:12px" />
      <el-form :model="form" @submit.prevent="onSubmit">
        <el-form-item label="学号" :error="errors.studentId || (idExists ? '该学号已被注册，请勿重复提交' : '')">
          <el-input v-model="form.studentId" placeholder="请输入11位学号" />
        </el-form-item>
        <el-form-item label="姓名" :error="errors.name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="密码" :error="errors.password">
          <el-input v-model="form.password" type="password" placeholder="至少6位" />
        </el-form-item>
        <el-form-item label="确认密码" :error="errors.confirm">
          <el-input v-model="form.confirm" type="password" placeholder="与密码一致" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" :disabled="loading || idExists" style="width:100%" @click="onSubmit">注册</el-button>
        </el-form-item>
        <div style="text-align:center"><router-link to="/login">返回登录</router-link></div>
      </el-form>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref, watch } from 'vue'
import http from '../api/http'
import { ElMessage } from 'element-plus'

const form = reactive({ studentId: '', name: '', password: '', confirm: '' })
const errors = reactive<{[k:string]: string}>({ studentId: '', name: '', password: '', confirm: '' })
const showAlert = ref(false)
const alertMsg = ref('')
const loading = ref(false)
const idExists = ref(false)
let checkTimer: any

const validate = () => {
  errors.studentId = /^\d{11}$/.test(form.studentId) ? '' : '学号必须为11位数字'
  errors.name = form.name ? '' : '姓名不能为空'
  errors.password = form.password.length >= 6 ? '' : '密码至少6位'
  errors.confirm = form.confirm === form.password ? '' : '两次密码不一致'
  const msgs = [errors.studentId, errors.name, errors.password, errors.confirm].filter(Boolean)
  if (msgs.length) { alertMsg.value = msgs.join('、'); showAlert.value = true }
  return msgs.length === 0
}

const onSubmit = async () => {
  if (!validate()) return
  if (idExists.value) { alertMsg.value = '该学号已被注册，请勿重复提交'; showAlert.value = true; return }
  try {
    loading.value = true
    await http.post('/auth/register', form)
    ElMessage({ type: 'success', message: '注册成功，请登录', duration: 3000 })
    window.location.href = '/login'
  } catch (e:any) {
    const status = e?.response?.status
    const msg = e?.response?.data?.message || '注册失败，请稍后再试'
    if (status === 409) {
      alertMsg.value = '该账号已被注册，请使用其他账号或尝试找回密码'
      idExists.value = true
    } else if (status === 403) {
      alertMsg.value = '查重接口不可用或被拦截，请稍后重试或联系管理员'
    } else {
      alertMsg.value = msg
    }
    showAlert.value = true
  } finally { loading.value = false }
}

watch(() => form.studentId, (val) => {
  if (!/^\d{11}$/.test(val || '')) { idExists.value = false; return }
  if (checkTimer) clearTimeout(checkTimer)
  checkTimer = setTimeout(async () => {
    try {
      const { data } = await http.get('/auth/exists', { params: { studentId: val } })
      idExists.value = !!data.exists
      if (idExists.value) { alertMsg.value = '该学号已被注册，请勿重复提交'; showAlert.value = true }
    } catch { idExists.value = false }
  }, 300)
})
</script>
