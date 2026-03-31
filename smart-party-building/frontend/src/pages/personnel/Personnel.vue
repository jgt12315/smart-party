<template>
  <div>
    <el-card>
      <template #header>
        <div>人员信息管理</div>
      </template>
      <el-form :model="form" label-width="120px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="学号"><el-input v-model="form.sid" /></el-form-item>
        <el-form-item label="支部"><el-input v-model="form.branch" /></el-form-item>
        <el-form-item label="阶段">
          <el-select v-model="form.stage">
            <el-option label="积极分子" value="积极分子" />
            <el-option label="发展对象" value="发展对象" />
            <el-option label="预备党员" value="预备党员" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">提交修改申请</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top:16px">
      <template #header>
        <div>CSV 导入导出</div>
      </template>
      <el-button @click="downloadTemplate">下载模板</el-button>
      <input type="file" accept=".csv" @change="onCsv" />
      <el-button type="success" style="margin-left:8px" @click="exportCsv">导出当前库</el-button>
      <el-table :data="rows" style="margin-top:12px">
        <el-table-column prop="sid" label="学号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="branch" label="支部" />
        <el-table-column prop="stage" label="当前阶段" />
      </el-table>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'

const form = reactive({ name: '', sid: '', branch: '', stage: '' })
const rows = ref<any[]>([])
const submit = () => {}
const downloadTemplate = () => {
  const csv = '学号,姓名,支部,当前阶段\n20230001,张三,软件学院党支部,积极分子\n'
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = '人员导入模板.csv'
  a.click()
}
const onCsv = (e: any) => {
  const file = e.target.files[0]
  if (!file) return
  file.text().then((t: string) => {
    const lines = t.trim().split(/\r?\n/).slice(1)
    rows.value = lines.map(l => {
      const [sid, name, branch, stage] = l.split(',')
      return { sid, name, branch, stage }
    })
  })
}
const exportCsv = () => {
  const header = '学号,姓名,支部,当前阶段\n'
  const body = rows.value.map(r => `${r.sid},${r.name},${r.branch},${r.stage}`).join('\n')
  const csv = header + body
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = '当前库导出.csv'
  a.click()
}
</script>

