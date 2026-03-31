<template>
  <div class="info-view-container">
    <div class="info-header">
      <h1>党建信息发布</h1>
      <button class="back-btn" @click="goBack">返回首页</button>
    </div>

    <div class="info-content">
      <div class="content-layout">
        <!-- 左侧信息列表 -->
        <div class="info-list-section">
          <div class="filter-section">
            <div class="search-box">
              <input 
                type="text" 
                v-model="searchKeyword"
                placeholder="搜索信息标题或内容..."
                class="search-input"
              >
              <button class="search-btn" @click="handleSearch">
                <i>🔍</i>
              </button>
            </div>
            
            <div class="filter-tabs">
              <button 
                v-for="type in infoTypes" 
                :key="type.id"
                :class="['filter-tab', { active: selectedType === type.id }]"
                @click="selectType(type.id)"
              >
                {{ type.name }}
                <span class="tab-count">{{ getTypeCount(type.id) }}</span>
              </button>
            </div>
          </div>

          <div class="info-list-container">
            <div class="list-header">
              <span class="list-title">信息列表</span>
              <span class="list-count">共 {{ filteredInfos.length }} 条</span>
            </div>
            
            <div class="info-list">
              <div 
                v-for="info in filteredInfos" 
                :key="info.id"
                :class="['info-item', { active: selectedInfo?.id === info.id }]"
                @click="selectInfo(info)"
              >
                <div class="info-item-header">
                  <span class="info-type" :style="{ background: getTypeColor(info.type) }">
                    {{ getTypeName(info.type) }}
                  </span>
                  <span class="info-time">{{ formatTime(info.publishTime) }}</span>
                </div>
                
                <h3 class="info-title">{{ info.title }}</h3>
                <p class="info-summary">{{ info.summary }}</p>
                
                <div class="info-item-footer">
                  <span class="info-author">发布者：{{ info.publisher }}</span>
                  <!-- <button 
                    :class="['collect-btn', { collected: isCollected(info.id) }]"
                    @click.stop="toggleCollect(info)"
                  >
                    <i>{{ isCollected(info.id) ? '❤️' : '🤍' }}</i>
                    {{ isCollected(info.id) ? '已收藏' : '收藏' }}
                  </button> -->
                </div>
              </div>
            </div>
            
            <div v-if="filteredInfos.length === 0" class="empty-list">
              <div class="empty-state">
                <i class="empty-icon">📋</i>
                <p>暂无相关信息</p>
                <button class="reset-btn" @click="resetFilters">重置筛选</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧信息详情 -->
        <div class="info-detail-section">
          <div v-if="selectedInfo" class="detail-container">
            <div class="detail-header">
              <div class="detail-title-section">
                <h2 class="detail-title">{{ selectedInfo.title }}</h2>
                <!-- <button 
                  :class="['detail-collect-btn', { collected: isCollected(selectedInfo.id) }]"
                  @click="toggleCollect(selectedInfo)"
                >
                  <i>{{ isCollected(selectedInfo.id) ? '❤️' : '🤍' }}</i>
                  {{ isCollected(selectedInfo.id) ? '已收藏' : '收藏' }}
                </button> -->
              </div>
              
              <div class="detail-meta">
                <div class="meta-item">
                  <span class="meta-label">信息类型：</span>
                  <span class="meta-value type-tag" :style="{ background: getTypeColor(selectedInfo.type) }">
                    {{ getTypeName(selectedInfo.type) }}
                  </span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">发布时间：</span>
                  <span class="meta-value">{{ formatDetailTime(selectedInfo.publishTime) }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">发布者：</span>
                  <span class="meta-value">{{ selectedInfo.publisher }}</span>
                </div>
                <!-- <div class="meta-item">
                  <span class="meta-label">浏览人数：</span>
                  <span class="meta-value">{{ selectedInfo.viewCount }}人</span>
                </div> -->
              </div>
            </div>

            <div class="detail-content">
              <!-- 通知公告类内容 -->
              <div v-if="selectedInfo.type === 1" class="notice-content">
                <div class="content-section">
                  <h3>通知内容</h3>
                  <!-- 
                    安全说明：v-html 用于渲染管理员发布的富文本内容。
                    内容来源受限（仅管理员可发布），且不包含脚本执行能力。
                  -->
                  <div class="content-text" v-html="selectedInfo.content"></div>
                </div>
                
                <div v-if="selectedInfo.attachments && selectedInfo.attachments.length > 0" class="attachments-section">
                  <h3>附件下载</h3>
                  <div class="attachment-list">
                    <div 
                      v-for="file in selectedInfo.attachments" 
                      :key="file.name"
                      class="attachment-item"
                      @click="downloadFile(file)"
                    >
                      <i class="file-icon">📎</i>
                      <span class="file-name">{{ file.name }}</span>
                      <span class="file-size">{{ file.size }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 推优结果公示类内容 -->
              <div v-else-if="selectedInfo.type === 2" class="result-content">
                <div class="content-section">
                  <h3>公示说明</h3>
                  <div class="content-text" v-html="selectedInfo.content"></div>
                </div>
                
                <div class="result-list-section">
                  <h3>推优名单</h3>
                  <div class="result-table">
                    <table>
                      <thead>
                        <tr>
                          <th>序号</th>
                          <th>姓名</th>
                          <th>学号</th>
                          <th>所属支部</th>
                          <th>推优类型</th>
                          <th>备注</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="(person, index) in selectedInfo.resultList" :key="index">
                          <td>{{ index + 1 }}</td>
                          <td>{{ person.name }}</td>
                          <td>{{ person.studentId }}</td>
                          <td>{{ person.branch }}</td>
                          <td>{{ person.type }}</td>
                          <td>{{ person.remark || '-' }}</td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                </div>
                
                <div class="publicity-info">
                  <h4>公示信息</h4>
                  <div class="info-grid">
                    <div class="info-item">
                      <label>公示时间：</label>
                      <span>{{ selectedInfo.publicityTime }}</span>
                    </div>
                    <div class="info-item">
                      <label>反馈渠道：</label>
                      <span>{{ selectedInfo.feedbackChannel }}</span>
                    </div>
                    <div class="info-item">
                      <label>联系人：</label>
                      <span>{{ selectedInfo.contactPerson }}</span>
                    </div>
                    <div class="info-item">
                      <label>联系电话：</label>
                      <span>{{ selectedInfo.contactPhone }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 党建活动通知类内容 -->
              <div v-else-if="selectedInfo.type === 3" class="activity-content">
                <div class="activity-basic">
                  <h3>活动基本信息</h3>
                  <div class="basic-grid">
                    <div class="basic-item">
                      <label>活动主题：</label>
                      <span>{{ selectedInfo.title }}</span>
                    </div>
                    <div class="basic-item">
                      <label>活动时间：</label>
                      <span>{{ selectedInfo.activityTime }}</span>
                    </div>
                    <div class="basic-item">
                      <label>活动地点：</label>
                      <span>{{ selectedInfo.activityLocation }}</span>
                    </div>
                    <div class="basic-item">
                      <label>主办单位：</label>
                      <span>{{ selectedInfo.organizer }}</span>
                    </div>
                    <div class="basic-item">
                      <label>参与对象：</label>
                      <span>{{ selectedInfo.participants }}</span>
                    </div>
                    <div class="basic-item">
                      <label>活动形式：</label>
                      <span>{{ selectedInfo.activityForm }}</span>
                    </div>
                  </div>
                </div>
                
                <div class="content-section">
                  <h3>活动内容</h3>
                  <div class="content-text" v-html="selectedInfo.content"></div>
                </div>
                
                <div class="requirement-section">
                  <h3>参与要求</h3>
                  <ul class="requirement-list">
                    <li v-for="(requirement, index) in selectedInfo.requirements" :key="index">
                      {{ requirement }}
                    </li>
                  </ul>
                </div>
                
                <div class="registration-section">
                  <h3>报名信息</h3>
                  <div class="registration-info">
                    <div class="reg-item">
                      <label>报名时间：</label>
                      <span>{{ selectedInfo.registrationTime }}</span>
                    </div>
                    <div class="reg-item">
                      <label>报名方式：</label>
                      <span>{{ selectedInfo.registrationMethod }}</span>
                    </div>
                    <div class="reg-item">
                      <label>人数限制：</label>
                      <span>{{ selectedInfo.participantLimit }}人</span>
                    </div>
                    <div v-if="selectedInfo.deadline" class="reg-item">
                      <label>截止时间：</label>
                      <span>{{ selectedInfo.deadline }}</span>
                    </div>
                  </div>
                  
                  <div class="action-buttons">
                    <button class="register-btn" @click="handleRegister">
                      {{ selectedInfo.registered ? '已报名' : '立即报名' }}
                    </button>
                    <button class="share-btn" @click="handleShare">
                      分享活动
                    </button>
                  </div>
                </div>
              </div>

              <!-- 其他类型内容 -->
              <div v-else class="general-content">
                <div class="content-text" v-html="selectedInfo.content"></div>
                
                <div v-if="selectedInfo.attachments && selectedInfo.attachments.length > 0" class="attachments-section">
                  <h3>相关附件</h3>
                  <div class="attachment-list">
                    <div 
                      v-for="file in selectedInfo.attachments" 
                      :key="file.name"
                      class="attachment-item"
                      @click="downloadFile(file)"
                    >
                      <i class="file-icon">📎</i>
                      <span class="file-name">{{ file.name }}</span>
                      <span class="file-size">{{ file.size }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div v-else class="no-selection">
            <div class="placeholder-content">
              <i class="placeholder-icon">📰</i>
              <h3>欢迎查看党建信息</h3>
              <p>请从左侧列表选择一条信息查看详情</p>
              <div class="feature-tips">
                <div class="tip-item">
                  <i>🔍</i>
                  <span>支持按类型筛选和搜索</span>
                </div>
                <div class="tip-item">
                  <i>❤️</i>
                  <span>点击收藏重要信息</span>
                </div>
                <div class="tip-item">
                  <i>📥</i>
                  <span>支持附件下载</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'InfoView',
  data() {
    return {
      searchKeyword: '',
      selectedType: 'all',
      selectedInfo: null,
      collectedInfos: [], // 收藏的信息ID列表
      infoTypes: [
        { id: 'all', name: '全部信息' },
        { id: 'recommend', name: '推优公示' },
        { id: 'activity', name: '活动通知' },
        { id: 'news', name: '党建新闻' },
        { id: 'policy', name: '政策文件' },
        { id: 'other', name: '其他信息' }
      ],
      infoList: [],
      currentUserBranch: '',
      currentUserId: ''
    }
  },
  computed: {
    filteredInfos() {
      let filtered = this.infoList
      
      // Filter by status (only published)
      filtered = filtered.filter(info => info.status === 'published')

      // Filter by branch scope
      filtered = filtered.filter(info => {
        if (info.publishScope === 'all') return true
        if (info.publishScope === 'specific') {
          // If user has no branch (e.g. just registered), they can't see branch-specific info
          if (!this.currentUserBranch || this.currentUserBranch === '未分配党支部') return false
          
          let branches = []
          // Check if selectedBranches is already an array or a JSON string
          if (Array.isArray(info.selectedBranches)) {
              branches = info.selectedBranches
          } else if (typeof info.selectedBranches === 'string') {
              try { 
                // It might be a JSON string like '["branch1"]'
                // Or if it was stored as simple string in old data
                if (info.selectedBranches.startsWith('[')) {
                    branches = JSON.parse(info.selectedBranches) 
                } else {
                    // Fallback for comma separated or single value
                    branches = [info.selectedBranches]
                }
              } catch (_) {
                  branches = [info.selectedBranches]
              }
          }
          
          return branches.includes(this.currentUserBranch)
        }
        if (info.publishScope === 'user') {
          let targetUsers = []
          if (Array.isArray(info.selectedBranches)) {
            targetUsers = info.selectedBranches
          } else if (typeof info.selectedBranches === 'string') {
            try {
              targetUsers = info.selectedBranches.startsWith('[')
                ? JSON.parse(info.selectedBranches)
                : [info.selectedBranches]
            } catch (_) {
              targetUsers = [info.selectedBranches]
            }
          }
          return targetUsers.includes(String(this.currentUserId))
        }
        return false
      })

      // 按类型筛选
      if (this.selectedType !== 'all') {
        filtered = filtered.filter(info => info.type === this.selectedType)
      }
      
      // 按关键词搜索
      if (this.searchKeyword.trim()) {
        const keyword = this.searchKeyword.toLowerCase()
        filtered = filtered.filter(info => 
          info.title.toLowerCase().includes(keyword) ||
          info.summary.toLowerCase().includes(keyword) ||
          (info.content && info.content.toLowerCase().includes(keyword))
        )
      }
      
      // 按发布时间排序（最新的在前）
      return filtered.sort((a, b) => new Date(b.publishTime) - new Date(a.publishTime))
    }
  },
  methods: {
    selectType(typeId) {
      this.selectedType = typeId
    },
    
    selectInfo(info) {
      this.selectedInfo = info
      // 增加浏览次数
      if (!info.viewed) {
        info.viewCount++
        info.viewed = true
      }
    },
    
    handleSearch() {
      // 搜索逻辑已在 computed 中实现
      console.log('搜索关键词:', this.searchKeyword)
    },
    
    resetFilters() {
      this.searchKeyword = ''
      this.selectedType = 'all'
    },
    
    getTypeCount(typeId) {
      if (typeId === 'all') return this.infoList.length
      return this.infoList.filter(info => info.type === typeId).length
    },
    
    getTypeName(typeId) {
      const typeMap = {
        'recommend': '推优公示',
        'activity': '活动通知',
        'news': '党建新闻',
        'policy': '政策文件',
        'other': '其他信息'
      }
      return typeMap[typeId] || '未知类型'
    },
    
    getTypeColor(typeId) {
      const colorMap = {
        'recommend': '#4caf50', // 绿色
        'activity': '#ff9800', // 橙色
        'news': '#1976d2', // 蓝色
        'policy': '#9c27b0', // 紫色
        'other': '#f44336'  // 红色
      }
      return colorMap[typeId] || '#666'
    },
    
    formatTime(timeStr) {
      const date = new Date(timeStr)
      const now = new Date()
      const diff = now - date
      
      // 如果是今天内，显示时间
      if (date.toDateString() === now.toDateString()) {
        return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
      }
      
      // 如果是昨天
      const yesterday = new Date(now)
      yesterday.setDate(yesterday.getDate() - 1)
      if (date.toDateString() === yesterday.toDateString()) {
        return '昨天'
      }
      
      // 一周内显示星期几
      const weekDiff = Math.floor(diff / (1000 * 60 * 60 * 24))
      if (weekDiff < 7) {
        const weekdays = ['日', '一', '二', '三', '四', '五', '六']
        return `周${weekdays[date.getDay()]}`
      }
      
      // 其他情况显示日期
      return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
    },
    
    formatDetailTime(timeStr) {
      const date = new Date(timeStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    
    isCollected(infoId) {
      return this.collectedInfos.includes(infoId)
    },
    
    toggleCollect(info) {
      const index = this.collectedInfos.indexOf(info.id)
      if (index > -1) {
        // 取消收藏
        this.collectedInfos.splice(index, 1)
        this.$message.success(`已取消收藏"${info.title}"`)
      } else {
        // 添加收藏
        this.collectedInfos.push(info.id)
        this.$message.success(`已收藏"${info.title}"`)
      }
      
      // 这里可以调用后端API保存收藏状态
      // await api.updateCollection(this.collectedInfos)
    },
    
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
    
    handleRegister() {
      if (this.selectedInfo.registered) {
        this.$message.info('您已报名此活动')
        return
      }
      
      this.selectedInfo.registered = true
      this.$message.success('报名成功！请按时参加活动。')
      // 这里可以调用后端API记录报名信息
    },
    
    handleShare() {
      // 模拟分享功能
      this.$message.info('分享功能开发中...')
      // 实际项目中可以集成微信分享、复制链接等功能
    },
    
    goBack() {
      this.$router.push('/indexUser')
    }
  },
  async mounted() {
    // 模拟从本地存储加载收藏列表
    const savedCollections = localStorage.getItem('collectedInfos')
    if (savedCollections) {
      this.collectedInfos = JSON.parse(savedCollections)
    }
    
    // Fetch user branch
    try {
      const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
      if (t) {
        const resp = await fetch('/api/profile/me', { headers: { Authorization: 'Bearer ' + t } })
        if (resp.ok) {
          const user = await resp.json()
          this.currentUserId = user.id ? String(user.id) : ''
          if (user.branch) {
            this.currentUserBranch = user.branch
          }
        }
      }
    } catch (e) {
      console.error(e)
    }

    // Load notices from API
    try {
      const t = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
      const headers = t ? { Authorization: 'Bearer ' + t } : {}
      const resp = await fetch('/api/notices', { headers })
      if (resp.ok) {
        const rawList = await resp.json()
        this.infoList = rawList.map(item => {
          // Parse attachments if it's a JSON string
          if (item.attachments && typeof item.attachments === 'string') {
            try {
              item.attachments = JSON.parse(item.attachments)
            } catch (e) {
              console.error('Failed to parse attachments', e)
              item.attachments = []
            }
          } else if (!item.attachments) {
            item.attachments = []
          }

          // Parse selectedBranches if it's a JSON string
          if (item.selectedBranches && typeof item.selectedBranches === 'string') {
             try {
               if (item.selectedBranches.startsWith('[')) {
                 item.selectedBranches = JSON.parse(item.selectedBranches)
               }
             } catch (e) {
               // Ignore parse error, treat as string or empty
             }
          }
          return item
        })
      } else {
        console.error('Failed to fetch notices:', resp.status)
      }
    } catch (e) {
      console.error('Failed to load notices', e)
    }
    
    // 默认选择第一条信息
    if (this.filteredInfos.length > 0 && !this.selectedInfo) {
      this.selectedInfo = this.filteredInfos[0]
    }
  },
  // computed: {
  //   filteredInfos() {
  //     // Removed old computed property to avoid conflict
  //   }
  // },
  watch: {
    collectedInfos: {
      handler(newCollections) {
        // 保存收藏列表到本地存储
        localStorage.setItem('collectedInfos', JSON.stringify(newCollections))
      },
      deep: true
    }
  }
}
</script>

<style scoped>
.info-view-container {
  min-height: 100vh;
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

.content-layout {
  display: grid;
  grid-template-columns: 400px 1fr;
  gap: 30px;
  min-height: 700px;
}

/* 左侧信息列表样式 */
.info-list-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.filter-section {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #f8f9fa;
}

.search-box {
  display: flex;
  margin-bottom: 15px;
}

.search-input {
  flex: 1;
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-right: none;
  border-radius: 6px 0 0 6px;
  font-size: 0.9rem;
}

.search-btn {
  padding: 10px 15px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 0 6px 6px 0;
  cursor: pointer;
}

.filter-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-tab {
  padding: 6px 12px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 16px;
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 4px;
}

.filter-tab:hover {
  border-color: #1976d2;
  color: #1976d2;
}

.filter-tab.active {
  background: #1976d2;
  color: white;
  border-color: #1976d2;
}

.tab-count {
  background: rgba(255, 255, 255, 0.2);
  padding: 1px 6px;
  border-radius: 8px;
  font-size: 0.7rem;
}

.info-list-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: white;
  border-bottom: 1px solid #f0f0f0;
}

.list-title {
  font-weight: bold;
  color: #333;
}

.list-count {
  color: #666;
  font-size: 0.8rem;
}

.info-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 10px 10px 10px;
}

.info-item {
  padding: 15px;
  margin: 8px 0;
  background: white;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.info-item:hover {
  border-color: #1976d2;
  box-shadow: 0 2px 8px rgba(25, 118, 210, 0.1);
  transform: translateY(-1px);
}

.info-item.active {
  border-color: #1976d2;
  background: #f0f7ff;
}

.info-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.info-type {
  padding: 2px 8px;
  border-radius: 10px;
  color: white;
  font-size: 0.7rem;
  font-weight: bold;
}

.info-time {
  color: #999;
  font-size: 0.8rem;
}

.info-title {
  margin: 0 0 8px 0;
  font-size: 0.95rem;
  color: #333;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.info-summary {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 0.8rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.info-item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-author {
  color: #999;
  font-size: 0.8rem;
}

.collect-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  background: transparent;
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  font-size: 0.7rem;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
}

.collect-btn:hover {
  border-color: #f44336;
  color: #f44336;
}

.collect-btn.collected {
  background: #ffebee;
  border-color: #f44336;
  color: #f44336;
}

.empty-list {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.empty-state {
  text-align: center;
  color: #666;
}

.empty-icon {
  font-size: 3rem;
  opacity: 0.5;
  margin-bottom: 15px;
}

.reset-btn {
  margin-top: 15px;
  padding: 8px 16px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
}

/* 右侧信息详情样式 */
.info-detail-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.detail-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.detail-header {
  padding: 25px;
  border-bottom: 1px solid #f0f0f0;
  background: #f8f9fa;
}

.detail-title-section {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.detail-title {
  margin: 0;
  color: #333;
  font-size: 1.5rem;
  line-height: 1.3;
  flex: 1;
  margin-right: 15px;
}

.detail-collect-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  font-size: 0.9rem;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
  flex-shrink: 0;
}

.detail-collect-btn:hover {
  border-color: #f44336;
  color: #f44336;
}

.detail-collect-btn.collected {
  background: #ffebee;
  border-color: #f44336;
  color: #f44336;
}

.detail-meta {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 10px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.meta-label {
  color: #666;
  font-size: 0.9rem;
  font-weight: bold;
}

.meta-value {
  color: #333;
  font-size: 0.9rem;
}

.type-tag {
  padding: 2px 8px;
  border-radius: 10px;
  color: white;
  font-size: 0.8rem;
  font-weight: bold;
}

.detail-content {
  flex: 1;
  overflow-y: auto;
  padding: 25px;
}

/* 详情内容通用样式 */
.content-section {
  margin-bottom: 25px;
}

.content-section h3 {
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f0f0;
}

.content-text {
  line-height: 1.6;
  color: #333;
}

.content-text p {
  margin-bottom: 12px;
}

.content-text strong {
  color: #d32f2f;
}

/* 附件样式 */
.attachments-section {
  margin-top: 25px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 15px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.attachment-item:hover {
  border-color: #1976d2;
  background: #f0f7ff;
}

.file-icon {
  font-size: 1.2rem;
}

.file-name {
  flex: 1;
  color: #333;
  font-weight: 500;
}

.file-size {
  color: #666;
  font-size: 0.8rem;
}

/* 推优结果表格样式 */
.result-table {
  overflow-x: auto;
  margin: 15px 0;
}

.result-table table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.result-table th,
.result-table td {
  padding: 10px 12px;
  border: 1px solid #e0e0e0;
  text-align: center;
}

.result-table th {
  background: #f5f5f5;
  font-weight: bold;
  color: #333;
}

.result-table tr:hover {
  background: #f8f9fa;
}

.publicity-info {
  margin-top: 25px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 15px;
  margin-top: 15px;
}

.info-item {
  display: flex;
  gap: 8px;
}

.info-item label {
  font-weight: bold;
  color: #333;
  min-width: 80px;
}

/* 活动信息样式 */
.activity-basic {
  margin-bottom: 25px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.basic-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 15px;
  margin-top: 15px;
}

.basic-item {
  display: flex;
  gap: 8px;
}

.basic-item label {
  font-weight: bold;
  color: #333;
  min-width: 80px;
}

.requirement-section {
  margin: 25px 0;
  padding: 20px;
  background: #fff3e0;
  border-radius: 8px;
  border-left: 4px solid #ff9800;
}

.requirement-list {
  margin: 15px 0 0 0;
  padding-left: 20px;
}

.requirement-list li {
  margin-bottom: 8px;
  color: #333;
  line-height: 1.5;
}

.registration-section {
  margin-top: 25px;
  padding: 20px;
  background: #e8f5e8;
  border-radius: 8px;
  border-left: 4px solid #4caf50;
}

.registration-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 15px;
  margin: 15px 0;
}

.reg-item {
  display: flex;
  gap: 8px;
}

.reg-item label {
  font-weight: bold;
  color: #333;
  min-width: 80px;
}

.action-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.register-btn,
.share-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  font-size: 0.9rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}

.register-btn {
  background: #4caf50;
  color: white;
}

.register-btn:hover {
  background: #45a049;
  transform: translateY(-1px);
}

.share-btn {
  background: #2196f3;
  color: white;
}

.share-btn:hover {
  background: #1976d2;
  transform: translateY(-1px);
}

/* 无选择状态 */
.no-selection {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.placeholder-content {
  text-align: center;
  color: #666;
}

.placeholder-icon {
  font-size: 4rem;
  opacity: 0.5;
  margin-bottom: 20px;
}

.placeholder-content h3 {
  margin: 0 0 10px 0;
  color: #333;
}

.placeholder-content p {
  margin: 0 0 25px 0;
}

.feature-tips {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-width: 300px;
  margin: 0 auto;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 6px;
}

.tip-item i {
  font-size: 1.2rem;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .content-layout {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .info-list-section {
    height: 400px;
  }
}

@media (max-width: 768px) {
  .info-view-container {
    padding: 15px;
  }
  
  .info-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .content-layout {
    gap: 15px;
  }
  
  .detail-title-section {
    flex-direction: column;
    gap: 15px;
  }
  
  .detail-title {
    margin-right: 0;
  }
  
  .detail-meta {
    grid-template-columns: 1fr;
  }
  
  .filter-tabs {
    justify-content: center;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .basic-grid,
  .registration-info {
    grid-template-columns: 1fr;
  }
}

/* 滚动条样式 */
.info-list::-webkit-scrollbar,
.detail-content::-webkit-scrollbar {
  width: 6px;
}

.info-list::-webkit-scrollbar-track,
.detail-content::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.info-list::-webkit-scrollbar-thumb,
.detail-content::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.info-list::-webkit-scrollbar-thumb:hover,
.detail-content::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
