<template>
  <div class="user-member-info-container">
    <div class="info-header">
      <h1>个人信息管理</h1>
      <button v-if="profileCompleted" class="back-btn" @click="goBack">返回首页</button>
    </div>

    <div class="info-content">
      <div class="initial-form" v-if="!profileCompleted">
        <h2>首次完善个人信息</h2>
        <div class="form-grid">
        <div class="form-item">
          <label>学号（11位）</label>
          <input type="text" v-model="form.studentNo" @input="onStudentNoInput" placeholder="例如 20221001xxx" readonly>
        </div>
        <div class="form-item">
          <label>姓名</label>
          <input type="text" v-model="form.name" placeholder="中文姓名" readonly>
        </div>
        <div class="form-item">
          <label>专业</label>
          <select v-model="form.major" disabled>
            <option value="">请选择</option>
            <option value="计算机">计算机</option>
            <option value="计算机科学与技术">计算机科学与技术</option>
            <option value="软件工程">软件工程</option>
            <option value="网络空间安全">网络空间安全</option>
          </select>
        </div>
        <div class="form-item">
          <label>班级</label>
          <input type="text" v-model="form.className" placeholder="如 2201" readonly>
        </div>
          <div class="form-item">
            <label>党支部</label>
            <select v-model="form.branch">
              <option value="">请选择</option>
              <option>计算机学生党支部</option>
              <option>软件工程学生第一党支部</option>
              <option>软件工程学生第二党支部</option>
              <option>网络（安全）学生党支部</option>
              <option>数据挖掘实验室学生党支部</option>
              <option>研究生党支部</option>
            </select>
          </div>
          <div class="form-item">
            <label>政治面貌</label>
            <select v-model="form.politic">
              <option value="">请选择</option>
              <option>入党申请人</option>
              <option>积极分子</option>
              <option>发展对象</option>
              <option>预备党员</option>
              <option>正式党员</option>
            </select>
          </div>
        </div>
        <div class="form-actions">
          <button class="submit-btn" @click="submitProfile">提交</button>
        </div>
      </div>
      <div class="initial-form" v-if="!profileCompleted">
        <h2>补充个人详细信息</h2>
        <div class="form-grid">
          <div class="form-item"><label>性别</label>
            <label><input type="radio" value="男" v-model="details.gender"> 男</label>
            <label><input type="radio" value="女" v-model="details.gender"> 女</label>
          </div>
          <div class="form-item"><label>民族</label>
            <select v-model="details.nation">
              <option value="汉族">汉族</option>
              <option value="满族">满族</option>
              <option value="蒙古族">蒙古族</option>
              <option value="回族">回族</option>
            </select>
          </div>
          <div class="form-item"><label>籍贯（省/市/区）</label>
            <div style="display:flex;gap:6px"><input v-model="details.province" placeholder="省"><input v-model="details.city" placeholder="市"><input v-model="details.district" placeholder="区/县"></div>
          </div>
          <div class="form-item"><label>身份证号</label><input v-model="details.idCard" placeholder="18位"></div>
          <div class="form-item"><label>出生日期</label><input type="date" v-model="details.birthday"></div>
          <div class="form-item"><label>联系电话</label><input v-model="details.phone" placeholder="11位手机号"></div>
          <div class="form-item"><label>家庭住址</label><input v-model="details.homeAddress" placeholder="详细地址"></div>
        </div>
      </div>
      <div class="content-grid" v-if="profileCompleted">
        <!-- 个人信息展示 -->
        <div class="personal-info-section">
          <div class="section-header">
            <h2>个人信息</h2>
            <button class="modify-btn" @click="showModifyModal = true">
              申请修改信息
            </button>
          </div>
          
          <div class="info-card">
            <div class="info-scroll-container">
              <div class="info-grid">
                <!-- 基础信息 -->
                <div class="info-group">
                  <h3>基础信息</h3>
                  <div class="info-item" v-for="field in basicFields" :key="field.key">
                    <label>{{ field.label }}：</label>
                    <span>{{ userInfo[field.key] || '-' }}</span>
                  </div>
                </div>

                <!-- 入党信息 -->
                <div class="info-group">
                  <h3>入党信息</h3>
                  <div class="info-item" v-for="field in partyFields" :key="field.key">
                    <label>{{ field.label }}：</label>
                    <span>{{ userInfo[field.key] || '-' }}</span>
                  </div>
                </div>

                <!-- 阶段特定信息 -->
                <div class="info-group" v-if="stageSpecificFields.length > 0">
                  <h3>阶段信息</h3>
                  <div class="info-item" v-for="field in stageSpecificFields" :key="field.key">
                    <label>{{ field.label }}：</label>
                    <span>{{ userInfo[field.key] || '-' }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 修改申请历史 -->
        <div class="modify-history-section">
          <div class="section-header">
            <h2>修改申请记录</h2>
            <div style="display:flex;align-items:center;gap:12px;">
              <span class="request-count">共 {{ modifyRequestTotal }} 条记录</span>
              <button class="modify-btn" @click="$router.push('/user-modify-applications')">查看全部</button>
            </div>
          </div>
          
          <div class="history-container">
            <div class="history-list">
              <div 
                v-for="request in modifyRequests" 
                :key="request.id"
                class="request-item"
              >
                <div class="request-header">
                  <div class="request-info">
                    <span class="request-id">申请编号：{{ request.id }}</span>
                    <span class="request-time">{{ request.submitTime }}</span>
                  </div>
                  <span :class="['request-status', request.status]">
                    {{ getStatusText(request.status) }}
                  </span>
                </div>
                
                <div class="request-content">
                  <div class="modify-summary">
                    <div class="summary-item">
                      <strong>修改字段：</strong>
                      <span>{{ Object.keys(request.modifiedData).map(key => getFieldLabel(key)).join('、') }}</span>
                    </div>
                  </div>
                  
                  <div class="request-meta">
                    <div class="reason">
                      <strong>修改理由：</strong>
                      <p>{{ request.reason }}</p>
                    </div>
                    
                    <div v-if="request.files && request.files.length > 0" class="attachments">
                      <strong>证明材料：</strong>
                      <div class="file-list">
                        <span 
                          v-for="file in request.files" 
                          :key="file.name"
                          class="file-tag"
                        >
                          {{ file.name }}
                        </span>
                      </div>
                    </div>
                    
                    <div v-if="request.feedback" class="feedback">
                      <strong>审核意见：</strong>
                      <p>{{ request.feedback }}</p>
                    </div>
                    
                    <div v-if="request.reviewTime" class="review-time">
                      <strong>审核时间：</strong>
                      <span>{{ request.reviewTime }}</span>
                    </div>
                  </div>
                  
                  <div class="request-actions" v-if="request.status === 'pending'">
                    <button class="cancel-btn" @click="withdrawRequest(request.id)" style="margin-top: 10px; padding: 5px 15px; font-size: 0.85rem;">
                      撤回申请
                    </button>
                  </div>
                </div>
              </div>
            </div>
            
            <div v-if="modifyRequests.length === 0" class="no-history">
              <div class="empty-state">
                <i class="empty-icon">📝</i>
                <p>暂无修改申请记录</p>
                <button class="empty-btn" @click="showModifyModal = true">
                  立即申请修改
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改申请弹窗 -->
    <div v-if="showModifyModal" class="modal-overlay" @click="showModifyModal = false">
      <div class="modal-content modify-modal" @click.stop>
        <div class="modal-header">
          <h3>申请修改个人信息</h3>
          <button class="close-btn" @click="showModifyModal = false">×</button>
        </div>
        
        <div class="modal-body">
          <!-- 修改表单 -->
          <div class="modify-form">
            <div class="form-section">
              <h4>选择修改字段</h4>
              <div class="field-selection">
                <label 
                  v-for="field in editableFields" 
                  :key="field.key"
                  class="field-checkbox"
                >
                  <input 
                    type="checkbox" 
                    :value="field.key" 
                    v-model="selectedFields"
                  >
                  <span class="checkmark"></span>
                  {{ field.label }}
                </label>
              </div>
            </div>

            <!-- 修改内容 -->
            <div class="form-section" v-if="selectedFields.length > 0">
              <h4>修改内容</h4>
              <div class="modify-inputs">
                <div 
                  v-for="fieldKey in selectedFields" 
                  :key="fieldKey"
                  class="form-group"
                >
                  <label>{{ getFieldLabel(fieldKey) }}：</label>
                  <input 
                    type="text" 
                    v-model="modifyForm[fieldKey]"
                    :placeholder="`请输入新的${getFieldLabel(fieldKey)}`"
                  >
                  <div class="current-value">
                    当前值：{{ userInfo[fieldKey] || '-' }}
                  </div>
                </div>
              </div>
            </div>

            <!-- 修改理由 -->
            <div class="form-section">
              <h4>修改理由</h4>
              <textarea 
                v-model="modifyForm.reason" 
                placeholder="请详细说明修改原因..."
                rows="4"
              ></textarea>
            </div>

            <!-- 证明材料上传 -->
            <div class="form-section">
              <h4>证明材料（可选）</h4>
              <div class="upload-area" @click="triggerFileInput" @drop="handleDrop" @dragover.prevent>
                <div class="upload-placeholder">
                  <i class="upload-icon">📎</i>
                  <p>点击或拖拽证明材料到此处上传</p>
                  <p class="upload-hint">支持格式：PDF, Word, 图片 (最大 10MB)</p>
                </div>
                <input 
                  type="file" 
                  ref="fileInput" 
                  multiple 
                  style="display: none" 
                  @change="handleFileSelect"
                >
              </div>
              
              <!-- 已上传文件列表 -->
              <div v-if="modifyForm.files.length > 0" class="file-list">
                <div v-for="(file, index) in modifyForm.files" :key="index" class="file-item">
                  <span class="file-name">{{ file.name }}</span>
                  <span class="file-size">{{ formatFileSize(file.size) }}</span>
                  <button class="remove-btn" @click="removeFile(index)">删除</button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="cancel-btn" @click="showModifyModal = false">取消</button>
          <button 
            class="submit-btn" 
            @click="handleModifySubmit" 
            :disabled="!isModifyFormValid"
          >
            提交申请
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UserMemberInfo',
  data() {
    return {
      showModifyModal: false,
      selectedFields: [],
      profileCompleted: false,
      form: { studentNo: '', name: '', major: '', className: '', branch: '', politic: '' },
      userInfo: {},
      details: { gender:'男', nation:'汉族', province:'', city:'', district:'', idCard:'', birthday:'', phone:'', homeAddress:'' },
      modifyForm: {
        reason: '',
        files: [],
        // 动态字段会在 selectedFields 变化时添加
      },
      modifyRequests: [],
      modifyRequestTotal: 0,
      // 可修改的字段列表
      editableFields: [
        { key: '姓名', label: '姓名' },
        { key: '学号', label: '学号' },
        { key: '性别', label: '性别' },
        { key: '民族', label: '民族' },
        { key: '联系电话', label: '联系电话' },
        { key: '家庭住址', label: '家庭住址' },
        { key: '所在党支部', label: '所在党支部' },
        { key: '现班级', label: '现班级' },
        { key: '申请入党时间', label: '申请入党时间' },
        { key: '现任职务', label: '现任职务' },
        { key: '党支部书记', label: '党支部书记' }
      ],
      // 所有字段的显示配置
      basicFields: [
        { key: '姓名', label: '姓名' },
        { key: '学号', label: '学号' },
        { key: '性别', label: '性别' },
        { key: '民族', label: '民族' },
        { key: '籍贯', label: '籍贯' },
        { key: '身份证号', label: '身份证号' },
        { key: '出生日期', label: '出生日期' },
        { key: '联系电话', label: '联系电话' },
        { key: '家庭住址', label: '家庭住址' }
      ],
      partyFields: [
        { key: '所在党支部', label: '所在党支部' },
        { key: '现班级', label: '现班级' },
        { key: '申请入党时间', label: '申请入党时间' },
        { key: '是否团员', label: '是否团员' },
        { key: '是否加入数挖党支部', label: '是否加入数挖党支部' },
        { key: '当前阶段', label: '当前阶段' }
      ]
    }
  },
  computed: {
    isModifyFormValid() {
      return (
        this.selectedFields.length > 0 &&
        this.modifyForm.reason.trim() &&
        this.selectedFields.every(field => this.modifyForm[field] && this.modifyForm[field].trim())
      )
    },
    stageSpecificFields() {
      // 根据用户当前阶段返回特定字段
      const stage = this.userInfo.当前阶段
      const stageFields = {
        '积极分子': [
          { key: '党支部书记', label: '党支部书记' },
          { key: '确定积极分子时间', label: '确定积极分子时间' },
          { key: '积极分子结业时间', label: '积极分子结业时间' }
        ],
        '发展对象': [
          { key: '党支部书记', label: '党支部书记' },
          { key: '确定积极分子时间', label: '确定积极分子时间' },
          { key: '积极分子结业时间', label: '积极分子结业时间' },
          { key: '确定为发展对象时间', label: '确定为发展对象时间' },
          { key: '发展对象结业时间', label: '发展对象结业时间' },
          { key: '支委会意见时间', label: '支委会意见时间' },
          { key: '现任职务', label: '现任职务' }
        ],
        '预备党员': [
          { key: '党支部书记', label: '党支部书记' },
          { key: '确定积极分子时间', label: '确定积极分子时间' },
          { key: '积极分子结业时间', label: '积极分子结业时间' },
          { key: '确定为发展对象时间', label: '确定为发展对象时间' },
          { key: '发展对象结业时间', label: '发展对象结业时间' },
          { key: '支委会意见时间', label: '支委会意见时间' },
          { key: '现任职务', label: '现任职务' },
          { key: '发展为预备党员时间', label: '发展为预备党员时间' },
          { key: '支部大会决议', label: '支部大会决议' },
          { key: '发展类型', label: '发展类型' },
          { key: '第一入党介绍人', label: '第一入党介绍人' },
          { key: '第二入党介绍人', label: '第二入党介绍人' }
        ],
        '正式党员': [
          { key: '党支部书记', label: '党支部书记' },
          { key: '确定积极分子时间', label: '确定积极分子时间' },
          { key: '积极分子结业时间', label: '积极分子结业时间' },
          { key: '确定为发展对象时间', label: '确定为发展对象时间' },
          { key: '发展对象结业时间', label: '发展对象结业时间' },
          { key: '支委会意见时间', label: '支委会意见时间' },
          { key: '现任职务', label: '现任职务' },
          { key: '发展为预备党员时间', label: '发展为预备党员时间' },
          { key: '支部大会决议', label: '支部大会决议' },
          { key: '发展类型', label: '发展类型' },
          { key: '第一入党介绍人', label: '第一入党介绍人' },
          { key: '第二入党介绍人', label: '第二入党介绍人' },
          { key: '是否按时转正', label: '是否按时转正' },
          { key: '转正时间', label: '转正时间' },
          { key: '学历', label: '学历' },
          { key: '个人身份', label: '个人身份' }
        ]
      }
      return stageFields[stage] || []
    }
  },
  beforeRouteLeave(to, from, next) {
    if (!this.profileCompleted) {
      alert('首次登录请先完成个人信息绑定')
      next(false)
      return
    }
    next()
  },
  methods: {
    async fetchProfile() {
      const t = sessionStorage.getItem('token') || ''
      const headers = t ? { Authorization: 'Bearer ' + t } : {}
      try {
        const loginUser = sessionStorage.getItem('username') || ''
        const rSid = sessionStorage.getItem('registered_studentId') || ''
        const rName = sessionStorage.getItem('registered_name') || ''
        const rMajor = sessionStorage.getItem('registered_major') || ''
        const rClass = sessionStorage.getItem('registered_className') || ''

        // 先尝试获取登录后的个人资料
        let data = null
        try {
          const resp = await fetch('/api/profile/me', { headers })
          if (resp.ok) data = await resp.json()
        } catch (_) {}

        if (data) {
          this.profileCompleted = !!data.profileCompleted
          if (data.name) this.userInfo.姓名 = data.name
          if (data.branch) this.userInfo.所在党支部 = data.branch
          if (data.className) this.userInfo.现班级 = data.className
          if (data.politic) this.userInfo.当前阶段 = data.politic
          if (data.studentNo || data.username) this.userInfo.学号 = (data.studentNo || data.username)
        } else {
          this.profileCompleted = false
        }

        const uname = (data && data.username) || loginUser || rSid
        this.form.studentNo = /^\d{11}$/.test(uname) ? uname : this.form.studentNo
        this.form.name = (data && data.name) || rName || this.form.name
        this.form.major = (data && data.major) || rMajor || this.form.major
        this.form.className = (data && data.className) || rClass || this.form.className

        // 若仍为空，则调用注册信息接口兜底
        if ((!this.form.name || !this.form.major || !this.form.className) && /^\d{11}$/.test(uname)) {
          try {
            const regResp = await fetch('/api/profile/registration?username=' + encodeURIComponent(uname), { headers })
            if (regResp.ok) {
              const reg = await regResp.json()
              if (!this.form.name && reg.name) this.form.name = reg.name
              if (!this.form.major && reg.major) this.form.major = reg.major
              if (!this.form.className && reg.className) this.form.className = reg.className
              if (!this.userInfo.学号) this.userInfo.学号 = reg.username || uname
            }
          } catch (_) {}
        }

        // 拉取详细信息用于个人信息展示
        try {
          const dResp = await fetch('/api/profile/details', { headers })
          if (dResp.ok) {
            const det = await dResp.json()
            if (det.gender) this.userInfo.性别 = det.gender
            if (det.nation) this.userInfo.民族 = det.nation
            const nativePlace = [det.province, det.city, det.district].filter(Boolean).join('/').trim()
            if (nativePlace) this.userInfo.籍贯 = nativePlace
            if (det.idCard) this.userInfo.身份证号 = det.idCard
            if (det.birthday) this.userInfo.出生日期 = det.birthday
            if (det.phone) this.userInfo.联系电话 = det.phone
            if (det.homeAddress) this.userInfo.家庭住址 = det.homeAddress
            if (det.joinPartyTime) this.userInfo.申请入党时间 = det.joinPartyTime
            if (det.partyPost) this.userInfo.现任职务 = det.partyPost
            if (det.extraInfo && det.extraInfo.partySecretary) this.userInfo.党支部书记 = det.extraInfo.partySecretary
          }
        } catch (_) {}
      } catch { this.profileCompleted = false }
    },
    async fetchModifyRequests() {
      const t = sessionStorage.getItem('token') || ''
      const headers = t ? { Authorization: 'Bearer ' + t } : {}
      try {
        const resp = await fetch('/api/profile/applications?page=0&size=3', { headers })
        if (resp.ok) {
          const data = await resp.json()
          this.modifyRequestTotal = data.totalElements || 0
          this.modifyRequests = data.content.map(req => ({
            id: req.id,
            submitTime: this.formatDate(req.applyTime),
            status: (req.status || '').toLowerCase(),
            reason: req.reason || '无',
            modifiedData: req.afterData || {},
            files: req.attachments || [],
            feedback: req.rejectReason,
            reviewTime: this.formatDate(req.reviewTime)
          }))
        }
      } catch (e) { console.error('Failed to load applications', e) }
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
    
    async withdrawRequest(id) {
      if (!confirm('确定要撤回该申请吗？')) return
      const t = sessionStorage.getItem('token') || ''
      const headers = t ? { Authorization: 'Bearer ' + t, 'Content-Type': 'application/json' } : {}
      try {
        const resp = await fetch(`/api/profile/applications/${id}/withdraw`, { method: 'POST', headers })
        if (resp.ok) {
          alert('撤回成功')
          this.fetchModifyRequests()
        } else {
          alert('撤回失败')
        }
      } catch (e) { alert('撤回异常') }
    },
    
    onStudentNoInput() {
      this.form.studentNo = this.form.studentNo.replace(/\D/g, '').slice(0, 11)
    },
    async submitProfile() {
      if (!this.form.studentNo || this.form.studentNo.length !== 11) { alert('请输入11位学号'); return }
      if (!this.form.name || !/^[\u4e00-\u9fa5]+$/.test(this.form.name)) { alert('请输入中文姓名'); return }
      if (!this.form.major) { alert('请选择专业'); return }
      if (!/^\d{4}$/.test(this.form.className)) { alert('班级格式为4位数字'); return }
      if (!this.form.branch) { alert('请选择党支部'); return }
      if (!this.form.politic) { alert('请选择政治面貌'); return }
      const t = sessionStorage.getItem('token') || ''
      const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
      const body = { studentNo: this.form.studentNo, name: this.form.name, major: this.form.major, className: this.form.className, branch: this.form.branch, politic: this.form.politic }
      try {
        const resp = await fetch('/api/profile/submit', { method: 'POST', headers, body: JSON.stringify(body) })
        if (!resp.ok) {
          const msg = await resp.text(); alert(msg.includes('invalid') ? '信息不合法，请检查' : '提交失败'); return
        }
        const detailsOk = this.details.gender && /^\d{17}[0-9Xx]$/.test(this.details.idCard) && /^1\d{10}$/.test(this.details.phone) && !!this.details.homeAddress
        if (!detailsOk) { alert('请补充有效的详细信息'); return }
        const d = await fetch('/api/profile/details', { method:'POST', headers, body: JSON.stringify({ gender:this.details.gender, nation:this.details.nation, province:this.details.province, city:this.details.city, district:this.details.district, idCard:this.details.idCard, birthday:this.details.birthday, phone:this.details.phone, homeAddress:this.details.homeAddress, leagueMember: false }) })
        if (!d.ok) { const t = await d.text(); alert(t || '详情提交失败'); return }
        alert('信息提交成功')
        this.profileCompleted = true
        this.$router.push('/indexUser')
      } catch { alert('提交异常，请稍后再试') }
    },
    getStatusText(status) {
      if (!status) return '未知'
      const statusMap = {
        pending: '待审核',
        approved: '已通过',
        rejected: '未通过',
        withdrawn: '已撤回'
      }
      return statusMap[status.toLowerCase()] || status
    },
    
    getFieldLabel(field) {
      const fieldMap = {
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
        partySecretary: '党支部书记',
        '姓名': '姓名',
        '学号': '学号',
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
        '现任职务': '现任职务',
        '党支部书记': '党支部书记',
        '确定积极分子时间': '确定积极分子时间',
        '积极分子结业时间': '积极分子结业时间',
        '确定为发展对象时间': '确定为发展对象时间',
        '发展对象结业时间': '发展对象结业时间',
        '支委会意见时间': '支委会意见时间',
        '发展为预备党员时间': '发展为预备党员时间',
        '支部大会决议': '支部大会决议',
        '发展类型': '发展类型',
        '第一入党介绍人': '第一入党介绍人',
        '第二入党介绍人': '第二入党介绍人',
        '是否按时转正': '是否按时转正',
        '转正时间': '转正时间',
        '学历': '学历',
        '个人身份': '个人身份'
      }
      return fieldMap[field] || field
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
        
        this.modifyForm.files.push(file)
      })
      
      // 清空文件输入，以便再次选择同一文件
      this.$refs.fileInput.value = ''
    },
    
    removeFile(index) {
      this.modifyForm.files.splice(index, 1)
    },
    
    formatFileSize(bytes) {
      if (bytes === 0) return '0 Bytes'
      const k = 1024
      const sizes = ['Bytes', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    },
    
    async handleModifySubmit() {
      if (!this.isModifyFormValid) {
        alert('请完善修改申请信息')
        return
      }
      
      try {
        const map = { 
          '姓名':'name', 
          '现班级':'className', 
          '所在党支部':'branch', 
          '政治面貌':'politic', 
          '专业':'major',
          '学号':'studentNo',
          '性别':'gender',
          '民族':'nation',
          '联系电话':'phone',
          '家庭住址':'homeAddress',
          '申请入党时间':'joinPartyTime',
          '现任职务':'partyPost',
          '党支部书记':'partySecretary'
        }
        const changes = {}
        this.selectedFields.forEach(field => {
          const k = map[field] || field
          changes[k] = this.modifyForm[field]
        })
        const attachments = []
        for (const file of this.modifyForm.files) {
          const uploaded = await this.uploadFile(file)
          attachments.push(uploaded)
        }
        const t = sessionStorage.getItem('token') || ''
        const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
        const resp = await fetch('/api/profile/update', {
          method: 'POST',
          headers,
          body: JSON.stringify({
            reason: this.modifyForm.reason,
            changes,
            attachments
          })
        })
        if (!resp.ok) {
          const error = await resp.json().catch(() => ({}))
          alert(error.message || '修改提交失败')
          return
        }
        alert('修改申请已提交')
        this.showModifyModal = false
        this.resetModifyForm()
        this.fetchProfile()
        this.fetchModifyRequests()
      } catch (error) {
        console.error('提交失败:', error)
        alert('修改申请提交失败，请重试')
      }
    },
    async uploadFile(file) {
      const formData = new FormData()
      formData.append('file', file)
      const t = sessionStorage.getItem('token') || ''
      const headers = t ? { Authorization: 'Bearer ' + t } : {}
      const resp = await fetch('/api/upload', {
        method: 'POST',
        headers,
        body: formData
      })
      if (!resp.ok) {
        throw new Error('附件上传失败')
      }
      return await resp.json()
    },
    
    resetModifyForm() {
      this.selectedFields = []
      this.modifyForm = {
        reason: '',
        files: []
      }
    },
    
    goBack() {
      this.$router.push('/indexUser')
    }
  },
  watch: {
    selectedFields(newFields) {
      // 当选择的字段变化时，初始化修改表单
      newFields.forEach(field => {
        if (!this.modifyForm.hasOwnProperty(field)) {
          this.$set(this.modifyForm, field, '')
        }
      })
      
      // 移除不再选择的字段
      Object.keys(this.modifyForm).forEach(key => {
        if (!['reason', 'files'].includes(key) && !newFields.includes(key)) {
          this.$delete(this.modifyForm, key)
        }
      })
    }
  },
  mounted() {
    this.fetchProfile()
    this.fetchModifyRequests()
    if (this.$route && this.$route.query && this.$route.query.edit) {
      this.showModifyModal = true
    }
  }
  ,
  created() {
    try {
      const loginUser = sessionStorage.getItem('username') || ''
      const rSid = sessionStorage.getItem('registered_studentId') || ''
      const rName = sessionStorage.getItem('registered_name') || ''
      const rMajor = sessionStorage.getItem('registered_major') || ''
      const rClass = sessionStorage.getItem('registered_className') || ''
      if (/^\d{11}$/.test(loginUser || rSid)) this.form.studentNo = (loginUser || rSid)
      if (rName) this.form.name = rName
      if (rMajor) this.form.major = rMajor
      if (rClass) this.form.className = rClass
    } catch (_) {}
  }
}
</script>

