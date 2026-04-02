<template>
  <div class="admin-page">
    <section class="hero hero-blue">
      <div>
        <div class="eyebrow">🧷 资源绑定与组卷</div>
        <h2>把题库和音频包快速绑定成可用试卷</h2>
        <p>题库负责题目、音频包负责听力素材，绑定后可以生成完整试卷供学生练习或模考。</p>
      </div>
      <div class="hero-badge">{{ papers.length }} 套已生成试卷</div>
    </section>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">📝 新建固定试卷</div></template>
      <el-form :inline="true" :model="form">
        <el-form-item label="试卷名称"><el-input v-model="form.name" style="width: 260px;" placeholder="如：CET4 模考卷（2025.12真题）" /></el-form-item>
        <el-form-item label="级别"><el-select v-model="form.level" style="width: 120px;"><el-option label="CET4" value="CET4" /><el-option label="CET6" value="CET6" /></el-select></el-form-item>
        <el-form-item label="时长(秒)"><el-input-number v-model="form.durationSec" :min="600" :max="20000" /></el-form-item>
      </el-form>
      <el-form :inline="true" :model="form" style="margin-top: 8px;">
        <el-form-item label="题库"><el-select v-model="form.bankId" filterable style="width: 360px;"><el-option v-for="b in banks" :key="b.id" :label="`[${b.level}] ${b.name} (#${b.id})`" :value="b.id" /></el-select></el-form-item>
        <el-form-item label="音频包"><el-select v-model="form.audioPackId" filterable style="width: 360px;"><el-option v-for="p in packs" :key="p.id" :label="`[${p.level}] ${p.name} (#${p.id})`" :value="p.id" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" round @click="bind">生成固定试卷</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">📄 试卷列表</div></template>
      <el-table :data="papers" style="width: 100%;">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="试卷名称" min-width="220" />
        <el-table-column prop="level" label="级别" width="90" />
        <el-table-column prop="paperType" label="类型" width="140" />
        <el-table-column prop="durationSec" label="时长(秒)" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const banks = ref([])
const packs = ref([])
const papers = ref([])
const form = reactive({ name: '示例固定试卷', level: 'CET4', durationSec: 7800, bankId: null, audioPackId: null })

async function load() { banks.value = (await http.get('/api/admin/banks')).data; packs.value = (await http.get('/api/admin/audio-packs')).data; papers.value = (await http.get('/api/admin/papers')).data }
async function bind() { try { await http.post('/api/admin/papers/bind', form); ElMessage.success('生成成功'); await load() } catch (e) { ElMessage.error(e.message) } }
onMounted(load)
</script>

<style scoped>
.admin-page { display:flex; flex-direction:column; gap:16px; }
.hero { display:flex; justify-content:space-between; align-items:center; gap:16px; padding:26px 28px; border-radius:24px; color:#fff; }
.hero-blue { background: linear-gradient(135deg, #2563eb, #3b82f6 58%, #60a5fa); box-shadow: 0 16px 36px rgba(59,130,246,0.18); }
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.hero h2 { margin:0 0 10px; font-size:28px; line-height:1.3; }
.hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.9); }
.hero-badge { padding: 16px 20px; border-radius: 20px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight:800; }
.panel-card { border-radius: 24px; border:1px solid #eef2f8; }
.panel-title { font-size:20px; font-weight:800; color:#1f2c4d; }
</style>
