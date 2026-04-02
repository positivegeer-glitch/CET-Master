<template>
  <div class="wrong-page">
    <section class="wrong-hero">
      <div>
        <div class="eyebrow">🧩 错题收录</div>
        <h2>错题按题型块收录，错题卷按真实结构自动补齐</h2>
        <p>全真模拟交卷后，系统会按 Part III Section A / Section B / Section C 的结构判断薄弱题型。你可以勾选需要强化的题型块，再生成一套完整的专项复习卷。</p>
      </div>
      <div class="hero-stats">
        <span>❌ 错题块 {{ wrongs.length }}</span>
      </div>
    </section>

    <el-tabs v-model="activeTab" class="center-tabs">
      <el-tab-pane label="错题" name="wrong">
        <div class="wrong-grid">
          <el-card class="panel-card" shadow="hover">
            <template #header>
              <div class="card-header-row">
                <div>
                  <div class="panel-title">📚 错题题型块</div>
                  <div class="panel-subtitle">按整块题型收录：Section A / B / C；听力不计入错题卷。</div>
                </div>
                <el-button size="small" type="danger" round :disabled="selectedWrongIds.length===0" @click="batchDeleteWrong">批量删除</el-button>
              </div>
            </template>

            <el-table :data="filteredWrongs" style="width:100%;" @selection-change="onWrongSelect" empty-text="当前基准试卷下暂无错题题型块">
              <el-table-column type="selection" width="46" />
              <el-table-column prop="bankName" label="题库/试卷来源" min-width="170" />
              <el-table-column prop="wrongTypeLabel" label="错题类型" min-width="170" />
              <el-table-column prop="questionCount" label="卷内题量" width="100" />
              <el-table-column prop="wrongCount" label="触发次数" width="100" />
              <el-table-column prop="lastWrongAt" label="最近收录时间" min-width="170" />
            </el-table>
          </el-card>

          <el-card class="panel-card" shadow="hover">
            <template #header>
              <div>
                <div class="panel-title">⚡ 生成错题强化卷</div>
                <div class="panel-subtitle">先选基准试卷，再勾选你要重点强化的错题题型。</div>
              </div>
            </template>

            <el-form :model="form" label-width="110px" class="form-area">
              <el-form-item label="选择基准试卷">
                <el-select v-model="form.basePaperId" filterable placeholder="请选择（用于确定题库与音频包）" style="width: 100%;">
                  <el-option v-for="p in papers" :key="p.id" :label="`[${p.level}] ${p.name} (#${p.id})`" :value="p.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="重点错题型">
                <el-checkbox-group v-model="form.selectedTypes">
                  <el-checkbox v-for="item in selectedBankWrongs" :key="item.id" :label="item.wrongType">
                    {{ item.wrongTypeLabel }}
                  </el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              <el-form-item label="试卷名称">
                <el-input v-model="form.name" placeholder="可选" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" round :disabled="!canGenerate" @click="generate">生成并开始</el-button>
                <el-button round @click="reload">刷新</el-button>
              </el-form-item>
            </el-form>

            <div class="tips-box warm">
              <div class="tips-title">📌 生成规则</div>
              <div class="tips-text">错题卷只保留Part III Section A 选词填空 + Part III Section B 段落匹配 + Part III Section C 仔细阅读。你勾选的题型会优先按错题题型块加入，未勾选的由题库自动补齐，保证整卷结构完整。</div>
            </div>
          </el-card>
        </div>
      </el-tab-pane>

    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import { useRouter } from 'vue-router'

const router = useRouter()
const activeTab = ref('wrong')
const wrongs = ref([])
const papers = ref([])
const selectedWrongIds = ref([])

const form = reactive({
  basePaperId: null,
  selectedTypes: [],
  name: '结构化错题强化卷'
})

