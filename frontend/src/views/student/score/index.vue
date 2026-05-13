<template>
  <div class="score-list">
    <el-card>
      <template #header>我的成绩</template>
      <el-table :data="scoreList" stripe @row-click="handleRowClick">
        <el-table-column prop="examName" label="考试名称" />
        <el-table-column prop="score" label="得分" width="80" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="submitTime" label="提交时间" />
        <el-table-column prop="rank" label="排名" width="80" />
      </el-table>
      <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="handlePageChange" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyScoreList } from '@/api/score'
import Pagination from '@/components/Pagination.vue'

const router = useRouter()
const scoreList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const loadData = async () => {
  const res = await getMyScoreList({ pageNum: pageNum.value, pageSize: pageSize.value })
  scoreList.value = res.data.list
  total.value = res.data.total
}

const handlePageChange = ({ pageNum: p, pageSize: s }) => {
  pageNum.value = p
  pageSize.value = s
  loadData()
}

const handleRowClick = (row) => {
  router.push(`/student/score/${row.id}`)
}

onMounted(() => loadData())
</script>