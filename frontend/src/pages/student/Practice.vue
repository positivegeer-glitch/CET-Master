<template>
  <div class="practice-page">
    <section class="hero-card">
      <div>
        <div class="eyebrow">🎯 专项练习中心</div>
        <h2>按模块精准刷题，练习与模考完全分离</h2>
        <p>
          这里专门负责专项练习。写作、听力、阅读、翻译四个模块独立进入，
          进入模块后再选择具体套题，确保 A 卷和 B 卷不会混题。
        </p>
        <div class="hero-tags">
          <span>✍️ 写作</span>
          <span>🎧 听力</span>
          <span>📖 阅读</span>
          <span>🌐 翻译</span>
        </div>
      </div>
      <div class="hero-aside">
        <div class="hero-stat">
          <div class="stat-value">{{ papers.length }}</div>
          <div class="stat-label">可练套题</div>
        </div>
        <div class="hero-tip">😊 建议先专项练薄弱模块，再进入全真模考。</div>
      </div>
    </section>

    <section class="module-grid">
      <article v-for="m in modules" :key="m.value" class="module-card">
        <div class="module-icon">{{ m.icon }}</div>
        <div class="module-title">{{ m.label }}</div>
        <div class="module-desc">{{ m.desc }}</div>
        <div class="module-meta">
<!--          <span>支持按套题选择</span>-->
<!--          <span>题目不串卷</span>-->
        </div>
        <el-button type="primary" round class="module-btn" @click="openPracticeDialog(m)">
          进入{{ m.label }}
        </el-button>
      </article>
    </section>

    <section class="tips-panel">
      <div class="tips-title">✨ 练习说明</div>
      <div class="tips-list">
        <span>• 每个模块独立保存练习进度</span>
        <span>• 进入后再选具体套题，如 A 卷写作 / B 卷写作</span>
        <span>• 练习模式可查看解析、原文与翻译</span>
      </div>
    </section>
  </div>

  <el-dialog v-model="practiceDialogVisible" :title="practiceDialogTitle" width="760px" class="paper-dialog">
    <div class="dialog-head">
      <div>
        <div class="dialog-title">请选择要练习的{{ sectionLabel(currentSection) }}套题</div>
        <div class="dialog-subtitle">同一模块下可以自由选择 A / B / C 等不同整套试卷中的对应部分。</div>
      </div>
      <div class="dialog-badge">{{ papers.length }} 套</div>
    </div>

    <div class="paper-list">
      <div v-for="row in papers" :key="row.id" class="paper-item">
        <div>
          <div class="paper-name">{{ row.name }}</div>
          <div class="paper-meta">
            <span>{{ row.level }}</span>
            <span>{{ Math.round((row.durationSec || 0) / 60) }} 分钟整卷</span>
          </div>
        </div>
        <el-button
          type="primary"
          round
          :disabled="!supportsSection(row, currentSection)"
          @click="startPractice(row.id, currentSection)"
        >
          练这套{{ sectionLabel(currentSection) }}
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useRouter } from 'vue-router'

const router = useRouter()
const papers = ref([])
const practiceDialogVisible = ref(false)
const currentSection = ref('WRITING')
const practiceDialogTitle = ref('选择套题')

const modules = [
  { value: 'WRITING', label: '写作', icon: '✍️', desc: '单独练作文，进入后再选具体套题。' },
  { value: 'LISTENING', label: '听力', icon: '🎧', desc: '按原套卷进入听力模块，避免不同卷混题。' },
  { value: 'READING', label: '阅读', icon: '📖', desc: '阅读材料与题目保持一一对应。' },
  { value: 'TRANSLATION', label: '翻译', icon: '🌐', desc: '按具体套题进入翻译专项练习。' }
]

async function load() {
  const res = await http.get('/api/student/papers')
  papers.value = res.data || []
}

function sectionLabel(section) {
  return ({ WRITING: '写作', LISTENING: '听力', READING: '阅读', TRANSLATION: '翻译' })[section] || section
}

function supportsSection(row, section) {
  return (row.sections || []).includes(section)
}

