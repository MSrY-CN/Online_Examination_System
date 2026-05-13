<template>
  <div class="exam-list">
    <el-tabs v-model="activeTab" @tab-change="loadData">
      <el-tab-pane label="待参加" name="0" />
      <el-tab-pane label="进行中" name="1" />
      <el-tab-pane label="已结束" name="2" />
    </el-tabs>
    <el-table :data="examList" stripe>
      <el-table-column prop="name" label="考试名称" />
      <el-table-column prop="startTime" label="开始时间" />
      <el-table-column prop="endTime" label="结束时间" />
      <el-table-column prop="duration" label="时长(分钟)" />
      <el-table-column prop="totalScore" label="总分" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]">{{ statusLabel[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status !== 2" type="primary" size="small" @click="$router.push(`/student/exam/${row.id}`)">查看详情</el-button>
          <el-button v-if="row.status === 2" size="small" @click="$router.push(`/student/score/${row.recordId}`)">查看成绩</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyExamList } from '@/api/exam'

const statusLabel = { 0: '未开始', 1: '进行中', 2: '已结束' }
const statusMap = { 0: 'info', 1: 'success', 2: 'warning' }

const activeTab = ref('0')
const examList = ref([])

const loadData = async () => {
  const res = await getMyExamList({ status: activeTab.value })
  examList.value = res.data.list
}

onMounted(() => loadData())
</script>