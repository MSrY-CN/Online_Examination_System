<template>
  <div :class="{ countdown: true, 'countdown-warning': isWarning, 'countdown-finished': isFinished }">
    <el-icon><Timer /></el-icon>
    <span>{{ formattedTime }}</span>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  endTime: { type: String, required: true }
})

const emit = defineEmits(['finished'])

const remaining = ref(0)

const isWarning = computed(() => remaining.value > 0 && remaining.value < 300)
const isFinished = computed(() => remaining.value <= 0)

const formattedTime = computed(() => {
  const h = Math.floor(remaining.value / 3600)
  const m = Math.floor((remaining.value % 3600) / 60)
  const s = remaining.value % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
})

let timer = null

const calculateRemaining = () => {
  const end = new Date(props.endTime).getTime()
  const now = Date.now()
  remaining.value = Math.max(0, Math.floor((end - now) / 1000))
  if (remaining.value <= 0) {
    clearInterval(timer)
    emit('finished')
  }
}

onMounted(() => {
  calculateRemaining()
  timer = setInterval(calculateRemaining, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.countdown {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}
.countdown-warning {
  color: #e6a23c;
}
.countdown-finished {
  color: #f56c6c;
}
</style>