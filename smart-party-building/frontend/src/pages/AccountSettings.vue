<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <div>账号设置</div>
      </div>
    </template>
    <div style="max-width:420px">
      <el-form :model="form">
        <el-form-item label="密码" :error="err">
          <el-input v-model="form.password" type="password" placeholder="输入密码进行验证" />
        </el-form-item>
        <el-button type="danger" @click="confirm">注销账号</el-button>
      </el-form>
    </div>
    <el-dialog v-model="show" title="确认注销">
      <div>确认立即注销并清除个人数据？此操作不可恢复。</div>
      <template #footer>
        <el-button @click="show=false">取消</el-button>
        <el-button type="danger" @click="deactivate">确定注销</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import http from '../api/http'
import { ElMessage } from 'element-plus'
const form = reactive({ password: '' })
const show = ref(false)
const err = ref('')
const confirm = () => {
  if (!form.password || form.password.length < 6) { err.value = '请输入有效密码'; return }
  err.value = ''
  show.value = true
}
const deactivate = async () => {
  try {
    await http.post('/auth/deactivate', { password: form.password })
    ElMessage({ type: 'success', message: '账号已注销', duration: 3000 })
    try { localStorage.removeItem('upload_records'); localStorage.removeItem('materials') } catch {}
    sessionStorage.clear()
    window.location.href = '/register'
  } catch (e:any) {
    const msg = e?.response?.data?.message || '注销失败'
    ElMessage({ type: 'error', message: msg, duration: 4000 })
  } finally { show.value = false }
}
</script>
