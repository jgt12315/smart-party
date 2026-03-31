<template>
  <div class="page">
    <h2>上传记录管理</h2>
    <div class="filters">
      <input v-model="username" placeholder="用户名" />
      <input v-model="type" placeholder="类型前缀" />
      <input v-model="keyword" placeholder="关键字" />
      <select v-model="status">
        <option value="">全部状态</option>
        <option value="成功">成功</option>
        <option value="失败">失败</option>
      </select>
      <button @click="refresh">查询</button>
      <button @click="exportCsv">导出CSV</button>
    </div>
    <table class="table">
      <thead>
        <tr>
          <th>用户</th>
          <th>文件名</th>
          <th>大小</th>
          <th>状态</th>
          <th>类型</th>
          <th>时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in list" :key="item.id">
          <td>{{ item.username }}</td>
          <td>{{ item.filename }}</td>
          <td>{{ formatSize(item.size) }}</td>
          <td>{{ item.status }}</td>
          <td>{{ item.type }}</td>
          <td>{{ formatTime(item.time) }}</td>
          <td>
            <a v-if="item.url" :href="item.url" target="_blank">下载</a>
            <button @click="removeAdmin(item)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script>
export default {
  name: 'AdminRecords',
  data() {
    return { list: [], status: '', type: '', keyword: '', username: '' }
  },
  created() { this.refresh() },
  methods: {
    async refresh() {
      const params = new URLSearchParams()
      if (this.username) params.append('username', this.username)
      if (this.status) params.append('status', this.status)
      if (this.type) params.append('type', this.type)
      if (this.keyword) params.append('keyword', this.keyword)
      params.append('page', '1'); params.append('size', '100')
      const resp = await fetch('/api/records/admin/search?' + params.toString(), { headers: this.authHeader() })
      if (!resp.ok) { alert('查询失败'); return }
      const data = await resp.json()
      this.list = (data.records || [])
    },
    async exportCsv() {
      const params = new URLSearchParams()
      if (this.username) params.append('username', this.username)
      if (this.status) params.append('status', this.status)
      if (this.type) params.append('type', this.type)
      if (this.keyword) params.append('keyword', this.keyword)
      const resp = await fetch('/api/records/admin/export?' + params.toString(), { headers: this.authHeader() })
      if (!resp.ok) { alert('导出失败'); return }
      const blob = await resp.blob()
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a'); a.href = url; a.download = 'upload_records.csv'; a.click(); URL.revokeObjectURL(url)
    },
    async removeAdmin(item) {
      if (!confirm('确认删除该记录？')) return
      const resp = await fetch('/api/records/admin/' + item.id, { method: 'DELETE', headers: this.authHeader() })
      if (!resp.ok) { alert('删除失败'); return }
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
