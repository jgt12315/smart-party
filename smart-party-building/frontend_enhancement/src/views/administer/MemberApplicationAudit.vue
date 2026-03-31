<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1>入党人员信息管理 / 信息修改审核</h1>
        <p>按条件筛选申请单，查看前后快照并完成审核处理</p>
      </div>
      <div class="header-actions">
        <button class="export-btn" @click="exportExcel">导出Excel</button>
        <button class="back-btn" @click="$router.push('/member-management')">返回人员管理</button>
      </div>
    </div>

    <div class="filter-panel">
      <input v-model.trim="filters.name" placeholder="用户昵称">
      <input v-model.trim="filters.phone" placeholder="手机号">
      <select v-model="filters.status">
        <option value="">全部状态</option>
        <option value="PENDING">待审核</option>
        <option value="APPROVED">已通过</option>
        <option value="REJECTED">已驳回</option>
        <option value="WITHDRAWN">已撤回</option>
      </select>
      <input v-model="filters.startDate" type="date">
      <input v-model="filters.endDate" type="date">
      <button class="query-btn" @click="search">查询</button>
      <button class="reset-btn" @click="reset">重置</button>
    </div>

    <div class="summary">
      <span>共 {{ total }} 条申请</span>
      <span>当前第 {{ page + 1 }} / {{ totalPages }} 页</span>
    </div>

    <div v-if="records.length" class="record-list">
      <div v-for="record in records" :key="record.id" class="record-card">
        <div class="card-head">
          <div class="meta-group">
            <span class="card-title">{{ record.userName || '未命名用户' }}</span>
            <span>手机号：{{ record.phone || '-' }}</span>
            <span>党支部：{{ record.branch || '-' }}</span>
            <span>申请时间：{{ formatDate(record.applyTime) }}</span>
          </div>
          <span :class="['status-tag', statusClass(record.status)]">{{ statusText(record.status) }}</span>
        </div>

        <div class="info-row">
          <span class="label">修改字段</span>
          <span>{{ record.modifiedFields.map(fieldLabel).join('、') || '无' }}</span>
        </div>

        <div class="info-row">
          <span class="label">申请理由</span>
          <span>{{ record.reason || '-' }}</span>
        </div>

        <div class="compare-grid">
          <div class="snapshot-panel">
            <h3>修改前快照</h3>
            <div v-for="(value, key) in record.beforeData" :key="`${record.id}-before-${key}`" class="snapshot-row">
              <span>{{ fieldLabel(key) }}</span>
              <span>{{ value || '-' }}</span>
            </div>
          </div>
          <div class="snapshot-panel">
            <h3>修改后快照</h3>
            <div v-for="(value, key) in record.afterData" :key="`${record.id}-after-${key}`" class="snapshot-row">
              <span>{{ fieldLabel(key) }}</span>
              <span class="after-value">{{ value || '-' }}</span>
            </div>
          </div>
        </div>

        <div v-if="record.attachments.length" class="info-row attachment-row">
          <span class="label">附件材料</span>
          <div class="attachment-list">
            <a
              v-for="item in record.attachments"
              :key="`${record.id}-${item.url}`"
              class="attachment-item"
              :href="item.url"
              target="_blank"
              rel="noreferrer"
            >
              <img v-if="isImage(item)" :src="item.url" :alt="item.name">
              <div v-else class="file-thumb">{{ item.name }}</div>
              <span>{{ item.name }}</span>
            </a>
          </div>
        </div>

        <div v-if="record.rejectReason" class="info-row">
          <span class="label">驳回原因</span>
          <span class="reject-text">{{ record.rejectReason }}</span>
        </div>

        <div v-if="record.reviewTime" class="info-row">
          <span class="label">审核时间</span>
          <span>{{ formatDate(record.reviewTime) }}</span>
        </div>

        <div v-if="record.status === 'PENDING'" class="action-row">
          <button class="approve-btn" @click="review(record, true)">通过</button>
          <button class="reject-btn" @click="review(record, false)">驳回</button>
        </div>
      </div>
    </div>

    <div v-else class="empty-state">
      <p>暂无符合条件的申请记录</p>
    </div>

    <div v-if="records.length" class="pagination">
      <button class="page-btn" :disabled="page === 0" @click="changePage(page - 1)">上一页</button>
      <button class="page-btn" :disabled="page + 1 >= totalPages" @click="changePage(page + 1)">下一页</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MemberApplicationAudit',
  data() {
    return {
      filters: {
        name: '',
        phone: '',
        status: '',
        startDate: '',
        endDate: ''
      },
      records: [],
      page: 0,
      size: 5,
      total: 0
    }
  },
  computed: {
    totalPages() {
      return Math.max(Math.ceil(this.total / this.size), 1)
    }
  },
  methods: {
    authHeader(withJson = false) {
      const token = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
      const headers = token ? { Authorization: 'Bearer ' + token } : {}
      return withJson ? { ...headers, 'Content-Type': 'application/json' } : headers
    },
    buildParams(targetPage = this.page) {
      const params = new URLSearchParams({
        page: String(targetPage),
        size: String(this.size)
      })
      if (this.filters.name) params.append('name', this.filters.name)
      if (this.filters.phone) params.append('phone', this.filters.phone)
      if (this.filters.status) params.append('status', this.filters.status)
      if (this.filters.startDate) params.append('startTime', `${this.filters.startDate}T00:00:00`)
      if (this.filters.endDate) params.append('endTime', `${this.filters.endDate}T23:59:59`)
      return params
    },
    async load(targetPage = 0) {
      const response = await fetch(`/api/admin/users/applications?${this.buildParams(targetPage).toString()}`, {
        headers: this.authHeader()
      })
      if (!response.ok) {
        alert('加载审核记录失败')
        return
      }
      const data = await response.json()
      this.records = data.content || []
      this.page = data.number || 0
      this.total = data.totalElements || 0
    },
    async review(record, approve) {
      let rejectReason = ''
      if (!approve) {
        rejectReason = prompt('请输入驳回原因') || ''
        if (!rejectReason.trim()) {
          alert('驳回时必须填写原因')
          return
        }
      }
      const response = await fetch(`/api/admin/users/applications/${record.id}/review`, {
        method: 'POST',
        headers: this.authHeader(true),
        body: JSON.stringify({
          approve,
          rejectReason
        })
      })
      if (!response.ok) {
        const error = await response.json().catch(() => ({}))
        alert(error.message || '审核失败')
        return
      }
      await this.load(this.page)
    },
    async exportExcel() {
      const response = await fetch(`/api/admin/users/applications/export?${this.buildParams(0).toString()}`, {
        headers: this.authHeader()
      })
      if (!response.ok) {
        alert('导出失败')
        return
      }
      const blob = await response.blob()
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = 'applications.xlsx'
      link.click()
      URL.revokeObjectURL(url)
    },
    search() {
      this.load(0)
    },
    reset() {
      this.filters = {
        name: '',
        phone: '',
        status: '',
        startDate: '',
        endDate: ''
      }
      this.load(0)
    },
    changePage(targetPage) {
      this.load(targetPage)
    },
    formatDate(value) {
      if (!value) return '-'
      return new Date(value).toLocaleString('zh-CN', { hour12: false })
    },
    statusText(status) {
      const map = {
        PENDING: '待审核',
        APPROVED: '已通过',
        REJECTED: '已驳回',
        WITHDRAWN: '已撤回'
      }
      return map[status] || status
    },
    statusClass(status) {
      return (status || '').toLowerCase()
    },
    fieldLabel(field) {
      const map = {
        name: '姓名',
        studentNo: '学号',
        gender: '性别',
        nation: '民族',
        phone: '联系电话',
        homeAddress: '家庭住址',
        branch: '所在党支部',
        className: '现班级',
        joinPartyTime: '申请入党时间',
        partyPost: '现任职务',
        partySecretary: '党支部书记'
      }
      return map[field] || field
    },
    isImage(item) {
      return (item.type || '').startsWith('image/')
    }
  },
  mounted() {
    this.load()
  }
}
</script>

