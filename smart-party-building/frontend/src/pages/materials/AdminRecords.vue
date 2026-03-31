<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <div>上传记录管理（管理员）</div>
        <div>
          <el-input v-model="username" placeholder="学号" style="width:160px;margin-right:8px" />
          <el-input v-model.number="userId" placeholder="学号ID" style="width:140px;margin-right:8px" />
          <el-select v-model="status" placeholder="状态" style="width:120px;margin-right:8px">
            <el-option label="全部" value="" />
            <el-option label="成功" value="成功" />
            <el-option label="失败" value="失败" />
          </el-select>
          <el-select v-model="type" placeholder="类型" style="width:120px;margin-right:8px">
            <el-option label="全部" value="" />
            <el-option label="PNG" value="png" />
            <el-option label="JPG" value="jpg" />
          </el-select>
          <el-input v-model="keyword" placeholder="文件名关键词" style="width:180px;margin-right:8px" />
          <el-date-picker v-model="range" type="datetimerange" start-placeholder="开始" end-placeholder="结束" style="margin-right:8px" />
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="backfill">补全学号ID</el-button>
          <el-button @click="exportCsv">导出 CSV</el-button>
        </div>
      </div>
    </template>
    <el-table :data="records" style="width:100%">
      <el-table-column prop="userId" label="学号ID" width="120" />
      <el-table-column prop="username" label="学号" width="140" />
      <el-table-column prop="filename" label="文件名" />
      <el-table-column prop="size" label="大小" width="120">
        <template #default="scope">{{ (scope.row.size/1024).toFixed(1) }} KB</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-tag :type="scope.row.status==='成功' ? 'success' : 'danger'">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="120" />
      <el-table-column prop="time" label="时间" width="180">
        <template #default="scope">{{ new Date(scope.row.time).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column prop="url" label="地址" />
    </el-table>
    <div style="display:flex;justify-content:flex-end;margin-top:12px">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize" @current-change="p => { page = p; load() }" />
    </div>
  </el-card>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import http from '../../api/http'

const userId = ref<number | null>(null)
const username = ref('')
const status = ref('')
const type = ref('')
const keyword = ref('')
const range = ref<[Date, Date] | null>(null)
const pageSize = 20
let page = 1
const total = ref(0)
const records = ref<any[]>([])

const buildParams = () => ({
  userId: userId.value || undefined,
  username: username.value || undefined,
  status: status.value || undefined,
  type: type.value || undefined,
  keyword: keyword.value || undefined,
  start: range.value ? range.value[0].getTime() : undefined,
  end: range.value ? range.value[1].getTime() : undefined,
  page,
  size: pageSize
})

const load = async () => {
  const { data } = await http.get('/records/admin/search', { params: buildParams() })
  records.value = data.records || []
  total.value = data.total || 0
}

const exportCsv = async () => {
  const { data } = await http.get('/records/admin/export', { params: buildParams(), responseType: 'blob' })
  const url = URL.createObjectURL(new Blob([data], { type: 'text/csv;charset=utf-8;' }))
  const a = document.createElement('a')
  a.href = url
  a.download = 'upload_records.csv'
  a.click()
  URL.revokeObjectURL(url)
}

const backfill = async () => {
  await http.post('/records/admin/backfill-userid')
  load()
}

load()
</script>
