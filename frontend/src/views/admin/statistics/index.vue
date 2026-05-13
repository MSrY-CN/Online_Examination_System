<template>
  <div class="statistics-page">
    <el-card>
      <div class="exam-select">
        <el-select v-model="selectedExamId" placeholder="请选择考试" @change="loadData">
          <el-option v-for="e in examList" :key="e.id" :label="e.name" :value="e.id" />
        </el-select>
      </div>
    </el-card>
    <el-row v-if="stats" :gutter="20" style="margin-top: 20px">
      <el-col :span="4">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.totalUser }}</div>
            <div class="stat-label">参考人数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.maxScore }}</div>
            <div class="stat-label">最高分</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.minScore }}</div>
            <div class="stat-label">最低分</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.avgScore }}</div>
            <div class="stat-label">平均分</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.passRate }}%</div>
            <div class="stat-label">通过率</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row v-if="stats" :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card>
          <template #header>分数分布</template>
          <div ref="chartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>成绩排名</template>
          <el-table :data="scoreList" stripe>
            <el-table-column prop="username" label="考生" />
            <el-table-column prop="score" label="得分" />
            <el-table-column prop="totalScore" label="总分" />
            <el-table-column prop="submitTime" label="提交时间" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getExamList } from '@/api/exam'
import { getStatistics, getExamScoreList } from '@/api/score'
import * as echarts from 'echarts'

const examList = ref([])
const selectedExamId = ref('')
const stats = ref(null)
const scoreList = ref([])
const chartRef = ref()

const loadData = async () => {
  if (!selectedExamId.value) return
  const res = await getStatistics(selectedExamId.value)
  stats.value = res.data
  const scoreRes = await getExamScoreList(selectedExamId.value, { pageNum: 1, pageSize: 50 })
  scoreList.value = scoreRes.data.list

  await nextTick()
  const chart = echarts.init(chartRef.value)
  const distribution = stats.value.scoreDistribution || []
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: distribution.map((d) => d.range) },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: distribution.map((d) => d.count), itemStyle: { color: '#409EFF' } }]
  })
}

onMounted(async () => {
  const res = await getExamList({ pageNum: 1, pageSize: 100 })
  examList.value = res.data.list
})
</script>

<style scoped>
.exam-select {
  display: flex;
  gap: 12px;
}
.stat-item {
  text-align: center;
}
.stat-value {
  font-size: 28px;
  color: #409EFF;
  font-weight: bold;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}
</style>