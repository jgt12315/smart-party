<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1>修改申请记录</h1>
        <p>查看历史申请、审核状态与处理结果</p>
      </div>
      <div class="header-actions">
        <button class="primary-btn" @click="$router.push('/user-member-info?edit=1')">新建修改申请</button>
        <button class="back-btn" @click="$router.push('/user-member-info')">返回个人信息</button>
      </div>
    </div>

    <div class="summary-bar">
      <span>共 {{ total }} 条记录</span>
      <span>当前第 {{ page + 1 }} / {{ totalPages }} 页</span>
    </div>

    <div v-if="records.length" class="record-list">
      <div v-for="record in records" :key="record.id" class="record-card">
        <div class="record-head">
          <div class="record-basic">
            <span class="record-id">申请单号：{{ record.id }}</span>
            <span>{{ formatDate(record.applyTime) }}</span>
          </div>
          <span :class="['status-tag', statusClass(record.status)]">{{ statusText(record.status) }}</span>
        </div>

        <div class="record-row">
          <span class="row-label">修改字段</span>
          <span>{{ record.modifiedFields.map(fieldLabel).join('、') || '无' }}</span>
        </div>

        <div class="compare-grid">
          <div class="compare-block">
            <h3>修改前</h3>
            <div v-for="(value, key) in record.beforeData" :key="`${record.id}-before-${key}`" class="compare-item">
              <span>{{ fieldLabel(key) }}</span>
              <span>{{ value || '-' }}</span>
            </div>
          </div>
          <div class="compare-block">
            <h3>修改后</h3>
            <div v-for="(value, key) in record.afterData" :key="`${record.id}-after-${key}`" class="compare-item">
              <span>{{ fieldLabel(key) }}</span>
              <span class="highlight">{{ value || '-' }}</span>
            </div>
          </div>
        </div>

        <div class="record-row">
          <span class="row-label">申请理由</span>
          <span>{{ record.reason || '-' }}</span>
        </div>

        <div v-if="record.rejectReason" class="record-row">
          <span class="row-label">驳回原因</span>
          <span class="reject-text">{{ record.rejectReason }}</span>
        </div>

        <div v-if="record.reviewTime" class="record-row">
          <span class="row-label">审核时间</span>
          <span>{{ formatDate(record.reviewTime) }}</span>
        </div>

        <div v-if="record.attachments.length" class="record-row attachment-row">
          <span class="row-label">附件材料</span>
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
              <div v-else class="file-box">{{ item.name }}</div>
              <span>{{ item.name }}</span>
            </a>
          </div>
        </div>

        <div v-if="record.status === 'PENDING'" class="action-row">
          <button class="withdraw-btn" @click="withdraw(record.id)">撤回待审核申请</button>
        </div>
      </div>
    </div>

    <div v-else class="empty-state">
      <p>暂无修改申请记录</p>
      <button class="primary-btn" @click="$router.push('/user-member-info?edit=1')">立即申请修改</button>
    </div>

    <div v-if="records.length" class="pagination">
      <button class="page-btn" :disabled="page === 0" @click="changePage(page - 1)">上一页</button>
      <button class="page-btn" :disabled="page + 1 >= totalPages" @click="changePage(page + 1)">下一页</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UserModifyApplications',
  data() {
    return {
      records: [],
      page: 0,
      size: 6,
      total: 0
    }
  },
  computed: {
    totalPages() {
      return Math.max(Math.ceil(this.total / this.size), 1)
    }
  },
  methods: {
    authHeader() {
      const token = sessionStorage.getItem('token') || ''
      return token ? { Authorization: 'Bearer ' + token } : {}
    },
    async loadRecords(targetPage = 0) {
      const params = new URLSearchParams({
        page: String(targetPage),
        size: String(this.size)
      })
      const response = await fetch(`/api/profile/applications?${params.toString()}`, {
        headers: this.authHeader()
      })
      if (!response.ok) {
        alert('加载申请记录失败')
        return
      }
      const data = await response.json()
      this.records = data.content || []
      this.total = data.totalElements || 0
      this.page = data.number || 0
    },
    async withdraw(id) {
      if (!confirm('确定撤回该待审核申请吗？')) return
      const response = await fetch(`/api/profile/applications/${id}/withdraw`, {
        method: 'POST',
        headers: this.authHeader()
      })
      if (!response.ok) {
        const error = await response.json().catch(() => ({}))
        alert(error.message || '撤回失败')
        return
      }
      await this.loadRecords(this.page)
    },
    changePage(targetPage) {
      this.loadRecords(targetPage)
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
    this.loadRecords()
  }
}
</script>

<style scoped>
.page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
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

.header-actions,
.summary-bar,
.pagination,
.action-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.summary-bar {
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.06);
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

.record-head,
.record-basic,
.record-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
}

.record-head {
  margin-bottom: 16px;
}

.record-basic {
  flex-wrap: wrap;
}

.record-id {
  font-weight: 700;
}

.row-label {
  min-width: 90px;
  color: #666;
}

.record-row {
  margin-top: 12px;
  align-items: flex-start;
}

.compare-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.compare-block {
  background: #fafafa;
  border-radius: 12px;
  padding: 14px;
}

.compare-block h3 {
  margin: 0 0 12px;
  font-size: 16px;
}

.compare-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 6px 0;
  border-bottom: 1px solid #eee;
}

.compare-item:last-child {
  border-bottom: 0;
}

.highlight {
  color: #1976d2;
  font-weight: 600;
}

.reject-text {
  color: #d32f2f;
}

.attachment-row {
  align-items: flex-start;
}

.attachment-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.attachment-item {
  width: 120px;
  text-decoration: none;
  color: #333;
}

.attachment-item img,
.file-box {
  width: 120px;
  height: 90px;
  border-radius: 10px;
  object-fit: cover;
  background: #f5f5f5;
  border: 1px solid #e5e5e5;
}

.file-box {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px;
  text-align: center;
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

.primary-btn,
.back-btn,
.page-btn,
.withdraw-btn {
  border: none;
  border-radius: 10px;
  cursor: pointer;
  padding: 10px 16px;
}

.primary-btn,
.withdraw-btn {
  background: #d32f2f;
  color: #fff;
}

.back-btn,
.page-btn {
  background: #f3f4f6;
  color: #333;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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
  .record-head,
  .record-row,
  .summary-bar {
    flex-direction: column;
    align-items: flex-start;
  }

  .compare-grid {
    grid-template-columns: 1fr;
  }
}
</style>
