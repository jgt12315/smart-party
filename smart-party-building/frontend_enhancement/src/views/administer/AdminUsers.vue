<template>
  <div class="page"><div class="card">
    <div class="header">
      <h2>用户信息管理</h2>
      <button class="back-btn" @click="goBack">返回首页</button>
    </div>
    <div class="filters">
      <input v-model="q" placeholder="按用户名/ID查询" />
      <select v-model="status">
        <option value="">全部状态</option>
        <option value="active">活跃</option>
        <option value="disabled">禁用</option>
      </select>
      <input type="date" v-model="start" />
      <input type="date" v-model="end" />
      <button @click="refresh">查询</button>
      <button @click="batchDelete" :disabled="selected.length===0">批量删除</button>
      <button class="add-admin-btn" @click="showAddAdmin = true">新增负责人</button>
    </div>
    <table class="table">
      <thead>
        <tr>
          <th><input type="checkbox" :checked="allChecked" @change="toggleAll($event)"/></th>
          <th>序号</th>
          <th>用户名</th>
          <th>姓名</th>
          <th>角色</th>
          <th>分支</th>
          <th>状态</th>
          <th>注册时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(u, index) in list" :key="u.id">
          <td><input type="checkbox" :value="u.id" v-model="selected" /></td>
          <td>{{ (page - 1) * size + index + 1 }}</td>
          <td>{{ u.username }}</td>
          <td>{{ u.name || '-' }}</td>
          <td>
            <span v-if="u.role === 'ADMIN'" class="role-tag admin">管理员</span>
            <span v-else-if="u.role === 'BRANCH_ADMIN'" class="role-tag branch">负责人</span>
            <span v-else class="role-tag user">学生</span>
          </td>
          <td>{{ u.branch || '-' }}</td>
          <td>{{ u.deactivated ? '禁用' : '活跃' }}</td>
          <td>{{ u.registeredAt || '-' }}</td>
          <td>
            <button @click="viewDetail(u)">详情</button>
            <button v-if="u.role !== 'ADMIN'" @click="delOne(u)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 新增负责人弹窗 -->
    <div class="modal" v-if="showAddAdmin">
      <div class="modal-body">
        <h3>新增支部负责人</h3>
        <div class="form-group">
          <label>账号:</label>
          <input v-model="newAdmin.username" placeholder="如: zbgly01" />
        </div>
        <div class="form-group">
          <label>姓名:</label>
          <input v-model="newAdmin.name" placeholder="负责人姓名" />
        </div>
        <div class="form-group">
          <label>管理支部:</label>
          <select v-model="newAdmin.branch">
            <option value="" disabled>请选择支部</option>
            <option v-for="b in branchList" :key="b" :value="b">{{ b }}</option>
          </select>
        </div>
        <p class="tip">默认密码: 123456</p>
        <div class="modal-actions">
          <button @click="createAdmin">创建</button>
          <button @click="showAddAdmin = false">取消</button>
        </div>
      </div>
    </div>
    <div class="pager">
      <button @click="prev" :disabled="page<=1">上一页</button>
      <span>第 {{ page }} / {{ totalPages }} 页</span>
      <button @click="next" :disabled="page>=totalPages">下一页</button>
    </div>

    <div class="modal" v-if="detail">
      <div class="modal-body">
        <h3>用户详情</h3>
        <div class="grid">
          <div class="row"><span class="label">ID</span><span class="value">{{ detail.id }}</span></div>
          <div class="row"><span class="label">用户名</span><span class="value">{{ detail.username }}</span></div>
          <div class="row"><span class="label">姓名</span><span class="value">{{ detail.name || '-' }}</span></div>
          <div class="row"><span class="label">分支</span><span class="value">{{ detail.branch || '-' }}</span></div>
          <div class="row"><span class="label">班级</span><span class="value">{{ detail.className || '-' }}</span></div>
          <div class="row"><span class="label">专业</span><span class="value">{{ detail.major || '-' }}</span></div>
          <div class="row"><span class="label">政治面貌</span><span class="value">{{ detail.politic || '-' }}</span></div>
          <div class="row"><span class="label">状态</span><span class="value">{{ detail.deactivated ? '禁用' : '活跃' }}</span></div>
          <div class="row"><span class="label">注册时间</span><span class="value">{{ detail.registeredAt || '-' }}</span></div>
          <div class="row"><span class="label">最后登录</span><span class="value">{{ detail.lastLoginAt || '-' }}</span></div>
          <div class="row"><span class="label">联系方式</span><span class="value">{{ detail.contact || '-' }}</span></div>
        </div>
        <div class="modal-actions">
          <button @click="detail=null">关闭</button>
        </div>
      </div>
    </div>

    <div class="toast" v-if="jobMsg">{{ jobMsg }}</div>
  </div></div>
</template>

