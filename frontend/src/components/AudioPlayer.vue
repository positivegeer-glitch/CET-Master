<template>
  <div>
    <audio
        ref="audio"
        controls
        preload="metadata"
        style="width: 100%;"
        :src="src"
        @timeupdate="onTimeUpdate"
        @seeking="onSeeking"
    />
    <div v-if="disableSeek" style="font-size: 12px; color:#999; margin-top: 4px;">
      模考模式：禁止拖拽进度条快进
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onBeforeUnmount } from 'vue'

const props = defineProps({
  src: { type: String, required: true },
  disableSeek: { type: Boolean, default: false }
})

const audio = ref(null)
let lastTime = 0

function onTimeUpdate() {
  if (!audio.value) return
  lastTime = audio.value.currentTime || 0
}

function onSeeking() {
  if (!audio.value) return
  if (!props.disableSeek) return
  audio.value.currentTime = lastTime
}

watch(() => props.src, () => {
  lastTime = 0
  if (audio.value) {
    audio.value.pause()
    audio.value.currentTime = 0
    audio.value.load()
  }
})

onBeforeUnmount(() => {
  if (audio.value) {
    audio.value.pause()
    audio.value.removeAttribute('src')
    audio.value.load()
  }
})
</script>