<template>
  <div class="member-management-container">
    <div class="management-header">
      <h1>入党人员信息管理</h1>
      <div class="header-actions">
        <button class="modify-requests-btn" @click="$router.push('/member-application-audit')">
          信息修改审核
          <span v-if="pendingModifyCount > 0" class="badge">{{ pendingModifyCount }}</span>
        </button>
        <button class="back-btn" @click="goBack">返回首页</button>
      </div>
    </div>

    <div class="management-content">
      <!-- 人员阶段选择 -->
      <div class="stage-selection">
        <h2>人员阶段</h2>
        <div class="stage-list">
          <div 
            v-for="stage in stageList" 
            :key="stage.id"
            :class="['stage-item', { active: selectedStage?.id === stage.id }]"
            @click="selectStage(stage)"
          >
            <h3>{{ stage.name }}</h3>
            <p>{{ stage.count }} 人</p>
          </div>
        </div>
      </div>

      <!-- 支部选择 -->
      <div class="branch-selection">
        <h2>党支部</h2>
        <div class="branch-list">
          <div 
            v-for="branch in branchList" 
            :key="branch.id"
            :class="['branch-item', { active: selectedBranch?.id === branch.id }]"
            @click="selectBranch(branch)"
          >
            <h3>{{ branch.name }}</h3>
            <p>{{ getBranchCount(branch.name) }} 人</p>
          </div>
        </div>
      </div>

      <!-- 人员列表 -->
      <div class="member-list">
        <div class="list-header">
          <div class="header-top">
            <h2 v-if="selectedStage && selectedBranch">
              {{ selectedBranch.name }} - {{ selectedStage.name }} ({{ filteredMembers.length }}人)
            </h2>
            <h2 v-else-if="selectedStage">
              {{ selectedStage.name }} ({{ filteredMembers.length }}人)
            </h2>
            <h2 v-else>请选择人员阶段和党支部</h2>
            
            <!-- 批量操作按钮 -->
            <div class="batch-actions">
              <div v-if="selectedMembers.length > 0" class="selected-info">
                <span class="selected-count">已选择 {{ selectedMembers.length }} 人</span>
                <button class="batch-btn delete-btn" @click="handleBatchDelete">
                  删除选中人员
                </button>
                <button 
                  v-if="selectedStage?.id === 1" 
                  class="batch-btn promote-btn"
                  @click="handleBatchPromote('applicant')"
                >
                  积极分子审议
                </button>
                <button 
                  v-else-if="selectedStage?.id === 2" 
                  class="batch-btn promote-btn"
                  @click="handleBatchPromote('activist')"
                >
                  发展对象审议
                </button>
                <button 
                  v-else-if="selectedStage?.id === 3" 
                  class="batch-btn promote-btn"
                  @click="handleBatchPromote('development')"
                >
                  预备党员审议
                </button>
                <button 
                  v-else-if="selectedStage?.id === 4" 
                  class="batch-btn promote-btn"
                  @click="handleBatchPromote('probationary')"
                >
                  党员转正
                </button>
              </div>
              <div v-else class="no-selection">
                <span>请选择人员进行批量操作</span>
              </div>
            </div>
          </div>
          
          <div class="header-actions">
            <button class="batch-btn add-btn" @click="openAddMemberModal">
              增加人员
            </button>
            <button class="batch-btn import-btn" @click="importCSV">
              导入CSV
            </button>
            <button class="batch-btn export-btn" @click="exportCSV">
              导出CSV
            </button>
            <input 
              type="file" 
              ref="csvFileInput" 
              style="display: none" 
              accept=".csv" 
              @change="handleFileUpload"
            >
          </div>
        </div>

        <div class="list-container">
          <div class="table-scroll-wrapper">
            <table class="member-table">
              <thead>
                <tr>
                  <th width="50">
                    <input 
                      type="checkbox" 
                      :checked="isAllSelected" 
                      @change="toggleSelectAll"
                    >
                  </th>
                  <th v-for="column in tableColumns" :key="column.key" :style="{ width: column.width }">
                    <div class="column-header" :title="column.title">
                      {{ column.title }}
                    </div>
                  </th>
                  <th width="80">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="member in filteredMembers" :key="member.id">
                  <td>
                    <input 
                      type="checkbox" 
                      :checked="selectedMembers.includes(member.id)" 
                      @change="toggleSelect(member.id)"
                    >
                  </td>
                  <td v-for="column in tableColumns" :key="column.key">
                    <div class="cell-content">
                      {{ member[column.key] || '-' }}
                    </div>
                  </td>
                  <td>
                    <button class="action-btn edit-btn" @click="openUpdatePoliticModal(member)">
                      修改身份
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-if="filteredMembers.length === 0" class="empty-state">
            <p>暂无人员数据</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 处理修改申请弹窗 -->
    <div v-if="showModifyRequests" class="modal-overlay" @click="showModifyRequests = false">
      <div class="modal-content modify-requests-modal" @click.stop>
        <div class="modal-header">
          <h3>处理用户修改申请</h3>
          <button class="close-btn" @click="showModifyRequests = false">×</button>
        </div>
        
        <div class="modal-body">
          <div class="requests-list">
            <div 
              v-for="request in modifyRequests" 
              :key="request.id"
              class="request-item"
            >
              <div class="request-header">
                <div class="request-info">
                  <h4>{{ request.userName }} - {{ request.branch }}</h4>
                  <span class="request-time">{{ request.submitTime }}</span>
                </div>
                <span :class="['request-status', request.status]">
                  {{ getRequestStatusText(request.status) }}
                </span>
              </div>
              
              <div class="request-content">
                <div class="original-info">
                  <h5>原信息：</h5>
                  <div class="info-grid">
                    <div v-for="(value, key) in request.originalData" :key="key" class="info-item">
                      <label>{{ getFieldLabel(key) }}：</label>
                      <span>{{ value || '-' }}</span>
                    </div>
                  </div>
                </div>
                
                <div class="modified-info">
                  <h5>申请修改为：</h5>
                  <div class="info-grid">
                    <div v-for="(value, key) in request.modifiedData" :key="key" class="info-item">
                      <label>{{ getFieldLabel(key) }}：</label>
                      <span class="modified-value">{{ value || '-' }}</span>
                    </div>
                  </div>
                </div>
                
                <div class="request-reason">
                  <label>修改理由：</label>
                  <p>{{ request.reason }}</p>
                </div>
              </div>
              
              <div class="request-actions" v-if="request.status === 'pending'">
                <button class="approve-btn" @click="handleModifyRequest(request.id, 'approved')">
                  同意修改
                </button>
                <button class="reject-btn" @click="handleModifyRequest(request.id, 'rejected')">
                  拒绝修改
                </button>
              </div>
              
              <div class="request-result" v-else>
                <span :class="['result-text', request.status]">
                  {{ request.status === 'approved' ? '已同意' : '已拒绝' }}
                  <span v-if="request.reviewTime"> - {{ request.reviewTime }}</span>
                </span>
              </div>
            </div>
          </div>
          
          <div v-if="modifyRequests.length === 0" class="empty-requests">
            <p>暂无待处理的修改申请</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 增加人员弹窗 -->
    <div v-if="showAddMemberModal" class="modal-overlay" @click="showAddMemberModal = false">
      <div class="modal-content add-member-modal" @click.stop>
        <div class="modal-header">
          <h3>增加人员</h3>
          <button class="close-btn" @click="showAddMemberModal = false">×</button>
        </div>
        
        <div class="modal-body">
          <div class="form-container">
            <div class="form-group">
              <label>姓名 <span style="color:red">*</span></label>
              <input v-model="newMember.姓名" placeholder="请输入姓名">
            </div>
            <div class="form-group">
              <label>学号 (账号) <span style="color:red">*</span></label>
              <input v-model="newMember.身份证号" placeholder="请输入11位学号" maxlength="11" @input="newMember.身份证号 = newMember.身份证号.replace(/\D/g, '').slice(0, 11)">
            </div>
            <div class="form-group">
              <label>专业 <span style="color:red">*</span></label>
              <select v-model="newMember.major">
                <option value="">请选择专业</option>
                <option v-for="m in majorList" :key="m" :value="m">{{ m }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>班级 (例如2201) <span style="color:red">*</span></label>
              <input v-model="newMember.现班级" placeholder="请输入4位班级号" maxlength="4" @input="newMember.现班级 = newMember.现班级.replace(/\D/g, '').slice(0, 4)">
            </div>
            <div class="form-group">
              <label>默认密码</label>
              <input type="text" value="123456" disabled style="background: #f5f5f5; color: #666;">
            </div>
          </div>
          <p style="font-size: 0.85rem; color: #666; margin-top: 10px;">
            注：新增人员默认归属“未分配党支部”，首次登录需完善个人信息。
          </p>
        </div>
        
        <div class="modal-footer">
          <button class="cancel-btn" @click="showAddMemberModal = false">取消</button>
          <button class="confirm-btn" @click="handleAddMember">确认添加</button>
        </div>
      </div>
    </div>

    <!-- 修改人员身份弹窗 -->
    <div v-if="showUpdatePoliticModal" class="modal-overlay" @click="showUpdatePoliticModal = false">
      <div class="modal-content update-politic-modal" @click.stop>
        <div class="modal-header">
          <h3>修改人员身份</h3>
          <button class="close-btn" @click="showUpdatePoliticModal = false">×</button>
        </div>
        
        <div class="modal-body">
          <div class="form-container">
            <div class="form-group">
              <label>当前人员：</label>
              <span>{{ selectedMemberForUpdate?.姓名 }}</span>
            </div>
            <div class="form-group">
              <label>选择新身份：</label>
              <select v-model="newPoliticStatus">
                <option value="入党申请人">入党申请人</option>
                <option value="积极分子">积极分子</option>
                <option value="发展对象">发展对象</option>
                <option value="预备党员">预备党员</option>
                <option value="正式党员">正式党员</option>
              </select>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="cancel-btn" @click="showUpdatePoliticModal = false">取消</button>
          <button class="confirm-btn" @click="handleUpdatePolitic">确认修改</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MemberManagement',
  data() {
    return {
      showModifyRequests: false,
      showAddMemberModal: false,
      showUpdatePoliticModal: false,
      selectedMemberForUpdate: null,
      newPoliticStatus: '',
      newMember: {},
      modifyRequests: [],
      selectedStage: null,
      selectedBranch: null,
      selectedMembers: [], // 存储选中的成员ID
      stageList: [
        { id: 1, name: '入党申请人', count: 0 },
        { id: 2, name: '积极分子', count: 0 },
        { id: 3, name: '发展对象', count: 0 },
        { id: 4, name: '预备党员', count: 0 },
        { id: 5, name: '正式党员', count: 0 }
      ],
      // 固定党支部列表，避免因无人员而不显示
      branchList: [
        { id: 1, name: '计算机学生党支部' },
        { id: 2, name: '软件工程学生第一党支部' },
        { id: 3, name: '软件工程学生第二党支部' },
        { id: 4, name: '网络（安全）学生党支部' },
        { id: 5, name: '数据挖掘实验室学生党支部' },
        { id: 6, name: '研究生党支部' },
        { id: 7, name: '未分配党支部' }
      ],
      majorList: ['计算机', '计算机科学与技术', '软件工程', '网络空间安全'],
      memberList: []
    }
  },
  computed: {
    pendingModifyCount() {
      return this.modifyRequests.filter(request => request.status === 'pending').length
    },
    filteredMembers() {
      let filtered = this.memberList
      
      if (this.selectedStage) {
        filtered = filtered.filter(member => member.stage === this.selectedStage.id)
      }
      
      if (this.selectedBranch) {
        filtered = filtered.filter(member => member.branch === this.selectedBranch.name)
      }
      
      return filtered
    },
    isAllSelected() {
      return this.filteredMembers.length > 0 && 
             this.selectedMembers.length === this.filteredMembers.length
    },
    tableColumns() {
      // 入党申请人的基础列
      const baseColumns = [
        { key: '姓名', title: '姓名', width: '80px' },
        { key: '性别', title: '性别', width: '60px' },
        { key: '民族', title: '民族', width: '80px' },
        { key: '籍贯', title: '籍贯', width: '100px' },
        { key: '身份证号', title: '身份证号', width: '160px' },
        { key: '出生日期', title: '出生日期', width: '100px' },
        { key: '联系电话', title: '联系电话', width: '110px' },
        { key: '家庭住址', title: '家庭住址', width: '120px' },
        { key: '所在党支部', title: '所在党支部', width: '140px' },
        { key: '现班级', title: '现班级', width: '100px' },
        { key: '申请入党时间', title: '申请入党时间', width: '110px' },
        { key: '是否团员', title: '是否团员', width: '80px' },
        { key: '是否加入数挖党支部', title: '是否加入数挖党支部', width: '140px' }
      ]

      // 积极分子阶段增加的列
      if (this.selectedStage?.id >= 2) {
        baseColumns.push(
          { key: '党支部书记', title: '党支部书记', width: '100px' },
          { key: '确定积极分子时间', title: '确定积极分子时间', width: '120px' },
          { key: '积极分子结业时间', title: '积极分子结业时间', width: '120px' }
        )
      }

      // 发展对象阶段增加的列
      if (this.selectedStage?.id >= 3) {
        baseColumns.push(
          { key: '确定为发展对象时间', title: '确定为发展对象时间', width: '140px' },
          { key: '发展对象结业时间', title: '发展对象结业时间', width: '120px' },
          { key: '支委会意见时间', title: '支委会意见时间', width: '120px' },
          { key: '现任职务', title: '现任职务', width: '100px' }
        )
      }

      // 预备党员阶段增加的列
      if (this.selectedStage?.id >= 4) {
        baseColumns.push(
          { key: '发展为预备党员时间', title: '发展为预备党员时间', width: '140px' },
          { key: '支部大会决议', title: '支部大会决议', width: '100px' },
          { key: '发展类型', title: '发展类型', width: '100px' },
          { key: '第一入党介绍人', title: '第一入党介绍人', width: '120px' },
          { key: '第二入党介绍人', title: '第二入党介绍人', width: '120px' }
        )
      }

      // 正式党员阶段增加的列
      if (this.selectedStage?.id >= 5) {
        baseColumns.push(
          { key: '是否按时转正', title: '是否按时转正', width: '100px' },
          { key: '转正时间', title: '转正时间', width: '100px' },
          { key: '学历', title: '学历', width: '80px' },
          { key: '个人身份', title: '个人身份', width: '100px' }
        )
      }

      return baseColumns
    }
  },
  methods: {
    // 新增的处理修改申请的方法
    getRequestStatusText(status) {
      const statusMap = {
        pending: '待处理',
        approved: '已同意',
        rejected: '已拒绝'
      }
      return statusMap[status] || status
    },
    
    getFieldLabel(field) {
      const fieldMap = {
        '姓名': '姓名',
        '性别': '性别',
        '民族': '民族',
        '籍贯': '籍贯',
        '身份证号': '身份证号',
        '出生日期': '出生日期',
        '联系电话': '联系电话',
        '家庭住址': '家庭住址',
        '所在党支部': '所在党支部',
        '现班级': '现班级',
        '申请入党时间': '申请入党时间',
        '是否团员': '是否团员',
        '是否加入数挖党支部': '是否加入数挖党支部',
        '现任职务': '现任职务'
      }
      return fieldMap[field] || field
    },
    
    async fetchModifyRequests() {
      const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
      const headers = t ? { Authorization: 'Bearer ' + t } : {}
      try {
        const resp = await fetch('/api/admin/users/applications?size=100', { headers })
        if (resp.ok) {
          const data = await resp.json()
          this.modifyRequests = data.content.map(req => ({
            id: req.id,
            userName: req.userName || req.userId,
            branch: req.branch || '未知支部',
            submitTime: this.formatDate(req.applyTime),
            status: req.status.toLowerCase(),
            reason: req.reason || '无',
            originalData: req.beforeData || {},
            modifiedData: req.afterData || {},
            reviewTime: this.formatDate(req.reviewTime)
          }))
        }
      } catch (e) { console.error('Fetch requests failed', e) }
    },
    
    formatDate(dateStr) {
      if (!dateStr) return '';
      try {
        const date = new Date(dateStr);
        return date.toLocaleString('zh-CN', { hour12: false });
      } catch (e) {
        return dateStr;
      }
    },
    
    async handleModifyRequest(requestId, action) {
      const request = this.modifyRequests.find(r => r.id === requestId)
      if (request) {
        const isApprove = action === 'approved'
        let rejectReason = ''
        if (!isApprove) {
          rejectReason = prompt('请输入拒绝理由:') || ''
        }
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { Authorization: 'Bearer ' + t, 'Content-Type': 'application/json' } : {}
        try {
          const resp = await fetch(`/api/admin/users/applications/${requestId}/review`, {
            method: 'POST',
            headers,
            body: JSON.stringify({ approve: isApprove, rejectReason })
          })
          if (resp.ok) {
            alert(`已${isApprove ? '同意' : '拒绝'}该修改申请`)
            this.fetchModifyRequests()
            this.loadMembers()
          } else {
            alert('操作失败')
          }
        } catch (e) { alert('操作异常') }
      }
    },
    
    openUpdatePoliticModal(member) {
      this.selectedMemberForUpdate = member
      const stageMap = {
        1: '入党申请人',
        2: '积极分子',
        3: '发展对象',
        4: '预备党员',
        5: '正式党员'
      }
      this.newPoliticStatus = stageMap[member.stage] || '入党申请人'
      this.showUpdatePoliticModal = true
    },
    async handleUpdatePolitic() {
      if (!this.selectedMemberForUpdate || !this.newPoliticStatus) return
      
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
        const resp = await fetch(`/api/admin/users/politic/${this.selectedMemberForUpdate.id}`, {
          method: 'POST',
          headers,
          body: JSON.stringify({ politic: this.newPoliticStatus })
        })
        
        if (!resp.ok) {
          const err = await resp.json().catch(() => ({}))
          alert('更新失败: ' + (err.message || '未知错误'))
          return
        }
        
        alert('身份更新成功')
        this.showUpdatePoliticModal = false
        this.selectedMemberForUpdate = null
        this.loadMembers() // 重新加载列表
      } catch (e) {
        console.error(e)
        alert('更新失败')
      }
    },
    // 删除单个人员
    async handleDelete(memberId) {
      if (confirm('确定要删除该人员吗？')) {
        try {
          const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
          const headers = t ? { Authorization: 'Bearer ' + t } : {}
          const resp = await fetch(`/api/admin/users/${memberId}`, { method: 'DELETE', headers })
          if (resp.ok) {
            const index = this.memberList.findIndex(member => member.id === memberId)
            if (index > -1) {
              const deletedMember = this.memberList[index]
              this.memberList.splice(index, 1)
              // 更新阶段统计
              const stage = this.stageList.find(s => s.id === deletedMember.stage)
              if (stage) stage.count--
              
              // 从选中列表中移除
              const selectedIndex = this.selectedMembers.indexOf(memberId)
              if (selectedIndex > -1) {
                this.selectedMembers.splice(selectedIndex, 1)
              }
              alert('删除成功')
            }
          } else {
            alert('删除失败')
          }
        } catch (e) {
          alert('删除失败')
        }
      }
    },
    
    // 批量删除人员
    async handleBatchDelete() {
      if (this.selectedMembers.length === 0) {
        alert('请先选择要删除的人员')
        return
      }
      
      if (confirm(`确定要删除选中的 ${this.selectedMembers.length} 名人员吗？`)) {
        try {
          const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
          const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
          const resp = await fetch('/api/admin/users/batch-delete', { 
            method: 'POST', 
            headers,
            body: JSON.stringify({ ids: this.selectedMembers })
          })
          
          if (resp.ok) {
            // 简单起见，直接重新加载列表
            await this.loadMembers()
            this.selectedMembers = []
            alert('批量删除任务已提交')
          } else {
            alert('批量删除失败')
          }
        } catch (e) {
          alert('批量删除失败')
        }
      }
    },
    
    // 打开增加人员弹窗
    openAddMemberModal() {
      this.newMember = {
        branch: '',
        politic: '入党申请人',
        major: '',
        身份证号: '',
        姓名: '',
        现班级: ''
      }
      this.showAddMemberModal = true
    },

    // 增加人员
    async handleAddMember() {
      if (!this.newMember.姓名) {
        alert('请输入姓名')
        return
      }
      if (!this.newMember.身份证号 || this.newMember.身份证号.length !== 11) {
        alert('请输入11位学号')
        return
      }
      if (!this.newMember.major) {
        alert('请选择专业')
        return
      }
      if (!this.newMember.现班级 || this.newMember.现班级.length !== 4) {
        alert('请输入4位班级号')
        return
      }
      
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
        
        // 构建后端需要的参数
        const payload = {
          studentId: this.newMember.身份证号,
          name: this.newMember.姓名,
          password: '123456', 
          confirm: '123456',
          branch: '', // 未分配
          className: this.newMember.现班级,
          major: this.newMember.major,
          politic: '入党申请人', // 默认
          profileCompleted: false // 需完善信息
        }
        
        // 调用注册接口
        const resp = await fetch('/api/auth/register', {
          method: 'POST',
          headers,
          body: JSON.stringify(payload)
        })
        
        if (resp.ok) {
          alert('添加成功，默认密码为 123456')
          this.showAddMemberModal = false
          this.newMember = {}
          await this.loadMembers()
        } else {
          const err = await resp.json().catch(() => ({}))
          alert('添加失败: ' + (err.message || '未知错误，可能是学号已存在'))
        }
      } catch (e) {
        console.error(e)
        alert('添加失败')
      }
    },
    
    // 导入CSV
    importCSV() {
      this.$refs.csvFileInput.click()
    },
    
    // 处理文件上传
    handleFileUpload(event) {
      const file = event.target.files[0]
      if (!file) return
      
      const reader = new FileReader()
      reader.onload = (e) => {
        const content = e.target.result
        this.parseCSV(content)
      }
      reader.readAsText(file, 'UTF-8')
      
      // 清空文件输入，以便再次选择同一文件
      event.target.value = ''
    },
    
    // 解析CSV内容
    parseCSV(content) {
      const lines = content.split('\n')
      const headers = lines[0].split(',').map(header => header.trim())
      
      // 验证CSV格式
      if (!headers.includes('姓名') || !headers.includes('身份证号')) {
        alert('CSV文件格式不正确，必须包含"姓名"和"身份证号"列')
        return
      }
      
      const newMembers = []
      let maxId = this.memberList.length > 0 ? Math.max(...this.memberList.map(m => m.id)) : 0
      
      for (let i = 1; i < lines.length; i++) {
        if (!lines[i].trim()) continue
        
        const values = lines[i].split(',').map(value => value.trim())
        if (values.length !== headers.length) continue
        
        const member = {
          id: ++maxId,
          stage: this.selectedStage ? this.selectedStage.id : 1,
          branch: this.selectedBranch ? this.selectedBranch.name : (this.branchList[0]?.name || '')
        }
        
        headers.forEach((header, index) => {
          member[header] = values[index] || ''
        })
        
        newMembers.push(member)
      }
      
      if (newMembers.length > 0) {
        this.memberList.push(...newMembers)
        alert(`成功导入 ${newMembers.length} 条人员数据`)
      } else {
        alert('未找到有效的人员数据')
      }
    },
    
    // 导出CSV
    exportCSV() {
      if (this.filteredMembers.length === 0) {
        alert('当前没有数据可以导出')
        return
      }
      
      // 获取表头
      const headers = this.tableColumns.map(col => col.title)
      
      // 构建CSV内容
      let csvContent = headers.join(',') + '\n'
      
      this.filteredMembers.forEach(member => {
        const row = headers.map(header => {
          const key = this.tableColumns.find(col => col.title === header)?.key
          return member[key] || ''
        })
        csvContent += row.join(',') + '\n'
      })
      
      // 创建下载链接
      const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' })
      const link = document.createElement('a')
      const url = URL.createObjectURL(blob)
      link.setAttribute('href', url)
      link.setAttribute('download', `入党人员信息_${new Date().toLocaleDateString()}.csv`)
      link.style.visibility = 'hidden'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
    },
    
    // 原有的其他方法
    selectStage(stage) {
      this.selectedStage = stage
      this.selectedMembers = [] // 切换阶段时清空选择
    },
    selectBranch(branch) {
      this.selectedBranch = branch
      this.selectedMembers = [] // 切换支部时清空选择
    },
    getBranchCount(branchName) {
      if (!this.selectedStage) return 0
      return this.memberList.filter(member => 
        member.stage === this.selectedStage.id && member.branch === branchName
      ).length
    },
    toggleSelect(memberId) {
      const index = this.selectedMembers.indexOf(memberId)
      if (index > -1) {
        this.selectedMembers.splice(index, 1)
      } else {
        this.selectedMembers.push(memberId)
      }
    },
    toggleSelectAll() {
      if (this.isAllSelected) {
        this.selectedMembers = []
      } else {
        this.selectedMembers = this.filteredMembers.map(member => member.id)
      }
    },
    handleBatchPromote(type) {
      const selectedNames = this.memberList
        .filter(member => this.selectedMembers.includes(member.id))
        .map(member => member.姓名)
      
      alert(`批量审议 ${selectedNames.join(', ')} 的 ${this.getStageName(type)} 阶段\n共 ${selectedNames.length} 人`)
      
      // 清空选择
      this.selectedMembers = []
    },
    getStageName(type) {
      const stageMap = {
        applicant: '入党申请人',
        activist: '积极分子', 
        development: '发展对象',
        probationary: '预备党员'
      }
      return stageMap[type] || type
    },
    exportRequests() {
      const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
      fetch('/api/admin/users/applications/export', {
        headers: t ? { Authorization: 'Bearer ' + t } : {}
      })
      .then(resp => resp.blob())
      .then(blob => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.style.display = 'none';
        a.href = url;
        a.download = 'applications.csv';
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
      })
      .catch(e => {
        console.error('Export failed', e);
        alert('导出失败');
      });
    },
    
    goBack() {
      this.$router.push('/indexAdministrer')
    },
    async loadMembers() {
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { Authorization: 'Bearer ' + t } : {}
        const resp = await fetch('/api/admin/users?page=1&size=500', { headers })
        if (!resp.ok) {
          try {
            const cached = localStorage.getItem('cached_members')
            if (cached) this.memberList = JSON.parse(cached)
          } catch (_) {}
          return
        }
        const data = await resp.json()
        const users = data.users || []
        this.memberList = users.map(u => ({
          id: u.id,
          姓名: u.name || '-',
          性别: u.gender || '-',
          民族: u.nation || '-',
          籍贯: (u.nativeProvince || '') + (u.nativeCity || '') + (u.nativeDistrict || '') || '-',
          身份证号: u.idCard || '-',
          出生日期: u.birthday || '-',
          联系电话: u.phone || '-',
          家庭住址: u.homeAddress || '-',
          所在党支部: u.branch || '-',
          现班级: u.className || '-',
          申请入党时间: u.registeredAt ? new Date(u.registeredAt).toLocaleDateString() : '-',
          是否团员: u.leagueMember ? '是' : '否',
          是否加入数挖党支部: u.branch ? '是' : '否',
          stage: this.mapStage(u.politic),
          branch: u.branch || '未分配党支部'
        }))
        try { localStorage.setItem('cached_members', JSON.stringify(this.memberList)) } catch (_) {}
        this.stageList.forEach(s => { s.count = this.memberList.filter(m => m.stage === s.id).length })
        // Don't overwrite branchList with only active branches
        // const names = Array.from(new Set(this.memberList.map(m => m.branch)))
        // this.branchList = names.map((n,i) => ({ id: i+1, name: n }))
      } catch (_) {
        try {
          const cached = localStorage.getItem('cached_members')
          if (cached) this.memberList = JSON.parse(cached)
        } catch (_) {}
      }
    },
    mapStage(politic) {
      const map = {
        '入党申请人': 1,
        '积极分子': 2,
        '发展对象': 3,
        '预备党员': 4,
        '正式党员': 5
      }
      return map[politic || '入党申请人'] || 1
    }
  }
  ,
  mounted() {
    this.loadMembers()
    this.fetchModifyRequests()
  }
}
</script>