<style scoped>
.user-member-info-container {
  min-height: 85vh;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  font-family: 'Arial', sans-serif;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.info-header h1 {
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

.info-content {
  max-width: 1400px;
  margin: 0 auto;
}
.initial-form { background: white; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.08); padding: 20px; margin-bottom: 20px }
.form-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px }
.form-item { display: flex; flex-direction: column; gap: 6px }
.form-actions { margin-top: 12px; display: flex; justify-content: flex-end }

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  align-items: stretch;
  min-height: 600px;
}

.personal-info-section,
.modify-history-section {
  background: white;
  padding: 25px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  height: 650px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
  flex-shrink: 0;
}

.section-header h2 {
  color: #333;
  margin: 0;
  font-size: 1.3rem;
}

.request-count {
  color: #666;
  font-size: 0.9rem;
  background: #f5f5f5;
  padding: 4px 12px;
  border-radius: 12px;
}

.modify-btn {
  padding: 10px 20px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.modify-btn:hover {
  background: #1565c0;
  transform: translateY(-1px);
}

.info-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 10px;
  padding: 0;
  border: 1px solid #e9ecef;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.info-scroll-container {
  flex: 1;
  overflow-y: auto;
  padding: 25px;
}

.info-grid {
  display: flex;
  flex-direction: column;
  gap: 25px;
  min-height: min-content;
}

