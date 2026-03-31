<template>
  <div class="portrait-page">
    <div class="page-decor ribbon ribbon-right"></div>
    <div class="page-decor ribbon ribbon-left"></div>
    <div class="page-decor star star-one">★</div>
    <div class="page-decor star star-two">★</div>
    <div class="page-decor star star-three">★</div>

    <div class="portrait-shell">
      <div class="page-header">
        <div>
          <h1>学生画像分析</h1>
          <p>保留原有导入、搜索、画像与权重业务逻辑，新增学期趋势展示与最近搜索记录</p>
        </div>
        <el-button round class="header-button" @click="goBack">返回首页</el-button>
      </div>

      <div class="top-grid">
        <el-card class="soft-card upload-card" shadow="hover">
          <div class="section-head">
            <div>
              <h3>导入数据</h3>
              <p>Excel 模板需包含学号、姓名、学期、绩点、志愿时长、入党材料评分、党团活动评分、奖惩情况</p>
            </div>
            <el-button type="primary" round class="operate-button" @click="openWeightDialog">权重热更新</el-button>
          </div>

          <el-upload
            class="upload-panel"
            drag
            action="#"
            :show-file-list="false"
            :http-request="uploadPortraitExcel"
            accept=".xlsx,.xls"
          >
            <div class="upload-icon">📘</div>
            <div class="el-upload__text">拖拽至此处，或点击上传</div>
            <div class="el-upload__tip">导入成功，已自动计算综合得分与学生标签，并按学期保存历史记录</div>
          </el-upload>

          <div class="weight-list compact">
            <div v-for="item in orderedWeights" :key="item.code" class="weight-item">
              <div class="weight-top">
                <span>{{ item.name }}</span>
                <strong>{{ formatPercent(item.value) }}</strong>
              </div>
              <el-progress
                :percentage="Math.round(Number(item.value) * 100)"
                :show-text="false"
                :stroke-width="8"
                :color="progressColor(item.code)"
              />
            </div>
          </div>
        </el-card>

        <el-card class="soft-card search-card" shadow="hover">
          <div class="section-head">
            <div>
              <h3>学生搜索框</h3>
              <p>支持最近5条搜索记录快速填充，并保留当前分页与查看逻辑</p>
            </div>
          </div>

          <div class="filter-bar">
            <el-input
              v-model="keyword"
              clearable
              placeholder="按学号或姓名搜索"
              class="keyword-input"
              @keyup.enter="loadPortraits(0)"
            />
            <el-button type="primary" round class="operate-button" @click="loadPortraits(0)">查询</el-button>
          </div>

          <div class="search-history">
            <div class="history-head">
              <span>最近搜索</span>
              <el-button v-if="searchHistory.length" type="danger" link @click="clearSearchHistory">清空</el-button>
            </div>
            <div class="history-list">
              <button
                v-for="item in searchHistory"
                :key="item"
                type="button"
                class="history-chip"
                @click="applySearchHistory(item)"
              >
                {{ item }}
              </button>
              <span v-if="!searchHistory.length" class="history-empty">暂无最近搜索</span>
            </div>
          </div>

          <div v-if="portraitList.length" class="portrait-list">
            <div
              v-for="item in portraitList"
              :key="item.id"
              class="portrait-list-item"
              :class="{ active: isActivePortrait(item) }"
            >
              <div class="list-main" @click="fetchPortraitDetail(item.id)">
                <div class="list-title-row">
                  <strong>{{ item.name || '-' }}</strong>
                  <span class="list-score">{{ item.compositeScore }}</span>
                </div>
                <div class="list-meta">{{ item.studentNumber || '-' }} · {{ item.term || '-' }}</div>
                <div class="list-tag">{{ item.comprehensiveTag || '-' }}</div>
              </div>
              <div class="list-actions">
                <el-button size="small" type="primary" plain @click.stop="fetchPortraitDetail(item.id)">查看</el-button>
                <el-button size="small" @click.stop="refreshPortrait(item)">更新</el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="请先导入或选择学生画像数据" />

          <div class="pager">
            <el-pagination
              layout="prev, pager, next"
              :current-page="page + 1"
              :page-size="size"
              :total="total"
              @current-change="changePage"
            />
          </div>
        </el-card>
      </div>

      <div v-if="selectedPortrait" class="main-grid">
        <section class="left-column">
          <el-card class="soft-card score-card" shadow="hover">
            <div class="score-label">综合得分</div>
            <div class="score-value">{{ selectedPortrait.compositeScore }}</div>
            <div class="score-meta">
              <span>{{ selectedPortrait.comprehensiveTag }}</span>
              <span>{{ selectedPortrait.term || '-' }}</span>
            </div>
          </el-card>

          <el-card class="soft-card info-card" shadow="hover">
            <div class="section-head">
              <div>
                <h3>学生画像详情</h3>
                <p>学期、基础信息、Q版形象和四类标签统一展示</p>
              </div>
            </div>

            <div class="info-body-vertical">
              <div class="avatar-hero">
                <div class="avatar-wrapper-large">
                  <img :src="studentImage" alt="学生形象" class="student-avatar-large" />
                  <span
                    v-for="(tag, index) in selectedPortrait.tags"
                    :key="tag.category"
                    class="tag-bubble-large"
                    :style="bubbleStyleLarge(tag.category, index)"
                  >
                    {{ tag.label }}
                  </span>
                </div>
              </div>

              <div class="core-info">
                <h2 class="student-name">{{ selectedPortrait.basicInfo.name || '-' }}</h2>
                <div class="core-tags">
                  <el-tag type="danger" effect="dark" round class="politic-tag">
                    {{ selectedPortrait.basicInfo.politic || '群众' }}
                  </el-tag>
                  <span class="branch-text">{{ selectedPortrait.basicInfo.branch || '暂无支部' }}</span>
                </div>
              </div>

              <div class="basic-grid-bottom">
                <div class="basic-item">
                  <span>学号</span>
                  <strong>{{ selectedPortrait.basicInfo.studentNumber || '-' }}</strong>
                </div>
                <div class="basic-item">
                  <span>学期</span>
                  <strong>{{ selectedPortrait.basicInfo.term || '-' }}</strong>
                </div>
                <div class="basic-item">
                  <span>专业</span>
                  <strong>{{ selectedPortrait.basicInfo.major || '-' }}</strong>
                </div>
                <div class="basic-item">
                  <span>班级</span>
                  <strong>{{ selectedPortrait.basicInfo.className || '-' }}</strong>
                </div>
              </div>
            </div>
          </el-card>
        </section>

        <section class="middle-column">
          <el-card class="soft-card chart-card" shadow="hover">
            <template #header>
              <div class="inner-title">能力雷达图</div>
            </template>
            <div ref="radarRef" class="chart-box"></div>
          </el-card>

          <el-card class="soft-card chart-card" shadow="hover">
            <template #header>
              <div class="inner-title">综合得分折线图</div>
            </template>
            <div ref="trendRef" class="chart-box"></div>
          </el-card>
        </section>

        <section class="right-column">
          <el-card class="soft-card breakdown-card" shadow="hover">
            <div class="section-head">
              <div>
                <h3>得分拆解</h3>
                <p>管理端保留原始值、权重、评语与最近更新时间</p>
              </div>
            </div>

            <div class="breakdown-list">
              <div v-for="item in selectedPortrait.scoreBreakdown" :key="item.name" class="breakdown-item">
                <div class="breakdown-top">
                  <strong>{{ item.name }}</strong>
                  <span>{{ item.score }}</span>
                </div>
                <div class="breakdown-sub">
                  <span>原始值：{{ item.rawValue }}</span>
                  <span>权重：{{ item.weight }}%</span>
                </div>
                <el-progress :percentage="Number(item.score)" :show-text="false" :stroke-width="10" color="#D32F2F" />
                <p>{{ item.description }}</p>
              </div>
            </div>

            <div class="detail-footer">最近更新时间：{{ formatDateTime(selectedPortrait.updatedAt) }}</div>
          </el-card>
        </section>
      </div>

      <el-card v-else class="soft-card empty-card" shadow="hover">
        <el-empty description="请先导入数据或从搜索结果中选择学生画像" />
      </el-card>

      <el-dialog v-model="weightDialogVisible" title="热更新权重配置" width="540px">
        <div class="weight-form">
          <div v-for="item in editableWeights" :key="item.code" class="weight-form-item">
            <span>{{ item.name }}</span>
            <el-input-number v-model="item.percent" :precision="0" :min="0" :max="100" />
          </div>
        </div>
        <template #footer>
          <el-button @click="weightDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitWeights">保存并生效</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import studentImage from '@/assets/images/student-avatar.jpg'

