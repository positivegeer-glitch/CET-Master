<template>
  <div class="admin-page">
    <section class="hero hero-cyan">
      <div>
        <div class="eyebrow">🎧 听力音频管理</div>
        <h2>集中上传听力资源，按音频包统一维护</h2>
        <p>文件名去掉后缀后会自动作为 audio_code，用于和题目中的音频编码精确匹配。</p>
      </div>
      <div class="hero-badge">{{ packs.length }} 个音频包</div>
    </section>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">🎼 新建音频包</div></template>
      <el-form :inline="true" :model="form">
        <el-form-item label="音频包名称"><el-input v-model="form.name" placeholder="如：2025年12月四级听力音频" style="width: 260px;" /></el-form-item>
        <el-form-item label="级别"><el-select v-model="form.level" style="width: 120px;"><el-option label="CET4" value="CET4" /><el-option label="CET6" value="CET6" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" round @click="createPack">创建音频包</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card class="panel-card" shadow="hover">
      <template #header><div class="panel-title">📦 音频包列表</div></template>
      <el-table :data="packs" style="width: 100%;" row-key="id" @row-click="selectPack">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="音频包名称" min-width="220" />
        <el-table-column prop="level" label="级别" width="90" />
        <el-table-column label="上传音频" width="220">
          <template #default="{ row }">
            <el-upload multiple :show-file-list="false" :http-request="(opt) => uploadAudio(row.id, opt.file)" accept=".mp3,.wav,.m4a">
              <el-button size="small" round>上传音频文件</el-button>
            </el-upload>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }"><el-button size="small" type="danger" round @click.stop="delPack(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div class="panel-tip">删除音频包会同步清理该音频包资源，以及由其绑定生成的试卷与作答记录。</div>
    </el-card>

    <el-card v-if="selectedPackId" class="panel-card" shadow="hover">
      <template #header><div class="panel-title">🎵 音频资源列表（packId={{ selectedPackId }}）</div></template>
      <el-table :data="resources" style="width: 100%;" row-key="id">
        <el-table-column prop="audioCode" label="audio_code" width="180" />
        <el-table-column prop="filePath" label="file_path" min-width="280" />
        <el-table-column label="操作" width="120"><template #default="{ row }"><el-button size="small" type="danger" round @click="delRes(row)">删除</el-button></template></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const form = reactive({ name: '示例音频包', level: 'CET4' })
const packs = ref([])
const selectedPackId = ref(null)
const resources = ref([])

async function loadPacks() { packs.value = (await http.get('/api/admin/audio-packs')).data }
async function createPack() { try { await http.post('/api/admin/audio-packs', form); ElMessage.success('创建成功'); await loadPacks() } catch (e) { ElMessage.error(e.message) } }
async function uploadAudio(packId, file) {
  const fd = new FormData(); fd.append('files', file)
  try { await http.post(`/api/admin/audio-packs/${packId}/upload`, fd, { headers: { 'Content-Type': 'multipart/form-data' } }); ElMessage.success('上传成功'); if (selectedPackId.value === packId) await loadResources(packId) } catch (e) { ElMessage.error(e.message) }
}
async function loadResources(packId) { resources.value = (await http.get(`/api/admin/audio-packs/${packId}/resources`)).data }
function selectPack(row) { selectedPackId.value = row.id; loadResources(row.id) }
async function delPack(row) {
  try { await ElMessageBox.confirm(`确认删除音频包：${row.name} (#${row.id})？`, '提示', { type: 'warning' }); await http.delete(`/api/admin/audio-packs/${row.id}`); ElMessage.success('已删除'); if (selectedPackId.value === row.id) { selectedPackId.value = null; resources.value = [] }; await loadPacks() } catch (e) { if (e !== 'cancel') ElMessage.error(e.message || String(e)) }
}
async function delRes(row) {
  try { await ElMessageBox.confirm(`确认删除音频：${row.audioCode}？`, '提示', { type: 'warning' }); await http.delete(`/api/admin/audio-packs/resources/${row.id}`); ElMessage.success('已删除'); await loadResources(selectedPackId.value) } catch (e) { if (e !== 'cancel') ElMessage.error(e.message || String(e)) }
}
onMounted(loadPacks)
</script>

<style scoped>
.admin-page { display:flex; flex-direction:column; gap:16px; }
.hero { display:flex; justify-content:space-between; align-items:center; gap:16px; padding:26px 28px; border-radius:24px; color:#fff; }
.hero-cyan { background: linear-gradient(135deg, #06b6d4, #2563eb 58%, #1d4ed8); box-shadow: 0 16px 36px rgba(37,99,235,0.18); }
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.hero h2 { margin:0 0 10px; font-size:28px; line-height:1.3; }
.hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.9); }
.hero-badge { padding: 16px 20px; border-radius: 20px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight:800; }
.panel-card { border-radius: 24px; border:1px solid #eef2f8; }
.panel-title { font-size:20px; font-weight:800; color:#1f2c4d; }
.panel-tip { margin-top: 12px; color:#7a8395; line-height:1.8; font-size:13px; }
</style>
