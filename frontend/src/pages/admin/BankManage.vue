<template>
  <div class="admin-page">
    <section class="hero hero-purple">
      <div>
        <div class="eyebrow">📥 题库导入中心</div>
        <h2>上传整套 Excel，自动识别写作 / 听力 / 阅读 / 翻译模块</h2>
        <p>支持按四六级整卷顺序自动识别模块：第 1 题写作，第 2-26 题听力，第 27-56 题阅读，第 57 题翻译。</p>
      </div>
      <el-link class="hero-link" type="primary" :href="templateUrl" target="_blank">下载标准 Excel 模板</el-link>
    </section>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">🧱 新建题库</div></template>
      <el-form :inline="true" :model="form">
        <el-form-item label="题库名称"><el-input v-model="form.name" placeholder="如：2025年6月四级真题 A 卷" style="width: 260px;" /></el-form-item>
        <el-form-item label="级别">
          <el-select v-model="form.level" style="width: 120px;"><el-option label="CET4" value="CET4" /><el-option label="CET6" value="CET6" /></el-select>
        </el-form-item>
        <el-form-item label="来源"><el-input v-model="form.source" placeholder="如：2025年6月真题" style="width: 220px;" /></el-form-item>
        <el-form-item><el-button type="primary" round @click="createBank">创建题库</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">📚 题库列表</div></template>
      <el-table :data="banks" style="width: 100%;">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="题库名称" min-width="220" />
        <el-table-column prop="level" label="级别" width="90" />
        <el-table-column prop="source" label="来源" min-width="180" />
        <el-table-column label="导入题目" width="200">
          <template #default="{ row }">
            <el-upload :show-file-list="false" :http-request="(opt) => uploadExcel(row.id, opt.file)" accept=".xlsx,.xls">
              <el-button size="small" round>上传 Excel</el-button>
            </el-upload>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }"><el-button size="small" type="danger" round @click="delBank(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div class="panel-tip">删除题库会同步清理该题库下的题目、题组、由该题库绑定生成的试卷与作答记录。</div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const templateUrl = '/templates/question_bank_template.xlsx'
const form = reactive({ name: '示例题库', level: 'CET4', source: '' })
const banks = ref([])

async function load() { banks.value = (await http.get('/api/admin/banks')).data }
async function createBank() {
  try { await http.post('/api/admin/banks', form); ElMessage.success('创建成功'); await load() } catch (e) { ElMessage.error(e.message) }
}
async function uploadExcel(bankId, file) {
  const fd = new FormData(); fd.append('file', file)
  try { await http.post(`/api/admin/banks/${bankId}/import-excel`, fd, { headers: { 'Content-Type': 'multipart/form-data' } }); ElMessage.success('导入成功') } catch (e) { ElMessage.error(e.message) }
}
async function delBank(row) {
  try { await ElMessageBox.confirm(`确认删除题库：${row.name} (#${row.id})？`, '提示', { type: 'warning' }); await http.delete(`/api/admin/banks/${row.id}`); ElMessage.success('已删除'); await load() } catch (e) { if (e !== 'cancel') ElMessage.error(e.message || String(e)) }
}
onMounted(load)
</script>

<style scoped>
.admin-page { display:flex; flex-direction:column; gap:16px; }
.hero { display:flex; justify-content:space-between; align-items:center; gap:16px; padding:26px 28px; border-radius:24px; color:#fff; }
.hero-purple { background: linear-gradient(135deg, #8b5cf6, #6366f1 58%, #3b82f6); box-shadow: 0 16px 36px rgba(99,102,241,0.18); }
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.hero h2 { margin:0 0 10px; font-size:28px; line-height:1.3; }
.hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.9); }
.hero-link { padding: 14px 18px; border-radius: 16px; background: rgba(255,255,255,0.18); color:#fff !important; }
.panel-card { border-radius: 24px; border:1px solid #eef2f8; }
.panel-title { font-size:20px; font-weight:800; color:#1f2c4d; }
.panel-tip { margin-top: 12px; color:#7a8395; line-height:1.8; font-size:13px; }
</style>