.info-group h3 {
  color: #d32f2f;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 2px solid #e0e0e0;
  font-size: 1.1rem;
  position: sticky;
  top: 0;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  z-index: 1;
  padding: 8px 0;
  margin-top: -8px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  transition: background-color 0.2s;
}

.info-item:hover {
  background: rgba(255, 255, 255, 0.5);
  border-radius: 4px;
  padding: 12px 8px;
}

.info-item label {
  font-weight: 600;
  color: #333;
  width: 120px;
  font-size: 0.9rem;
}

.info-item span {
  color: #555;
  text-align: right;
  flex: 1;
  font-size: 0.9rem;
  word-break: break-word;
  padding-left: 10px;
}

/* 修改申请历史样式 */
.history-container {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  flex: 1;
}

.request-item {
  border: 1px solid #e8e8e8;
  border-radius: 10px;
  padding: 20px;
  background: #fafafa;
  transition: all 0.3s ease;
}

.request-item:hover {
  border-color: #1976d2;
  box-shadow: 0 2px 12px rgba(25, 118, 210, 0.1);
  transform: translateY(-2px);
}

.request-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.request-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.request-id {
  font-weight: bold;
  color: #333;
  font-size: 0.9rem;
}

.request-time {
  color: #666;
  font-size: 0.8rem;
}

