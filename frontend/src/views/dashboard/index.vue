<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.examCount }}</div>
            <div class="stat-label">今日考试数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.userCount }}</div>
            <div class="stat-label">今日参考人数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.pendingCount }}</div>
            <div class="stat-label">待阅卷数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.avgScore }}</div>
            <div class="stat-label">平均分</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>最近考试</template>
          <el-table :data="recentExams" stripe>
            <el-table-column prop="name" label="考试名称" />
            <el-table-column prop="startTime" label="开始时间" />
            <el-table-column prop="endTime" label="结束时间" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="statusMap[row.status]">{{ statusLabel[row.status] }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>成绩分布</template>
          <div ref="chartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStats } from '@/api/dashboard'

const stats = ref({ examCount: 0, userCount: 0, pendingCount: 0, avgScore: 0 })
const recentExams = ref([])
const chartRef = ref()
let chart = null

const statusLabel = { 0: '未开始', 1: '进行中', 2: '已结束' }
const statusMap = { 0: 'info', 1: 'success', 2: 'warning' }

const fetchData = async () => {
  try {
    const res = await getDashboardStats()
    const data = res.data
    stats.value = {
      examCount: data.examCount,
      userCount: data.userCount,
      pendingCount: data.pendingCount,
      avgScore: data.avgScore
    }
    recentExams.value = data.recentExams || []

    if (chart && data.scoreDistribution) {
      chart.setOption({
        xAxis: { type: 'category', data: data.scoreDistribution.map(d => d.range) },
        series: [{ type: 'bar', data: data.scoreDistribution.map(d => d.count), itemStyle: { color: '#409EFF' } }]
      })
    }
  } catch (e) {
    console.error('获取仪表盘数据失败', e)
  }
}

onMounted(() => {
  chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['0-59', '60-69', '70-79', '80-89', '90-100'] },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: [0, 0, 0, 0, 0], itemStyle: { color: '#409EFF' } }]
  })
  window.addEventListener('resize', () => chart.resize())
  fetchData()
})
</script>

<style scoped>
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
