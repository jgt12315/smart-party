<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div>历史上传记录</div>
          <div>
            <el-date-picker v-model="range" type="datetimerange" start-placeholder="开始时间" end-placeholder="结束时间" style="margin-right:8px" />
            <el-select v-model="status" placeholder="状态" style="width:140px;margin-right:8px">
              <el-option label="全部" value="" />
              <el-option label="成功" value="成功" />
              <el-option label="失败" value="失败" />
            </el-select>
            <el-select v-model="fileType" placeholder="文件类型" style="width:140px;margin-right:8px">
              <el-option label="全部" value="" />
              <el-option label="PNG" value="png" />
              <el-option label="JPG" value="jpg" />
            </el-select>
            <el-input v-model="keyword" placeholder="文件名关键词" style="width:200px;margin-right:8px" />
            <el-button type="primary" @click="refresh">筛选</el-button>
          </div>
        </div>
      </template>
      <el-table :data="pageData" style="width:100%">
        <el-table-column prop="userId" label="学号ID" width="120" />
        <el-table-column prop="time" label="时间" width="180">
          <template #default="scope">{{ formatTime(scope.row.time) }}</template>
        </el-table-column>
        <el-table-column prop="filename" label="文件名称" />
        <el-table-column prop="size" label="大小" width="120">
          <template #default="scope">{{ (scope.row.size/1024).toFixed(1) }} KB</template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status==='成功' ? 'success' : 'danger'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260">
          <template #default="scope">
            <el-button size="small" @click="view(scope.row)">详情</el-button>
            <el-button size="small" type="primary" @click="download(scope.row)">重新下载</el-button>
            <el-button size="small" type="danger" @click="remove(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:12px">
        <el-pagination background layout="prev, pager, next" :total="filtered.length" :page-size="pageSize" @current-change="p => current = p" />
      </div>
    </el-card>
    <el-dialog v-model="show" title="记录详情">
      <div>时间：{{ formatTime(currentRec?.time || 0) }}</div>
      <div>文件名：{{ currentRec?.filename }}</div>
      <div>大小：{{ ((currentRec?.size || 0)/1024).toFixed(1) }} KB</div>
      <div>状态：{{ currentRec?.status }}</div>
      <div>类型：{{ currentRec?.type || '未知' }}</div>
      <div>地址：{{ currentRec?.url || '-' }}</div>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getRecords, removeRecord, UploadRecord } from '../../utils/records'
import http from '../../api/http'

const range = ref<[Date, Date] | null>(null)
const status = ref('')
const fileType = ref('')
const keyword = ref('')
const pageSize = 20
const current = ref(1)
const list = ref<UploadRecord[]>([])
const refresh = async () => {
  try {
    const params:any = { status: status.value || undefined, type: fileType.value || undefined, keyword: keyword.value || undefined,
      start: range.value ? range.value[0].getTime() : undefined, end: range.value ? range.value[1].getTime() : undefined, page: 1, size: 200 }
    const { data } = await http.get('/records/my', { params })
    list.value = (data.records || [])
  } catch {
    list.value = getRecords()
  }
}
const filtered = computed(() => {
  return list.value
    .filter(r => !status.value || r.status === status.value)
    .filter(r => !keyword.value || r.filename.toLowerCase().includes(keyword.value.toLowerCase()))
    .filter(r => {
      if (!range.value) return true
      const [s, e] = range.value
      return r.time >= s.getTime() && r.time <= e.getTime()
    })
    .filter(r => {
      if (!fileType.value) return true
      const ext = (r.filename.split('.').pop() || '').toLowerCase()
      if (fileType.value === 'png') return ext === 'png'
      if (fileType.value === 'jpg') return ext === 'jpg' || ext === 'jpeg'
      return true
    })
    .sort((a,b) => b.time - a.time)
})
const pageData = computed(() => filtered.value.slice((current.value-1)*pageSize, (current.value)*pageSize))
const formatTime = (t:number) => new Date(t).toLocaleString()

const show = ref(false)
const currentRec = ref<UploadRecord | null>(null)
const view = (r: UploadRecord) => { currentRec.value = r; show.value = true }
const download = (r: UploadRecord) => {
  if (!r.url) { ElMessage({ type: 'warning', message: '无可下载内容', duration: 3000 }); return }
  const a = document.createElement('a')
  if (r.url.startsWith('data:image')) {
    a.href = r.url
    a.download = r.filename
  } else {
    a.href = r.url
    a.download = r.filename
    a.target = '_blank'
  }
  a.click()
}
const remove = async (r: UploadRecord) => {
  await ElMessageBox.confirm('确定删除该记录？', '删除确认', { type: 'warning' })
  try {
    await http.delete(`/records/${r.id}`)
    ElMessage({ type: 'success', message: '已删除', duration: 2000 })
    refresh()
  } catch {
    removeRecord(r.id)
    ElMessage({ type: 'warning', message: '网络异常，已删除本地记录', duration: 2000 })
    refresh()
  }
}
onMounted(() => { refresh(); try { const bc = new BroadcastChannel('spb-records'); bc.onmessage = (ev) => { if (ev.data?.action === 'record-added') refresh() } } catch {} })
</script>