<style scoped>
.member-management-container {
  min-height: 75vh;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  font-family: 'Arial', sans-serif;
  min-width: 140vh;
}

.management-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.management-header h1 {
  color: #d32f2f;
  margin: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.modify-requests-btn {
  padding: 10px 20px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.3s;
  position: relative;
}

.modify-requests-btn:hover {
  background: #1565c0;
}

.badge {
  position: absolute;
  top: -8px;
  right: -8px;
  background: #f44336;
  color: white;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  font-size: 0.7rem;
  display: flex;
  align-items: center;
  justify-content: center;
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

.management-content {
  display: grid;
  grid-template-columns: 200px 200px 1fr;
  gap: 20px;
  height: calc(100vh - 150px);
}

.stage-selection h2,
.branch-selection h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 1.2rem;
}

.stage-list,
.branch-list {
  background: white;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  max-height: 600px;
  overflow-y: auto;
  min-height: 78vh;
}

.stage-item,
.branch-item {
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 6px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.stage-item:hover,
.branch-item:hover {
  border-color: #d32f2f;
  background: #f9f9f9;
}

.stage-item.active,
.branch-item.active {
  border-color: #d32f2f;
  background: #fff5f5;
}

.stage-item h3,
.branch-item h3 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 1rem;
}

.stage-item p,
.branch-item p {
  margin: 4px 0;
  color: #666;
  font-size: 0.9rem;
}

.member-list .list-header {
  margin-bottom: 20px;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.header-top h2 {
  color: #333;
  font-size: 1.2rem;
  margin: 0;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.selected-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.selected-count {
  color: #d32f2f;
  font-weight: bold;
}

.batch-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.3s;
}

.promote-btn {
  background: #d32f2f;
  color: white;
}

.promote-btn:hover {
  background: #b71c1c;
}

.delete-btn {
  background: #f44336;
  color: white;
}

.delete-btn:hover {
  background: #d32f2f;
}

.add-btn {
  background: #4caf50;
  color: white;
}

.add-btn:hover {
  background: #45a049;
}

.import-btn {
  background: #2196f3;
  color: white;
}

.import-btn:hover {
  background: #0b7dda;
}

.export-btn {
  background: #ff9800;
  color: white;
}

.export-btn:hover {
  background: #e68900;
}

.no-selection {
  color: #999;
  font-size: 0.9rem;
}

.list-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  max-height: 550px;
  margin-top: -10px;
  overflow: hidden;
  min-height: 73.5vh;
  display: flex;
  flex-direction: column;
}

/* 表格滚动包装器 */
.table-scroll-wrapper {
  flex: 1;
  overflow: auto;
  border: 1px solid #eee;
  border-radius: 6px;
  max-width: 85vh; 
  min-height: 71vh;
}

.member-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
  min-width: 100%; /* 表格最小宽度为容器宽度 */
}

