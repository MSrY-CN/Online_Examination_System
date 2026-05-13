import { ref, computed, onUnmounted } from 'vue'

export function useCountdown(totalSeconds) {
  const remaining = ref(totalSeconds)
  let timer = null

  const hours = computed(() => Math.floor(remaining.value / 3600))
  const minutes = computed(() => Math.floor((remaining.value % 3600) / 60))
  const seconds = computed(() => remaining.value % 60)
  const isFinished = computed(() => remaining.value <= 0)
  const formatted = computed(() => {
    const h = String(hours.value).padStart(2, '0')
    const m = String(minutes.value).padStart(2, '0')
    const s = String(seconds.value).padStart(2, '0')
    return `${h}:${m}:${s}`
  })

  const start = () => {
    if (timer) return
    timer = setInterval(() => {
      if (remaining.value > 0) {
        remaining.value--
      } else {
        stop()
      }
    }, 1000)
  }

  const stop = () => {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }

  const reset = (newSeconds) => {
    stop()
    remaining.value = newSeconds || totalSeconds
  }

  onUnmounted(() => stop())

  return { remaining, hours, minutes, seconds, isFinished, formatted, start, stop, reset }
}