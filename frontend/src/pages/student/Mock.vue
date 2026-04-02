<template>
  <div class="mock-page">
    <section class="mock-hero">
      <div>
        <div class="eyebrow">🎯 全真模拟中心</div>
        <h2>考试卷与错题卷分区管理，练正式卷和刷错题卷互不干扰</h2>
        <p>考试卷只显示管理员上传的正式试卷；错题卷只显示你自己生成的错题模拟卷，并支持直接删除。</p>
      </div>
      <div class="mock-badges">
        <span>📘 考试卷 {{ examPapers.length }}</span>
        <span>🧩 错题卷 {{ wrongPapers.length }}</span>
      </div>
    </section>

    <div class="mock-grid">
      <section class="mock-card">
        <div class="card-header">
          <div>
            <div class="card-title">📋 考试卷</div>
            <div class="card-subtitle">这里只存放管理员上传的正式试卷。</div>
          </div>
        </div>

        <el-table :data="examPapers" class="mock-table" empty-text="暂无考试卷">
          <el-table-column prop="name" label="试卷名称" min-width="220" />
          <el-table-column prop="level" label="级别" width="100" />
          <el-table-column prop="durationSec" label="时长(秒)" width="110" />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button type="primary" round @click="startMock(row.id)">开始模考</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section class="mock-card wrong-card">
        <div class="card-header">
          <div>
            <div class="card-title">🧠 错题卷</div>
            <div class="card-subtitle">这里只存放你生成的错题模拟卷，做完后也可以删除。</div>
          </div>
          <el-button plain round @click="goWrongCenter">去生成错题卷</el-button>
        </div>

        <el-table :data="wrongPapers" class="mock-table" empty-text="还没有错题卷">
          <el-table-column prop="name" label="试卷名称" min-width="220" />
          <el-table-column prop="level" label="级别" width="100" />
          <el-table-column prop="durationSec" label="时长(秒)" width="110" />
          <el-table-column label="操作" width="220">
            <template #default="{ row }">
              <div class="action-row">
                <el-button type="success" round @click="startWrong(row.id)">开始错题模考</el-button>
                <el-button type="danger" plain circle @click="removeWrongPaper(row.id)">删</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import http from '../../api/http'

const router = useRouter()
const examPapers = ref([])
const wrongPapers = ref([])

async function load() {
  const [examRes, wrongRes] = await Promise.all([
    http.get('/api/student/papers', { params: { type: 'FIXED' } }),
    http.get('/api/student/papers', { params: { type: 'GENERATED_WRONG' } })
  ])
  examPapers.value = examRes.data || []
  wrongPapers.value = wrongRes.data || []
}

async function startMock(paperId) {
  try {
    const res = await http.post('/api/student/attempts/start', { paperId, mode: 'MOCK' })
    router.push(`/student/attempt/${res.data.attemptId}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function startWrong(paperId) {
  try {
    const res = await http.post('/api/student/attempts/start', { paperId, mode: 'WRONG' })
    router.push(`/student/attempt/${res.data.attemptId}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function goWrongCenter() {
  router.push('/student/wrong')
}

async function removeWrongPaper(paperId) {
  try {
    await ElMessageBox.confirm('确认删除这张错题模拟卷吗？删除后其作答记录也会一并清理。', '提示', { type: 'warning' })
    await http.delete(`/api/student/wrong-paper/papers/${paperId}`)
    ElMessage.success('已删除错题模拟卷')
    await load()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || String(e))
  }
}

onMounted(load)
</script>

<style scoped>
.mock-page { display:flex; flex-direction:column; gap:18px; }
.mock-hero { display:flex; align-items:center; justify-content:space-between; gap:16px; padding:28px; border-radius:24px; background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 52%, #1d4ed8 100%); color: #fff; box-shadow: 0 16px 36px rgba(37, 99, 235, 0.22); }
.eyebrow { font-size: 14px; font-weight: 700; margin-bottom: 10px; }
.mock-hero h2 { margin: 0 0 10px; font-size: 30px; line-height: 1.3; }
.mock-hero p { margin: 0; max-width: 860px; line-height: 1.8; color: rgba(255,255,255,0.92); }
.mock-badges { display:grid; gap:10px; }
.mock-badges span { padding: 12px 16px; border-radius: 16px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight: 700; white-space: nowrap; }
.mock-grid { display:grid; grid-template-columns: 1fr 1fr; gap:16px; }
.mock-card { padding: 22px; border-radius: 24px; background: #fff; border: 1px solid #eef2f8; box-shadow: 0 10px 30px rgba(25, 42, 70, 0.08); }
.wrong-card { background: linear-gradient(180deg, #ffffff 0%, #fff8f3 100%); }
.card-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; gap:12px; }
.card-title { font-size: 22px; font-weight: 800; color: #1f2c4d; }
.card-subtitle { margin-top: 6px; color: #7a8395; }
.action-row { display:flex; align-items:center; gap:8px; }
@media (max-width: 1200px) {
  .mock-hero { flex-direction: column; align-items: flex-start; }
  .mock-grid { grid-template-columns: 1fr; }
}
</style>
