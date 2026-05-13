<template>
  <div class="paper-edit">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>试卷基本信息</template>
          <el-form ref="paperFormRef" :model="paperForm" :rules="paperRules" label-width="80px">
            <el-form-item label="试卷名称" prop="name">
              <el-input v-model="paperForm.name" />
            </el-form-item>
            <el-form-item label="描述">
              <el-input v-model="paperForm.description" type="textarea" />
            </el-form-item>
            <el-form-item label="时长(分钟)" prop="duration">
              <el-input-number v-model="paperForm.duration" :min="1" />
            </el-form-item>
            <el-form-item label="及格分数" prop="passScore">
              <el-input-number v-model="paperForm.passScore" :min="0" :precision="1" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleAutoGenerate">自动组卷</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>题库选题</template>
          <div class="question-search">
            <el-select v-model="questionSearch.type" placeholder="题型" clearable style="width: 100px">
              <el-option label="单选" :value="1" /><el-option label="多选" :value="2" /><el-option label="判断" :value="3" /><el-option label="简答" :value="4" />
            </el-select>
            <el-input v-model="questionSearch.keyword" placeholder="关键词" clearable style="width: 160px" />
            <el-button icon="Search" @click="loadQuestions">搜索</el-button>
          </div>
          <el-table :data="availableQuestions" stripe max-height="400" style="margin-top: 8px">
            <el-table-column prop="content" label="题目" show-overflow-tooltip />
            <el-table-column prop="type" label="题型" width="80">
              <template #default="{ row }">{{ typeLabelMap[row.type] }}</template>
            </el-table-column>
            <el-table-column prop="difficulty" label="难度" width="60" />
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="addQuestion(row)">选题</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            已选题目 (总分: {{ totalScore }})
          </template>
          <el-table :data="selectedQuestions" stripe max-height="400">
            <el-table-column prop="content" label="题目" show-overflow-tooltip />
            <el-table-column prop="type" label="题型" width="80">
              <template #default="{ row }">{{ typeLabelMap[row.type] }}</template>
            </el-table-column>
            <el-table-column label="分值" width="100">
              <template #default="{ row }">
                <el-input-number v-model="row.score" :min="0.5" :step="0.5" :precision="1" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ $index }">
                <el-button size="small" type="danger" icon="Delete" @click="removeQuestion($index)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 16px; text-align: center">
            <el-button type="primary" @click="handleSave">保存试卷</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="autoDialogVisible" title="自动组卷配置" width="600px">
      <div v-for="(rule, idx) in autoRules" :key="idx" style="display: flex; gap: 8px; margin-bottom: 12px; align-items: center">
        <el-select v-model="rule.type" placeholder="题型" style="width: 100px">
          <el-option label="单选" :value="1" /><el-option label="多选" :value="2" /><el-option label="判断" :value="3" /><el-option label="简答" :value="4" />
        </el-select>
        <el-select v-model="rule.difficulty" placeholder="难度" style="width: 80px">
          <el-option v-for="d in 5" :key="d" :label="d" :value="d" />
        </el-select>
        <el-input-number v-model="rule.count" :min="1" placeholder="数量" />
        <el-input-number v-model="rule.score" :min="0.5" :step="0.5" :precision="1" placeholder="分值" />
        <el-button icon="Delete" circle @click="autoRules.splice(idx, 1)" />
      </div>
      <el-button icon="Plus" @click="autoRules.push({ type: 1, difficulty: 3, count: 10, score: 2 })">添加规则</el-button>
      <template #footer>
        <el-button @click="autoDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAutoGenerateSubmit">生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPaperDetail, createPaper, updatePaper, autoGenerate } from '@/api/paper'
import { getQuestionList } from '@/api/question'
import { ElMessage } from 'element-plus'
import { requiredRule } from '@/utils/validate'

const typeLabelMap = { 1: '单选', 2: '多选', 3: '判断', 4: '简答' }
const route = useRoute()
const router = useRouter()

const paperFormRef = ref()
const paperForm = ref({ name: '', description: '', duration: 60, passScore: 60 })
const paperRules = {
  name: requiredRule('请输入试卷名称'),
  duration: requiredRule('请输入时长'),
  passScore: requiredRule('请输入及格分数')
}

const availableQuestions = ref([])
const questionSearch = ref({ type: '', keyword: '' })
const selectedQuestions = ref([])

const totalScore = computed(() => selectedQuestions.value.reduce((sum, q) => sum + q.score, 0))

const autoDialogVisible = ref(false)
const autoRules = ref([{ type: 1, difficulty: 3, count: 10, score: 2 }])

const loadQuestions = async () => {
  const res = await getQuestionList({ pageNum: 1, pageSize: 50, ...questionSearch.value })
  availableQuestions.value = res.data.list
}

const addQuestion = (question) => {
  if (selectedQuestions.value.find((q) => q.id === question.id)) {
    ElMessage.warning('该题目已选择')
    return
  }
  selectedQuestions.value.push({ ...question, score: question.score || 2 })
}

const removeQuestion = (idx) => {
  selectedQuestions.value.splice(idx, 1)
}

const handleAutoGenerate = () => {
  autoRules.value = [{ type: 1, difficulty: 3, count: 10, score: 2 }]
  autoDialogVisible.value = true
}

const handleAutoGenerateSubmit = async () => {
  const res = await autoGenerate({
    name: paperForm.value.name,
    duration: paperForm.value.duration,
    passScore: paperForm.value.passScore,
    rules: autoRules.value
  })
  if (res.data) {
    selectedQuestions.value = res.data.questions || []
    ElMessage.success('自动组卷成功')
  }
  autoDialogVisible.value = false
}

const handleSave = async () => {
  const valid = await paperFormRef.value.validate().catch(() => false)
  if (!valid) return
  const submitData = {
    ...paperForm.value,
    questions: selectedQuestions.value.map((q) => ({ questionId: q.id, score: q.score }))
  }
  const paperId = route.params.id
  if (paperId) {
    await updatePaper(paperId, submitData)
    ElMessage.success('修改成功')
  } else {
    await createPaper(submitData)
    ElMessage.success('创建成功')
  }
  router.push('/admin/paper')
}

onMounted(async () => {
  loadQuestions()
  const paperId = route.params.id
  if (paperId) {
    const res = await getPaperDetail(paperId)
    paperForm.value = { name: res.data.name, description: res.data.description, duration: res.data.duration, passScore: res.data.passScore }
    selectedQuestions.value = res.data.questions || []
  }
})
</script>

<style scoped>
.question-search {
  display: flex;
  gap: 8px;
}
</style>