<template>
  <div class="page">
    <h2>历史上传记录</h2>
    <div class="filters">
      <select v-model="status">
        <option value="">全部状态</option>
        <option value="成功">成功</option>
        <option value="失败">失败</option>
      </select>
      <input v-model="type" placeholder="文件类型前缀，如 image/" />
      <input v-model="keyword" placeholder="关键字（文件名包含）" />
      <button @click="refresh">查询</button>
    </div>
    <table class="table">
      <thead>
        <tr>
          <th>时间</th>
          <th>文件名</th>
          <th>大小</th>
          <th>状态</th>
          <th>类型</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in list" :key="item.id">
          <td>{{ formatTime(item.time) }}</td>
          <td>{{ item.filename }}</td>
          <td>{{ formatSize(item.size) }}</td>
          <td>{{ item.status }}</td>
          <td>{{ item.type }}</td>
          <td>
            <a v-if="item.url" :href="item.url" target="_blank">下载</a>
            <button @click="confirmRemove(item)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script>
import { getRecords, removeRecord } from '@/utils/records'

export default {
  name: 'History',
  data() {
    return { list: [], status: '', type: '', keyword: '' }
  },
  created() { this.refresh() },
  methods: {
    async refresh() {
      try {
        const params = new URLSearchParams()
        if (this.status) params.append('status', this.status)
        if (this.type) params.append('type', this.type)
        if (this.keyword) params.append('keyword', this.keyword)
        params.append('page', '1'); params.append('size', '100')
        const resp = await fetch('/api/records/my?' + params.toString(), { headers: this.authHeader() })
        if (!resp.ok) throw new Error('fetch failed')
        const data = await resp.json()
        this.list = (data.records || [])
      } catch {
        this.list = getRecords()
      }
    },
    async confirmRemove(item) {
      if (!confirm('确定删除该记录吗？')) return
      try {
        const resp = await fetch('/api/records/' + item.id, { method: 'DELETE', headers: this.authHeader() })
        if (!resp.ok) throw new Error('delete failed')
      } catch {
        removeRecord(String(item.id))
      }
      this.refresh()
    },
    authHeader() {
      const t = sessionStorage.getItem('token') || ''
      return t ? { Authorization: 'Bearer ' + t } : {}
    },
    formatTime(t) {
      if (!t) return ''
      const d = typeof t === 'number' ? new Date(t) : new Date(t)
      return d.toLocaleString()
    },
    formatSize(s) {
      if (!s && s !== 0) return ''
      if (s < 1024) return s + ' B'
      if (s < 1024*1024) return (s/1024).toFixed(1) + ' KB'
      return (s/1024/1024).toFixed(1) + ' MB'
    }
  }
}
</script>

<style scoped>
.page { padding: 16px }
.filters { display: flex; gap: 8px; margin-bottom: 12px }
.table { width: 100%; border-collapse: collapse }
.table th, .table td { border: 1px solid #ddd; padding: 6px; text-align: left }
</style>