const SEARCH_HISTORY_KEY = 'student-portrait-recent-searches'

export default {
  name: 'StudentProfile',
  data() {
    return {
      keyword: '',
      portraitList: [],
      selectedPortrait: null,
      page: 0,
      size: 8,
      total: 0,
      weights: [],
      editableWeights: [],
      searchHistory: [],
      weightDialogVisible: false,
      radarChart: null,
      trendChart: null,
      studentImage
    }
  },
  computed: {
    orderedWeights() {
      const orders = ['gpa', 'material', 'volunteer', 'activity', 'rewardPunishment']
      return [...this.weights].sort((a, b) => orders.indexOf(a.code) - orders.indexOf(b.code))
    }
  },
  mounted() {
    this.loadSearchHistory()
    this.loadWeights()
    this.loadPortraits(0)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
    if (this.radarChart) {
      this.radarChart.dispose()
      this.radarChart = null
    }
    if (this.trendChart) {
      this.trendChart.dispose()
      this.trendChart = null
    }
  },
  methods: {
    authHeaders(withJson = false) {
      const token = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
      const headers = token ? { Authorization: 'Bearer ' + token } : {}
      return withJson ? { ...headers, 'Content-Type': 'application/json' } : headers
    },
    async loadWeights() {
      const response = await fetch('/api/admin/student-portraits/weights', {
        headers: this.authHeaders()
      })
      if (!response.ok) {
        ElMessage.error('权重加载失败')
        return
      }
      const data = await response.json()
      this.weights = data
      this.editableWeights = data.map(item => ({
        ...item,
        percent: Math.round(Number(item.value) * 100)
      }))
    },
    async loadPortraits(targetPage = 0) {
      const params = new URLSearchParams({
        page: String(targetPage),
        size: String(this.size)
      })
      if (this.keyword.trim()) {
        params.append('keyword', this.keyword.trim())
      }
      const response = await fetch(`/api/admin/student-portraits?${params.toString()}`, {
        headers: this.authHeaders()
      })
      if (!response.ok) {
        ElMessage.error('画像列表加载失败')
        return
      }
      const data = await response.json()
      if (this.keyword.trim()) {
        this.rememberSearch(this.keyword.trim())
      }
      this.portraitList = data.content || []
      this.page = data.number || 0
      this.total = data.totalElements || 0
      if (this.portraitList.length) {
        const preferred = this.selectedPortrait
          ? this.portraitList.find(item => item.studentNumber === this.selectedPortrait.basicInfo.studentNumber)
          : this.portraitList[0]
        if (preferred) {
          this.fetchPortraitDetail(preferred.id)
        }
      } else {
        this.selectedPortrait = null
      }
    },
    async fetchPortraitDetail(id) {
      const response = await fetch(`/api/admin/student-portraits/${id}`, {
        headers: this.authHeaders()
      })
      if (!response.ok) {
        ElMessage.error('画像详情加载失败')
        return
      }
      this.selectedPortrait = await response.json()
      this.$nextTick(() => {
        this.renderCharts()
      })
    },
    async refreshPortrait(item) {
      await this.fetchPortraitDetail(item.id)
      await this.loadPortraits(this.page)
    },
    changePage(page) {
      this.loadPortraits(page - 1)
    },
    openWeightDialog() {
      this.editableWeights = this.weights.map(item => ({
        ...item,
        percent: Math.round(Number(item.value) * 100)
      }))
      this.weightDialogVisible = true
    },
    async submitWeights() {
      const total = this.editableWeights.reduce((sum, item) => sum + Number(item.percent || 0), 0)
      if (total !== 100) {
        ElMessage.warning('五项权重之和必须为 100%')
        return
      }
      const response = await fetch('/api/admin/student-portraits/weights', {
        method: 'PUT',
        headers: this.authHeaders(true),
        body: JSON.stringify(this.editableWeights.map(item => ({
          code: item.code,
          value: Number(item.percent) / 100
        })))
      })
      const data = await response.json().catch(() => ({}))
      if (!response.ok) {
        ElMessage.error(data.message || '权重更新失败')
        return
      }
      ElMessage.success(data.message || '权重已更新')
      this.weightDialogVisible = false
      await this.loadWeights()
      await this.loadPortraits(this.page)
    },
    async uploadPortraitExcel(option) {
      const formData = new FormData()
      formData.append('file', option.file)
      const response = await fetch('/api/admin/student-portraits/import', {
        method: 'POST',
        headers: this.authHeaders(),
        body: formData
      })
      const data = await response.json().catch(() => ({}))
      if (!response.ok) {
        ElMessage.error(data.message || '导入失败')
        return
      }
      ElMessage.success(`导入成功，已自动计算综合得分与学生标签，共 ${data.importedCount || 0} 条`)
      await this.loadPortraits(0)
    },
    renderCharts() {
      this.renderRadar()
      this.renderTrend()
    },
    ensureChart(refName, chartKey) {
      const element = this.$refs[refName]
      if (!element) return null
      if (!element.clientWidth || !element.clientHeight) {
        window.setTimeout(() => {
          if (this.selectedPortrait) {
            this.renderCharts()
          }
        }, 120)
        return null
      }
      const existing = echarts.getInstanceByDom(element)
      if (existing) {
        this[chartKey] = existing
        return existing
      }
      this[chartKey] = echarts.init(element)
      return this[chartKey]
    },
    renderRadar() {
      if (!this.selectedPortrait) return
      const indicators = this.selectedPortrait.radarIndicators || []
      const chart = this.ensureChart('radarRef', 'radarChart')
      if (!chart) return
      chart.clear()
      chart.setOption({
        tooltip: {},
        radar: {
          radius: '68%',
          indicator: indicators.map(item => ({
            name: item.name,
            max: 100
          })),
          splitArea: {
            areaStyle: {
              color: ['rgba(255, 255, 255, 0.95)', 'rgba(255, 249, 230, 0.78)']
            }
          },
          axisName: {
            color: '#5F4B32',
            fontSize: 12
          }
        },
        series: [
          {
            type: 'radar',
            data: [
              {
                value: indicators.map(item => Number(item.score)),
                areaStyle: {
                  color: 'rgba(211, 47, 47, 0.22)'
                },
                lineStyle: {
                  color: '#D32F2F',
                  width: 2
                },
                itemStyle: {
                  color: '#FFC107'
                }
              }
            ]
          }
        ]
      })
      window.removeEventListener('resize', this.handleResize)
      window.addEventListener('resize', this.handleResize, { passive: true })
    },
    renderTrend() {
      if (!this.selectedPortrait) return
      const trendSeries = this.selectedPortrait.trendSeries || []
      const chart = this.ensureChart('trendRef', 'trendChart')
      if (!chart) return
      chart.clear()
      chart.setOption({
        tooltip: {
          trigger: 'axis'
        },
        grid: {
          left: 44,
          right: 24,
          top: 28,
          bottom: 42
        },
        xAxis: {
          type: 'category',
          data: trendSeries.map(item => item.term),
          axisLabel: {
            color: '#7A6B4D'
          }
        },
        yAxis: {
          type: 'value',
          name: '综合得分',
          min: 0,
          max: 100,
          axisLabel: {
            color: '#7A6B4D'
          }
        },
        series: [
          {
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 10,
            data: trendSeries.map(item => Number(item.compositeScore || 0)),
            lineStyle: {
              width: 3,
              color: '#E6A23C'
            },
            itemStyle: {
              color: '#D32F2F'
            },
            areaStyle: {
              color: 'rgba(230, 162, 60, 0.16)'
            }
          }
        ]
      })
    },
    handleResize() {
      if (this.radarChart) {
        this.radarChart.resize()
      }
      if (this.trendChart) {
        this.trendChart.resize()
      }
    },
    isActivePortrait(item) {
      return this.selectedPortrait
        && item.studentNumber === this.selectedPortrait.basicInfo.studentNumber
        && item.term === this.selectedPortrait.term
    },
    bubbleStyleLarge(category, index) {
      const colors = {
        'academic': { bg: 'rgba(64, 158, 255, 0.95)', border: '#409EFF' },
        'volunteer': { bg: 'rgba(103, 194, 58, 0.95)', border: '#67C23A' },
        'material': { bg: 'rgba(142, 68, 173, 0.95)', border: '#8E44AD' },
        'comprehensive': { bg: 'rgba(230, 162, 60, 0.95)', border: '#E6A23C' }
      }
      const c = colors[category] || colors.comprehensive
      
      const positions = [
        { top: '-10px', left: '50%', transform: 'translateX(-50%)' },
        { top: '45px', right: '-25px' },
        { bottom: '-10px', left: '50%', transform: 'translateX(-50%)' },
        { top: '45px', left: '-25px' }
      ]
      const pos = positions[index % 4]

      return {
        background: c.bg,
        border: `1px solid ${c.border}`,
        boxShadow: `0 4px 12px ${c.bg.replace('0.95', '0.4')}`,
        ...pos
      }
    },
    tagColor(category) {
      if (category === '学业标签') return '#409EFF'
      if (category === '志愿标签') return '#67C23A'
      if (category === '材料标签') return '#9B59B6'
      return '#E6A23C'
    },
    progressColor(code) {
      if (code === 'gpa') return '#409EFF'
      if (code === 'material') return '#9B59B6'
      if (code === 'volunteer') return '#67C23A'
      if (code === 'activity') return '#E6A23C'
      return '#D32F2F'
    },
    formatPercent(value) {
      return `${Math.round(Number(value) * 100)}%`
    },
    formatDateTime(value) {
      if (!value) return '-'
      const text = String(value).replace('T', ' ').replace(/\.\d+$/, '')
      if (/Z|[+-]\d{2}:\d{2}$/.test(String(value))) {
        return new Intl.DateTimeFormat('sv-SE', {
          timeZone: 'Asia/Shanghai',
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
          second: '2-digit',
          hour12: false
        }).format(new Date(value))
      }
      return text
    },
    loadSearchHistory() {
      try {
        const data = JSON.parse(localStorage.getItem(SEARCH_HISTORY_KEY) || '[]')
        this.searchHistory = Array.isArray(data) ? data.slice(0, 5) : []
      } catch (error) {
        this.searchHistory = []
      }
    },
    rememberSearch(keyword) {
      const normalized = keyword.trim()
      if (!normalized) return
      const next = [normalized, ...this.searchHistory.filter(item => item !== normalized)].slice(0, 5)
      this.searchHistory = next
      localStorage.setItem(SEARCH_HISTORY_KEY, JSON.stringify(next))
    },
    applySearchHistory(keyword) {
      this.keyword = keyword
      this.loadPortraits(0)
    },
    clearSearchHistory() {
      this.searchHistory = []
      localStorage.removeItem(SEARCH_HISTORY_KEY)
    },
    goBack() {
      this.$router.push('/indexAdministrer')
    }
  }
}
</script>

