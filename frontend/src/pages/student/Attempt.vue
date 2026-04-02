<template>
  <div class="attempt-shell" v-loading="loading">
    <section class="attempt-top" v-if="detail">
      <div>
        <div class="top-kicker">{{ modeBadge }}</div>
        <h1>{{ detail.paper.name }}</h1>
        <div class="top-meta">
          <span>📚 {{ detail.paper.level }}</span>
          <span>🧩 {{ detail.attempt.section ? sectionLabel(detail.attempt.section) : '整套试卷' }}</span>
          <span>📍 当前第 {{ currentSortNo }} 题 (内部序号: {{ currentOrder }} / {{ questions.length }})</span>
          <span v-if="detail.attempt.mode === 'MOCK'">⏱️ {{ countdownText }}</span>
          <span v-else-if="detail.attempt.mode === 'PRACTICE'">🪄 练习模式支持原文/翻译</span>
        </div>
      </div>
      <div class="top-actions">
        <el-button class="ghost-btn" @click="back">返回</el-button>
        <el-button v-if="detail.attempt.mode === 'PRACTICE'" class="ghost-btn" :disabled="loading" @click="reset">重做</el-button>
        <el-button type="primary" :disabled="isFinished" @click="submit">交卷</el-button>
      </div>
    </section>

    <section class="result-dashboard" v-if="isFinished">
      <div class="score-cards">
        <div class="score-card">
          <div class="score-label">客观题得分</div>
          <div class="score-value">{{ detail?.attempt?.objectiveScore || 0 }}</div>
        </div>
        <div class="score-card">
          <div class="score-label">主观题自评分</div>
          <div class="score-value">{{ detail?.attempt?.subjectiveScore || 0 }}</div>
        </div>
        <div class="score-card total-score">
          <div class="score-label">考试总得分</div>
          <div class="score-value">
            {{ (Number(detail?.attempt?.objectiveScore || 0) + Number(detail?.attempt?.subjectiveScore || 0)).toFixed(1) }}
          </div>
        </div>
        <div class="score-card">
          <div class="score-label">答题总用时</div>
          <div class="score-value">{{ timeSpentText }}</div>
        </div>
      </div>

      <div style="text-align: right; margin-bottom: 10px;" v-if="isFinished">
        <el-button type="primary" size="small" @click="openScoreDialog">✍️ 主观题手动评分</el-button>
      </div>

      <div class="question-grid">
        <div
            v-for="(q, idx) in questions"
            :key="q.id"
            class="grid-item"
            :class="{
      'is-correct': isCorrect(q),
      'is-wrong': isWrong(q),
      'is-subjective': isSubjective(q),
      'is-current': currentId === q.id,
      'is-text-label': shouldUseTextLabel(idx)
    }"
            @click="currentId = q.id"
        >
          {{ getGridLabel(q, idx) }}
        </div>
      </div>
    </section>
    <div v-if="current" class="attempt-main">
      <template v-if="isFinished && isSubjective(current)">
        <section class="material-panel">
          <div class="panel-header">
            <div><div class="panel-title">官方参考与解析</div></div>
            <div class="panel-chip">范文/译文区</div>
          </div>
          <el-scrollbar height="64vh">
            <div class="material-body">
              <div v-if="current.sampleAnswer" class="helper-block">
                <div class="helper-title">官方范文</div>
                <div class="helper-content">{{ current.sampleAnswer }}</div>
              </div>
              <div v-if="parseAnswerJson(current.answerJson)" class="helper-block">
                <div class="helper-title">参考答案 / 译文</div>
                <div class="helper-content">{{ parseAnswerJson(current.answerJson) }}</div>
              </div>
              <div v-if="current.analysis" class="helper-block">
                <div class="helper-title">解析</div>
                <div class="helper-content">{{ current.analysis }}</div>
              </div>
            </div>
          </el-scrollbar>
        </section>

        <section class="question-panel">
          <div class="panel-header">
            <div><div class="panel-title">我的作答与评分</div></div>
            <div class="panel-chip">{{ qLabel() }}</div>
          </div>
          <el-scrollbar height="64vh">
            <div class="question-body-wrap">
              <div class="helper-block" style="background: #f9f5ff; border-color: #f3e8ff;">
                <div class="helper-title">我的作答</div>
                <div class="helper-content">{{ answers[current.id] || '未作答' }}</div>
              </div>

              <div class="score-panel">
                <el-alert title="请对照左侧范文对自己的作答进行打分，提交后更新总分" type="warning" show-icon :closable="false" />
                <div class="score-form">
                  <el-input-number v-model="selfScore" :min="0" :max="213" />
                  <el-button type="primary" :loading="selfScoreSaving" @click="submitSelfScore">提交本套主观题自评分</el-button>
                </div>
              </div>

              <div class="quick-nav">
                <el-button :disabled="currentIndex <= 0" @click="goPrev">上一题</el-button>
                <div class="quick-progress">已答 {{ answeredCount }} / {{ questions.length }}</div>
                <el-button :disabled="currentIndex >= questions.length - 1" type="primary" plain @click="goNext">下一题</el-button>
              </div>
            </div>
          </el-scrollbar>
        </section>
      </template>
      <template v-else>
        <section class="material-panel">
          <div class="panel-header">
            <div>
              <div class="panel-title">题目信息</div>
              <div class="panel-subtitle">阅读材料、听力音频和题组信息统一放在左侧</div>
            </div>
            <div class="panel-chip">{{ leftPanelTag }}</div>
          </div>

          <div v-if="current.group?.audioUrl" class="audio-wrap">
            <AudioPlayer :src="current.group.audioUrl" :disableSeek="isMockDuringExam" />
            <div class="audio-tip">audio_code：{{ current.group.audioCode }}</div>
          </div>

          <el-scrollbar height="64vh">
            <div class="material-body">
              <template v-if="leftMaterialText">
                <div class="material-title">{{ materialTitle }}</div>
                <div class="material-content">{{ leftMaterialText }}</div>
              </template>

              <template v-else>
                <div class="material-empty">
                  <div class="material-empty-icon">🧾</div>
                  <div class="material-empty-title">当前题目没有独立材料</div>
                  <div class="material-empty-text">写作、翻译或普通单题会把题干和作答区域放在右侧，左侧仅保留信息区。</div>
                </div>
              </template>
            </div>
          </el-scrollbar>
        </section>

        <section class="question-panel">
          <div class="panel-header">
            <div>
              <div class="panel-title">作答区</div>
              <div class="panel-subtitle">问题、选项、笔记与解析统一放在右侧</div>
            </div>
            <div class="header-actions">
              <el-button
                  v-if="canShowHelperButton"
                  round
                  plain
                  class="header-btn"
                  @click="helperDialog = true"
              >
                📖 原文和翻译
              </el-button>
              <div class="panel-chip">{{ qLabel() }}</div>
            </div>
          </div>

          <el-scrollbar height="64vh">
            <div class="question-body-wrap">
              <div class="question-card" :key="`question-${current?.id || 'empty'}`">
                <div class="question-tag">{{ current.qType }}</div>
                <QuestionBody
                    :key="current?.id"
                    :question="current"
                    :answer="answers[current.id] || ''"
                    :readonly="isFinished"
                    @change="(v) => onAnswerChange(current.id, v)"
                />
              </div>

              <div class="quick-nav">
                <el-button :disabled="currentIndex <= 0" @click="goPrev">上一题</el-button>
                <div class="quick-progress">已答 {{ answeredCount }} / {{ questions.length }}</div>
                <el-button :disabled="currentIndex >= questions.length - 1" type="primary" plain @click="goNext">下一题</el-button>
              </div>

              <div class="note-panel">
                <div class="section-header">
                  <div>
                    <div class="section-title">个人笔记</div>
                    <div class="section-desc">记录自己的思路、易错点和关键词</div>
                  </div>
                  <el-button size="small" :disabled="noteSaving" @click="saveNote">保存笔记</el-button>
                </div>
                <el-input v-model="note" type="textarea" :rows="4" placeholder="例如：这道题考的是转折、同义替换、固定搭配……" />
              </div>

              <div v-if="isFinished && !isMockDuringExam && (current.analysis || parseAnswerJson(current.answerJson) || current.sampleAnswer)" class="analysis-panel">
                <!-- 第一部分：参考答案 -->
                <div class="section-header">
                  <div>
                    <div class="section-title">参考答案</div>
                  </div>
                </div>
                <!-- 显示单独的 A -->
                <div style="padding-left: 20px; font-size: 18px; font-weight: bold; margin-bottom: 16px;">
                  {{ parseAnswerJson(current.answerJson).replace("参考答案：", "").replace("。", "") }}
                </div>

                <!-- 第二部分：答案解析 -->
                <div class="section-header">
                  <div>
                    <div class="section-title">答案解析</div>
                  </div>
                </div>
                <!-- 详细解析内容 -->
                <div v-if="current.analysis" style="padding-left: 20px; line-height: 1.8;" class="analysis-text">
                  {{ current.analysis }}
                </div>

                <!-- 参考范文 -->
                <div v-if="current.sampleAnswer" class="helper-block compact">
                  <div class="helper-title">参考范文</div>
                  <div class="helper-content">{{ current.sampleAnswer }}</div>
                </div>
              </div>
            </div>
          </el-scrollbar>
        </section>
      </template>
    </div>

    <el-empty v-else-if="!loading" description="暂无题目" />

    <el-dialog v-model="helperDialog" width="780px" :title="helperDialogTitle">
      <div class="helper-modal" v-if="current">
        <div v-if="helperOriginalText" class="helper-block">
          <div class="helper-title">原文</div>
          <div class="helper-content">{{ helperOriginalText }}</div>
        </div>
        <div v-if="helperTranslationText" class="helper-block">
          <div class="helper-title">翻译</div>
          <div class="helper-content">{{ helperTranslationText }}</div>
        </div>
        <el-empty v-if="!helperOriginalText && !helperTranslationText" description="当前题目暂无可展示的原文或翻译" />
      </div>
    </el-dialog>

    <el-dialog v-model="scoreDialogVisible" title="主观题手动评分" width="400px" append-to-body>
      <div v-for="q in subjectiveQuestions" :key="q.id" style="margin-bottom: 20px; border-bottom: 1px solid #f0f0f0; padding-bottom: 15px;">
        <div style="margin-bottom: 10px; font-weight: bold; color: #333;">
          {{ (q.qtype || q.qType || q.type || '').toUpperCase() === 'WRITE' ? '✍️ 写作题' : '📖 翻译题' }}
          <span style="font-weight: normal; color: #999; font-size: 12px;"> (范围: 0-106.5分)</span>
        </div>
        <el-input-number
            v-model="scoreMap[q.id]"
            :min="0"
            :max="106.5"
            :precision="1"
            :step="5"
            style="width: 100%"
        />
      </div>
      <template #footer>
        <el-button @click="scoreDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="selfScoreSaving" @click="handleScoreSubmit">确认并更新总分</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import AudioPlayer from '../../components/AudioPlayer.vue'