function openPracticeDialog(module) {
  currentSection.value = module.value
  practiceDialogTitle.value = `选择要练习的${module.label}套题`
  practiceDialogVisible.value = true
}

async function startPractice(paperId, section) {
  try {
    const res = await http.post('/api/student/attempts/start', { paperId, mode: 'PRACTICE', section })
    practiceDialogVisible.value = false
    router.push(`/student/attempt/${res.data.attemptId}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.practice-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.hero-card {
  display: grid;
  grid-template-columns: 1.7fr 0.8fr;
  gap: 16px;
  padding: 28px;
  border-radius: 24px;
  background: linear-gradient(135deg, #4f8cff 0%, #6c63ff 55%, #7f7cf6 100%);
  color: #fff;
  box-shadow: 0 16px 36px rgba(71, 106, 255, 0.22);
}
.eyebrow {
  font-size: 14px;
  font-weight: 700;
  opacity: 0.95;
  margin-bottom: 10px;
}
.hero-card h2 {
  margin: 0 0 10px;
  font-size: 32px;
  line-height: 1.3;
}
.hero-card p {
  margin: 0;
  max-width: 760px;
  line-height: 1.8;
  color: rgba(255,255,255,0.9);
}
.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}
.hero-tags span,
.dialog-badge {
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255,255,255,0.16);
  backdrop-filter: blur(10px);
}
.hero-aside {
  display: flex;
  flex-direction: column;
  gap: 14px;
  justify-content: center;
}
.hero-stat,
.hero-tip {
  padding: 18px;
  border-radius: 20px;
  background: rgba(255,255,255,0.16);
  backdrop-filter: blur(10px);
}
.stat-value {
  font-size: 34px;
  font-weight: 800;
}
.stat-label {
  margin-top: 4px;
  color: rgba(255,255,255,0.86);
}
.hero-tip {
  line-height: 1.8;
}
.module-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}
.module-card {
  padding: 22px;
  border-radius: 22px;
  background: #fff;
  border: 1px solid #eef1f7;
  box-shadow: 0 10px 28px rgba(25, 42, 70, 0.07);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.module-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 18px 34px rgba(25, 42, 70, 0.12);
}
.module-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  background: linear-gradient(135deg, #eef4ff, #f4eeff);
  font-size: 28px;
  margin-bottom: 16px;
}
.module-title {
  font-size: 28px;
  font-weight: 800;
  color: #1e2a4a;
}
.module-desc {
  margin-top: 10px;
  line-height: 1.8;
  color: #6a7486;
  min-height: 58px;
}
.module-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}
.module-meta span {
  padding: 6px 10px;
  border-radius: 999px;
  background: #f3f7ff;
  color: #5a73d8;
  font-size: 12px;
}
.module-btn {
  margin-top: 18px;
}
.tips-panel {
  padding: 18px 22px;
  border-radius: 20px;
  background: linear-gradient(180deg, #fff 0%, #f9fbff 100%);
  border: 1px solid #e8eef8;
}
.tips-title {
  font-size: 18px;
  font-weight: 700;
  color: #1e2a4a;
}
.tips-list {
  margin-top: 10px;
  display: flex;
  gap: 18px;
  flex-wrap: wrap;
  color: #6a7486;
}
.dialog-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}
.dialog-title {
  font-size: 20px;
  font-weight: 700;
  color: #1e2a4a;
}
.dialog-subtitle {
  margin-top: 6px;
  color: #7a8395;
}
.dialog-badge {
  color: #fff;
  background: linear-gradient(135deg, #4f8cff, #7b61ff);
}
.paper-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.paper-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 16px 18px;
  border-radius: 18px;
  background: #f8fbff;
  border: 1px solid #edf2fb;
}
.paper-name {
  font-size: 17px;
  font-weight: 700;
  color: #23304f;
}
.paper-meta {
  margin-top: 6px;
  display: flex;
  gap: 12px;
  color: #7a8395;
  font-size: 13px;
}
@media (max-width: 1200px) {
  .module-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .hero-card { grid-template-columns: 1fr; }
}
</style>
