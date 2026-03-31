<template>
  <div class="material-audit-container">
    <div class="audit-header">
      <h1>党建材料审核</h1>
      <button class="back-btn" @click="goBack">返回首页</button>
    </div>

    <div class="audit-content">
      <!-- 支部选择 -->
      <div class="branch-selection">
        <h2>党支部选择</h2>
        <div class="branch-list">
          <div 
            v-for="branch in branchList" 
            :key="branch.id"
            :class="['branch-item', { active: selectedBranch?.id === branch.id }]"
            @click="selectBranch(branch)"
          >
            <h3>{{ branch.name }}</h3>
            <p>待审核：{{ branch.pendingCount }} 人</p>
          </div>
        </div>
      </div>

      <!-- 材料列表 -->
      <div class="material-list">
        <h2 v-if="selectedBranch">{{ selectedBranch.name }} - 待审核人员</h2>
        <h2 v-else>待审核人员列表</h2>
        <div class="list-container">
          <div 
            v-for="material in filteredMaterialList" 
            :key="material.id"
            :class="['material-item', { active: selectedMaterial?.id === material.id }]"
            @click="selectMaterial(material)"
          >
            <div class="material-info">
              <h3>{{ material.title }}</h3>
              <p>提交人：{{ material.submitter }}</p>
              <p>所属支部：{{ material.branch }}</p>
              <p>提交时间：{{ material.submitTime }}</p>
              <div v-if="material.aiCheckStatus" class="ai-status">
                <span v-if="material.aiCheckStatus === 'CHECKING'" class="ai-tag checking">AI检测中...</span>
                <span v-else-if="material.aiCheckStatus === 'FAILED'" class="ai-tag failed">检测失败</span>
                <span v-else-if="material.aiCheckStatus === 'DONE'" :class="['ai-tag', getAiRiskLevel(material.aiRate)]">
                  AI率: {{ material.aiRate }}%
                </span>
              </div>
              <span :class="['status', material.status]">{{ getStatusText(material.status) }}</span>
            </div>
          </div>
          <div v-if="filteredMaterialList.length === 0" class="empty-state">
            <p>暂无待审核材料</p>
          </div>
        </div>
      </div>

      <!-- 审核区域 -->
      <div class="audit-panel">
        <div v-if="selectedMaterial" class="audit-details">
          <div class="material-preview">
            <h3>材料预览 - {{ selectedMaterial.title }}</h3>
            <div class="preview-content">
              <template v-if="selectedMaterial && selectedMaterial.fileUrl">
                <img 
                  v-if="isImage(selectedMaterial.fileUrl)" 
                  :src="selectedMaterial.fileUrl" 
                  alt="材料预览" 
                  class="preview-image"
                >
                <iframe 
                  v-else-if="isPdf(selectedMaterial.fileUrl)" 
                  :src="selectedMaterial.fileUrl" 
                  class="preview-iframe"
                  title="PDF预览"
                ></iframe>
                <div v-else class="preview-fallback">
                  <p>此文件暂不支持在线预览，请下载后查看</p>
                  <a :href="selectedMaterial.fileUrl" target="_blank" rel="noopener" class="download-link">下载文件</a>
                </div>
              </template>
              <div v-else class="material-placeholder">
                <p>📄 材料电子版预览区域</p>
                <p>请选择左侧待审核材料进行预览</p>
              </div>
            </div>
            <div class="preview-actions" v-if="selectedMaterial && selectedMaterial.fileUrl">
              <a :href="selectedMaterial.fileUrl" target="_blank" rel="noopener" class="download-link">在新窗口打开</a>
            </div>
            
            <div v-if="selectedMaterial && selectedMaterial.aiCheckStatus === 'DONE'" class="ai-report">
              <h4>🤖 AI 检测报告</h4>
              <div class="ai-score-bar">
                <div class="ai-score-fill" :style="{ width: selectedMaterial.aiRate + '%', background: getAiColor(selectedMaterial.aiRate) }"></div>
              </div>
              <p>
                AI生成概率：<strong>{{ selectedMaterial.aiRate }}%</strong> 
                <span v-if="selectedMaterial.aiRate > 50" style="color: red; margin-left: 10px;">(高风险)</span>
                <span v-else-if="selectedMaterial.aiRate > 20" style="color: orange; margin-left: 10px;">(中风险)</span>
                <span v-else style="color: green; margin-left: 10px;">(低风险)</span>
              </p>
              <p class="ai-tip" v-if="selectedMaterial.aiRate > 20">建议结合内容质量酌情扣分</p>
            </div>
          </div>

          <div class="audit-form">
            <h3>审核意见</h3>
            <div class="form-group">
              <label>评分</label>
              <div class="score-input">
                <input 
                  type="number" 
                  v-model="auditData.score" 
                  min="0" 
                  max="100" 
                  placeholder="请输入分数(0-100)"
                >
                <span>分</span>
              </div>
            </div>

            <div class="form-group">
              <label>审核结果</label>
              <div class="result-buttons">
                <button 
                  :class="['result-btn', 'pass', { active: auditData.result === 'pass' }]"
                  @click="setResult('pass')"
                >
                  通过
                </button>
                <button 
                  :class="['result-btn', 'reject', { active: auditData.result === 'reject' }]"
                  @click="setResult('reject')"
                >
                  不通过
                </button>
              </div>
            </div>

            <div class="form-group">
              <label>评语</label>
              <textarea 
                v-model="auditData.comment" 
                placeholder="请输入审核评语..."
                rows="4"
              ></textarea>
            </div>

            <div class="audit-actions">
              <button class="submit-btn" @click="submitAudit" :disabled="!canSubmit">
                提交审核
              </button>
              <button class="reset-btn" @click="resetForm">重置</button>
            </div>
          </div>
        </div>

        <div v-else class="no-selection">
          <p v-if="selectedBranch">请选择 {{ selectedBranch.name }} 的人员进行审核</p>
          <p v-else>请先选择党支部，然后选择要审核的人员</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MaterialAudit',
  data() {
    return {
      selectedBranch: null,
      selectedMaterial: null,
      auditData: {
        score: null,
        result: '',
        comment: ''
      },
      branchList: [],
      materialList: []
    }
  },
  computed: {
    filteredMaterialList() {
      if (!this.selectedBranch) {
        return this.materialList
      }
      return this.materialList.filter(material => 
        material.branch === this.selectedBranch.name && (material.status === '待审' || material.status === '待审核')
      )
    },
    canSubmit() {
      return this.auditData.score !== null && 
             this.auditData.result !== '' && 
             this.auditData.comment.trim() !== ''
    }
  },
  methods: {
    selectBranch(branch) {
      this.selectedBranch = branch
      this.selectedMaterial = null
      this.resetForm()
    },
    selectMaterial(material) {
      this.selectedMaterial = material
      this.resetForm()
    },
    setResult(result) {
      this.auditData.result = result
    },
    async submitAudit() {
      if (!this.canSubmit) {
        alert('请填写完整的审核信息')
        return
      }
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
        const id = this.selectedMaterial.id
        if (this.auditData.result === 'pass') {
          const resp = await fetch(`/api/materials/${id}/approve`, { method: 'POST', headers, body: JSON.stringify({ score: Number(this.auditData.score || 0), comment: this.auditData.comment || '' }) })
          if (!resp.ok) { 
            const err = await resp.json().catch(() => ({}))
            console.error('Approve failed:', err)
            alert('审核提交失败: ' + (err.message || '未知错误')); 
            return 
          }
        } else {
          const resp = await fetch(`/api/materials/${id}/reject`, { method: 'POST', headers, body: JSON.stringify({ comment: this.auditData.comment || '' }) })
          if (!resp.ok) { 
            const err = await resp.json().catch(() => ({}))
            console.error('Reject failed:', err)
            alert('审核提交失败: ' + (err.message || '未知错误')); 
            return 
          }
        }
        await this.loadPending()
        alert('审核提交成功！')
        this.resetForm()
        this.selectedMaterial = null
      } catch (e) { 
        console.error('Submit error:', e)
        alert('审核提交失败') 
      }
    },
    resetForm() {
      this.auditData = {
        score: null,
        result: '',
        comment: ''
      }
    },
    goBack() {
      this.$router.push('/indexAdministrer')
    },
    getStatusText(status) {
      const statusMap = {
        待审: '待审核',
        通过: '已通过',
        不通过: '未通过'
      }
      return statusMap[status] || status
    },
    async loadPending() {
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { Authorization: 'Bearer ' + t } : {}
        const resp = await fetch('/api/materials/pending', { headers })
        if (!resp.ok) {
          try {
            const cached = localStorage.getItem('cached_materials')
            if (cached) this.materialList = JSON.parse(cached)
          } catch (_) {}
          return
        }
        const list = await resp.json()
        const materials = Array.isArray(list) ? list : []
        const enriched = []
        for (const m of materials) {
          const raw = m.url || ''
          const fileUrl = raw ? (raw.startsWith('/api/') ? raw : ('/api/public/files/' + raw)) : ''
          enriched.push({
            id: m.id,
            title: m.type,
            submitter: m.username,
            branch: m.branch || '-',
            submitTime: new Date(m.createdAt || Date.now()).toLocaleString('zh-CN'),
            status: m.status,
            fileUrl,
            aiRate: m.aiRate || 0,
            aiCheckStatus: m.aiCheckStatus || ''
          })
        }
        this.materialList = enriched
        try { localStorage.setItem('cached_materials', JSON.stringify(enriched)) } catch (_) {}
        this.branchList = this.buildBranchList(this.materialList)
      } catch (_) {
        try {
          const cached = localStorage.getItem('cached_materials')
          if (cached) this.materialList = JSON.parse(cached)
        } catch (_) {}
      }
    },
    buildBranchList(list) {
      // Define all branches to ensure completeness
      const allBranches = [
        '计算机学生党支部',
        '软件工程学生第一党支部',
        '软件工程学生第二党支部',
        '网络（安全）学生党支部',
        '数据挖掘实验室学生党支部',
        '研究生党支部'
      ]
      
      const map = new Map()
      // Initialize all branches with 0 count
      allBranches.forEach(b => map.set(b, 0))
      
      // Update counts based on actual data
      list.forEach(m => {
        const name = m.branch
        if (name) {
          const prev = map.get(name) || 0
          map.set(name, prev + 1)
        }
      })
      
      return Array.from(map.entries()).map(([name, count], idx) => ({ id: idx+1, name, pendingCount: count }))
    },
    isImage(url) { return /(\.png|\.jpg|\.jpeg)$/i.test(url) },
    isPdf(url) { return /(\.pdf)$/i.test(url) },
    getAiRiskLevel(rate) {
      if (rate > 50) return 'high-risk'
      if (rate > 20) return 'medium-risk'
      return 'low-risk'
    },
    getAiColor(rate) {
      if (rate > 50) return '#f44336'
      if (rate > 20) return '#ff9800'
      return '#4caf50'
    }
  }
  ,
  mounted() {
    this.loadPending()
  }
}
</script>

