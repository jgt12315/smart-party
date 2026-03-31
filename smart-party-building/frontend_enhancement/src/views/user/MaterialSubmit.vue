<template>
  <div class="material-submit-container">
    <div class="submit-header">
      <h1>党建材料提交</h1>
      <button class="back-btn" @click="goBack">返回首页</button>
    </div>

    <div class="submit-content">
      <!-- 材料类型选择 -->
      <div class="material-type-section">
        <h2>选择材料类型</h2>
        <div class="type-grid">
          <div 
            v-for="type in materialTypes" 
            :key="type.id"
            class="type-card"
            @click="openSubmitModal(type)"
          >
            <div class="type-icon">
              <i>{{ type.icon }}</i>
            </div>
            <h3>{{ type.name }}</h3>
            <p>{{ type.description }}</p>
            <div class="submit-count">
              <!-- 已提交 {{ getSubmitCount(type.name) }} 次 -->
            </div>
          </div>
        </div>
      </div>

      <!-- 提交历史 -->
      <div class="submit-history-section">
        <h2>提交历史</h2>
        <div class="history-list">
          <div v-for="record in submitHistory" :key="record.id" class="history-item">
            <div class="history-header">
              <div class="material-info">
                <span class="material-title">{{ record.title }}</span>
                <span class="material-type">{{ record.type }}</span>
              </div>
              <span :class="['status-badge', record.status]">
                {{ getStatusText(record.status) }}
              </span>
            </div>
            <div class="history-details">
              <span class="submit-time">提交时间：{{ record.submitTime }}</span>
              <span class="review-time" v-if="record.reviewTime">审核时间：{{ record.reviewTime }}</span>
            </div>
            <div v-if="record.feedback" class="feedback">
              <strong>审核反馈：</strong>{{ record.feedback }}
            </div>
            <div v-if="record.files && record.files.length > 0" class="file-attachments">
              <strong>附件：</strong>
              <span v-for="(file, index) in record.files" :key="index" class="file-tag">
                {{ file.name }}
              </span>
            </div>
          </div>
        </div>
        
        <div v-if="submitHistory.length === 0" class="no-history">
          <p>暂无提交记录</p>
        </div>
      </div>
    </div>

    <!-- 提交材料弹窗 -->
    <div v-if="showSubmitModal" class="modal-overlay" @click="closeSubmitModal">
      <div class="modal-content submit-modal" @click.stop>
        <div class="modal-header">
          <h3>提交{{ currentMaterialType?.name }}</h3>
          <button class="close-btn" @click="closeSubmitModal">×</button>
        </div>
        
        <div class="modal-body">
          <!-- 用户信息展示 -->
          <div class="user-info-display">
            <h4>个人信息</h4>
            <div class="info-grid">
              <div class="info-item">
                <label>姓名：</label>
                <span>{{ userInfo.name }}</span>
              </div>
              <div class="info-item">
                <label>学号：</label>
                <span>{{ userInfo.studentId }}</span>
              </div>
              <div class="info-item">
                <label>所属支部：</label>
                <span>{{ userInfo.branch }}</span>
              </div>
              <div class="info-item">
                <label>当前阶段：</label>
                <span>{{ userInfo.stage }}</span>
              </div>
            </div>
          </div>

          <!-- 材料表单 -->
          <div class="material-form">
            <div class="form-group">
              <label>材料标题</label>
              <input 
                type="text" 
                v-model="submitForm.title" 
                placeholder="请输入材料标题"
                class="form-input"
              >
            </div>
            
            <div class="form-group">
              <label>材料内容</label>
              <textarea 
                v-model="submitForm.content" 
                placeholder="请输入材料详细内容..."
                rows="6"
                class="form-textarea"
              ></textarea>
            </div>

            <!-- 文件上传 -->
            <div class="form-group">
              <label>附件上传</label>
              <div class="upload-area" @click="triggerFileInput" @drop="handleDrop" @dragover.prevent>
                <div class="upload-placeholder">
                  <i class="upload-icon">📎</i>
                  <p>点击或拖拽文件到此处上传</p>
                  <p class="upload-hint">支持格式：PDF, Word, 图片 (最大 10MB)</p>
                </div>
                <input 
                  type="file" 
                  ref="fileInput" 
                  multiple 
                  accept=".pdf,.doc,.docx,image/*"
                  style="display: none" 
                  @change="handleFileSelect"
                >
              </div>
              
              <!-- 已上传文件列表 -->
              <div v-if="submitForm.files.length > 0" class="file-list">
                <div v-for="(file, index) in submitForm.files" :key="index" class="file-item">
                  <span class="file-name">{{ file.name }}</span>
                  <span class="file-size">{{ formatFileSize(file.size) }}</span>
                  <button class="remove-btn" @click="removeFile(index)">删除</button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="cancel-btn" @click="closeSubmitModal">取消</button>
          <button class="submit-btn" @click="handleSubmit" :disabled="!isFormValid">
            提交材料
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MaterialSubmit',
  data() {
    return {
      showSubmitModal: false,
      currentMaterialType: null,
      userInfo: {
        name: '',
        studentId: '',
        branch: '',
        stage: ''
      },
      submitForm: {
        title: '',
        content: '',
        files: []
      },
      materialTypes: [
        {
          id: 1,
          name: '入党申请书',
          icon: '📝',
          description: '提交入党申请材料'
        },
        {
          id: 2,
          name: '思想汇报',
          icon: '💭',
          description: '定期思想汇报材料'
        },
        {
          id: 3,
          name: '学习心得',
          icon: '📚',
          description: '理论学习心得体会'
        },
        {
          id: 4,
          name: '实践报告',
          icon: '🌟',
          description: '社会实践和志愿服务报告'
        },
        {
          id: 5,
          name: '转正申请',
          icon: '✅',
          description: '预备党员转正申请材料'
        },
        {
          id: 6,
          name: '其他材料',
          icon: '📋',
          description: '其他相关党建材料'
        }
      ],
      submitHistory: [
        // 模拟数据
        {
          id: 1,
          title: '2024年第一季度思想汇报',
          type: '思想汇报',
          submitTime: '2024-03-15 14:30:00',
          reviewTime: '2024-03-18 09:20:00',
          status: 'approved',
          feedback: '思想汇报内容详实，认识深刻，同意通过。',
          files: [
            { name: '思想汇报.pdf', size: 1024000 }
          ]
        },
        {
          id: 2,
          title: '入党申请书',
          type: '入党申请书',
          submitTime: '2024-01-10 09:15:00',
          reviewTime: '2024-01-12 14:30:00',
          status: 'approved',
          feedback: '入党动机端正，材料完整，已接收。',
          files: [
            { name: '入党申请书.doc', size: 512000 }
          ]
        },
        {
          id: 3,
          title: '社区志愿服务报告',
          type: '实践报告',
          submitTime: '2024-02-20 16:45:00',
          reviewTime: '2024-02-22 11:15:00',
          status: 'rejected',
          feedback: '报告内容不够详细，请补充具体活动过程和心得体会。',
          files: [
            { name: '志愿服务照片1.jpg', size: 2048000 },
            { name: '志愿服务报告.pdf', size: 1536000 }
          ]
        }
      ]
    }
  },
  computed: {
    isFormValid() {
      return this.submitForm.title.trim() && this.submitForm.content.trim()
    }
  },
  methods: {
    openSubmitModal(type) {
      this.currentMaterialType = type
      this.showSubmitModal = true
      this.resetForm()
    },
    
    closeSubmitModal() {
      this.showSubmitModal = false
      this.currentMaterialType = null
      this.resetForm()
    },
    
    resetForm() {
      this.submitForm = {
        title: '',
        content: '',
        files: []
      }
    },
    
    triggerFileInput() {
      this.$refs.fileInput.click()
    },
    
    handleFileSelect(event) {
      const files = Array.from(event.target.files)
      this.processFiles(files)
    },
    
    handleDrop(event) {
      event.preventDefault()
      const files = Array.from(event.dataTransfer.files)
      this.processFiles(files)
    },
    
    processFiles(files) {
      files.forEach(file => {
        // 检查文件大小（10MB限制）
        if (file.size > 10 * 1024 * 1024) {
          alert(`文件 ${file.name} 超过10MB限制，请重新选择`)
          return
        }
        
        // 检查文件类型
        const allowedTypes = [
          'application/pdf',
          'application/msword',
          'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
          'image/jpeg',
          'image/png',
          'image/gif'
        ]
        
        if (!allowedTypes.includes(file.type)) {
          alert(`文件 ${file.name} 格式不支持，请选择PDF、Word或图片文件`)
          return
        }
        
        this.submitForm.files.push(file)
      })
      
      // 清空文件输入，以便再次选择同一文件
      this.$refs.fileInput.value = ''
    },
    
    removeFile(index) {
      this.submitForm.files.splice(index, 1)
    },
    
    formatFileSize(bytes) {
      if (bytes === 0) return '0 Bytes'
      const k = 1024
      const sizes = ['Bytes', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    },
    
    getStatusText(status) {
      const statusMap = {
        pending: '审核中',
        approved: '已通过',
        rejected: '未通过'
      }
      return statusMap[status] || status
    },
    
    getSubmitCount(typeName) {
      return this.submitHistory.filter(record => record.type === typeName).length
    },
    
    async handleSubmit() {
      if (!this.isFormValid) {
        alert('请填写材料标题和内容')
        return
      }
      
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { Authorization: 'Bearer ' + t } : {}
        const file = this.submitForm.files[0]
        if (!file) { alert('请至少选择一个附件'); return }
        const fd = new FormData()
        fd.append('type', this.currentMaterialType.name)
        fd.append('file', file)
        const resp = await fetch('/api/materials/upload', { method: 'POST', headers, body: fd })
        if (!resp.ok) { const msg = await resp.text(); alert(msg || '提交失败'); return }
        const data = await resp.json()
        this.submitHistory.unshift({
          id: data.id,
          title: this.submitForm.title,
          type: this.currentMaterialType.name,
          submitTime: new Date().toLocaleString('zh-CN'),
          status: '审核中',
          feedback: '',
          files: [{ name: file.name, size: file.size, url: data.fileUrl || '' }]
        })
        alert('材料提交成功！请等待审核。')
        this.closeSubmitModal()
        
      } catch (error) {
        alert('材料提交失败，请重试')
      }
    },
    
    goBack() {
      this.$router.push('/indexUser')
    }
  },
  mounted() {
    const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
    const headers = t ? { Authorization: 'Bearer ' + t } : {}
    fetch('/api/profile/me', { headers })
      .then(r => r.ok ? r.json() : null)
      .then(d => {
        if (d) {
          this.userInfo = { name: d.name || '', studentId: d.username || '', branch: d.branch || '', stage: d.politic || '' }
          try { localStorage.setItem('cached_profile_me', JSON.stringify(this.userInfo)) } catch (_) {}
        } else {
          const cached = localStorage.getItem('cached_profile_me')
          if (cached) this.userInfo = JSON.parse(cached)
        }
      })
    fetch('/api/materials/my', { headers })
      .then(r => r.ok ? r.json() : [])
      .then(list => { 
        if (Array.isArray(list)) { 
          this.submitHistory = list.map(m => ({ id: m.id, title: m.type, type: m.type, submitTime: new Date(m.createdAt || Date.now()).toLocaleString('zh-CN'), status: m.status === '待审' ? '审核中' : (m.status === '通过' ? '已通过' : '未通过'), feedback: m.comment || '', files: (m.fileUrl || m.imageUrl || m.url) ? [{ name: (m.fileUrl || m.imageUrl || m.url), size: 0, url: (m.fileUrl || m.imageUrl || m.url) }] : [] })) 
          try { localStorage.setItem('cached_submit_history', JSON.stringify(this.submitHistory)) } catch (_) {}
        } else {
          const cached = localStorage.getItem('cached_submit_history')
          if (cached) this.submitHistory = JSON.parse(cached)
        }
      })
  }
}
</script>

