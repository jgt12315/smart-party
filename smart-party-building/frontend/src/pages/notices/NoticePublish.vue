<template>
  <el-card>
    <template #header>
      <div>发布通知</div>
    </template>
    <el-form :model="form" label-width="120px">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option label="推优公示" value="推优公示" />
          <el-option label="活动通知" value="活动通知" />
        </el-select>
      </el-form-item>
      <el-form-item label="发布范围"><el-input v-model="form.scope" placeholder="支部或全系统" /></el-form-item>
      <el-form-item label="发布时间"><el-date-picker v-model="form.publishAt" type="datetime" /></el-form-item>
      <el-form-item label="内容">
        <QuillEditor v-model:content="form.content" content-type="html" style="height:240px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="save">保存</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script lang="ts" setup>
import { reactive } from 'vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

const form = reactive({ title: '', type: '', scope: '', publishAt: '', content: '' })
const save = () => {
  const list = JSON.parse(localStorage.getItem('notices') || '[]')
  list.unshift({ id: Date.now(), ...form })
  localStorage.setItem('notices', JSON.stringify(list))
}
</script>