const paperMap = computed(() => Object.fromEntries((papers.value || []).map(p => [p.id, p])))
const selectedBankId = computed(() => {
  const p = paperMap.value[form.basePaperId]
  return p?.bankId || null
})
const selectedBankWrongs = computed(() => {
  if (!selectedBankId.value) return []
  return wrongs.value.filter(item => item.bankId === selectedBankId.value)
})
const filteredWrongs = computed(() => {
  if (!selectedBankId.value) return wrongs.value
  return wrongs.value.filter(item => item.bankId === selectedBankId.value)
})
const canGenerate = computed(() => !!form.basePaperId && form.selectedTypes.length > 0)

watch(() => form.basePaperId, () => {
  const allowed = new Set(selectedBankWrongs.value.map(item => item.wrongType))
  form.selectedTypes = form.selectedTypes.filter(t => allowed.has(t))
  selectedWrongIds.value = []
})

function onWrongSelect(rows) {
  selectedWrongIds.value = rows.map(r => r.id)
  form.selectedTypes = rows.map(r => r.wrongType)
}


async function reload() {
  try {
    const [wrongRes, paperRes] = await Promise.all([
      http.get('/api/student/wrong-paper/wrongs'),
      http.get('/api/student/papers', { params: { type: 'FIXED' } })
    ])
    wrongs.value = wrongRes.data || []
    papers.value = paperRes.data || []
    selectedWrongIds.value = []
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function batchDeleteWrong() {
  try {
    await ElMessageBox.confirm(`确认删除所选 ${selectedWrongIds.value.length} 条错题题型记录？`, '提示', { type: 'warning' })
    await http.post('/api/student/wrong-paper/wrongs/batch-delete', { ids: selectedWrongIds.value })
    ElMessage.success('错题题型记录已删除')
    await reload()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || String(e))
  }
}


async function generate() {
  try {
    const res = await http.post('/api/student/wrong-paper/generate', form)
    const paperId = res.data.paperId
    const start = await http.post('/api/student/attempts/start', { paperId, mode: 'WRONG' })
    router.push(`/student/attempt/${start.data.attemptId}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

onMounted(reload)
</script>

<style scoped>
.wrong-page { display:flex; flex-direction:column; gap:18px; }
.wrong-hero {
  display:flex; justify-content:space-between; gap:16px; align-items:center; padding:28px; border-radius:24px;
  background: linear-gradient(135deg, #f97316, #fb7185 55%, #f43f5e); color:#fff; box-shadow: 0 16px 36px rgba(244, 63, 94, 0.18);
}
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.wrong-hero h2 { margin:0 0 10px; font-size:30px; line-height:1.3; }
.wrong-hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.92); }
.hero-stats { display:grid; gap:10px; }
.hero-stats span { padding: 14px 18px; border-radius:18px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight:800; white-space:nowrap; }
.center-tabs :deep(.el-tabs__header) { margin-bottom: 8px; }
.center-tabs :deep(.el-tabs__item) { font-size: 16px; font-weight: 700; }
.wrong-grid { display:grid; grid-template-columns: 1.15fr 0.85fr; gap:16px; }
.panel-card { border-radius: 24px; border: 1px solid #eef2f8; }
.card-header-row { display:flex; align-items:center; justify-content:space-between; gap:12px; }
.panel-title { font-size:22px; font-weight:800; color:#1f2c4d; }
.panel-subtitle { margin-top:6px; color:#7a8395; }
.form-area { margin-top: 10px; }
.tips-box { margin-top: 16px; padding: 16px; border-radius: 18px; }
.tips-box.warm { background: linear-gradient(135deg, #fff7ed, #fff1f2); }
.tips-title { font-weight: 800; color:#9a3412; }
.tips-text { margin-top: 8px; line-height:1.8; color:#7c2d12; }
.stem-preview { display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; overflow:hidden; line-height:1.7; }
@media (max-width: 1200px) {
  .wrong-hero { flex-direction:column; align-items:flex-start; }
  .wrong-grid { grid-template-columns: 1fr; }
}
</style>
