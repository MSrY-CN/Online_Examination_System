<template>
  <div class="score-detail">
    <el-card>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="考试名称">{{ detail.examName }}</el-descriptions-item>
        <el-descriptions-item label="得分">{{ detail.score }}/{{ detail.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="正确题数">{{ detail.correctCount }}</el-descriptions-item>
        <el-descriptions-item label="错误题数">{{ detail.wrongCount }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
    <el-card style="margin-top: 20px">
      <template #header>答题详情</template>
      <el-table :data="detail.answers" stripe>
        <el-table-column prop="questionContent" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="type" label="题型" width="80">
          <template #default="{ row }">{{ typeLabelMap[row.type] }}</template>
        </el-table-column>
        <el-table-column prop="userAnswer" label="用户答案" width="100" />
        <el-table-column prop="correctAnswer" label="正确答案" width="100" />
        <el-table-column prop="isCorrect" label="是否正确" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isCorrect === 1 ? 'success' : 'danger'">{{ row.isCorrect === 1 ? '正确' : '错误' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="得分" width="80" />
        <el-table-column prop="questionScore" label="题目分值" width="80" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getScoreDetail } from '@/api/score'

const typeLabelMap = { 1: '单选', 2: '多选', 3: '判断', 4: '简答' }

const route = useRoute()
const detail = ref({ answers: [] })

onMounted(async () => {
  const res = await getScoreDetail(route.params.recordId)
  detail.value = res.data
})
</script>