<script>
export default {
  name: 'AdminUsers',
  data() {
    return { 
      q: '', status: '', start: '', end: '', list: [], total: 0, page: 1, size: 20, selected: [], detail: null, jobMsg: '', allChecked: false,
      showAddAdmin: false,
      newAdmin: { username: '', name: '', branch: '' },
      branchList: ['计算机学生党支部', '软件工程学生第一党支部', '软件工程学生第二党支部', '网络（安全）学生党支部', '数据挖掘实验室学生党支部', '研究生党支部']
    }
  },
  computed: { totalPages() { return Math.max(1, Math.ceil(this.total / this.size)) } },
  created() { this.refresh() },
  methods: {
    authHeader() { const t = sessionStorage.getItem('token')||''; return t?{ Authorization:'Bearer '+t }:{} },
    async createAdmin() {
      if (!this.newAdmin.username || !this.newAdmin.branch) return alert('请填写账号和支部')
      const resp = await fetch('/api/admin/users/create-branch-admin', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', ...this.authHeader() },
        body: JSON.stringify(this.newAdmin)
      })
      if (resp.ok) {
        alert('创建成功')
        this.showAddAdmin = false
        this.newAdmin = { username: '', name: '', branch: '' }
        this.refresh()
      } else {
        const msg = await resp.text()
        alert('创建失败: ' + msg)
      }
    },
    async refresh() {
      const params = new URLSearchParams();
      if (this.q) params.append('q', this.q)
      if (this.status) params.append('status', this.status)
      if (this.start) params.append('start', String(new Date(this.start).getTime()))
      if (this.end) params.append('end', String(new Date(this.end).getTime()))
      params.append('page', String(this.page)); params.append('size', String(this.size))
      const resp = await fetch('/api/admin/users?' + params.toString(), { headers: this.authHeader() })
      if (!resp.ok) { alert('加载失败'); return }
      const data = await resp.json(); this.list = data.users || []; this.total = data.total || 0; this.allChecked = false; this.selected = []
    },
    prev() { if (this.page>1) { this.page--; this.refresh() } },
    next() { if (this.page<this.totalPages) { this.page++; this.refresh() } },
    async viewDetail(u) { const r = await fetch('/api/admin/users/' + u.id, { headers: this.authHeader() }); if (r.ok) this.detail = await r.json() },
    async delOne(u) {
      if (!confirm('确认删除该用户及关联数据？此操作不可恢复')) return
      const resp = await fetch('/api/admin/users/batch-delete', { method:'POST', headers: { 'Content-Type':'application/json', ...this.authHeader() }, body: JSON.stringify({ ids: [u.id] }) })
      if (!resp.ok) { const t = await resp.text(); alert(t||'删除失败'); return }
      // 轮询任务直到完成
      const data = await resp.json(); const jobId = data.jobId
      const poll = async () => { const r = await fetch('/api/admin/users/jobs/' + jobId, { headers: this.authHeader() }); if (r.ok) { const s = await r.json(); if ((s.status||'').startsWith('done')) { this.refresh(); return } } setTimeout(poll, 800) }
      poll()
    },
    async batchDelete() {
      if (!confirm('确认批量删除选中用户及所有关联数据？不可恢复')) return
      const resp = await fetch('/api/admin/users/batch-delete', { method:'POST', headers: { 'Content-Type':'application/json', ...this.authHeader() }, body: JSON.stringify({ ids: this.selected }) })
      if (!resp.ok) { alert('批量删除启动失败'); return }
      const data = await resp.json(); const jobId = data.jobId; this.jobMsg = '批量删除任务已启动: ' + jobId
      const poll = async () => { const r = await fetch('/api/admin/users/jobs/' + jobId, { headers: this.authHeader() }); if (r.ok) { const s = await r.json(); this.jobMsg = '任务状态: ' + s.status; if ((s.status||'').startsWith('done')) { this.refresh(); return } } setTimeout(poll, 1000) }
      poll()
    },
    toggleAll(e) { const v = e.target.checked; this.allChecked = v; this.selected = v ? this.list.map(x=>x.id) : [] }
    ,goBack() { this.$router.push('/indexAdministrer') }
  }
}
</script>

<style scoped>
.role-tag { padding: 2px 6px; border-radius: 4px; font-size: 0.8rem; color: #fff }
.role-tag.admin { background: #d32f2f }
.role-tag.branch { background: #1976d2 }
.role-tag.user { background: #757575 }
.add-admin-btn { margin-left: auto; background: #1976d2; color: #fff; padding: 6px 12px; border: none; border-radius: 4px; cursor: pointer }
.form-group { margin-bottom: 12px }
.form-group label { display: block; margin-bottom: 4px; color: #666 }
.form-group input, .form-group select { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px }
.tip { font-size: 0.8rem; color: #999; margin-top: 8px }
.page { padding:24px; min-height:85vh; display:flex; justify-content:center; align-items:flex-start }
.card { width:100%; max-width:1100px; border-radius:12px; padding:16px; background:rgba(255,255,255,0.95); border:1px solid rgba(255,255,255,0.7); box-shadow:0 8px 24px rgba(0,0,0,0.12); backdrop-filter: blur(6px) }
.header { display:flex; justify-content:space-between; align-items:center; margin-bottom:20px; padding-bottom:12px; border-bottom:1px solid #eee }
.header h2 { color:#d32f2f; margin:0 }
.filters { display:flex; gap:8px; margin-bottom:12px; flex-wrap:wrap }
.table { width:100%; border-collapse:collapse; background:#fff; border-radius:8px; overflow:hidden }
.table th,.table td { border:1px solid #eee; padding:8px }
.table thead th { background:#fafafa }
.pager { margin-top:12px; display:flex; gap:8px; align-items:center }
.modal { position:fixed; left:0; top:0; right:0; bottom:0; background:rgba(0,0,0,0.35); display:flex; align-items:center; justify-content:center }
.modal-body { background:#fff; border-radius:8px; padding:16px; width:480px }
.grid { display:grid; grid-template-columns: 1fr 1fr; gap:8px }
.row { display:grid; grid-template-columns: 100px 1fr; gap:8px }
.label { color:#666; text-align:right }
.value { color:#333; font-weight:600 }
.toast { position:fixed; right:12px; bottom:12px; background:#333; color:#fff; padding:8px 12px; border-radius:4px }
.back-btn { padding:10px 20px; background:#d32f2f; color:#fff; border:none; border-radius:4px; cursor:pointer; font-size:0.9rem; transition:background-color 0.3s }
.back-btn:hover { background:#b71c1c }
</style>
