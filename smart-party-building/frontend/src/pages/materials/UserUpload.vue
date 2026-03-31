<template>
  <el-card>
    <template #header>
      <div>上传党建材料</div>
    </template>
    <el-alert v-if="feedback.visible" :type="feedback.type" :closable="false" show-icon :title="feedback.message" style="margin-bottom:12px" />
    <el-form :model="form" label-width="100px">
      <el-form-item label="材料类型">
        <el-select v-model="form.type" placeholder="选择类型">
          <el-option label="入党申请书" value="入党申请书" />
          <el-option label="思想汇报" value="思想汇报" />
          <el-option label="自传" value="自传" />
        </el-select>
      </el-form-item>
      <el-form-item label="图片">
        <el-upload :auto-upload="false" :on-change="onFile" accept="image/png,image/jpeg">
          <el-button type="primary">选择文件</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" :disabled="!form.type || !fileData" @click="submit">提交</el-button>
        <el-progress v-if="loading" :percentage="percent" style="width:200px;margin-left:12px" />
      </el-form-item>
    </el-form>
    <div v-if="preview" style="margin-top:12px">
      <img :src="preview" style="max-width:480px" />
    </div>
    <div style="margin-top:12px">
      <el-button type="info" plain @click="$router.push('/materials/history')">查看历史上传记录</el-button>
    </div>
  </el-card>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { addMaterial } from '../../utils/mock'
import { addRecord } from '../../utils/records'

const form = reactive({ type: '' as '入党申请书' | '思想汇报' | '自传' | '' })
const feedback = reactive<{ visible: boolean; type: 'success' | 'error' | 'warning'; message: string }>({ visible: false, type: 'success', message: '' })
const preview = ref('')
const fileData = ref<File | null>(null)
const onFile = (file: any) => {
  fileData.value = file.raw
  const reader = new FileReader()
  reader.onload = e => { preview.value = String(e.target?.result || '') }
  reader.readAsDataURL(file.raw)
}
const loading = ref(false)
const percent = ref(0)
const submit = async () => {
  if (!form.type) { ElMessage({ type: 'warning', message: '请选择材料类型', duration: 5000 }); return }
  if (!fileData.value) { ElMessage({ type: 'warning', message: '请先选择图片文件', duration: 5000 }); return }
  const userId = sessionStorage.getItem('userId')
  if (!userId) { ElMessage({ type: 'error', message: '当前会话缺失用户ID，请重新登录', duration: 5000 }); return }
  const fd = new FormData()
  fd.append('type', form.type)
  fd.append('file', fileData.value)
  loading.value = true
  percent.value = 1
  try {
    const { data } = await http.post('/materials/upload', fd, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 8000,
      onUploadProgress: (e: any) => {
        if (e.total) percent.value = Math.min(99, Math.round((e.loaded / e.total) * 100))
      }
    })
    percent.value = 100
    ElMessage({ type: 'success', message: `上传成功：${data.imageUrl}`, duration: 5000 })
    feedback.type = 'success'; feedback.message = '上传成功，材料已提交审核'; feedback.visible = true
    try { const bc = new BroadcastChannel('spb-materials'); bc.postMessage({ action: 'uploaded' }) } catch {}
    addRecord({ id: String(Date.now()), time: Date.now(), filename: (fileData.value as File).name, size: (fileData.value as File).size, status: '成功', type: (fileData.value as File).type, url: data.imageUrl, username: sessionStorage.getItem('username') || '', userId: sessionStorage.getItem('userId') || '' })
    try { await http.post('/records', { filename: (fileData.value as File).name, size: (fileData.value as File).size, status: '成功', type: (fileData.value as File).type, url: data.imageUrl }) } catch {}
    try { const bc2 = new BroadcastChannel('spb-records'); bc2.postMessage({ action: 'record-added' }) } catch {}
  } catch (err: any) {
    const user = sessionStorage.getItem('username') || 'user'
    const uid = sessionStorage.getItem('userId') || ''
    addMaterial({ id: String(Date.now()), user, userId: uid, type: form.type as any, url: preview.value, status: '待审' })
    const msg = err?.response?.data?.message || '上传失败：网络或后端服务不可用'
    ElMessage({ type: 'error', message: msg, duration: 5000 })
    feedback.type = 'error'; feedback.message = msg; feedback.visible = true
    try { const bc = new BroadcastChannel('spb-materials'); bc.postMessage({ action: 'uploaded' }) } catch {}
    percent.value = 100
    addRecord({ id: String(Date.now()), time: Date.now(), filename: (fileData.value as File).name, size: (fileData.value as File).size, status: '失败', type: (fileData.value as File).type, url: preview.value, username: sessionStorage.getItem('username') || '', userId: sessionStorage.getItem('userId') || '' })
    try { await http.post('/records', { filename: (fileData.value as File).name, size: (fileData.value as File).size, status: '失败', type: (fileData.value as File).type, url: preview.value }) } catch {}
    try { const bc2 = new BroadcastChannel('spb-records'); bc2.postMessage({ action: 'record-added' }) } catch {}
  }
  setTimeout(() => { loading.value = false; percent.value = 0 }, 3000)
  setTimeout(() => { feedback.visible = false }, 5000)
  preview.value = ''
  fileData.value = null
}
</script>
