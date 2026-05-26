import { get, post } from '@/utils/request'

export const getMyScoreList = (params) => get('/score/my', params)
export const getScoreDetail = (recordId) => get(`/score/${recordId}`)
export const getExamScoreList = (examId, params) => get(`/score/exam/${examId}`, params)
export const getStatistics = (examId) => get(`/score/statistics/${examId}`)
export const gradeShortAnswers = (data) => post('/score/grade', data)