import QuestionBody from '../../components/QuestionBody.vue'

const props = defineProps({
  attemptId: { type: String, required: true }
})

const router = useRouter()
const loading = ref(false)
const detail = ref(null)
const answers = ref({})
const correctResults = ref({})
const currentId = ref(null)
const timer = ref(null)
const countdownText = ref('--:--:--')
const note = ref('')
const noteSaving = ref(false)
const selfScore = ref(0)
const selfScoreSaving = ref(false)
const helperDialog = ref(false)

// 🌟 新增：解析answerJson，把JSON格式转成纯文本
const parseAnswerJson = (jsonStr) => {
  if (!jsonStr) return ''
  try {
    const parsed = JSON.parse(jsonStr)
    // 兼容 "见 sample_answer" 和 "见sample_answer" 两种写法
    const ans = (parsed.ans || '').trim()
    if (ans === "见 sample_answer" || ans === "见sample_answer") {
      return ""
    }
    return parsed.ans || parsed.answer || JSON.stringify(parsed)
  } catch (e) {
    return jsonStr
  }
}
// 🌟 新增：手动评分相关变量
const scoreDialogVisible = ref(false)
const scoreMap = ref({})

// 🌟 新增：过滤出当前试卷中的主观题（写作和翻译）
const subjectiveQuestions = computed(() => {
  if (!questions.value) return [];
  return questions.value.filter(q => {
    const type = (q.qtype || q.qType || q.type || '').toUpperCase();
    return type === 'WRITE' || type === 'TRANSLATE';
  });
});