.request-status {
  padding: 6px 12px;
  border-radius: 15px;
  font-size: 0.8rem;
  font-weight: bold;
  white-space: nowrap;
}

.request-status.pending {
  background: #fff3cd;
  color: #856404;
  border: 1px solid #ffeaa7;
}

.request-status.approved {
  background: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.request-status.rejected {
  background: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}

.request-status.withdrawn {
  background: #e2e3e5;
  color: #383d41;
  border: 1px solid #d6d8db;
}

.request-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.modify-summary {
  padding: 12px;
  background: white;
  border-radius: 6px;
  border-left: 3px solid #1976d2;
}

.summary-item {
  display: flex;
  gap: 8px;
}

.summary-item strong {
  color: #333;
  font-size: 0.9rem;
  white-space: nowrap;
}

.summary-item span {
  color: #555;
  font-size: 0.9rem;
}

.request-meta {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.reason,
.feedback,
.attachments,
.review-time {
  padding: 12px;
  background: white;
  border-radius: 6px;
  border-left: 3px solid #28a745;
}

.feedback {
  border-left-color: #dc3545;
}

.attachments {
  border-left-color: #ffc107;
}

.review-time {
  border-left-color: #6c757d;
}

.reason strong,
.feedback strong,
.attachments strong,
.review-time strong {
  color: #333;
  font-size: 0.9rem;
  display: block;
  margin-bottom: 5px;
}

.reason p,
.feedback p {
  margin: 0;
  color: #666;
  line-height: 1.4;
  font-size: 0.9rem;
}

.file-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 5px;
}

.file-tag {
  background: #e3f2fd;
  color: #1976d2;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 0.8rem;
  border: 1px solid #bbdefb;
}

.no-history {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  color: #666;
  text-align: center;
}

.empty-icon {
  font-size: 3rem;
  opacity: 0.5;
}

.empty-state p {
  margin: 0;
  font-size: 1rem;
}

.empty-btn {
  padding: 8px 20px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.empty-btn:hover {
  background: #1565c0;
  transform: translateY(-1px);
}

/* 滚动条样式 */
.info-scroll-container::-webkit-scrollbar,
.history-container::-webkit-scrollbar {
  width: 6px;
}

.info-scroll-container::-webkit-scrollbar-track,
.history-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.info-scroll-container::-webkit-scrollbar-thumb,
.history-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.info-scroll-container::-webkit-scrollbar-thumb:hover,
.history-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 弹窗样式和其他样式保持不变 */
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

.modify-modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  border-bottom: 1px solid #eee;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px 12px 0 0;
}

.modal-header h3 {
  margin: 0;
  color: #333;
  font-size: 1.2rem;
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
  border-radius: 50%;
  transition: all 0.3s;
}

.close-btn:hover {
  color: #333;
  background: #f0f0f0;
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 25px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding: 20px 25px;
  border-top: 1px solid #eee;
  background: #f8f9fa;
  border-radius: 0 0 12px 12px;
}

/* 修改表单样式 */
.modify-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-section h4 {
  color: #333;
  margin-bottom: 15px;
  font-size: 1rem;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.field-selection {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 10px;
}

.field-checkbox {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 12px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  transition: all 0.3s;
  background: white;
}

.field-checkbox:hover {
  border-color: #1976d2;
  background: #f8f9fa;
  transform: translateY(-1px);
}

.field-checkbox input[type="checkbox"] {
  display: none;
}

.checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid #ddd;
  border-radius: 4px;
  position: relative;
  transition: all 0.3s;
  flex-shrink: 0;
}

.field-checkbox input[type="checkbox"]:checked + .checkmark {
  background: #1976d2;
  border-color: #1976d2;
}

.field-checkbox input[type="checkbox"]:checked + .checkmark::after {
  content: '✓';
  color: white;
  font-size: 12px;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.modify-inputs {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-weight: 600;
  color: #333;
  font-size: 0.9rem;
}

.form-group input,
.modify-form textarea {
  padding: 12px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 6px;
  font-size: 0.9rem;
  transition: all 0.3s;
  background: white;
}

.form-group input:focus,
.modify-form textarea:focus {
  outline: none;
  border-color: #1976d2;
  box-shadow: 0 0 0 3px rgba(25, 118, 210, 0.1);
}

.current-value {
  font-size: 0.8rem;
  color: #666;
  background: #f8f9fa;
  padding: 6px 10px;
  border-radius: 4px;
  border-left: 3px solid #6c757d;
}

.modify-form textarea {
  resize: vertical;
  min-height: 100px;
}

/* 文件上传样式 */
.upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafafa;
}

.upload-area:hover {
  border-color: #1976d2;
  background: #f0f7ff;
}

.upload-placeholder {
  color: #666;
}

.upload-icon {
  font-size: 2rem;
  display: block;
  margin-bottom: 10px;
  opacity: 0.6;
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
  padding: 10px 15px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.file-item:hover {
  border-color: #1976d2;
  background: #f8f9fa;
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
  padding: 6px 12px;
  background: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.8rem;
  transition: all 0.3s;
}

.remove-btn:hover {
  background: #d32f2f;
  transform: translateY(-1px);
}

/* 按钮样式 */
.cancel-btn,
.submit-btn {
  padding: 12px 30px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 600;
  transition: all 0.3s;
}

.cancel-btn {
  background: #6c757d;
  color: white;
}

.cancel-btn:hover {
  background: #5a6268;
  transform: translateY(-1px);
}

.submit-btn {
  background: #1976d2;
  color: white;
}

.submit-btn:hover:not(:disabled) {
  background: #1565c0;
  transform: translateY(-1px);
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .personal-info-section,
  .modify-history-section {
    padding: 20px;
    height: auto;
    min-height: 500px;
  }
}

@media (max-width: 768px) {
  .user-member-info-container {
    padding: 15px;
  }
  
  .info-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .content-grid {
    gap: 15px;
  }
  
  .personal-info-section,
  .modify-history-section {
    padding: 15px;
    height: auto;
  }
  
  .section-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .info-grid {
    gap: 20px;
  }
  
  .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
  
  .info-item label {
    min-width: auto;
  }
  
  .field-selection {
    grid-template-columns: 1fr;
  }
  
  .modal-footer {
    flex-direction: column;
  }
  
  .cancel-btn,
  .submit-btn {
    width: 100%;
  }
}
</style>
