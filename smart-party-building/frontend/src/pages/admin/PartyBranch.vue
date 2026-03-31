<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <div>党支部管理</div>
        <div style="display:flex;align-items:center">
          <el-input v-model="qStudentId" placeholder="学号筛选" style="width:160px;margin-right:8px" />
          <el-input v-model="qName" placeholder="姓名筛选" style="width:140px;margin-right:8px" />
          <el-select v-model="qBranch" placeholder="当前党支部" style="width:160px;margin-right:8px">
            <el-option label="全部" value="" />
            <el-option label="党支部1" value="党支部1" />
            <el-option label="党支部2" value="党支部2" />
            <el-option label="党支部3" value="党支部3" />
            <el-option label="党支部4" value="党支部4" />
          </el-select>
          <el-select v-model="bulkBranch" placeholder="分配为..." style="width:160px;margin-right:8px">
            <el-option label="党支部1" value="党支部1" />
            <el-option label="党支部2" value="党支部2" />
            <el-option label="党支部3" value="党支部3" />
            <el-option label="党支部4" value="党支部4" />
          </el-select>
          <el-button :disabled="!bulkBranch || selected.length===0" @click="assignBulk" style="margin-right:8px">批量分配</el-button>
          <el-button type="primary" :disabled="!bulkBranch" @click="assignBulkFilter">按筛选一键分配</el-button>
        </div>
      </div>
    </template>
    <el-table :data="filteredUsers" @selection-change="sels => selected = sels.map(x=>x.id)" style="width:100%">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="学号ID" width="140" />
      <el-table-column prop="username" label="学号" width="140" />
      <el-table-column prop="name" label="姓名" width="140" />
      <el-table-column prop="role" label="角色" width="100" />
      <el-table-column prop="branch" label="党支部" width="160">
        <template #default="scope">
          <el-select v-model="scope.row.branch" placeholder="选择" @change="val => assign(scope.row.id, val)" style="width:140px">
            <el-option label="党支部1" value="党支部1" />
            <el-option label="党支部2" value="党支部2" />
            <el-option label="党支部3" value="党支部3" />
            <el-option label="党支部4" value="党支部4" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script lang="ts" setup>
import { ref, computed } from 'vue'
import http from '../../api/http'

const users = ref<any[]>([])
let selected:number[] = []
const bulkBranch = ref('')
const qStudentId = ref('')
const qName = ref('')
const qBranch = ref('')
const filteredUsers = computed(() => {
  return users.value
    .filter(u => !qStudentId.value || String(u.username || '').includes(qStudentId.value))
    .filter(u => !qName.value || String(u.name || '').includes(qName.value))
    .filter(u => !qBranch.value || (u.branch || '') === qBranch.value)
})

const load = async () => {
  const { data } = await http.get('/admin/users')
  users.value = data.users || []
}
const assign = async (id:number, branch:string) => {
  await http.put(`/admin/users/${id}/branch`, undefined, { params: { branch } })
  load()
}
const assignBulk = async () => {
  await http.post('/admin/users/branch/bulk', { ids: selected, branch: bulkBranch.value })
  bulkBranch.value = ''
  selected = []
  load()
}

const assignBulkFilter = async () => {
  const ids = filteredUsers.value.map(u => u.id)
  await http.post('/admin/users/branch/bulk', { ids, branch: bulkBranch.value })
  bulkBranch.value = ''
  selected = []
  load()
}

load()
</script>
