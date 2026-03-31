<template>
  <el-card>
    <template #header>
      <div>材料审核</div>
    </template>
    <el-table :data="list" style="width:100%">
    <el-table-column label="用户" width="160">
      <template #default="scope">
        <div>{{ scope.row.username || scope.row.user || 'N/A' }}</div>
        <div style="color:#909399;font-size:12px">ID: {{ scope.row.userId || 'N/A' }}</div>
      </template>
    </el-table-column>
      <el-table-column prop="type" label="类型" width="140" />
      <el-table-column label="预览" width="120">
        <template #default="scope">
          <el-button size="small" @click="preview(scope.row.url)">预览</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column label="操作" width="260">
        <template #default="scope">
          <el-input-number v-model="scope.row.score" :min="0" :max="100" />
          <el-button type="success" size="small" style="margin-left:8px" @click="approve(scope.row)">通过</el-button>
          <el-input v-model="scope.row.comment" placeholder="评语" style="width:160px;margin-left:8px" />
          <el-button type="danger" size="small" style="margin-left:8px" @click="reject(scope.row)">不通过</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="show" width="600px">
      <img :src="img" style="max-width:560px" />
    </el-dialog>
  </el-card>
</template>

<script lang="ts" setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import http from '../../api/http'
import { getMaterials, saveMaterials } from '../../utils/mock'

type Row = { id:number; user?:string; username?:string; type:string; url:string; status:string; score?:number; comment?:string }
const list = ref<Row[]>([])
const show = ref(false)
const img = ref('')
const preview = (u: string) => {
  if (u.startsWith('data:image')) img.value = u
  else img.value = u.startsWith('/api/public') ? u : `/api/public/files/${u}`
  show.value = true
}
const approve = async (row: Row) => {
  try { await http.post(`/materials/${row.id}/approve`, { score: row.score || 0 }); await load() } catch { row.status = '通过'; saveMaterials(list.value as any) }
}
const reject = async (row: Row) => {
  try { await http.post(`/materials/${row.id}/reject`, { comment: row.comment || '' }); await load() } catch { row.status = '不通过'; saveMaterials(list.value as any) }
}
let timer: any
const mergePending = (remote: Row[], local: any[]) => {
  const map = new Map<number | string, Row>()
  remote.forEach(r => map.set(r.id, r))
  local.filter((x: any) => x.status === '待审').forEach((x: any) => {
    const id = (x.id as any) || Date.now()
    map.set(id, { id: Number(id), username: x.user, type: x.type, url: x.url, status: x.status, userId: x.userId })
  })
  return Array.from(map.values()).sort((a,b) => (b.id - a.id))
}
const load = async () => {
  try { const { data } = await http.get('/materials/pending'); list.value = mergePending(data, getMaterials() as any) }
  catch { list.value = mergePending([], getMaterials() as any) }
}
const onStorage = (e: StorageEvent) => { if (e.key === 'materials') load() }
onMounted(() => { load(); timer = setInterval(load, 60 * 1000); window.addEventListener('storage', onStorage) })
onBeforeUnmount(() => { if (timer) clearInterval(timer); window.removeEventListener('storage', onStorage) })
try {
  const bc = new BroadcastChannel('spb-materials')
  bc.onmessage = (ev) => { if (ev.data?.action === 'uploaded') load() }
} catch {}
</script>
