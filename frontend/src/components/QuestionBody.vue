<template>
  <div class="question-body">
    <div class="stem-text">{{ question.stem }}</div>

    <div v-if="hasOptions" class="answer-block">
      <el-radio-group :model-value="answer" :disabled="readonly" @change="emitChange">
        <el-radio
            v-for="(v, k) in options"
            :key="k"
            :label="k"
            class="radio-option"
        >
          <b>{{ k }}.</b> {{ v }}
        </el-radio>
      </el-radio-group>
    </div>

    <div v-else-if="isDropdownQuestion" class="answer-block">
      <div class="select-title">{{ dropdownTitle }}</div>

      <el-select
          :model-value="normalizedAnswer"
          :disabled="readonly"
          clearable
          filterable
          placeholder="请选择答案"
          class="answer-select"
          @change="emitChange"
          @clear="emitChange('')"
      >
        <el-option
            v-for="item in dropdownChoices"
            :key="item.value"
            :label="item.label"
            :value="item.value"
        />
      </el-select>

      <div class="select-tip">
        当前答案：{{ normalizedAnswer || '未作答' }}
      </div>
    </div>

    <div v-else class="answer-block">
      <el-input
          :model-value="answer"
          type="textarea"
          :rows="8"
          :readonly="readonly"
          placeholder="请输入你的答案..."
          @input="emitChange"
      />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  question: { type: Object, required: true },
  answer: { type: String, default: '' },
  readonly: { type: Boolean, default: false }
})

const emit = defineEmits(['change'])

// 1. 解析数据库中的 options_json
const options = computed(() => {
  try {
    const optionsStr = props.question.optionsJson || props.question.optionsjson || props.question.options_json
    if (!optionsStr) return null
    return JSON.parse(optionsStr)
  } catch (e) {
    return null
  }
})

// 2. 识别题型
const qType = computed(() => {
  const typeStr = props.question.qType || props.question.qtype || props.question.q_type || ''
  return String(typeStr).toUpperCase()
})
const isReadBank = computed(() => qType.value === 'READ_BANK')
const isReadMatch = computed(() => qType.value === 'READ_MATCH')
const isDropdownQuestion = computed(() => isReadBank.value || isReadMatch.value)

// 3. 【关键修改】判断是否显示单选按钮。如果是下拉题型，坚决不显示单选按钮
const hasOptions = computed(() => {
  if (isDropdownQuestion.value) return false; // 下拉题型不走单选按钮逻辑
  return options.value && Object.keys(options.value).length > 0
})

const normalizedAnswer = computed(() => String(props.answer || '').trim().toUpperCase())

const dropdownTitle = computed(() => {
  if (isReadBank.value) return '请选择最合适的单词编号'
  if (isReadMatch.value) return '请选择对应段落编号'
  return '请选择答案'
})

// 4. 【关键修改】从数据库的 options_json 生成下拉列表
const dropdownChoices = computed(() => {
  const choices = []

  // 如果是选词填空，并且数据库里有 options_json，直接读取！
  if (isReadBank.value && options.value) {
    for (const [letter, word] of Object.entries(options.value)) {
      choices.push({
        value: letter,                    // 实际提交的答案（如 A）
        label: `${letter}) ${word}`       // 下拉框展示的内容（如 A) accepted）
      })
    }
    return choices;
  }

  // 兜底逻辑：如果是段落匹配，或者数据库忘填 options_json，给默认字母列表
  let letters = []
  if (isReadBank.value) {
    letters = 'ABCDEFGHIJKLMNO'.split('')
  } else if (isReadMatch.value) {
    letters = 'ABCDEFGHIJKLMNOPQRST'.split('')
  }

  return letters.map(letter => ({
    value: letter,
    label: letter
  }))
})

function emitChange(v) {
  emit('change', v)
}
</script>

<style scoped>
/* 样式保持不变 */
.question-body {
  display: flex;
  flex-direction: column;
}

.stem-text {
  font-size: 15px;
  line-height: 1.8;
  white-space: pre-wrap;
  color: #22304f;
}

.answer-block {
  margin-top: 12px;
}

.radio-option {
  display: block;
  margin: 8px 0;
}

.select-title {
  margin-bottom: 10px;
  font-size: 14px;
  font-weight: 700;
  color: #41506d;
}

.answer-select {
  width: 240px;
  max-width: 100%;
}

.select-tip {
  margin-top: 10px;
  font-size: 12px;
  color: #8a94a7;
}
</style>