.member-table th,
.member-table td {
  padding: 8px 12px;
  border: 1px solid #eee;
  text-align: left;
  vertical-align: middle;
  white-space: nowrap;
}

.member-table th {
  background: #f5f5f5;
  font-weight: bold;
  color: #333;
  position: sticky;
  top: 0;
  z-index: 10;
}

.column-header {
  line-height: 1.2;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cell-content {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.member-table tr:hover {
  background: #f9f9f9;
}

.member-table input[type="checkbox"] {
  cursor: pointer;
}

.action-btn {
  padding: 4px 8px;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 0.8rem;
  transition: background-color 0.3s;
}

.edit-btn {
  background: #2196f3;
  color: white;
}

.edit-btn:hover {
  background: #0b7dda;
}

.empty-state {
  text-align: center;
  color: #666;
  padding: 40px 20px;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 滚动条样式 */
.table-scroll-wrapper::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

.table-scroll-wrapper::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.table-scroll-wrapper::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

.table-scroll-wrapper::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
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

.modify-requests-modal,
.add-member-modal {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 800px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.update-politic-modal {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 500px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.update-politic-modal select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 0.9rem;
  width: 100%;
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

.requests-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.request-item {
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 20px;
  background: #fafafa;
}

.request-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.request-info h4 {
  margin: 0 0 5px 0;
  color: #333;
}

.request-time {
  color: #666;
  font-size: 0.9rem;
}

.request-status {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
}

.request-status.pending {
  background: #ffeb3b;
  color: #333;
}

.request-status.approved {
  background: #4caf50;
  color: white;
}

.request-status.rejected {
  background: #f44336;
  color: white;
}

.request-content {
  margin-bottom: 15px;
}

.request-content h5 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 0.9rem;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 10px;
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item label {
  font-weight: bold;
  color: #666;
  font-size: 0.8rem;
}

.info-item span {
  color: #333;
}

.modified-value {
  color: #1976d2;
  font-weight: bold;
}

.request-reason {
  margin-top: 15px;
}

.request-reason label {
  font-weight: bold;
  color: #666;
  font-size: 0.9rem;
}

.request-reason p {
  margin: 8px 0 0 0;
  color: #333;
  line-height: 1.4;
  background: white;
  padding: 10px;
  border-radius: 4px;
  border-left: 3px solid #1976d2;
}

.request-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.approve-btn, .reject-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.8rem;
  transition: background-color 0.3s;
}

.approve-btn {
  background: #4caf50;
  color: white;
}

.approve-btn:hover {
  background: #45a049;
}

.reject-btn {
  background: #f44336;
  color: white;
}

.reject-btn:hover {
  background: #da190b;
}

.request-result {
  margin-top: 15px;
}

.result-text {
  font-weight: bold;
  font-size: 0.9rem;
}

.result-text.approved {
  color: #4caf50;
}

.result-text.rejected {
  color: #f44336;
}

.empty-requests {
  text-align: center;
  color: #666;
  padding: 40px 20px;
}

/* 添加人员表单样式 */
.form-container {
  max-height: 400px;
  overflow-y: auto;
  padding: 10px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.form-group label {
  font-weight: bold;
  color: #333;
  font-size: 0.9rem;
}

.form-group input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 0.9rem;
}

.form-group input:focus {
  outline: none;
  border-color: #1976d2;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding: 20px;
  border-top: 1px solid #eee;
}

.cancel-btn, .confirm-btn {
  padding: 10px 20px;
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

.confirm-btn {
  background: #1976d2;
  color: white;
}

.confirm-btn:hover {
  background: #1565c0;
}

@media (max-width: 1024px) {
  .management-content {
    grid-template-columns: 1fr;
    height: auto;
  }
  
  .list-container {
    max-height: 300px;
  }
  
  .table-scroll-wrapper {
    max-width: 100%; /* 在小屏幕上取消最大宽度限制 */
  }
}
</style>