<style scoped>
.page {
  max-width: 1180px;
  margin: 0 auto;
  padding: 24px;
}

.page-header,
.header-actions,
.filter-panel,
.summary,
.card-head,
.info-row,
.pagination,
.action-row,
.meta-group {
  display: flex;
  gap: 12px;
}

.page-header,
.summary,
.card-head,
.info-row {
  justify-content: space-between;
}

.page-header {
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0 0 8px;
  color: #d32f2f;
}

.page-header p {
  margin: 0;
  color: #666;
}

.filter-panel {
  flex-wrap: wrap;
  padding: 16px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  margin-bottom: 16px;
}

.filter-panel input,
.filter-panel select {
  min-width: 150px;
  border: 1px solid #ddd;
  border-radius: 10px;
  padding: 10px 12px;
}

.summary {
  align-items: center;
  margin-bottom: 16px;
}

.record-list {
  display: grid;
  gap: 16px;
}

.record-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.meta-group {
  flex-wrap: wrap;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
}

.label {
  min-width: 88px;
  color: #666;
}

.compare-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.snapshot-panel {
  background: #fafafa;
  border-radius: 12px;
  padding: 14px;
}

.snapshot-panel h3 {
  margin: 0 0 12px;
  font-size: 16px;
}

.snapshot-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 6px 0;
  border-bottom: 1px solid #eee;
}

.snapshot-row:last-child {
  border-bottom: none;
}

.after-value {
  color: #1976d2;
  font-weight: 600;
}

.attachment-row {
  align-items: flex-start;
  margin-top: 12px;
}

.attachment-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.attachment-item {
  width: 120px;
  color: #333;
  text-decoration: none;
}

.attachment-item img,
.file-thumb {
  width: 120px;
  height: 90px;
  object-fit: cover;
  border-radius: 10px;
  border: 1px solid #e5e5e5;
  background: #f5f5f5;
}

.file-thumb {
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 8px;
  font-size: 12px;
}

.status-tag {
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 700;
}

.status-tag.pending {
  background: #fff4e5;
  color: #d17b00;
}

.status-tag.approved {
  background: #e8f5e9;
  color: #2e7d32;
}

.status-tag.rejected {
  background: #fdecea;
  color: #c62828;
}

.status-tag.withdrawn {
  background: #eceff1;
  color: #546e7a;
}

.approve-btn,
.reject-btn,
.export-btn,
.back-btn,
.query-btn,
.reset-btn,
.page-btn {
  border: none;
  border-radius: 10px;
  cursor: pointer;
  padding: 10px 16px;
}

.approve-btn,
.query-btn,
.export-btn {
  background: #d32f2f;
  color: #fff;
}

.reject-btn {
  background: #616161;
  color: #fff;
}

.back-btn,
.reset-btn,
.page-btn {
  background: #f3f4f6;
  color: #333;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.reject-text {
  color: #c62828;
}

.pagination {
  justify-content: center;
  margin-top: 20px;
}

.empty-state {
  background: #fff;
  border-radius: 16px;
  padding: 48px 24px;
  text-align: center;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

@media (max-width: 768px) {
  .page-header,
  .summary,
  .card-head,
  .info-row {
    flex-direction: column;
    align-items: flex-start;
  }

  .compare-grid {
    grid-template-columns: 1fr;
  }
}
</style>
