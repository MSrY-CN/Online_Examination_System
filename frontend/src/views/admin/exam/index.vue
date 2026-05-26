<template>
  <div class="exam-manage">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchForm.name" placeholder="考试名称" clearable style="width: 200px" />
        <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="未开始" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已结束" :value="2" />
        </el-select>
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
        <el-button type="success" icon="Plus" @click="openDialog(null)">新增考试</el-button>
      </div>
      <el-table :data="examList" stripe style="margin-top: 16px">
        <el-table-column prop="name" label="考试名称" />
        <el-table-column prop="paperName" label="试卷" />
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]">{{ statusLabel[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" icon="Edit" @click="openDialog(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="考试名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="考试说明">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="试卷" prop="paperId">
          <el-select v-model="form.paperId" placeholder="请选择试卷">
            <el-option v-for="p in paperList" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试时间" prop="timeRange">
          <div class="time-range-row">
            <el-date-picker
              v-model="form.timeRange"
              type="datetimerange"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DDTHH:mm:ss"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
            />
            <el-button size="small" @click="setStartTimeToNow">开始时间设为当前</el-button>
          </div>
        </el-form-item>
        <el-form-item label="考试时长" prop="duration">
          <el-input-number v-model="form.duration" :min="1" />
        </el-form-item>
        <el-form-item label="分配考生">
          <el-select v-model="form.userIds" multiple placeholder="选择考生" filterable>
            <el-option v-for="u in userList" :key="u.id" :label="u.realName || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getExamList, createExam, updateExam, deleteExam } from '@/api/exam'
import { getPaperList } from '@/api/paper'
import { getUserList } from '@/api/user'
import { ElMessage } from 'element-plus'
import { requiredRule } from '@/utils/validate'
import Pagination from '@/components/Pagination.vue'

const statusLabel = { 0: '未开始', 1: '进行中', 2: '已结束' }
const statusMap = { 0: 'info', 1: 'success', 2: 'warning' }

const examList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchForm = ref({ name: '', status: '' })

const paperList = ref([])
const userList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增考试')
const formRef = ref()
const form = ref({ id: null, name: '', description: '', paperId: '', timeRange: [], duration: 60, userIds: [] })

const formRules = {
  name: requiredRule('请输入考试名称'),
  paperId: requiredRule('请选择试卷'),
  timeRange: requiredRule('请选择考试时间'),
  duration: requiredRule('请输入考试时长')
}

const pad = (value) => String(value).padStart(2, '0')

const formatLocalDateTime = (date) => {
  const year = date.getFullYear()
  const month = pad(date.getMonth() + 1)
  const day = pad(date.getDate())
  const hours = pad(date.getHours())
  const minutes = pad(date.getMinutes())
  const seconds = pad(date.getSeconds())
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`
}

const parseLocalDateTime = (value) => {
  if (!value) return null
  const normalized = String(value).replace(' ', 'T')
  const date = new Date(normalized)
  return Number.isNaN(date.getTime()) ? null : date
}

const setStartTimeToNow = () => {
  const now = new Date()
  const startTime = formatLocalDateTime(now)
  const currentEnd = form.value.timeRange?.[1]
  const currentEndDate = parseLocalDateTime(currentEnd)
  let endTime = currentEnd

  if (!currentEndDate || currentEndDate <= now) {
    const duration = Number(form.value.duration) > 0 ? Number(form.value.duration) : 60
    const endDate = new Date(now.getTime() + duration * 60 * 1000)
    endTime = formatLocalDateTime(endDate)
  }

  form.value.timeRange = [startTime, endTime]
}

const loadData = async () => {
  const res = await getExamList({ pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value })
  examList.value = res.data.list
  total.value = res.data.total
}

const handlePageChange = ({ pageNum: p, pageSize: s }) => {
  pageNum.value = p
  pageSize.value = s
  loadData()
}

const openDialog = (row) => {
  if (row) {
    dialogTitle.value = '编辑考试'
    form.value = { ...row, timeRange: [row.startTime, row.endTime], userIds: row.userIds || [] }
  } else {
    dialogTitle.value = '新增考试'
    form.value = { id: null, name: '', description: '', paperId: '', timeRange: [], duration: 60, userIds: [] }
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const submitData = {
    ...form.value,
    startTime: form.value.timeRange[0],
    endTime: form.value.timeRange[1]
  }
  delete submitData.timeRange
  if (form.value.id) {
    await updateExam(form.value.id, submitData)
    ElMessage.success('修改成功')
  } else {
    await createExam(submitData)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await deleteExam(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(async () => {
  loadData()
  const paperRes = await getPaperList({ pageNum: 1, pageSize: 100 })
  paperList.value = paperRes.data.list
  const userRes = await getUserList({ pageNum: 1, pageSize: 100 })
  userList.value = userRes.data.list
})
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.time-range-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
