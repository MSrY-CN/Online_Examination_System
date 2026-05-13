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
          <el-tag :type="statusMap[examInfo.status]">{{ statusLabel[examInfo.status] }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <div v-if="examInfo.description" style="margin-top: 16px; color: #606266">{{ examInfo.description }}</div>
      <div style="margin-top: 24px; text-align: center">
        <el-button v-if="examInfo.status === 1" type="primary" size="large" @click="handleStart">开始考试</el-button>
        <el-button v-if="examInfo.status === 0" type="info" size="large" disabled>考试未开始</el-button>
        <el-button v-if="examInfo.status === 2" type="warning" size="large" disabled>考试已结束</el-button>
      </div>
      <div v-if="examInfo.status === 0" style="margin-top: 16px; text-align: center; color: #909399">
        考试将于 {{ examInfo.startTime }} 开始，请耐心等待
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getExamDetail } from '@/api/exam'

const statusLabel = { 0: '未开始', 1: '进行中', 2: '已结束' }
const statusMap = { 0: 'info', 1: 'success', 2: 'warning' }

const route = useRoute()
const router = useRouter()
const examInfo = ref({})

const handleStart = () => {
  router.push(`/student/answer/${route.params.id}`)
}

onMounted(async () => {
  const res = await getExamDetail(route.params.id)
  examInfo.value = res.data
})
</script>