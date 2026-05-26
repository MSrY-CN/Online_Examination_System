<template>
  <div class="question-manage">
    <el-card>
      <div class="search-bar">
        <el-select v-model="searchForm.type" placeholder="题型" clearable style="width: 120px">
          <el-option label="单选题" :value="1" />
          <el-option label="多选题" :value="2" />
          <el-option label="判断题" :value="3" />
          <el-option label="简答题" :value="4" />
        </el-select>
        <el-tree-select v-model="searchForm.categoryId" :data="categoryTree" :props="{ children: 'children', label: 'name' }" check-strictly placeholder="分类" clearable style="width: 160px" />
        <el-select v-model="searchForm.difficulty" placeholder="难度" clearable style="width: 120px">
          <el-option v-for="d in 5" :key="d" :label="d" :value="d" />
        </el-select>
        <el-input v-model="searchForm.keyword" placeholder="关键词" clearable style="width: 200px" />
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
        <el-button type="success" icon="Plus" @click="openAddDialog">新增</el-button>
        <el-button type="warning" icon="Upload" @click="importDialogVisible = true">批量导入</el-button>
        <el-popconfirm :title="`确定删除选中的 ${selectedQuestions.length} 道题目？`" @confirm="handleBatchDelete">
          <template #reference>
            <el-button type="danger" icon="Delete" :disabled="selectedQuestions.length === 0">批量删除{{ selectedQuestions.length ? `(${selectedQuestions.length})` : '' }}</el-button>
          </template>
        </el-popconfirm>
        <el-button icon="Download" @click="handleExportTemplate">导出模板</el-button>
      </div>
      <el-table ref="tableRef" :data="questionList" stripe style="margin-top: 16px" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="48" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="type" label="题型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.type]" size="small">{{ typeLabelMap[row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-rate v-model="row.difficulty" disabled :max="5" size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="80" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openDetailDialog(row)">详情</el-button>
            <el-button size="small" icon="Edit" @click="openEditDialog(row)">编辑</el-button>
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

    <el-dialog v-model="editDialogVisible" :title="editDialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="题目内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="题型" prop="type">
          <el-select v-model="form.type" @change="handleTypeChange">
            <el-option label="单选题" :value="1" />
            <el-option label="多选题" :value="2" />
            <el-option label="判断题" :value="3" />
            <el-option label="简答题" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === 1 || form.type === 2" label="选项">
          <div v-for="(opt, idx) in form.options" :key="idx" style="display: flex; gap: 8px; margin-bottom: 8px">
            <el-input v-model="form.options[idx]" :placeholder="`${optionLabels[idx]}.选项内容`" />
            <el-button icon="Delete" circle @click="removeOption(idx)" />
          </div>
          <el-button icon="Plus" @click="addOption">添加选项</el-button>
        </el-form-item>
        <el-form-item v-if="form.type === 3" label="正确答案">
          <el-radio-group v-model="form.answer">
            <el-radio value="T">正确</el-radio>
            <el-radio value="F">错误</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 1" label="正确答案" prop="answer">
          <el-radio-group v-model="form.answer">
            <el-radio v-for="(opt, idx) in form.options" :key="idx" :value="optionLabels[idx]">{{ optionLabels[idx] }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 2" label="正确答案" prop="answer">
          <el-checkbox-group v-model="form.answerList">
            <el-checkbox v-for="(opt, idx) in form.options" :key="idx" :label="optionLabels[idx]" :value="optionLabels[idx]">{{ optionLabels[idx] }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item v-if="form.type === 4" label="正确答案" prop="answer">
          <el-input v-model="form.answer" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="难度">
          <el-rate v-model="form.difficulty" :max="5" />
        </el-form-item>
        <el-form-item label="分值" prop="score">
          <el-input-number v-model="form.score" :min="0.5" :step="0.5" :precision="1" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-tree-select v-model="form.categoryId" :data="categoryTree" :props="{ children: 'children', label: 'name' }" check-strictly placeholder="请选择分类" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="题目详情" width="600px">
      <QuestionCard :question="detailData" mode="display" />
    </el-dialog>

    <el-dialog v-model="importDialogVisible" title="批量导入题目" width="400px">
      <el-upload drag accept=".xlsx,.xls" :auto-upload="false" :on-change="handleFileChange" :limit="1">
        <el-icon><UploadFilled /></el-icon>
        <div>拖拽文件或点击上传Excel文件</div>
      </el-upload>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getQuestionList, addQuestion, updateQuestion, deleteQuestion, deleteQuestions, importQuestions, exportTemplate } from '@/api/question'
import { getCategoryTree } from '@/api/category'
import { ElMessage } from 'element-plus'
import { requiredRule } from '@/utils/validate'
import Pagination from '@/components/Pagination.vue'
import QuestionCard from '@/components/QuestionCard.vue'

const typeLabelMap = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '简答题' }
const typeTagMap = { 1: '', 2: 'success', 3: 'warning', 4: 'danger' }
const optionLabels = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H']

const questionList = ref([])
const selectedQuestions = ref([])
const tableRef = ref()
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchForm = ref({ type: '', categoryId: '', difficulty: '', keyword: '' })
const categoryTree = ref([])

const editDialogVisible = ref(false)
const editDialogTitle = ref('新增题目')
const formRef = ref()
const form = ref({
  id: null, content: '', type: 1, options: ['A.', 'B.', 'C.', 'D.'],
  answer: '', answerList: [], analysis: '', difficulty: 3, score: 2, categoryId: ''
})

const detailDialogVisible = ref(false)
const detailData = ref({})
const importDialogVisible = ref(false)
const importFile = ref(null)

const formRules = {
  content: requiredRule('请输入题目内容'),
  type: requiredRule('请选择题型'),
  score: requiredRule('请输入分值'),
  categoryId: requiredRule('请选择分类'),
  answer: requiredRule('请输入正确答案')
}

const loadData = async () => {
  const res = await getQuestionList({ pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value })
  questionList.value = res.data.list
  total.value = res.data.total
  selectedQuestions.value = []
  tableRef.value?.clearSelection()
}

const loadCategory = async () => {
  const res = await getCategoryTree()
  categoryTree.value = res.data
}

const handlePageChange = ({ pageNum: p, pageSize: s }) => {
  pageNum.value = p
  pageSize.value = s
  selectedQuestions.value = []
  loadData()
}

const handleSelectionChange = (selection) => {
  selectedQuestions.value = selection
}

const handleTypeChange = () => {
  if (form.value.type === 1 || form.value.type === 2) {
    form.value.options = ['A.', 'B.', 'C.', 'D.']
  } else {
    form.value.options = []
  }
  form.value.answer = ''
  form.value.answerList = []
}

const addOption = () => {
  const idx = form.value.options.length
  if (idx < 8) {
    form.value.options.push(`${optionLabels[idx]}.`)
  }
}

const removeOption = (idx) => {
  if (form.value.options.length > 2) {
    form.value.options.splice(idx, 1)
  }
}

const openAddDialog = () => {
  editDialogTitle.value = '新增题目'
  form.value = { id: null, content: '', type: 1, options: ['A.', 'B.', 'C.', 'D.'], answer: '', answerList: [], analysis: '', difficulty: 3, score: 2, categoryId: '' }
  editDialogVisible.value = true
}

const openEditDialog = (row) => {
  editDialogTitle.value = '编辑题目'
  form.value = { ...row, answerList: row.type === 2 ? row.answer.split('').filter((c) => optionLabels.includes(c)) : [] }
  editDialogVisible.value = true
}

const openDetailDialog = (row) => {
  detailData.value = row
  detailDialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const submitData = { ...form.value }
  if (submitData.type === 2) {
    submitData.answer = submitData.answerList.sort().join('')
  }
  if (form.value.id) {
    await updateQuestion(form.value.id, submitData)
    ElMessage.success('修改成功')
  } else {
    await addQuestion(submitData)
    ElMessage.success('新增成功')
  }
  editDialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await deleteQuestion(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleBatchDelete = async () => {
  if (!selectedQuestions.value.length) return
  const selectedCount = selectedQuestions.value.length
  await deleteQuestions(selectedQuestions.value.map((item) => item.id))
  ElMessage.success('批量删除成功')
  selectedQuestions.value = []
  if (questionList.value.length === selectedCount && pageNum.value > 1) {
    pageNum.value -= 1
  }
  loadData()
}

const handleFileChange = (file) => {
  importFile.value = file.raw
}

const handleImport = async () => {
  if (!importFile.value) {
    ElMessage.warning('请选择文件')
    return
  }
  await importQuestions(importFile.value)
  ElMessage.success('导入成功')
  importDialogVisible.value = false
  loadData()
}

const handleExportTemplate = async () => {
  const res = await exportTemplate()
  const url = window.URL.createObjectURL(new Blob([res]))
  const link = document.createElement('a')
  link.href = url
  link.setAttribute('download', '题目导入模板.xlsx')
  link.click()
  window.URL.revokeObjectURL(url)
}

onMounted(() => {
  loadData()
  loadCategory()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}
</style>