const questions = computed(() => detail.value?.questions || [])
const sameId = (a, b) => String(a) === String(b)
const currentIndex = computed(() => questions.value.findIndex(q => sameId(q.id, currentId.value)))
const current = computed(() => questions.value.find(q => sameId(q.id, currentId.value)) || null)
const currentOrder = computed(() => currentIndex.value >= 0 ? currentIndex.value + 1 : 0)
const isFinished = computed(() => detail.value?.attempt?.status === 'SUBMITTED' || detail.value?.attempt?.status === 'EXPIRED')
const isMockDuringExam = computed(() => detail.value?.attempt?.mode === 'MOCK' && !isFinished.value)
const isPractice = computed(() => detail.value?.attempt?.mode === 'PRACTICE')
const answeredCount = computed(() => questions.value.filter(q => !!answers.value[q.id]).length)
const modeBadge = computed(() => {
  if (!detail.value) return ''
  if (detail.value.attempt.mode === 'MOCK') return '⏱️ 全真模拟'
  if (detail.value.attempt.mode === 'WRONG') return '🧠 错题模考'
  return '✍️ 专项练习'
})
const leftPanelTag = computed(() => {
  if (current.value?.group?.groupType === 'READING' && readingSubsectionTitle.value) return readingSubsectionTitle.value
  return current.value?.group?.groupType || '题目信息'
})
const leftMaterialText = computed(() => {
  if (!current.value?.group) return ''
  if (current.value.group.groupType === 'LISTENING') return ''
  return current.value.group.materialText || ''
})
const currentSortNo = computed(() => Number(current.value?.sortNo ?? current.value?.sort_no ?? 0))
const readingSubsectionTitle = computed(() => {
  const n = currentSortNo.value
  if (n >= 27 && n <= 36) return 'Section A · 选词填空'
  if (n >= 37 && n <= 46) return 'Section B · 段落匹配'
  if (n >= 47 && n <= 51) return 'Section C · 第一篇阅读'
  if (n >= 52 && n <= 56) return 'Section C · 第二篇阅读'
  return ''
})
const materialTitle = computed(() => {
  const groupType = current.value?.group?.groupType
  if (groupType === 'READING') return readingSubsectionTitle.value || '阅读材料'
  if (groupType === 'LISTENING') return '听力材料'
  return '题组材料'
})
const helperOriginalText = computed(() => {
  if (!isPractice.value || !current.value?.group) return ''
  const groupType = current.value.group.groupType
  if (groupType === 'LISTENING') return current.value.group.materialText || ''
  return ''
})
const helperTranslationText = computed(() => {
  if (!isPractice.value || !current.value?.group) return ''
  return current.value.group.materialTranslation || ''
})
const canShowHelperButton = computed(() => {
  if (!isPractice.value || isFinished.value && detail.value?.attempt?.mode !== 'PRACTICE') return false
  return !!(helperOriginalText.value || helperTranslationText.value)
})
const helperDialogTitle = computed(() => {
  if (current.value?.group?.groupType === 'LISTENING') return '原文和翻译（练习模式）'
  if (current.value?.group?.groupType === 'READING') return '阅读翻译（练习模式）'
  return '原文和翻译'
})