<style scoped>
.portrait-page {
  min-height: 100vh;
  padding: 24px;
  background: #FFF9E6;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  position: relative;
  overflow: hidden;
}

.portrait-shell {
  position: relative;
  z-index: 2;
  max-width: 1360px;
  margin: 0 auto;
}

.page-decor {
  position: absolute;
  pointer-events: none;
  z-index: 0;
}

.ribbon {
  width: 320px;
  height: 92px;
  border-radius: 999px;
  background: linear-gradient(135deg, rgba(211, 47, 47, 0.18), rgba(255, 193, 7, 0.12));
}

.ribbon-right {
  top: -28px;
  right: -60px;
  transform: rotate(-12deg);
}

.ribbon-left {
  left: -80px;
  bottom: 32px;
  transform: rotate(14deg);
}

.star {
  color: #FFC107;
  opacity: 0.85;
}

.star-one {
  top: 76px;
  right: 92px;
  font-size: 18px;
}

.star-two {
  top: 116px;
  right: 138px;
  font-size: 12px;
}

.star-three {
  bottom: 118px;
  left: 56px;
  font-size: 16px;
}

.page-header,
.section-head,
.weight-top,
.breakdown-top,
.breakdown-sub,
.history-head,
.score-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-header {
  margin-bottom: 20px;
  gap: 16px;
}

