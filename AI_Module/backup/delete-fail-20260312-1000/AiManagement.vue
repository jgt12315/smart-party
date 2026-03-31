<template>
  <div class="ai-admin-container">
    <!-- 头部导航 -->
    <div class="admin-header">
      <div class="header-left">
        <el-button @click="$router.push('/indexAdministrer')" icon="Back" circle></el-button>
        <h1>AI 智能助手管理后台</h1>
      </div>
      <div class="header-right">
        <el-tag type="success" effect="dark">系统运行中</el-tag>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row" v-loading="statsLoading">
      <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>📚 知识库总量</span>
          </div>
        </template>
        <div class="stat-value">{{ stats.kb_count || 0 }}</div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>💬 总提问次数</span>
          </div>
        </template>
        <div class="stat-value">{{ stats.total_ask || 0 }}</div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>🛡️ 今日拦截攻击</span>
          </div>
        </template>
        <div class="stat-value danger">{{ auditStats.blocked_count || 0 }}</div>
      </el-card>
      
       <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>👥 活跃用户</span>
          </div>
        </template>
        <div class="stat-value">{{ activeUsersCount || 0 }}</div>
      </el-card>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <el-tabs v-model="activeTab" type="border-card">
        
        <!-- 1. 知识库管理 -->
        <el-tab-pane label="知识库管理" name="knowledge">
          <div class="tab-actions">
            <el-button type="primary" icon="Plus" @click="openAddDialog">新增问答</el-button>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索问题..."
              prefix-icon="Search"
              style="width: 300px; margin-left: 10px"
              clearable
            />
          </div>

          <el-table :data="filteredKnowledge" style="width: 100%" stripe height="500">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="question" label="问题" show-overflow-tooltip />
            <el-table-column prop="answer" label="回答" show-overflow-tooltip />
            <el-table-column prop="category" label="分类" width="120">
              <template #default="{ row }">
                <el-tag size="small">{{ row.category || '默认' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button size="small" @click="editKb(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteKb(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 2. 遗漏问题分析 -->
        <el-tab-pane label="遗漏问题发现" name="missed">
          <el-alert
            title="以下是用户经常提问但AI无法回答的高频问题，建议录入知识库"
            type="warning"
            show-icon
            :closable="false"
            style="margin-bottom: 15px"
          />
          <el-table :data="missedQuestions" style="width: 100%" stripe>
            <el-table-column prop="user_question" label="用户提问" />
            <el-table-column prop="count" label="提问次数" width="120" sortable />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button type="success" size="small" @click="quickAdd(row.user_question)">
                  立即录入
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 3. 安全审计日志 -->
        <el-tab-pane label="安全审计" name="audit">
          <div class="tab-actions">
             <el-button type="danger" plain @click="exportBlacklist">导出高风险名单</el-button>
          </div>
          <el-table :data="auditLogs" style="width: 100%" height="500" :row-class-name="tableRowClassName">
            <el-table-column prop="timestamp" label="时间" width="180" />
            <el-table-column prop="user_role" label="用户" width="180" />
            <el-table-column prop="user_query" label="提问内容" show-overflow-tooltip />
            <el-table-column prop="result_type" label="处理结果" width="200">
              <template #default="{ row }">
                <el-tag :type="getAuditTagType(row.result_type)">{{ formatResultType(row.result_type) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 5. 数据统计图表 -->
        <el-tab-pane label="数据洞察" name="charts">
          <div class="charts-grid">
            <div class="chart-box" ref="gradeChartRef"></div>
            <div class="chart-box" ref="hotChartRef"></div>
          </div>
          
          <!-- 新增：各年级关注问题 TOP5 -->
          <div class="grade-top-list">
            <h3>🎓 各年级关注问题</h3>
            <div class="grade-list-container" v-if="stats.grade_hot_map && Object.keys(stats.grade_hot_map).length > 0">
              <el-card v-for="(questions, grade) in stats.grade_hot_map" :key="grade" class="grade-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>📌 {{ grade }}级</span>
                  </div>
                </template>
                <div v-for="(q, idx) in questions" :key="idx" class="q-item">
                  <span class="q-idx">{{ idx + 1 }}.</span>
                  <span class="q-text" :title="q.matched_question">{{ q.matched_question }}</span>
                  <span class="q-count">{{ q.count }}次</span>
                </div>
              </el-card>
            </div>
            <el-empty v-else description="暂无各年级关注问题数据" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 弹窗：新增/编辑知识库 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑问答' : '新增问答'"
      width="50%"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="问题">
          <el-input v-model="form.question" placeholder="请输入标准问题" />
        </el-form-item>
        <el-form-item label="回答">
          <el-input
            v-model="form.answer"
            type="textarea"
            :rows="5"
            placeholder="请输入AI回答的内容"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="入党流程" value="入党流程" />
            <el-option label="思想理论" value="思想理论" />
            <el-option label="规章制度" value="规章制度" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveKb">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

// --- 状态定义 ---
const activeTab = ref('knowledge')
const statsLoading = ref(false)
const stats = ref({})
const auditStats = ref({})
const knowledgeList = ref([])
const feedbackList = ref([]) // 新增
const missedQuestions = ref([])
const auditLogs = ref([])
const activeUsersCount = ref(0) // 模拟数据
const searchKeyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({ id: null, question: '', answer: '', category: '入党流程' })

const gradeChartRef = ref(null)
const hotChartRef = ref(null)

// --- 计算属性 ---
const filteredKnowledge = computed(() => {
  if (!searchKeyword.value) return knowledgeList.value
  return knowledgeList.value.filter(item => 
    item.question.includes(searchKeyword.value) || 
    item.answer.includes(searchKeyword.value)
  )
})

// --- API 方法 (使用 fetch 封装) ---
const getToken = () => sessionStorage.getItem('token') || ''
const authHeaders = () => ({ 'Authorization': 'Bearer ' + getToken(), 'Content-Type': 'application/json' })

const fetchStats = async () => {
  statsLoading.value = true
  try {
    const res = await fetch('/api/admin/ai/stats', { headers: authHeaders() })
    if (res.ok) {
      const data = await res.json()
      stats.value = data
      renderCharts(data)
    }
  } catch (e) {
    console.error(e)
  } finally {
    statsLoading.value = false
  }
}

const fetchKnowledge = async () => {
  try {
    const res = await fetch('/api/admin/ai/knowledge', { headers: authHeaders() })
    if (res.ok) knowledgeList.value = await res.json()
  } catch (e) {}
}

const fetchFeedback = async () => { // 新增
  try {
    const res = await fetch('/api/admin/ai/feedback', { headers: authHeaders() })
    if (res.ok) feedbackList.value = await res.json()
  } catch (e) {}
}

const fetchMissed = async () => {
  try {
    const res = await fetch('/api/admin/ai/missed', { headers: authHeaders() })
    if (res.ok) missedQuestions.value = await res.json()
  } catch (e) {}
}

const fetchAudit = async () => {
  try {
    const res = await fetch('/api/admin/ai/audit', { headers: authHeaders() })
    if (res.ok) {
        const data = await res.json()
        auditLogs.value = data.logs || []
        auditStats.value.blocked_count = data.risk_users_count || 0
    }
  } catch (e) {}
}

// --- 业务逻辑 ---
const openAddDialog = () => {
  isEdit.value = false
  form.value = { id: null, question: '', answer: '', category: '入党流程' }
  dialogVisible.value = true
}

const editKb = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const deleteKb = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条知识吗？', '提示', { type: 'warning' })
    const res = await fetch(`/api/admin/ai/knowledge/${id}`, { 
      method: 'DELETE', 
      headers: authHeaders() 
    })
    const data = await res.json()
    if (data.success) {
      ElMessage.success('删除成功')
      fetchKnowledge()
      fetchStats() // 更新总数
    } else {
        ElMessage.error(data.msg || '删除失败')
    }
  } catch (e) {
      if (e !== 'cancel') {
          ElMessage.error('网络错误')
      }
  }
}

const saveKb = async () => {
  if (!form.value.question || !form.value.answer) {
    ElMessage.warning('请填写完整')
    return
  }
  const url = '/api/admin/ai/knowledge'
  const method = isEdit.value ? 'PUT' : 'POST'
  
  // 构造完整的 payload，确保字段齐全
  const payload = {
    id: form.value.id,
    question: form.value.question,
    answer: form.value.answer,
    category: form.value.category || '默认',
    source: form.value.source || '人工录入',
    tags: form.value.tags || '',
    similar_questions: form.value.similar_questions || ''
  }

  try {
    const res = await fetch(url, {
      method,
      headers: authHeaders(),
      body: JSON.stringify(payload)
    })
    const data = await res.json()
    if (data.success) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      fetchKnowledge()
      fetchStats()
    } else {
      ElMessage.error(data.msg || '保存失败')
    }
  } catch (e) {
    ElMessage.error('网络错误')
  }
}

const quickAdd = (question) => {
  openAddDialog()
  form.value.question = question
}

const exportBlacklist = async () => {
  try {
    const res = await fetch('/api/admin/ai/export-blacklist', {
      method: 'GET',
      headers: authHeaders()
    })
    
    if (res.ok) {
        // 检查 Content-Type，如果返回的是 json (错误信息)，则解析并提示
        const contentType = res.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            const errorData = await res.json();
            ElMessage.warning(errorData.message || '导出失败');
            return;
        }

      const blob = await res.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = 'risk_users.csv'
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
      ElMessage.success('导出成功')
    } else {
      ElMessage.error('导出失败，请稍后重试')
    }
  } catch (e) {
    ElMessage.error('网络错误')
  }
}

