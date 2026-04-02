<template>
  <div style="display:grid; grid-template-columns: 1.1fr 0.9fr; gap: 16px;">
    <el-card>
      <template #header>
        <div style="font-weight: 600;">专项练习</div>
      </template>

      <el-alert
        title="练习模式已拆分为四个模块。进入模块后，再选择要练习的套题，例如 A 卷写作 / B 卷写作。"
        type="success"
        show-icon
        :closable="false"
        style="margin-bottom: 14px;"
      />

      <div style="display:grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px;">
        <el-card v-for="m in modules" :key="m.value" shadow="hover">
          <div style="font-size: 18px; font-weight: 700; margin-bottom: 6px;">{{ m.label }}</div>
          <div style="font-size: 13px; color:#666; min-height: 40px; line-height: 1.6;">{{ m.desc }}</div>
          <el-button type="primary" style="margin-top: 12px;" @click="openPracticeDialog(m)">进入{{ m.label }}</el-button>
        </el-card>
      </div>
    </el-card>

    <el-card>
      <template #header>
        <div style="font-weight: 600;">全真模考</div>
      </template>

      <el-alert
        title="模考仍按整套试卷进行，严格倒计时，交卷后才可查看答案与解析。"
        type="info"
        show-icon
        :closable="false"
        style="margin-bottom: 12px;"
      />

      <el-table :data="papers" style="width: 100%;">
        <el-table-column prop="name" label="试卷名称" min-width="180" />
        <el-table-column prop="level" label="级别" width="90" />
        <el-table-column prop="durationSec" label="时长(秒)" width="110" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="startMock(row.id)">开始模考</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>

  <el-dialog v-model="practiceDialogVisible" :title="practiceDialogTitle" width="720px">
    <el-table :data="papers" style="width:100%;">
      <el-table-column prop="name" label="套题" min-width="220" />
      <el-table-column prop="level" label="级别" width="90" />
      <el-table-column label="可练模块" min-width="180">
        <template #default="{ row }">
          <el-tag v-for="s in row.sections || []" :key="s" size="small" style="margin-right: 6px; margin-bottom: 4px;">
            {{ sectionLabel(s) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button
            size="small"
            type="primary"
            :disabled="!supportsSection(row, currentSection)"
            @click="startPractice(row.id, currentSection)"
          >
            练这套
          </el-button>
        </template>
      </el-table-column>
    </el-table>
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
  { value: 'WRITING', label: '写作', desc: '单独练习作文题，支持按 A / B / C 套分别进入。' },
  { value: 'LISTENING', label: '听力', desc: '单独练习听力模块，保留套题维度，避免不同卷混题。' },
  { value: 'READING', label: '阅读', desc: '单独练习阅读模块，材料与题目按原套卷对应。' },
  { value: 'TRANSLATION', label: '翻译', desc: '单独练习翻译题，按具体套题进入。' }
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

async function startMock(paperId) {
  try {
    const res = await http.post('/api/student/attempts/start', { paperId, mode: 'MOCK' })
    router.push(`/student/attempt/${res.data.attemptId}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

onMounted(load)
</script>