<style scoped>
.material-submit-container {
  min-height: 100vh;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  font-family: 'Arial', sans-serif;
}

.submit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.submit-header h1 {
  color: #d32f2f;
  margin: 0;
}

.back-btn {
  padding: 10px 20px;
  background: #d32f2f;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.back-btn:hover {
  background: #b71c1c;
}

.submit-content {
  max-width: 1200px;
  margin: 0 auto;
}

.material-type-section,
.submit-history-section {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.material-type-section h2,
.submit-history-section h2 {
  color: #333;
  margin-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 10px;
}

.type-grid {
  display: flex;
  flex-direction: row;
  gap: 16px;
  overflow-x: auto;
  padding-bottom: 8px;
  scroll-snap-type: x mandatory;
}

.type-card {
  border: 2px solid #f0f0f0;
  border-radius: 8px;
  padding: 18px 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  min-width: 240px;
  flex: 0 0 auto;
  scroll-snap-align: start;
}

.type-card:hover {
  border-color: #1976d2;
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(25, 118, 210, 0.1);
}

.type-icon {
  font-size: 2.5rem;
  margin-bottom: 15px;
}

.type-card h3 {
  color: #333;
  margin-bottom: 10px;
  font-size: 1.2rem;
}

.type-card p {
  color: #666;
  font-size: 0.9rem;
  margin-bottom: 10px;
}

.submit-count {
  color: #1976d2;
  font-size: 0.8rem;
  font-weight: bold;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.submit-modal {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding: 20px;
  border-top: 1px solid #eee;
}

/* 用户信息展示 */
.user-info-display {
  margin-bottom: 25px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 6px;
}

.user-info-display h4 {
  margin: 0 0 15px 0;
  color: #333;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 10px;
}

.info-item {
  display: flex;
  gap: 8px;
}

.info-item label {
  font-weight: bold;
  color: #666;
  min-width: 70px;
}

.info-item span {
  color: #333;
}

/* 表单样式 */
.material-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-weight: bold;
  color: #333;
  font-size: 0.9rem;
}

.form-input,
.form-textarea {
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 0.9rem;
  transition: border-color 0.3s;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: #1976d2;
}

.form-textarea {
  resize: vertical;
  min-height: 120px;
}

/* 文件上传样式 */
.upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-area:hover {
  border-color: #1976d2;
  background: #f8f9fa;
}

.upload-placeholder {
  color: #666;
}

.upload-icon {
  font-size: 2rem;
  display: block;
  margin-bottom: 10px;
}

.upload-hint {
  font-size: 0.8rem;
  color: #999;
  margin-top: 5px;
}

.file-list {
  margin-top: 15px;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 4px;
  margin-bottom: 8px;
}

.file-name {
  flex: 1;
  color: #333;
  font-size: 0.9rem;
}

.file-size {
  color: #666;
  margin: 0 15px;
  font-size: 0.8rem;
}

.remove-btn {
  padding: 4px 8px;
  background: #f44336;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 0.8rem;
}

.remove-btn:hover {
  background: #d32f2f;
}

/* 按钮样式 */
.cancel-btn,
.submit-btn {
  padding: 10px 25px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.3s;
}

.cancel-btn {
  background: #f5f5f5;
  color: #333;
}

.cancel-btn:hover {
  background: #e0e0e0;
}

.submit-btn {
  background: #1976d2;
  color: white;
}

.submit-btn:hover:not(:disabled) {
  background: #1565c0;
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

/* 历史记录样式 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.history-item {
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 20px;
  background: #fafafa;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.material-info {
  flex: 1;
}

.material-title {
  font-weight: bold;
  color: #333;
  font-size: 1.1rem;
  display: block;
  margin-bottom: 5px;
}

.material-type {
  color: #666;
  font-size: 0.9rem;
  background: #e3f2fd;
  padding: 2px 8px;
  border-radius: 12px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
  white-space: nowrap;
}

.status-badge.pending {
  background: #ffeb3b;
  color: #333;
}

.status-badge.approved {
  background: #4caf50;
  color: white;
}

.status-badge.rejected {
  background: #f44336;
  color: white;
}

.history-details {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
  color: #666;
  font-size: 0.9rem;
}

.feedback {
  padding: 10px;
  background: white;
  border-radius: 4px;
  border-left: 3px solid #1976d2;
  color: #333;
  margin-bottom: 10px;
}

.file-attachments {
  padding: 8px 12px;
  background: white;
  border-radius: 4px;
  border: 1px solid #eee;
}

.file-tag {
  background: #e3f2fd;
  color: #1976d2;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 0.8rem;
  margin-left: 8px;
}

.no-history {
  text-align: center;
  padding: 40px 20px;
  color: #666;
}

@media (max-width: 768px) {
  .submit-content { padding: 0 10px; }
  .material-type-section,
  .submit-history-section { padding: 20px; }
  .type-grid { gap: 12px; }
  .history-header { flex-direction: column; gap: 10px; }
  .history-details { flex-direction: column; gap: 5px; }
  .info-grid { grid-template-columns: 1fr; }
  .modal-footer { flex-direction: column; }
  .cancel-btn,
  .submit-btn { width: 100%; }
}
</style>