// --- 图表渲染 ---
const renderCharts = (data) => {
  if (!data) return
  
  nextTick(() => {
    // 1. 年级提问分布 (饼图)
    if (gradeChartRef.value) {
      const chart = echarts.init(gradeChartRef.value)
      chart.setOption({
        title: { text: '各年级提问占比', left: 'center' },
        tooltip: { trigger: 'item' },
        legend: { bottom: '0' },
        series: [{
          type: 'pie',
          radius: '50%',
          data: (data.grade_counts || []).map(i => ({ value: i.count, name: i.grade + '级' })),
          emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
        }]
      })
    }

    // 2. 热门问题 (柱状图)
    if (hotChartRef.value) {
      const chart = echarts.init(hotChartRef.value)
      const hotData = data.global_hot || []
      chart.setOption({
        title: { text: '热门提问 TOP 5', left: 'center' },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: hotData.map(i => i.matched_question.substring(0, 5) + '...'), axisLabel: { interval: 0, rotate: 30 } },
        yAxis: { type: 'value' },
        series: [{
          data: hotData.map(i => i.count),
          type: 'bar',
          itemStyle: { color: '#1976d2' }
        }]
      })
    }
  })
}

// --- 辅助函数 ---
const formatResultType = (type) => {
  const map = {
    'normal': '正常',
    'security_injection_blocked': '注入拦截',
    'security_auth_attempt': '越权尝试',
    'no_match': '无答案'
  }
  return map[type] || type
}

