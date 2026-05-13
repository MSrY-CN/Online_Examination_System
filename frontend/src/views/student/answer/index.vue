<template>
  <div class="answer-page">
    <div class="answer-header">
      <h3>{{ examData.paper?.name || '在线考试' }}</h3>
      <div class="answer-timer">
        <Countdown :end-time="examEndTime" @finished="handleAutoSubmit" />
      </div>
    </div>
    <el-row :gutter="20" style="margin-top: 16px">
      <el-col :span="4">
        <el-card class="answer-card">
          <template #header>答题卡</template>
          <div class="answer-card-grid">
            <el-button
              v-for="(q, idx) in examStore.questions"
              :key="q.id"
              :class="{ 'card-btn': true, 'card-btn-active': currentIndex === idx, 'card-btn-done': examStore.answers[q.id] }"
              size="small"
              @click="currentIndex = idx"
            >
              {{ idx + 1 }}
            </el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card v-if="currentQuestion">
          <QuestionCard :question="currentQuestion" mode="answer" @answer-change="handleAnswerChange" />
          <div class="answer-nav">
            <el-button :disabled="currentIndex === 0" @click="currentIndex--">上一题</el-button>
            <el-button :disabled="currentIndex === examStore.questions.length - 1" @click="currentIndex++">下一题</el-button>
            <el-popconfirm title="确定提交试卷？提交后不可修改" @confirm="handleSubmit">
              <template #reference>
                <el-button type="danger">提交试卷</el-button>
              </template>
            </el-popconfirm>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { startExam, saveAnswer, submitExam } from '@/api/exam'
import { useExamStore } from '@/store/exam'
import { ElMessage } from 'element-plus'
import Countdown from '@/components/Countdown.vue'
import QuestionCard from '@/components/QuestionCard.vue'

const route = useRoute()
const router = useRouter()
const examStore = useExamStore()

const currentIndex = ref(0)
const examData = ref({})
const examEndTime = ref('')
let autoSaveTimer = null

const currentQuestion = computed(() => examStore.questions[currentIndex.value])

const handleAnswerChange = ({ questionId, answer }) => {
  examStore.setAnswer(questionId, answer)
}

const handleAutoSubmit = () => {
  ElMessage.warning('考试时间已结束，自动提交')
  doSubmit()
}

const handleSubmit = () => {
  doSubmit()
}

const doSubmit = async () => {
  const answers = Object.entries(examStore.answers).map(([questionId, answer]) => ({ questionId, answer }))
  await submitExam({ recordId: examStore.recordId, answers })
  examStore.clearExam()
  removeAntiCheat()
  router.push('/student/score')
}

const autoSave = async () => {
  const answers = Object.entries(examStore.answers).map(([questionId, answer]) => ({ questionId, answer }))
  if (answers.length > 0) {
    await saveAnswer({ recordId: examStore.recordId, answers }).catch(() => {})
  }
}

const setupAntiCheat = () => {
  document.oncontextmenu = (e) => e.preventDefault()
  document.oncopy = (e) => e.preventDefault()
  document.onpaste = (e) => e.preventDefault()
  document.addEventListener('visibilitychange', handleVisibilityChange)
}

const removeAntiCheat = () => {
  document.oncontextmenu = null
  document.oncopy = null
  document.onpaste = null
  document.removeEventListener('visibilitychange', handleVisibilityChange)
}

const handleVisibilityChange = () => {
  if (document.hidden) {
    examStore.incrementSwitch()
    ElMessage.warning(`切屏次数: ${examStore.switchCount}/3`)
    if (examStore.switchCount >= 3) {
      ElMessage.error('切屏次数超过限制，自动提交')
      doSubmit()
    }
  }
}

onMounted(async () => {
  const res = await startExam(route.params.id)
  examData.value = res.data
  examStore.setExamData(res.data)
  const duration = res.data.paper.duration
  const endTime = new Date(Date.now() + duration * 60 * 1000)
  examEndTime.value = endTime.toISOString()
  setupAntiCheat()
  autoSaveTimer = setInterval(autoSave, 30000)
})

onUnmounted(() => {
  if (autoSaveTimer) clearInterval(autoSaveTimer)
  removeAntiCheat()
})
</script>

<style scoped>
.answer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-radius: 4px;
}
.answer-timer {
  font-size: 18px;
}
.answer-card-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 4px;
}
.card-btn {
  width: 32px;
  height: 32px;
  text-align: center;
}
.card-btn-active {
  background-color: #409EFF;
  color: #fff;
}
.card-btn-done {
  background-color: #e6a23c;
  color: #fff;
}
.answer-nav {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 16px;
  padding: 16px 0;
}
</style>