function sectionLabel(section) {
  return ({ WRITING: '写作', LISTENING: '听力', READING: '阅读', TRANSLATION: '翻译' })[section] || section
}

function qLabel() {
  const realNum = currentSortNo.value || currentOrder.value
  return `第 ${realNum} 题`
}

const shouldUseTextLabel = (idx) => {
  const section = detail.value?.attempt?.section

  // 听力练习：固定显示 1-25
  if (section === 'LISTENING') return false

  // 阅读练习：固定显示 26-55
  if (section === 'READING') return false

  // 其他情况保留原来的 Write / Translate 样式
  return idx === 0 || idx === questions.value.length - 1
}

const getGridLabel = (q, idx) => {
  const section = detail.value?.attempt?.section

  // 听力专项：固定从 1 开始
  if (section === 'LISTENING') {
    return idx + 1
  }

  // 阅读专项：固定从 26 开始
  if (section === 'READING') {
    return idx + 26
  }

  // 其他情况保持原逻辑
  if (idx === 0) return 'Write'
  if (idx === questions.value.length - 1) return 'Translate'
  return idx
}

const isSubjective = (q) => {
  const type = (q.qtype || q.qType || q.type || '').toUpperCase();
  return type === 'WRITE' || type === 'TRANSLATE';
}

const isCorrect = (q) => {
  if (!q || isSubjective(q)) return false
  return correctResults.value[q.id] === true || correctResults.value[String(q.id)] === true
}

