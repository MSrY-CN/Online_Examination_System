<template>
  <div class="question-card">
    <div class="question-header">
      <el-tag :type="typeTagMap[question.type]" size="small">{{ typeLabelMap[question.type] }}</el-tag>
      <span class="question-score">{{ question.score }}分</span>
      <span class="question-difficulty">难度: {{ question.difficulty }}</span>
    </div>
    <div class="question-content">{{ question.content }}</div>
    <div v-if="mode === 'answer'" class="question-answer-area">
      <template v-if="question.type === 1">
        <el-radio-group v-model="userAnswer" @change="emitAnswer">
          <el-radio v-for="opt in question.options" :key="opt" :value="opt.charAt(0)">{{ opt }}</el-radio>
        </el-radio-group>
      </template>
      <template v-if="question.type === 2">
        <el-checkbox-group v-model="userAnswerList" @change="emitAnswer">
          <el-checkbox v-for="opt in question.options" :key="opt" :label="opt" :value="opt.charAt(0)">{{ opt }}</el-checkbox>
        </el-checkbox-group>
      </template>
      <template v-if="question.type === 3">
        <el-radio-group v-model="userAnswer" @change="emitAnswer">
          <el-radio value="T">正确</el-radio>
          <el-radio value="F">错误</el-radio>
        </el-radio-group>
      </template>
      <template v-if="question.type === 4">
        <el-input v-model="userAnswer" type="textarea" :rows="4" placeholder="请输入答案" @input="emitAnswer" />
      </template>
    </div>
    <div v-if="mode === 'display'" class="question-display-area">
      <div v-if="question.options" class="question-options">
        <p v-for="opt in question.options" :key="opt">{{ opt }}</p>
      </div>
      <div class="question-correct-answer">
        <strong>正确答案：</strong>{{ question.answer }}
      </div>
      <div v-if="question.analysis" class="question-analysis">
        <strong>解析：</strong>{{ question.analysis }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  question: { type: Object, required: true },
  mode: { type: String, default: 'display' }
})

const emit = defineEmits(['answer-change'])

const typeLabelMap = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '简答题' }
const typeTagMap = { 1: '', 2: 'success', 3: 'warning', 4: 'danger' }

const userAnswer = ref('')
const userAnswerList = ref([])

const emitAnswer = () => {
  let answer = userAnswer.value
  if (props.question.type === 2) {
    answer = userAnswerList.value.sort().join('')
  }
  emit('answer-change', { questionId: props.question.id, answer })
}
</script>

<style scoped>
.question-card {
  padding: 16px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}
.question-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.question-score {
  color: #409EFF;
  font-size: 14px;
}
.question-difficulty {
  color: #909399;
  font-size: 13px;
}
.question-content {
  font-size: 16px;
  line-height: 1.6;
  margin-bottom: 16px;
}
.question-answer-area,
.question-display-area {
  padding: 12px 0;
}
.question-correct-answer {
  color: #67c23a;
  margin-top: 12px;
}
.question-analysis {
  color: #909399;
  margin-top: 8px;
}
</style>