const getAuditTagType = (type) => {
  if (type === 'normal') return 'success'
  if (type === 'no_match') return 'info'
  if (type === 'rag_enhanced_generation' || type === 'high_confidence_match' || type === 'low_confidence_ai_only') return 'primary' // 非风险项
  return 'danger'
}

const tableRowClassName = ({ row }) => {
  if (row.result_type === 'security_injection_blocked' || row.result_type === 'security_auth_attempt' || row.result_type === 'prompt_injection_warning') return 'warning-row'
  return ''
}

// --- 生命周期 ---
onMounted(() => {
  fetchStats()
  fetchKnowledge()
  fetchFeedback() // 新增
  fetchMissed()
  fetchAudit()
})
</script>

<style scoped>
.ai-admin-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.header-left h1 {
  margin: 0;
  font-size: 1.5rem;
  color: #303133;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card .card-header {
  font-weight: bold;
  color: #606266;
}

.stat-value {
  font-size: 2rem;
  font-weight: bold;
  color: #409EFF;
  text-align: center;
}

.stat-value.danger {
  color: #F56C6C;
}

.main-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.tab-actions {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  padding: 20px;
}

.chart-box {
  height: 400px;
  background: #fff;
  border: 1px solid #EBEEF5;
  border-radius: 4px;
  padding: 10px;
}

.grade-top-list {
  padding: 20px;
  background: white;
  margin-top: 20px;
}

.grade-top-list h3 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #303133;
  font-size: 16px;
  border-left: 4px solid #409EFF;
  padding-left: 10px;
}

.grade-list-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.grade-card .card-header {
  font-weight: bold;
  color: #d32f2f;
}

.q-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
}

.q-idx {
  margin-right: 5px;
  font-weight: bold;
  color: #909399;
}

.q-text {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-right: 10px;
}

.q-count {
  color: #d32f2f;
  font-weight: bold;
}

:deep(.warning-row) {
  background: #fdf6ec;
}
</style>