const isWrong = (q) => {
  if (!q || isSubjective(q)) return false
  return correctResults.value[q.id] === false || correctResults.value[String(q.id)] === false
}

const timeSpentText = computed(() => {
  const attempt = detail.value?.attempt
  if (!attempt) return '--'
  const startStr = attempt.createdAt || attempt.createTime || attempt.startedAt || ''
  const endStr = attempt.submittedAt || attempt.submitTime || ''
  if (!startStr || !endStr) return '未知'
  const start = new Date(startStr.replace(/-/g, '/')).getTime()
  const end = new Date(endStr.replace(/-/g, '/')).getTime()
  if (isNaN(start) || isNaN(end) || end < start) return '未知'
  const diffSeconds = Math.floor((end - start) / 1000)
  const m = Math.floor(diffSeconds / 60)
  const s = diffSeconds % 60
  return `${m}分 ${s}秒`
})

async function loadDetail() {
  loading.value = true
  try {
    const res = await http.get(`/api/student/attempts/${props.attemptId}/detail`)
    detail.value = res.data
    answers.value = { ...(res.data.answers || {}) }
    correctResults.value = { ...(res.data.correctResults || {}) }
    selfScore.value = Number(res.data.attempt?.subjectiveScore || 0)

    if (!currentId.value && questions.value.length) {
      currentId.value = questions.value[0].id
    } else if (currentId.value && !questions.value.some(q => sameId(q.id, currentId.value))) {
      currentId.value = questions.value[0]?.id || null
    }
    helperDialog.value = false
    await loadNote()
    updateCountdown()
    startTimer()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function onAnswerChange(questionId, value) {
  answers.value = { ...answers.value, [questionId]: value }
  try {
    await http.put(`/api/student/attempts/${props.attemptId}/answer`, { questionId, answerText: value })
  } catch (e) {
    ElMessage.error(e.message)
  }
}


async function submit() {
  if (isFinished.value) return
  try {
    await ElMessageBox.confirm('确认交卷吗？', '提示', { type: 'warning' })
    const res = await http.post(`/api/student/attempts/${props.attemptId}/submit`)
    ElMessage.success(`已交卷，客观题得分：${res.data.objectiveScore}`)
    await loadDetail()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || String(e))
  }
}

async function reset() {
  try {
    await ElMessageBox.confirm('确认清空当前练习作答并重做吗？', '提示', { type: 'warning' })
    await http.post(`/api/student/attempts/${props.attemptId}/reset`)
    ElMessage.success('已重置')
    await loadDetail()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || String(e))
  }
}

function back() {
  const mode = detail.value?.attempt?.mode
  if (mode === 'MOCK' || mode === 'WRONG') router.push('/student/mock')
  else router.push('/student/practice')
}

function setCurrentByIndex(nextIndex) {
  if (nextIndex < 0 || nextIndex >= questions.value.length) return
  const nextQuestion = questions.value[nextIndex]
  if (!nextQuestion) return
  currentId.value = nextQuestion.id
}

function goPrev() {
  setCurrentByIndex(currentIndex.value - 1)
}

function goNext() {
  setCurrentByIndex(currentIndex.value + 1)
}

async function loadNote() {
  if (!current.value) return
  try {
    const res = await http.get(`/api/student/questions/${current.value.id}/note`)
    note.value = res.data.content || ''
  } catch {
    note.value = ''
  }
}

async function saveNote() {
  if (!current.value) return
  noteSaving.value = true
  try {
    await http.put(`/api/student/questions/${current.value.id}/note`, { content: note.value })
    ElMessage.success('笔记已保存')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    noteSaving.value = false
  }
}

