<template>
  <el-card>
    <template #header>
      <div>通知列表</div>
    </template>
    <div style="margin-bottom:12px">
      <el-select v-model="type" placeholder="筛选类型" style="width:200px;margin-right:8px">
        <el-option label="全部" value="" />
        <el-option label="推优公示" value="推优公示" />
        <el-option label="活动通知" value="活动通知" />
      </el-select>
      <el-button @click="refresh">刷新</el-button>
    </div>
    <el-row :gutter="12">
      <el-col :span="8" v-for="n in filtered" :key="n.id">
        <el-card>
          <div style="font-weight:600">{{ n.title }}</div>
          <div style="color:#909399">{{ n.type }} · {{ n.scope }}</div>
          <div style="margin-top:8px" v-html="n.content"></div>
          <el-button size="small" style="margin-top:8px" @click="fav(n)">{{ isFav(n.id) ? '取消收藏' : '收藏' }}</el-button>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>

<script lang="ts" setup>
import { ref, computed } from 'vue'
const type = ref('')
const list = ref<any[]>(JSON.parse(localStorage.getItem('notices') || '[]'))
const refresh = () => { list.value = JSON.parse(localStorage.getItem('notices') || '[]') }
const filtered = computed(() => list.value.filter(x => !type.value || x.type === type.value))
const favs = ref<number[]>(JSON.parse(localStorage.getItem('fav_notices') || '[]'))
const isFav = (id: number) => favs.value.includes(id)
const fav = (n: any) => {
  if (isFav(n.id)) favs.value = favs.value.filter(x => x !== n.id)
  else favs.value.push(n.id)
  localStorage.setItem('fav_notices', JSON.stringify(favs.value))
}
</script>

