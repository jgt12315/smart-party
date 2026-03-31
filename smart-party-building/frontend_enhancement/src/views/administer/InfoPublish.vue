<template>
  <div class="info-publish-container">
    <div class="publish-header">
      <h1>党建信息发布</h1>
      <button class="back-btn" @click="goBack">返回首页</button>
    </div>

    <div class="publish-content">
      <!-- 功能选项卡 -->
      <div class="function-tabs">
        <button 
          :class="['tab-btn', { active: activeTab === 'publish' }]"
          @click="activeTab = 'publish'"
        >
          信息编辑
        </button>
        <button 
          :class="['tab-btn', { active: activeTab === 'manage' }]"
          @click="activeTab = 'manage'"
        >
          信息管理
        </button>
      </div>

      <!-- 信息编辑区域 -->
      <div v-if="activeTab === 'publish'" class="publish-section">
        <div class="publish-form">
          <div class="form-group">
            <label>信息类型 <span class="required">*</span></label>
            <select v-model="newInfo.type">
              <option value="recommend">推优公示</option>
              <option value="activity">活动通知</option>
              <option value="news">党建新闻</option>
              <option value="policy">政策文件</option>
              <option value="other">其他信息</option>
            </select>
          </div>

          <div class="form-group">
            <label>信息标题 <span class="required">*</span></label>
            <input 
              type="text" 
              v-model="newInfo.title" 
              placeholder="请输入信息标题"
              maxlength="100"
            >
            <span class="char-count">{{ newInfo.title.length }}/100</span>
          </div>

          <div class="form-group">
            <label>发布范围 <span class="required">*</span></label>
            <div class="branch-selection">
              <label class="radio-label">
                <input 
                  type="radio" 
                  v-model="newInfo.publishScope" 
                  value="all"
                >
                全系统
              </label>
              <label class="radio-label">
                <input 
                  type="radio" 
                  v-model="newInfo.publishScope" 
                  value="specific"
                >
                指定党支部
              </label>
            </div>
            <div v-if="newInfo.publishScope === 'specific'" class="specific-branches">
              <div 
                v-for="branch in branchList" 
                :key="branch.value"
                class="branch-checkbox"
              >
                <label>
                  <input 
                    type="checkbox" 
                    :value="branch.value" 
                    v-model="newInfo.selectedBranches"
                  >
                  {{ branch.label }}
                </label>
              </div>
            </div>
          </div>

          <div class="form-group">
            <label>公示/生效时长 <span class="required">*</span></label>
            <div class="duration-selection">
              <select v-model="newInfo.durationUnit">
                <option value="days">天</option>
                <option value="weeks">周</option>
                <option value="months">月</option>
                <option value="permanent">永久</option>
              </select>
              <input 
                v-if="newInfo.durationUnit !== 'permanent'"
                type="number" 
                v-model="newInfo.duration" 
                min="1" 
                max="365"
                placeholder="时长"
              >
            </div>
          </div>

          <div class="form-group">
            <label>信息内容 <span class="required">*</span></label>
            <div class="editor-toolbar">
              <button @click="formatText('bold')" title="加粗">B</button>
              <button @click="formatText('italic')" title="斜体">I</button>
              <button @click="formatText('underline')" title="下划线">U</button>
              <button @click="insertImage" title="插入图片">📷</button>
              <button @click="insertLink" title="插入链接">🔗</button>
            </div>
            <textarea 
              v-model="newInfo.content" 
              placeholder="请输入信息内容..."
              rows="12"
              ref="editor"
            ></textarea>
            <span class="char-count">{{ newInfo.content.length }}/5000</span>
          </div>

          <div class="form-group">
            <label>附件上传</label>
            <div class="file-upload">
              <input 
                type="file" 
                ref="fileInput" 
                @change="handleFileUpload" 
                multiple
                style="display: none"
              >
              <button class="upload-btn" @click="$refs.fileInput.click()">
                选择文件
              </button>
              <span class="file-tip">支持图片、文档等格式，单个文件不超过10MB</span>
            </div>
            <div v-if="newInfo.attachments.length > 0" class="file-list">
              <div 
                v-for="(file, index) in newInfo.attachments" 
                :key="index"
                class="file-item"
              >
                <span class="file-name">{{ file.name }}</span>
                <button class="remove-file" @click="removeFile(index)">×</button>
              </div>
            </div>
          </div>

          <div class="publish-options">
            <label class="checkbox-label">
              <input 
                type="checkbox" 
                v-model="newInfo.scheduledPublish"
              >
              定时发布
            </label>
            <div v-if="newInfo.scheduledPublish" class="schedule-time">
              <label>发布时间：</label>
              <input 
                type="datetime-local" 
                v-model="newInfo.scheduleTime"
                :min="minScheduleTime"
              >
            </div>
          </div>

          <div class="form-actions">
            <button class="save-btn" @click="saveDraft">保存草稿</button>
            <button class="preview-btn" @click="previewInfo">预览</button>
            <button class="publish-btn" @click="publishInfo" :disabled="!canPublish">
              {{ newInfo.scheduledPublish ? '设置定时发布' : '立即发布' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 信息管理区域 -->
      <div v-else class="manage-section">
        <div class="manage-header">
          <div class="search-box">
            <input 
              type="text" 
              v-model="searchKeyword" 
              placeholder="搜索标题或内容..."
              @keyup.enter="searchInfo"
            >
            <button class="search-btn" @click="searchInfo">搜索</button>
          </div>
          <div class="filter-options">
            <select v-model="filterType">
              <option value="all">全部类型</option>
              <option value="recommend">推优公示</option>
              <option value="activity">活动通知</option>
              <option value="news">党建新闻</option>
              <option value="policy">政策文件</option>
              <option value="other">其他信息</option>
            </select>
            <select v-model="filterStatus">
              <option value="all">全部状态</option>
              <option value="published">已发布</option>
              <option value="draft">草稿</option>
              <option value="scheduled">定时发布</option>
              <option value="expired">已过期</option>
              <option value="archived">已归档</option>
            </select>
          </div>
        </div>

        <div class="info-list">
          <table class="info-table">
            <thead>
              <tr>
                <th width="60">ID</th>
                <th width="200">标题</th>
                <th width="100">类型</th>
                <th width="120">发布范围</th>
                <th width="140">发布时间</th>
                <th width="140">过期时间</th>
                <th width="80">状态</th>
                <th width="180">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="info in filteredInfoList" :key="info.id">
                <td>{{ info.id }}</td>
                <td class="title-cell">
                  <div class="title-content" :title="info.title">
                    {{ info.title }}
                  </div>
                </td>
                <td>
                  <span :class="['type-tag', info.type]">
                    {{ getTypeText(info.type) }}
                  </span>
                </td>
                <td>{{ getScopeText(info.publishScope, info.selectedBranches) }}</td>
                <td>{{ info.publishTime || '--' }}</td>
                <td>{{ info.expireTime || '--' }}</td>
                <td>
                  <span :class="['status-tag', info.status]">
                    {{ getStatusText(info.status) }}
                  </span>
                </td>
                <td>
                  <div class="action-buttons">
                    <button 
                      v-if="info.status === 'draft'" 
                      class="edit-btn"
                      @click="editInfo(info)"
                    >
                      编辑
                    </button>
                    <button 
                      v-if="info.status === 'draft' || info.status === 'scheduled'" 
                      class="publish-btn"
                      @click="publishSingleInfo(info.id)"
                    >
                      {{ info.status === 'scheduled' ? '立即发布' : '发布' }}
                    </button>
                    <button 
                      class="view-btn"
                      @click="viewInfo(info)"
                    >
                      查看
                    </button>
                    <button 
                      v-if="info.status === 'published' || info.status === 'expired'" 
                      class="archive-btn"
                      @click="archiveInfo(info.id)"
                    >
                      下架
                    </button>
                    <button 
                      v-if="info.status !== 'archived'" 
                      class="delete-btn"
                      @click="deleteInfo(info.id)"
                    >
                      删除
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
          <div v-if="filteredInfoList.length === 0" class="empty-state">
            <p>暂无信息数据</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 查看信息弹窗 -->
    <div v-if="showViewModal" class="modal-overlay view-modal-overlay" @click="showViewModal = false">
      <div class="modal-content view-modal" @click.stop>
        <div class="modal-header">
          <h2>{{ viewingInfo.title }}</h2>
          <button class="close-btn" @click="showViewModal = false">×</button>
        </div>
        
        <div class="modal-body">
          <div class="info-meta">
            <div class="meta-item">
              <strong>信息类型：</strong>
              <span :class="['type-tag', viewingInfo.type]">
                {{ getTypeText(viewingInfo.type) }}
              </span>
            </div>
            <div class="meta-item">
              <strong>发布范围：</strong>
              <span>{{ getScopeText(viewingInfo.publishScope, viewingInfo.selectedBranches) }}</span>
            </div>
            <div class="meta-item">
              <strong>发布时间：</strong>
              <span>{{ viewingInfo.publishTime || '--' }}</span>
            </div>
            <div class="meta-item">
              <strong>过期时间：</strong>
              <span>{{ viewingInfo.expireTime || '--' }}</span>
            </div>
            <div class="meta-item">
              <strong>信息状态：</strong>
              <span :class="['status-tag', viewingInfo.status]">
                {{ getStatusText(viewingInfo.status) }}
              </span>
            </div>
          </div>
          
          <div class="info-content">
            <h3>信息内容</h3>
            <div class="content-body">
              {{ viewingInfo.content }}
            </div>
          </div>

          <div v-if="viewingInfo.attachments && viewingInfo.attachments.length > 0" class="info-attachments">
            <h3>附件列表</h3>
            <div class="attachments-list">
              <div 
                v-for="(file, index) in viewingInfo.attachments" 
                :key="index"
                class="attachment-item"
              >
                <span class="file-icon">📎</span>
                <span class="file-name">{{ file.name }}</span>
                <span v-if="file.size" style="margin-right: 10px; color: #666">{{ file.size }}</span>
                <button class="download-btn" @click="downloadFile(file)">下载</button>
              </div>
            </div>
          </div>

          <div class="info-actions" v-if="viewingInfo.status === 'draft' || viewingInfo.status === 'scheduled'">
            <button class="edit-large-btn" @click="editInfoFromModal(viewingInfo)">
              ✏️ 编辑信息
            </button>
            <button class="publish-large-btn" @click="publishFromModal(viewingInfo.id)">
              📢 {{ viewingInfo.status === 'scheduled' ? '立即发布' : '发布信息' }}
            </button>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="close-large-btn" @click="showViewModal = false">
            关闭
          </button>
        </div>
      </div>
    </div>

    <!-- 预览弹窗 -->
    <div v-if="showPreview" class="modal-overlay" @click="showPreview = false">
      <div class="modal-content preview-modal" @click.stop>
        <div class="modal-header">
          <h3>信息预览</h3>
          <button class="close-btn" @click="showPreview = false">×</button>
        </div>
        <div class="modal-body">
          <div class="preview-content">
            <h2 class="preview-title">{{ newInfo.title }}</h2>
            <div class="preview-meta">
              <span>类型：{{ getTypeText(newInfo.type) }}</span>
              <span>发布范围：{{ getScopeText(newInfo.publishScope, newInfo.selectedBranches) }}</span>
              <span>公示时长：{{ getDurationText(newInfo.duration, newInfo.durationUnit) }}</span>
              <span v-if="newInfo.scheduledPublish">发布时间：{{ formatScheduleTime(newInfo.scheduleTime) }}</span>
            </div>
            <div class="preview-body">
              {{ newInfo.content }}
            </div>
            <div v-if="newInfo.attachments.length > 0" class="preview-attachments">
              <h4>附件：</h4>
              <ul>
                <li v-for="(file, index) in newInfo.attachments" :key="index">
                  {{ file.name }}
                </li>
              </ul>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="close-large-btn" @click="showPreview = false">关闭预览</button>
          <button class="publish-large-btn" @click="publishInfo" :disabled="!canPublish">
            {{ newInfo.scheduledPublish ? '确认定时发布' : '确认发布' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'InfoPublish',
  data() {
    return {
      activeTab: 'publish',
      newInfo: {
        type: 'recommend',
        title: '',
        publishScope: 'all',
        selectedBranches: [],
        duration: 7,
        durationUnit: 'days',
        content: '',
        attachments: [],
        scheduledPublish: false,
        scheduleTime: ''
      },
      searchKeyword: '',
      filterType: 'all',
      filterStatus: 'all',
      showPreview: false,
      showViewModal: false,
      viewingInfo: {},
      branchList: [
        { label: '计算机学生党支部', value: '计算机学生党支部' },
        { label: '软件工程学生第一党支部', value: '软件工程学生第一党支部' },
        { label: '软件工程学生第二党支部', value: '软件工程学生第二党支部' },
        { label: '网络（安全）学生党支部', value: '网络（安全）学生党支部' },
        { label: '数据挖掘实验室学生党支部', value: '数据挖掘实验室学生党支部' },
        { label: '研究生党支部', value: '研究生党支部' }
      ],
      infoList: []
    }
  },
  mounted() {
    // this.loadBranches() // No longer need to load dynamically
    this.loadInfoList()
  },
  computed: {
    canPublish() {
      return this.newInfo.title.trim() !== '' && 
             this.newInfo.content.trim() !== '' &&
             (this.newInfo.publishScope === 'all' || this.newInfo.selectedBranches.length > 0)
    },
    minScheduleTime() {
      const now = new Date()
      now.setMinutes(now.getMinutes() + 10) // 最少10分钟后
      return now.toISOString().slice(0, 16)
    },
    filteredInfoList() {
      let filtered = this.infoList
      
      // 按搜索关键词过滤
      if (this.searchKeyword) {
        const keyword = this.searchKeyword.toLowerCase()
        filtered = filtered.filter(info => 
          info.title.toLowerCase().includes(keyword) || 
          info.content.toLowerCase().includes(keyword)
        )
      }
      
      // 按类型过滤
      if (this.filterType !== 'all') {
        filtered = filtered.filter(info => info.type === this.filterType)
      }
      
      // 按状态过滤
      if (this.filterStatus !== 'all') {
        filtered = filtered.filter(info => info.status === this.filterStatus)
      }
      
      return filtered
    }
  },
  methods: {
    // 文本格式化方法
    // 优化：直接插入HTML标签，以便在 InfoView 中通过 v-html 正确渲染
    formatText(type) {
      const textarea = this.$refs.editor
      const start = textarea.selectionStart
      const end = textarea.selectionEnd
      const selectedText = this.newInfo.content.substring(start, end)
      
      let formattedText = selectedText
      switch (type) {
        case 'bold':
          formattedText = `<b>${selectedText}</b>`
          break
        case 'italic':
          formattedText = `<i>${selectedText}</i>`
          break
        case 'underline':
          formattedText = `<u>${selectedText}</u>`
          break
      }
      
      this.newInfo.content = 
        this.newInfo.content.substring(0, start) + 
        formattedText + 
        this.newInfo.content.substring(end)
    },
    
    insertImage() {
      const imageUrl = prompt('请输入图片URL：')
      if (imageUrl) {
        const textarea = this.$refs.editor
        const start = textarea.selectionStart
        // 插入HTML img标签
        this.newInfo.content = 
          this.newInfo.content.substring(0, start) + 
          `<img src="${imageUrl}" alt="图片" style="max-width:100%"/>` + 
          this.newInfo.content.substring(start)
      }
    },
    
    insertLink() {
      const url = prompt('请输入链接URL：')
      const text = prompt('请输入链接文本：', url)
      if (url && text) {
        const textarea = this.$refs.editor
        const start = textarea.selectionStart
        // 插入HTML a标签
        this.newInfo.content = 
          this.newInfo.content.substring(0, start) + 
          `<a href="${url}" target="_blank">${text}</a>` + 
          this.newInfo.content.substring(start)
      }
    },
    
    // 文件处理
    async handleFileUpload(event) {
      const files = Array.from(event.target.files)
      for (const file of files) {
        if (file.size > 10 * 1024 * 1024) {
          alert(`文件 ${file.name} 超过10MB限制`)
          continue
        }
        
        try {
          const formData = new FormData()
          formData.append('file', file)
          
          const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
          const headers = t ? { Authorization: 'Bearer ' + t } : {}
          
          // Show uploading state (optional, maybe console log for now)
          console.log(`Uploading ${file.name}...`)
          
          const resp = await fetch('/api/upload', {
            method: 'POST',
            headers,
            body: formData
          })
          
          if (resp.ok) {
            const data = await resp.json()
            this.newInfo.attachments.push({
              name: data.name || file.name,
              url: data.url,
              size: this.formatSize(data.size || file.size),
              type: data.type
            })
          } else {
            alert(`文件 ${file.name} 上传失败`)
          }
        } catch (e) {
          console.error(e)
          alert(`文件 ${file.name} 上传出错`)
        }
      }
      event.target.value = ''
    },
    
    formatSize(bytes) {
      if (bytes === 0) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    },
    
    removeFile(index) {
      this.newInfo.attachments.splice(index, 1)
    },
    
    // 下载文件方法
    downloadFile(file) {
      if (!file.url) {
        alert('该文件无法下载（缺少链接）')
        return
      }
      
      const link = document.createElement('a')
      link.href = file.url
      link.setAttribute('download', file.name)
      link.target = '_blank'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
    },
    
    // 信息操作
    async saveDraft() {
      const draftInfo = {
        ...this.newInfo,
        status: 'draft',
        selectedBranches: JSON.stringify(this.newInfo.selectedBranches),
        // Store full attachment objects (name, url, size, type)
        attachments: JSON.stringify(this.newInfo.attachments)
      }
      
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
        
        const resp = await fetch('/api/admin/notices', {
          method: 'POST',
          headers,
          body: JSON.stringify(draftInfo)
        })
        
        if (resp.ok) {
          alert('草稿保存成功！')
          this.resetForm()
          this.loadInfoList()
        } else {
          alert('保存失败')
        }
      } catch (e) {
        console.error(e)
        alert('保存失败')
      }
    },
    
    async publishInfo() {
      const publishTime = this.newInfo.scheduledPublish ? 
        new Date(this.newInfo.scheduleTime) : new Date()
      
      const expireTime = this.calculateExpireTime(publishTime)
      
      const newInfo = {
        ...this.newInfo,
        status: this.newInfo.scheduledPublish ? 'scheduled' : 'published',
        publishTime: this.newInfo.scheduledPublish ? null : publishTime.toISOString(),
        scheduleTime: this.newInfo.scheduledPublish ? this.newInfo.scheduleTime : null,
        expireTime: expireTime ? new Date(expireTime).toISOString() : null,
        publisher: '管理员',
        selectedBranches: JSON.stringify(this.newInfo.selectedBranches),
        attachments: JSON.stringify(this.newInfo.attachments)
      }
      
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
        
        const resp = await fetch('/api/admin/notices', {
          method: 'POST',
          headers,
          body: JSON.stringify(newInfo)
        })
        
        if (resp.ok) {
          if (this.newInfo.scheduledPublish) {
            alert(`定时发布设置成功！信息将在 ${this.formatScheduleTime(this.newInfo.scheduleTime)} 自动发布`)
          } else {
            alert('信息发布成功！')
          }
          this.resetForm()
          this.loadInfoList()
        } else {
          alert('发布失败')
        }
      } catch (e) {
        console.error(e)
        alert('发布失败')
      }
    },
    
    calculateExpireTime(publishTime) {
      if (this.newInfo.durationUnit === 'permanent') return null
      
      const expireTime = new Date(publishTime)
      switch (this.newInfo.durationUnit) {
        case 'days':
          expireTime.setDate(expireTime.getDate() + parseInt(this.newInfo.duration))
          break
        case 'weeks':
          expireTime.setDate(expireTime.getDate() + parseInt(this.newInfo.duration) * 7)
          break
        case 'months':
          expireTime.setMonth(expireTime.getMonth() + parseInt(this.newInfo.duration))
          break
      }
      return expireTime
    },
    
    async publishSingleInfo(id) {
      const info = this.infoList.find(item => item.id === id)
      if (info) {
        const publishTime = new Date()
        const expireTime = this.calculateExpireTime(publishTime) // Note: this relies on newInfo which might not be set correctly if we are just publishing from list
        // Better to re-calculate based on info content or just set to published
        
        // Update status
        info.status = 'published'
        info.publishTime = publishTime.toISOString()
        
        try {
          const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
          const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
          const resp = await fetch(`/api/admin/notices/${id}`, {
            method: 'PUT',
            headers,
            body: JSON.stringify(info)
          })
          if (resp.ok) {
             alert('信息发布成功！')
             this.loadInfoList()
          }
        } catch (e) {
            console.error(e)
        }
      }
    },
    
    publishFromModal(id) {
      this.publishSingleInfo(id)
      this.showViewModal = false
    },
    
    async archiveInfo(id) {
      const info = this.infoList.find(item => item.id === id)
      if (info) {
        info.status = 'archived'
        try {
          const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
          const headers = t ? { 'Content-Type': 'application/json', Authorization: 'Bearer ' + t } : { 'Content-Type': 'application/json' }
          await fetch(`/api/admin/notices/${id}`, {
            method: 'PUT',
            headers,
            body: JSON.stringify(info)
          })
          alert('信息已下架！')
          this.loadInfoList()
        } catch (e) { console.error(e) }
      }
    },
    
    editInfo(info) {
      this.activeTab = 'publish'
      this.newInfo = {
        type: info.type,
        title: info.title,
        publishScope: info.publishScope,
        selectedBranches: info.selectedBranches ? JSON.parse(info.selectedBranches) : [],
        duration: 7, // Default or parse from expireTime
        durationUnit: 'days',
        content: info.content,
        attachments: info.attachments ? JSON.parse(info.attachments) : [],
        scheduledPublish: info.status === 'scheduled',
        scheduleTime: info.scheduleTime || ''
      }
      // Note: In real edit, we should probably keep the ID and update instead of create new. 
      // But for now, let's just populate form. 
      // Ideally we should track editingId.
    },
    
    editInfoFromModal(info) {
      this.editInfo(info)
      this.showViewModal = false
    },
    
    viewInfo(info) {
      this.viewingInfo = { 
          ...info,
          selectedBranches: info.selectedBranches ? JSON.parse(info.selectedBranches) : [],
          attachments: info.attachments ? JSON.parse(info.attachments) : []
      }
      this.showViewModal = true
    },
    
    async deleteInfo(id) {
      if (confirm('确定要删除这条信息吗？')) {
        try {
            const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
            const headers = t ? { Authorization: 'Bearer ' + t } : {}
            await fetch(`/api/admin/notices/${id}`, { method: 'DELETE', headers })
            alert('删除成功！')
            this.loadInfoList()
        } catch (e) { console.error(e) }
      }
    },
    
    previewInfo() {
      if (!this.canPublish) {
        alert('请填写完整信息后再预览')
        return
      }
      this.showPreview = true
    },
    
    searchInfo() {
      // 搜索逻辑已在computed中实现
    },
    
    resetForm() {
      this.newInfo = {
        type: 'recommend',
        title: '',
        publishScope: 'all',
        selectedBranches: [],
        duration: 7,
        durationUnit: 'days',
        content: '',
        attachments: [],
        scheduledPublish: false,
        scheduleTime: ''
      }
    },
    
    // 辅助方法
    getTypeText(type) {
      const typeMap = {
        recommend: '推优公示',
        activity: '活动通知',
        news: '党建新闻',
        policy: '政策文件',
        other: '其他信息'
      }
      return typeMap[type] || type
    },
    
    getScopeText(scope, selectedBranches) {
      if (scope === 'all') return '全系统'
      let branches = []
      if (Array.isArray(selectedBranches)) {
          branches = selectedBranches
      } else if (typeof selectedBranches === 'string') {
          try { 
            if (selectedBranches.startsWith('[')) {
                branches = JSON.parse(selectedBranches)
            } else {
                branches = [selectedBranches]
            }
          } catch (_) {
              branches = [selectedBranches]
          }
      }
      if (branches.length === 0) return '未选择支部'
      return `指定${branches.length}个支部`
    },
    
    getStatusText(status) {
      const statusMap = {
        published: '已发布',
        draft: '草稿',
        scheduled: '定时发布',
        expired: '已过期',
        archived: '已归档'
      }
      return statusMap[status] || status
    },
    
    getDurationText(duration, unit) {
      if (unit === 'permanent') return '永久'
      const unitMap = {
        days: '天',
        weeks: '周',
        months: '月'
      }
      return `${duration}${unitMap[unit]}`
    },
    
    formatScheduleTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    },
    
    goBack() {
      this.$router.push('/indexAdministrer')
    },
    
    async loadBranches() {
       // ...
    },

    async loadInfoList() {
      try {
        const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
        const headers = t ? { Authorization: 'Bearer ' + t } : {}
        const resp = await fetch('/api/admin/notices', { headers })
        if (resp.ok) {
            this.infoList = await resp.json()
        }
      } catch (e) {
        console.error('Failed to load info list', e)
      }
    },

    saveData() {
      // No longer needed
    }
  }
}
</script>