async function submitSelfScore() {
  selfScoreSaving.value = true
  try {
    await http.post(`/api/student/attempts/${props.attemptId}/self-score`, { subjectiveScore: selfScore.value })
    ElMessage.success('自评分已提交')
    await loadDetail()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    selfScoreSaving.value = false
  }
}

// 🌟 新增：手动评分逻辑函数
function openScoreDialog() {
  if (subjectiveQuestions.value.length === 0) {
    ElMessage.warning("未在试卷中找到写作或翻译题");
    return;
  }
  subjectiveQuestions.value.forEach(q => {
    if (scoreMap.value[q.id] === undefined) {
      scoreMap.value[q.id] = 0;
    }
  });
  scoreDialogVisible.value = true;
}

async function handleScoreSubmit() {
  selfScoreSaving.value = true
  try {
    const totalSubjective = Object.values(scoreMap.value).reduce((sum, val) => sum + (Number(val) || 0), 0)
    await http.post(`/api/student/attempts/${props.attemptId}/self-score`, {
      subjectiveScore: totalSubjective
    })
    ElMessage.success('评分成功，总分已更新')
    scoreDialogVisible.value = false
    await loadDetail()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    selfScoreSaving.value = false
  }
}

function updateCountdown() {
  const ddl = detail.value?.attempt?.deadlineAt
  if (!ddl || detail.value?.attempt?.mode !== 'MOCK' || isFinished.value) {
    countdownText.value = isFinished.value ? '已结束' : '不限时'
    return
  }
  const diff = new Date(ddl.replace(' ', 'T')).getTime() - Date.now()
  if (diff <= 0) {
    countdownText.value = '00:00:00'
    clearInterval(timer.value)
    timer.value = null
    loadDetail()
    return
  }
  const h = String(Math.floor(diff / 3600000)).padStart(2, '0')
  const m = String(Math.floor((diff % 3600000) / 60000)).padStart(2, '0')
  const s = String(Math.floor((diff % 60000) / 1000)).padStart(2, '0')
  countdownText.value = `${h}:${m}:${s}`
}

function startTimer() {
  clearInterval(timer.value)
  if (detail.value?.attempt?.mode === 'MOCK' && !isFinished.value) {
    timer.value = setInterval(updateCountdown, 1000)
  }
}

watch(currentId, () => {
  helperDialog.value = false
  loadNote()
})

onMounted(loadDetail)
onUnmounted(() => clearInterval(timer.value))
</script>

