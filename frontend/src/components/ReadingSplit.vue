<template>
  <div style="display:flex; gap: 12px;">
    <el-card style="flex: 1;">
      <div style="font-weight: 600; margin-bottom: 8px;">{{ leftTitle }}</div>
      <el-scrollbar height="58vh">
        <div style="white-space: pre-wrap; line-height: 1.75;">{{ leftText }}</div>
      </el-scrollbar>
    </el-card>

    <el-card style="flex: 1;">
      <el-scrollbar height="62vh">
        <slot name="right" />
      </el-scrollbar>
    </el-card>
  </div>
</template>

<script setup>
defineProps({
  leftTitle: { type: String, default: '材料' },
  leftText: { type: String, default: '' }
})
</script>
