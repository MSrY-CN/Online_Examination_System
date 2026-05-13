import { defineStore } from 'pinia'

export const useExamStore = defineStore('exam', {
  state: () => ({
    currentExam: null,
    recordId: null,
    questions: [],
    answers: {},
    remainingTime: 0,
    switchCount: 0
  }),
  actions: {
    setExamData(data) {
      this.recordId = data.recordId
      this.questions = data.questions
      this.remainingTime = data.paper.duration * 60
      this.answers = {}
      this.switchCount = 0
    },
    setAnswer(questionId, answer) {
      this.answers[questionId] = answer
    },
    incrementSwitch() {
      this.switchCount++
    },
    clearExam() {
      this.currentExam = null
      this.recordId = null
      this.questions = []
      this.answers = {}
      this.remainingTime = 0
      this.switchCount = 0
    }
  }
})