<style scoped>
/* 样式部分与之前相同，主要调整了表单布局和新增元素的样式 */
.required {
  color: #f44336;
}

.branch-selection {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.specific-branches {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 10px;
  margin-top: 10px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 4px;
  border: 1px solid #e9ecef;
}

.branch-checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
}

.duration-selection {
  display: flex;
  gap: 10px;
  align-items: center;
}

.duration-selection select,
.duration-selection input {
  width: auto;
}

.duration-selection input {
  width: 100px;
}

.publish-options {
  margin: 20px 0;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 4px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-weight: bold;
}

.schedule-time {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.schedule-time input {
  width: auto;
}

.archive-btn {
  background: #ff9800;
  color: white;
}

.archive-btn:hover {
  background: #f57c00;
}

.info-publish-container {
  min-height: 75vh;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  font-family: 'Arial', sans-serif;
  min-width: 140vh;
}

.publish-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.publish-header h1 {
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

.publish-content {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.function-tabs {
  display: flex;
  margin-bottom: 30px;
  border-bottom: 1px solid #eee;
}

.tab-btn {
  padding: 12px 24px;
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  cursor: pointer;
  font-size: 1rem;
  color: #666;
  transition: all 0.3s;
}

.tab-btn.active {
  color: #d32f2f;
  border-bottom-color: #d32f2f;
}

.tab-btn:hover {
  color: #d32f2f;
}

.publish-form {
  max-width: 800px;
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

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  font-family: inherit;
}

.form-group textarea {
  resize: vertical;
}

.char-count {
  display: block;
  text-align: right;
  color: #666;
  font-size: 0.8rem;
  margin-top: 5px;
}

.editor-toolbar {
  display: flex;
  gap: 5px;
  margin-bottom: 10px;
}

.editor-toolbar button {
  padding: 6px 12px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}

.editor-toolbar button:hover {
  background: #f5f5f5;
}

.file-upload {
  display: flex;
  align-items: center;
  gap: 15px;
}

.upload-btn {
  padding: 8px 16px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.file-tip {
  color: #666;
  font-size: 0.9rem;
}

.file-list {
  margin-top: 10px;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f5f5f5;
  border-radius: 4px;
  margin-bottom: 5px;
}

.file-name {
  flex: 1;
}

.remove-file {
  background: none;
  border: none;
  color: #f44336;
  cursor: pointer;
  font-size: 1.2rem;
}

.form-actions {
  display: flex;
  gap: 15px;
  margin-top: 30px;
}

.save-btn,
.preview-btn,
.publish-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.save-btn {
  background: #757575;
  color: white;
}

.save-btn:hover {
  background: #616161;
}

.preview-btn {
  background: #ff9800;
  color: white;
}

.preview-btn:hover {
  background: #f57c00;
}

.publish-btn {
  background: #d32f2f;
  color: white;
}

.publish-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.publish-btn:not(:disabled):hover {
  background: #b71c1c;
}

/* 信息管理样式 */
.manage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-box {
  display: flex;
  gap: 10px;
}

.search-box input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 300px;
}

.search-btn {
  padding: 8px 16px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.filter-options {
  display: flex;
  gap: 15px;
}

.filter-options select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.info-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.info-table th,
.info-table td {
  padding: 12px;
  border: 1px solid #eee;
  text-align: left;
}

.info-table th {
  background: #f5f5f5;
  font-weight: bold;
  color: #333;
}

.title-cell {
  max-width: 250px;
}

.title-content {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.type-tag,
.status-tag {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
}

.type-tag.news { background: #e3f2fd; color: #1976d2; }
.type-tag.notice { background: #fff3e0; color: #f57c00; }
.type-tag.activity { background: #e8f5e8; color: #388e3c; }
.type-tag.policy { background: #f3e5f5; color: #7b1fa2; }
.type-tag.other { background: #f5f5f5; color: #616161; }

.status-tag.published { background: #e8f5e8; color: #388e3c; }
.status-tag.draft { background: #fff3e0; color: #f57c00; }
.status-tag.archived { background: #f5f5f5; color: #616161; }

.action-buttons {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
}

.action-buttons button {
  padding: 4px 8px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.8rem;
  white-space: nowrap;
}

.edit-btn { background: #ff9800; color: white; }
.publish-btn { background: #4caf50; color: white; }
.view-btn { background: #2196f3; color: white; }
.delete-btn { background: #f44336; color: white; }

.edit-btn:hover { background: #f57c00; }
.publish-btn:hover { background: #45a049; }
.view-btn:hover { background: #1976d2; }
.delete-btn:hover { background: #da190b; }

.empty-state {
  text-align: center;
  color: #666;
  padding: 40px 20px;
}

/* 查看信息弹窗样式 */
.view-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1001;
}

.view-modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 900px;
  max-height: 85vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.3);
  animation: modalSlideIn 0.3s ease-out;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(-50px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.view-modal .modal-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 30px;
  border-bottom: 2px solid #eee;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px 12px 0 0;
}

.view-modal .modal-header h2 {
  margin: 0;
  color: #d32f2f;
  font-size: 1.8rem;
  line-height: 1.3;
  flex: 1;
  margin-right: 20px;
}

.view-modal .close-btn {
  background: none;
  border: none;
  font-size: 2rem;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s;
}

.view-modal .close-btn:hover {
  background: #f5f5f5;
  color: #333;
}

.view-modal .modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 30px;
}

.info-meta {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
  padding: 25px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #d32f2f;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.meta-item strong {
  color: #666;
  font-size: 0.9rem;
  font-weight: 600;
}

.meta-item span:not(.type-tag):not(.status-tag) {
  color: #333;
  font-size: 1rem;
  font-weight: 500;
}

.info-content {
  margin-bottom: 30px;
}

.info-content h3 {
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e9ecef;
  font-size: 1.3rem;
}

.content-body {
  background: white;
  padding: 25px;
  border-radius: 8px;
  border: 1px solid #e9ecef;
  line-height: 1.8;
  font-size: 1.05rem;
  color: #444;
  white-space: pre-wrap;
  max-height: 400px;
  overflow-y: auto;
}

.info-attachments {
  margin-bottom: 30px;
}

.info-attachments h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 1.3rem;
}

.attachments-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #e9ecef;
}

.file-icon {
  font-size: 1.2rem;
}

.file-name {
  flex: 1;
  color: #333;
  font-weight: 500;
}

.download-btn {
  padding: 8px 16px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}

.download-btn:hover {
  background: #1565c0;
}

.info-actions {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.edit-large-btn,
.publish-large-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s;
}

.edit-large-btn {
  background: #ff9800;
  color: white;
}

.edit-large-btn:hover {
  background: #f57c00;
  transform: translateY(-2px);
}

.publish-large-btn {
  background: #4caf50;
  color: white;
}

.publish-large-btn:hover {
  background: #45a049;
  transform: translateY(-2px);
}

.modal-footer {
  padding: 20px 30px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
}

.close-large-btn {
  padding: 12px 30px;
  background: #757575;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s;
}

.close-large-btn:hover {
  background: #616161;
  transform: translateY(-2px);
}

/* 预览弹窗样式 */
.preview-modal {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 700px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.preview-modal .modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.preview-modal .modal-header h3 {
  margin: 0;
  color: #333;
}

.preview-content {
  line-height: 1.6;
}

.preview-title {
  color: #333;
  margin-bottom: 15px;
  border-bottom: 2px solid #d32f2f;
  padding-bottom: 10px;
}

.preview-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 0.9rem;
  color: #666;
}

.preview-body {
  white-space: pre-wrap;
  margin-bottom: 20px;
}

.preview-attachments {
  border-top: 1px solid #eee;
  padding-top: 15px;
}

.preview-attachments h4 {
  margin-bottom: 10px;
  color: #333;
}

.preview-attachments ul {
  list-style: none;
  padding: 0;
}

.preview-attachments li {
  padding: 5px 0;
  color: #1976d2;
}
</style>