<style scoped>
.material-audit-container {
  min-height: 75vh;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  font-family: 'Arial', sans-serif;
  min-width: 140vh;
}

.audit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.audit-header h1 {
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

.audit-content {
  display: grid;
  grid-template-columns: 250px 300px 1fr;
  gap: 20px;
  height: calc(100vh - 150px);
}

.branch-selection h2 {
  color: #333;
  margin-bottom: 20px;
}

.branch-list {
  background: white;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  max-height: 500px;
  overflow-y: auto;
  min-height: 77vh;
}

.branch-item {
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 6px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.branch-item:hover {
  border-color: #d32f2f;
  background: #f9f9f9;
}

.branch-item.active {
  border-color: #d32f2f;
  background: #fff5f5;
}

.branch-item h3 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 1rem;
}

.branch-item p {
  margin: 4px 0;
  color: #666;
  font-size: 0.9rem;
}

.material-list h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 1.05rem;
}

.list-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  max-height: 600px;
  overflow-y: auto;
  min-height: 78vh;
}

.material-item {
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 6px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.material-item:hover {
  border-color: #d32f2f;
  background: #f9f9f9;
}

.material-item.active {
  border-color: #d32f2f;
  background: #fff5f5;
}

.material-info h3 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 1rem;
}

.material-info p {
  margin: 4px 0;
  color: #666;
  font-size: 0.9rem;
}

