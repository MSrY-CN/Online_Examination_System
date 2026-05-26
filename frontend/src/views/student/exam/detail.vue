<template>
  <div class="exam-detail">
    <el-card>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="考试名称">{{ examInfo.name }}</el-descriptions-item>
        <el-descriptions-item label="总分">{{ examInfo.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ examInfo.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ examInfo.endTime }}</el-descriptions-item>
        <el-descriptions-item label="时长">{{ examInfo.duration }}分钟</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusMap[displayStatus]">{{ statusLabel[displayStatus] }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <div v-if="examInfo.description" style="margin-top: 16px; color: #606266">{{ examInfo.description }}</div>
      <div style="margin-top: 24px; text-align: center">
        <el-button v-if="displayStatus === 1" type="primary" size="large" @click="handleStart">开始考试</el-button>
        <el-button v-if="displayStatus === 0" type="info" size="large" disabled>考试未开始</el-button>
        <el-button v-if="displayStatus === 2" type="warning" size="large" disabled>考试已结束</el-button>
      </div>
      <div v-if="displayStatus === 0" style="margin-top: 16px; text-align: center; color: #909399">
        考试将于 {{ examInfo.startTime }} 开始，请耐心等待
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getExamDetail } from '@/api/exam'

const statusLabel = { 0: '未开始', 1: '进行中', 2: '已结束' }
const statusMap = { 0: 'info', 1: 'success', 2: 'warning' }

const route = useRoute()
const router = useRouter()
const examInfo = ref({})

const parseLocalDateTime = (value) => {
  if (!value) return null
  const date = new Date(String(value).replace(' ', 'T'))
  return Number.isNaN(date.getTime()) ? null : date
}

const displayStatus = computed(() => {
  const startTime = parseLocalDateTime(examInfo.value.startTime)
  const endTime = parseLocalDateTime(examInfo.value.endTime)
  if (!startTime || !endTime) {
    return examInfo.value.status
  }
  const now = new Date()
  if (now < startTime) return 0
  if (now > endTime) return 2
  return 1
})

const handleStart = () => {
  router.push(`/student/answer/${route.params.id}`)
}

onMounted(async () => {
  const res = await getExamDetail(route.params.id)
  examInfo.value = res.data
})
</script>