.page-header h1,
.section-head h3,
.inner-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #D32F2F;
}

.page-header p,
.section-head p,
.detail-footer,
.breakdown-item p,
.history-empty {
  margin: 6px 0 0;
  font-size: 12px;
  color: #8A6D3B;
  line-height: 1.6;
}

.soft-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  background: rgba(255, 255, 255, 0.96);
}

.top-grid {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.header-button,
.operate-button,
.history-chip {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.header-button:hover,
.operate-button:hover,
.history-chip:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(211, 47, 47, 0.18);
}

.upload-panel {
  margin-top: 16px;
}

.upload-panel :deep(.el-upload-dragger) {
  width: 100%;
  border-radius: 12px;
  border: 1px dashed rgba(211, 47, 47, 0.28);
  background: #FFFCF3;
  padding: 24px 16px;
}

.upload-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.weight-list,
.portrait-list,
.breakdown-list,
.weight-form {
  display: grid;
  gap: 16px;
}

.weight-list.compact {
  margin-top: 18px;
}

.weight-item,
.breakdown-item {
  padding: 14px;
  border-radius: 10px;
  background: #FFFDF7;
}

.weight-top {
  margin-bottom: 8px;
  font-size: 14px;
  color: #333;
}

.weight-top strong,
.list-score,
.breakdown-top span {
  color: #D32F2F;
  font-weight: 700;
}

.filter-bar {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 12px;
  margin-top: 16px;
}

.search-history {
  margin-top: 16px;
}

.history-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.history-chip {
  border: none;
  border-radius: 16px;
  padding: 6px 12px;
  background: #FFF3CD;
  color: #8A6D3B;
  cursor: pointer;
}

.portrait-list {
  margin-top: 18px;
}

.portrait-list-item {
  border: 1px solid #F0E4C3;
  border-radius: 10px;
  padding: 12px;
  background: #FFFFFF;
  transition: background 0.2s ease, transform 0.2s ease, box-shadow 0.2s ease;
}

.portrait-list-item:hover {
  background: #F7F7F7;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.portrait-list-item.active {
  background: #FFF3CD;
  border-color: #F2D27D;
}

.list-main {
  cursor: pointer;
}

.list-title-row {
  min-height: 48px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.list-title-row strong,
.list-meta,
.basic-item strong,
.breakdown-top strong {
  font-size: 14px;
  color: #333;
}

.list-meta {
  margin-top: 4px;
  font-size: 12px;
  color: #666;
}

.list-tag {
  display: inline-flex;
  margin-top: 8px;
  padding: 6px 12px;
  border-radius: 16px;
  background: rgba(230, 162, 60, 0.14);
  color: #B9770E;
  font-size: 12px;
}

.list-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.main-grid {
  display: grid;
  grid-template-columns: 30% 32% 38%;
  gap: 20px;
}

.left-column,
.middle-column,
.right-column {
  display: grid;
  gap: 20px;
}

.left-column {
  grid-template-rows: 160px minmax(420px, 1fr);
}

.middle-column {
  grid-template-rows: minmax(260px, 1fr) minmax(260px, 1fr);
}

.score-card {
  background: linear-gradient(135deg, #D32F2F, #FFC107);
  color: #fff;
}

.score-label {
  font-size: 12px;
}

.score-value {
  margin-top: 10px;
  font-size: 42px;
  font-weight: 700;
  line-height: 1;
}

.score-meta {
  margin-top: 16px;
  color: rgba(255, 255, 255, 0.94);
  font-size: 12px;
}

.info-body-vertical {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 24px;
  gap: 24px;
}

.avatar-hero {
  display: flex;
  justify-content: center;
  padding: 10px 0;
}

.avatar-wrapper-large {
  position: relative;
  width: 220px;
  height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.student-avatar-large {
  width: 180px;
  height: 180px;
  object-fit: cover;
  object-position: center top;
  border-radius: 50%;
  border: 6px solid #fff;
  box-shadow: 0 8px 24px rgba(211, 47, 47, 0.15);
  background: #fff;
  z-index: 2;
}

.tag-bubble-large {
  position: absolute;
  padding: 8px 16px;
  border-radius: 20px;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
  white-space: nowrap;
  backdrop-filter: blur(4px);
  z-index: 3;
  animation: floatBubble 4s ease-in-out infinite;
}

.tag-bubble-large:nth-child(2) { animation-delay: 0s; }
.tag-bubble-large:nth-child(3) { animation-delay: -1s; }
.tag-bubble-large:nth-child(4) { animation-delay: -2s; }
.tag-bubble-large:nth-child(5) { animation-delay: -3s; }

.core-info {
  text-align: center;
  width: 100%;
}

.student-name {
  margin: 0 0 12px;
  font-size: 26px;
  font-weight: 800;
  color: #2C3E50;
  letter-spacing: 1px;
}

.core-tags {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.politic-tag {
  font-size: 13px;
  padding: 0 12px;
  height: 26px;
}

.branch-text {
  font-size: 14px;
  color: #606266;
  background: #F4F4F5;
  padding: 4px 14px;
  border-radius: 14px;
  border: 1px solid #E4E7ED;
}

.basic-grid-bottom {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 8px;
}

.basic-item {
  padding: 12px;
  border-radius: 10px;
  background: #FFFDF7;
}



.basic-item span {
  display: block;
  margin-bottom: 6px;
  font-size: 12px;
  color: #8A6D3B;
}



.chart-box {
  width: 100%;
  height: 320px;
}

.breakdown-sub {
  margin: 8px 0 10px;
  font-size: 12px;
  color: #8A6D3B;
}

.detail-footer {
  margin-top: 14px;
}

.weight-form-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  border-radius: 10px;
  background: #FFFDF7;
}

@keyframes floatBubble {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-6px);
  }
}

@media (max-width: 1200px) {
  .top-grid,
  .main-grid {
    grid-template-columns: 1fr;
  }

  .left-column,
  .middle-column,
  .right-column {
    grid-template-rows: auto;
  }
}

@media (max-width: 768px) {
  .portrait-page {
    padding: 16px;
  }

  .page-header,
  .section-head,
  .history-head,
  .score-meta {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-bar,
  .basic-grid-bottom {
    grid-template-columns: 1fr;
  }

  .info-body-vertical {
    gap: 16px;
  }
}
</style>