.ai-status {
  margin: 5px 0;
}

.ai-tag {
  display: inline-block;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.75rem;
  color: white;
}

.ai-tag.checking { background: #2196f3; }
.ai-tag.failed { background: #9e9e9e; }
.ai-tag.high-risk { background: #f44336; }
.ai-tag.medium-risk { background: #ff9800; }
.ai-tag.low-risk { background: #4caf50; }

.ai-report {
  margin-top: 20px;
  padding: 15px;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 6px;
}

.ai-score-bar {
  height: 8px;
  background: #eee;
  border-radius: 4px;
  margin: 10px 0;
  overflow: hidden;
}

.ai-score-fill {
  height: 100%;
  transition: width 0.5s;
}

.ai-tip {
  font-size: 0.85rem;
  color: #666;
  margin-top: 5px;
}

.status {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 0.8rem;
  margin-top: 5px;
}

.status.pending {
  background: #ffeb3b;
  color: #333;
}

.status.reviewed {
  background: #4caf50;
  color: white;
}

.empty-state {
  text-align: center;
  color: #666;
  padding: 40px 20px;
}

.audit-panel {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.audit-details {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.material-preview h3,
.audit-form h3 {
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.preview-content {
  border: 1px solid #ddd;
  border-radius: 6px;
  padding: 40px;
  text-align: center;
  background: #f9f9f9;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.preview-image { max-width: 100%; max-height: 520px; object-fit: contain; }
.preview-iframe { width: 100%; height: 520px; border: none; }
.preview-fallback { color: #666; }
.download-link { color: #1677ff; text-decoration: none; }

.material-placeholder {
  color: #666;
}

.material-placeholder p {
  margin: 10px 0;
}

.audit-form {
  flex: 1;
}

.form-group {
  margin-bottom: 25px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: bold;
}

.score-input {
  display: flex;
  align-items: center;
  gap: 10px;
}

.score-input input {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 120px;
}

.result-buttons {
  display: flex;
  gap: 15px;
}

.result-btn {
  padding: 12px 24px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.result-btn.pass.active {
  background: #4caf50;
  color: white;
  border-color: #4caf50;
}

.result-btn.reject.active {
  background: #f44336;
  color: white;
  border-color: #f44336;
}

.result-btn:hover:not(.active) {
  border-color: #d32f2f;
}

textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  resize: vertical;
  font-family: inherit;
}

.audit-actions {
  display: flex;
  gap: 15px;
  margin-top: 30px;
}

.submit-btn {
  padding: 12px 30px;
  background: #d32f2f;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.submit-btn:not(:disabled):hover {
  background: #b71c1c;
}

.reset-btn {
  padding: 12px 30px;
  background: #f5f5f5;
  color: #333;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.reset-btn:hover {
  background: #e0e0e0;
}

.no-selection {
  text-align: center;
  color: #666;
  padding: 60px 20px;
}

@media (max-width: 1024px) {
  .audit-content {
    grid-template-columns: 1fr;
    height: auto;
  }
  
  .list-container {
    max-height: 300px;
  }
}
</style>
