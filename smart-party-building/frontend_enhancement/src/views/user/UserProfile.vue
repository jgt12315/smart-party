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
          <h1>个人画像分析</h1>
          <p>仅展示当前登录学生的个人画像，隐藏所有权重信息，并新增学期得分趋势展示</p>
        </div>
        <el-button round class="header-button" @click="goBack">返回首页</el-button>
      </div>

      <el-card v-if="loading" class="soft-card loading-card" shadow="hover">
        <el-skeleton :rows="8" animated />
      </el-card>

      <el-card v-else-if="empty" class="soft-card empty-card" shadow="hover">
        <el-empty description="管理员暂未导入你的学生画像数据">
          <el-button type="primary" round class="header-button" @click="goBack">返回首页</el-button>
        </el-empty>
      </el-card>

      <div v-else-if="portrait" class="main-grid">
        <section class="left-column">
          <el-card class="soft-card score-card" shadow="hover">
            <div class="score-label">综合得分</div>
            <div class="score-value">{{ portrait.compositeScore }}</div>
            <div class="score-meta">
              <span>{{ portrait.comprehensiveTag }}</span>
              <span>{{ portrait.term || '-' }}</span>
            </div>
            <div class="score-time">最近更新时间：{{ formatDateTime(portrait.updatedAt) }}</div>
          </el-card>

          <el-card class="soft-card info-card" shadow="hover">
            <div class="section-head">
              <div>
                <h3>基础信息</h3>
                <p>Q版学生形象、四类标签与基础资料统一展示</p>
              </div>
            </div>

            <div class="info-body-vertical">
              <div class="avatar-hero">
                <div class="avatar-wrapper-large">
                  <img :src="studentImage" alt="学生形象" class="student-avatar-large" />
                  <span
                    v-for="(tag, index) in portrait.tags"
                    :key="tag.category"
                    class="tag-bubble-large"
                    :style="bubbleStyleLarge(tag.category, index)"
                  >
                    {{ tag.label }}
                  </span>
                </div>
              </div>

              <div class="core-info">
                <h2 class="student-name">{{ portrait.basicInfo.name || '-' }}</h2>
                <div class="core-tags">
                  <el-tag type="danger" effect="dark" round class="politic-tag">
                    {{ portrait.basicInfo.politic || '群众' }}
                  </el-tag>
                  <span class="branch-text">{{ portrait.basicInfo.branch || '暂无支部' }}</span>
                </div>
              </div>

              <div class="basic-grid-bottom">
                <div class="basic-item">
                  <span>学号</span>
                  <strong>{{ portrait.basicInfo.studentNumber || '-' }}</strong>
                </div>
                <div class="basic-item">
                  <span>学期</span>
                  <strong>{{ portrait.basicInfo.term || '-' }}</strong>
                </div>
                <div class="basic-item">
                  <span>专业</span>
                  <strong>{{ portrait.basicInfo.major || '-' }}</strong>
                </div>
                <div class="basic-item">
                  <span>班级</span>
                  <strong>{{ portrait.basicInfo.className || '-' }}</strong>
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
                <h3>得分拆解列表</h3>
                <p>仅展示原始值、得分与评语，不显示任何权重信息</p>
              </div>
            </div>

            <div class="breakdown-list">
              <div v-for="item in portrait.scoreBreakdown" :key="item.name" class="breakdown-item">
                <div class="breakdown-top">
                  <strong>{{ item.name }}</strong>
                  <span>{{ item.score }}</span>
                </div>
                <div class="breakdown-sub">
                  <span>原始值：{{ item.rawValue }}</span>
                </div>
                <el-progress :percentage="Number(item.score)" :show-text="false" :stroke-width="10" color="#D32F2F" />
                <p>{{ item.description }}</p>
              </div>
            </div>
          </el-card>
        </section>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import studentImage from '@/assets/images/student-avatar.jpg'

export default {
  name: 'UserProfile',
  data() {
    return {
      loading: true,
      empty: false,
      portrait: null,
      radarChart: null,
      trendChart: null,
      studentImage
    }
  },
  mounted() {
    this.loadPortrait()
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
    authHeaders() {
      const token = sessionStorage.getItem('token') || localStorage.getItem('token') || ''
      return token ? { Authorization: 'Bearer ' + token } : {}
    },
    async loadPortrait() {
      this.loading = true
      const response = await fetch('/api/growth/portrait/me', {
        headers: this.authHeaders()
      })
      const data = await response.json().catch(() => ({}))
      if (!response.ok) {
        ElMessage.error(data.message || '加载个人画像失败')
        this.loading = false
        return
      }
      if (data.empty) {
        this.empty = true
        this.portrait = null
        this.loading = false
        return
      }
      this.empty = false
      this.portrait = data
      this.loading = false
      this.$nextTick(() => {
        this.renderCharts()
      })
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
          if (this.portrait) {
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
      if (!this.portrait) return
      const indicators = this.portrait.radarIndicators || []
      const chart = this.ensureChart('radarRef', 'radarChart')
      if (!chart) return
      chart.clear()
      chart.setOption({
        tooltip: {},
        radar: {
          radius: '68%',
          indicator: indicators.map(item => ({ name: item.name, max: 100 })),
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
      if (!this.portrait) return
      const trendSeries = this.portrait.trendSeries || []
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
    goBack() {
      this.$router.push('/indexUser')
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
.breakdown-top,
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
.score-time,
.breakdown-item p {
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

.header-button {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.header-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(211, 47, 47, 0.18);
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

.score-time {
  color: rgba(255, 255, 255, 0.94);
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

.basic-item strong,
.breakdown-top strong {
  font-size: 14px;
  color: #333;
}



.chart-box {
  width: 100%;
  height: 320px;
}

.breakdown-list {
  display: grid;
  gap: 16px;
}

.breakdown-item {
  padding: 14px;
  border-radius: 10px;
  background: #FFFDF7;
}

.breakdown-top span {
  color: #D32F2F;
  font-size: 14px;
  font-weight: 700;
}

.breakdown-sub {
  margin: 8px 0 10px;
  font-size: 12px;
  color: #8A6D3B;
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
  .score-meta {
    flex-direction: column;
    align-items: flex-start;
  }

  .basic-grid-bottom {
    grid-template-columns: 1fr;
  }

  .info-body-vertical {
    gap: 16px;
  }
}
</style>
