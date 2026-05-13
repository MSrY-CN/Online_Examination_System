<template>
  <div class="paper-manage">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchForm.name" placeholder="试卷名称" clearable style="width: 200px" />
        <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
        </el-select>
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
        <el-button type="success" icon="Plus" @click="$router.push('/admin/paper/edit')">新增试卷</el-button>
      </div>
      <el-table :data="paperList" stripe style="margin-top: 16px">
        <el-table-column prop="name" label="试卷名称" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="passScore" label="及格分" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" icon="Edit" @click="$router.push(`/admin/paper/edit/${row.id}`)">编辑</el-button>
            <el-button v-if="row.status === 0" size="small" type="success" @click="handlePublish(row.id)">发布</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger" icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="handlePageChange" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPaperList, deletePaper, publishPaper } from '@/api/paper'
import { ElMessage } from 'element-plus'
import Pagination from '@/components/Pagination.vue'

const paperList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchForm = ref({ name: '', status: '' })

const loadData = async () => {
  const res = await getPaperList({ pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value })
  paperList.value = res.data.list
  total.value = res.data.total
}

const handlePageChange = ({ pageNum: p, pageSize: s }) => {
  pageNum.value = p
  pageSize.value = s
  loadData()
}

const handlePublish = async (id) => {
  await publishPaper(id)
  ElMessage.success('发布成功')
  loadData()
}

const handleDelete = async (id) => {
  await deletePaper(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}
</style>