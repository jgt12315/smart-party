<template>
  <div style="display:flex;align-items:center;justify-content:center;min-height:100vh;background:#f5f7fa;padding:16px">
    <el-card style="width:520px;max-width:100%">
      <h2 style="text-align:center;margin-bottom:16px">完善个人信息</h2>
      <el-progress :percentage="progress" status="success" style="margin-bottom:12px" />
      <el-alert v-if="showAlert" type="error" :closable="true" @close="showAlert=false" show-icon :title="alertMsg" style="margin-bottom:12px" />
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号" :error="errors.studentNo">
          <el-input v-model="form.studentNo" placeholder="11位数字" />
        </el-form-item>
        <el-form-item label="姓名" :error="errors.name">
          <el-input v-model="form.name" placeholder="中文姓名" />
        </el-form-item>
        <el-form-item label="专业" :error="errors.major">
          <el-select v-model="form.major" placeholder="选择专业">
            <el-option label="计算机" value="计算机" />
            <el-option label="计算机科学与技术" value="计算机科学与技术" />
            <el-option label="软件工程" value="软件工程" />
            <el-option label="网络空间安全" value="网络空间安全" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" :error="errors.className">
          <el-input v-model="form.className" placeholder="如 2201班" />
        </el-form-item>
        <el-form-item label="党支部" :error="errors.branch">
          <el-select v-model="form.branch" placeholder="选择党支部">
            <el-option label="党支部1" value="党支部1" />
            <el-option label="党支部2" value="党支部2" />
            <el-option label="党支部3" value="党支部3" />
            <el-option label="党支部4" value="党支部4" />
          </el-select>
        </el-form-item>
        <el-form-item label="政治面貌" :error="errors.politic">
          <el-radio-group v-model="form.politic">
            <el-radio label="无" />
            <el-radio label="积极分子" />
            <el-radio label="发展对象" />
            <el-radio label="预备党员" />
            <el-radio label="党员" />
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" :disabled="loading || !valid" style="width:100%" @click="submit">提交</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { reactive, computed } from 'vue'
import http from '../api/http'
import { ElMessage } from 'element-plus'

const form = reactive({ studentNo: '', name: '', major: '', className: '', branch: '', politic: '' })
const errors = reactive<{[k:string]: string}>({ studentNo: '', name: '', major: '', className: '', branch: '', politic: '' })
let showAlert = false
let alertMsg = ''
let loading = false

const validate = () => {
  errors.studentNo = /^\d{11}$/.test(form.studentNo) ? '' : '学号需为11位数字'
  errors.name = /^[\u4e00-\u9fa5]+$/.test(form.name) ? '' : '姓名需为中文'
  errors.major = form.major ? '' : '请选择专业'
  errors.className = /^\d{4}班$/.test(form.className) ? '' : '班级格式如 2201班'
  errors.branch = form.branch ? '' : '请选择党支部'
  errors.politic = form.politic ? '' : '请选择政治面貌阶段'
  const msgs = Object.values(errors).filter(Boolean)
  showAlert = !!msgs.length
  alertMsg = msgs.join('、')
}

const valid = computed(() => {
  validate()
  return Object.values(errors).every(x => !x)
})

const progress = computed(() => {
  const total = 6
  const cnt = ['studentNo','name','major','className','branch','politic'].filter(k => (form as any)[k]).length
  return Math.round((cnt/total)*100)
})

const submit = async () => {
  validate()
  if (!valid.value) return
  try {
    loading = true
    await http.post('/profile/submit', { studentNo: form.studentNo, name: form.name, major: form.major, className: form.className, branch: form.branch, politic: form.politic })
    sessionStorage.setItem('profileCompleted', 'true')
    ElMessage({ type: 'success', message: '信息提交成功', duration: 3000 })
    window.location.href = '/'
  } catch (e:any) {
    const msg = e?.response?.data?.message || '提交失败，请稍后再试'
    alertMsg = msg
    showAlert = true
  } finally { loading = false }
}
</script>
