<template>
  <el-card>
    <template #header>
      <div>学生画像</div>
    </template>
    <div style="margin-bottom:12px">
      <el-input v-model="query" placeholder="输入学号或姓名（管理员）" style="width:260px;margin-right:8px" />
      <el-button @click="search">查询</el-button>
    </div>
    <div style="display:flex;gap:16px;flex-wrap:wrap">
      <div id="radar" style="width:460px;height:360px"></div>
      <el-card style="flex:1">
        <div>标签</div>
        <div style="margin-top:8px">
          <el-tag v-for="t in tags" :key="t" style="margin-right:8px">{{ t }}</el-tag>
        </div>
        <el-divider />
        <div>建议</div>
        <ul>
          <li v-for="a in advices" :key="a">{{ a }}</li>
        </ul>
      </el-card>
    </div>
  </el-card>
</template>

<script lang="ts" setup>
import * as echarts from 'echarts'
import { onMounted, ref } from 'vue'
import { avgScoreByUser } from '../../utils/mock'

const role = localStorage.getItem('role') || ''
const username = localStorage.getItem('username') || ''
const query = ref('')
const targetUser = ref('')
const tags = ref<string[]>([])
const advices = ref<string[]>([])

const mockGpa = () => 3 + Math.random()
const mockVolunteer = () => 10 + Math.round(Math.random() * 90)
const render = () => {
  const el = document.getElementById('radar')!
  const chart = echarts.init(el)
  const idea = avgScoreByUser(targetUser.value || username)
  const gpa = mockGpa()
  const vol = mockVolunteer()
  chart.setOption({
    tooltip: {},
    radar: { indicator: [
      { name: '思想表现', max: 100 },
      { name: '学业绩点', max: 4 },
      { name: '志愿时长', max: 100 }
    ] },
    series: [{ type: 'radar', data: [{ value: [idea, gpa, vol] }] }]
  })
  tags.value = [idea >= 80 ? '思想扎实型' : '需提升思想汇报质量', gpa >= 3.5 ? '学业优秀' : '学业待提升', vol >= 40 ? '实践积极' : '志愿时长不足']
  advices.value = [idea < 60 ? '加强思想汇报' : '保持优良表现', gpa < 3.3 ? '提升专业课成绩' : '维持学习状态', vol < 30 ? '增加志愿服务参与' : '持续参与实践']
}

const search = () => { if (role === 'ADMIN') { targetUser.value = query.value; render() } }
onMounted(() => render())
</script>