<style scoped>
.attempt-shell { display:flex; flex-direction:column; gap:16px; }
.attempt-top { display:flex; justify-content:space-between; gap:16px; align-items:flex-start; padding:24px 26px; border-radius:24px; background: linear-gradient(135deg, #13293d, #1d4ed8 60%, #2563eb); color:#fff; box-shadow: 0 16px 36px rgba(29, 78, 216, 0.2); }
.top-kicker { display:inline-flex; padding:8px 12px; border-radius:999px; background: rgba(255,255,255,0.12); font-weight:700; font-size:13px; }
.attempt-top h1 { margin:12px 0 10px; font-size:30px; }
.top-meta { display:flex; flex-wrap:wrap; gap:10px; color: rgba(255,255,255,0.9); }
.top-meta span { padding:8px 12px; border-radius:999px; background: rgba(255,255,255,0.12); font-size:13px; }
.top-actions { display:flex; gap:10px; flex-wrap:wrap; }
.ghost-btn { background: rgba(255,255,255,0.12); color:#fff; border-color: rgba(255,255,255,0.22); }
.attempt-main { display:grid; grid-template-columns: 1.05fr 0.95fr; gap:16px; min-height: 0; }
.material-panel, .question-panel { background:#fff; border:1px solid #eef2f8; border-radius:24px; box-shadow: 0 10px 30px rgba(25, 42, 70, 0.08); padding:20px; min-width:0; }
.panel-header { display:flex; align-items:flex-start; justify-content:space-between; gap:12px; margin-bottom:16px; }
.panel-title { font-size:22px; font-weight:800; color:#1f2c4d; }
.panel-subtitle { margin-top:6px; color:#7a8395; }
.panel-chip { padding:8px 12px; border-radius:999px; background:#eef6ff; color:#2563eb; font-weight:700; font-size:13px; white-space: nowrap; }
.header-actions { display:flex; gap:8px; align-items:center; flex-wrap:wrap; justify-content:flex-end; }
.header-btn { border-radius:999px; }
.audio-wrap { margin-bottom:14px; padding:14px; border-radius:18px; background:#f8fbff; border:1px solid #e8f1ff; }
.audio-tip { margin-top:8px; color:#8a94a7; font-size:12px; }
.material-body { display:flex; flex-direction:column; gap:16px; padding-right:6px; }
.material-title, .helper-title { font-size:16px; font-weight:800; color:#1f2c4d; margin-bottom:8px; }
.material-content, .helper-content, .analysis-text { white-space: pre-wrap; line-height:1.85; color:#2f3a52; }
.material-empty { text-align:center; padding:52px 20px; border-radius:22px; background: linear-gradient(135deg, #f8fbff, #f9f5ff); border:1px dashed #dfe7f6; }
.material-empty-icon { font-size:34px; }
.material-empty-title { margin-top:10px; font-size:18px; font-weight:800; color:#22304f; }
.material-empty-text { margin-top:8px; color:#7a8395; line-height:1.8; }
.helper-block { padding:16px; border-radius:18px; background:#f8fafc; border:1px solid #edf2f7; margin-bottom: 12px; }
.helper-block.compact { margin-top:12px; }
.question-body-wrap { display:flex; flex-direction:column; gap:16px; padding-right:6px; }
.question-card, .note-panel, .analysis-panel, .score-panel { padding:18px; border-radius:22px; background:#fff; border:1px solid #edf2f8; }
.question-tag { display:inline-flex; padding:7px 11px; border-radius:999px; background: linear-gradient(135deg, #eff6ff, #eef2ff); color:#1d4ed8; font-weight:700; font-size:12px; margin-bottom:14px; }
.quick-nav { display:flex; align-items:center; justify-content:space-between; gap:12px; padding:14px 18px; border-radius:18px; background:#f8fbff; border:1px solid #edf2f8; }
.quick-progress { font-weight:700; color:#47546f; }
.section-header { display:flex; align-items:flex-start; justify-content:space-between; gap:12px; margin-bottom:14px; }
.section-title { font-size:18px; font-weight:800; color:#1f2c4d; }
.section-desc { margin-top:4px; color:#7a8395; }
.score-form { margin-top:14px; display:flex; gap:12px; align-items:center; }
.helper-modal { max-height: 60vh; overflow: auto; }
@media (max-width: 1100px) {
  .attempt-top { flex-direction:column; }
  .attempt-main { grid-template-columns: 1fr; }
}
.result-dashboard { background: #fff; border-radius: 24px; padding: 24px; box-shadow: 0 10px 30px rgba(25, 42, 70, 0.08); display: flex; flex-direction: column; gap: 20px; }
.score-cards { display: flex; gap: 20px; }
.score-card { flex: 1; background: #f8fbff; border-radius: 16px; padding: 16px 20px; border: 1px solid #edf2f8; text-align: center; }
.score-card .score-label { color: #7a8395; font-size: 14px; font-weight: bold; margin-bottom: 8px; }
.score-card .score-value { color: #1d4ed8; font-size: 28px; font-weight: 900; }
.score-card.total-score { background: linear-gradient(135deg, #eff6ff, #dbeafe); border-color: #bfdbfe; }
.score-card.total-score .score-value { color: #2563eb; }
.question-grid { display: flex; flex-wrap: wrap; gap: 12px; }
.grid-item { width: 42px; height: 42px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-weight: 700; color: #47546f; background: #f1f5f9; cursor: pointer; transition: all 0.2s; border: 2px solid transparent; }
.grid-item:hover { transform: translateY(-2px); }
.grid-item.is-current { border-color: #2563eb; transform: scale(1.05); }
.grid-item.is-text-label { width: auto !important; padding: 0 16px; font-size: 14px; }
.grid-item.is-correct { background: #10b981; color: #fff; border: none; }
.grid-item.is-wrong { background: #ef4444; color: #fff; border: none; }
.grid-item.is-subjective { background: #f59e0b; color: #fff; border: none; }
</style>
