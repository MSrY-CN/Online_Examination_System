<template>
  <span :class="{ 'timer-warning': isWarning }">{{ formatted }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  seconds: { type: Number, default: 0 }
})

const isWarning = computed(() => props.seconds < 300)

const formatted = computed(() => {
  const h = Math.floor(props.seconds / 3600)
  const m = Math.floor((props.seconds % 3600) / 60)
  const s = props.seconds % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
})
</script>

<style scoped>
.timer-warning {
  color: #f56c6c;
  font-weight: bold;
}
</style>