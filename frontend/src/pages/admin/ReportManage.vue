<template>
  <div class="admin-page">
    <section class="hero hero-green">
      <div>
        <div class="eyebrow">📊 考务监控与导出</div>
        <h2>快速筛选学生作答记录，导出考试报表</h2>
        <p>支持按用户名和试卷 ID 过滤，便于教务老师查看模考和练习数据。</p>
      </div>
      <div class="hero-badge">{{ list.length }} 条结果</div>
    </section>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">🔎 查询条件</div></template>
      <el-form :inline="true" :model="filter">
        <el-form-item label="用户名"><el-input v-model="filter.username" placeholder="模糊搜索" style="width: 200px;" /></el-form-item>
        <el-form-item label="试卷ID"><el-input v-model="filter.paperId" placeholder="可选" style="width: 140px;" /></el-form-item>
        <el-form-item>
          <el-button type="primary" round @click="load">查询</el-button>
          <el-button round @click="exportExcel">导出 Excel</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">📋 作答记录</div></template>
      <el-table :data="list" style="width: 100%;">
        <el-table-column prop="attemptId" label="AttemptID" width="110" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="paperName" label="试卷" min-width="220" />
        <el-table-column prop="mode" label="模式" width="110" />
        <el-table-column prop="status" label="状态" width="110" />
        <el-table-column prop="totalScore" label="总分" width="100" />
        <el-table-column prop="submittedAt" label="交卷时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import axios from 'axios'
import { useAuthStore } from '../../stores/auth'
const auth = useAuthStore()
const filter = reactive({ username: '', paperId: '' })
const list = ref([])
async function load() {
  try { const res = await http.get('/api/admin/reports/attempts', { params: { username: filter.username || undefined, paperId: filter.paperId ? Number(filter.paperId) : undefined } }); list.value = res.data } catch (e) { ElMessage.error(e.message) }
}
async function exportExcel() {
  try {
    const resp = await axios.get('/api/admin/reports/attempts/export', { params: { username: filter.username || undefined, paperId: filter.paperId ? Number(filter.paperId) : undefined }, responseType: 'blob', headers: { Authorization: 'Bearer ' + auth.token } })
    const blob = new Blob([resp.data], { type: resp.headers['content-type'] || 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a'); a.href = url; a.download = 'attempt_report.xlsx'; a.click(); window.URL.revokeObjectURL(url)
  } catch (e) { ElMessage.error(e.message || '导出失败') }
}
onMounted(load)
</script>

<style scoped>
.admin-page { display:flex; flex-direction:column; gap:16px; }
.hero { display:flex; justify-content:space-between; align-items:center; gap:16px; padding:26px 28px; border-radius:24px; color:#fff; }
.hero-green { background: linear-gradient(135deg, #10b981, #0ea5e9 58%, #2563eb); box-shadow: 0 16px 36px rgba(14,165,233,0.18); }
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.hero h2 { margin:0 0 10px; font-size:28px; line-height:1.3; }
.hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.9); }
.hero-badge { padding: 16px 20px; border-radius: 20px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight:800; }
.panel-card { border-radius: 24px; border:1px solid #eef2f8; }
.panel-title { font-size:20px; font-weight:800; color:#1f2c4d; }
</style>
