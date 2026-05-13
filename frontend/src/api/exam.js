import { get, post, put, del } from '@/utils/request'

export const getExamList = (params) => get('/exam/list', params)
export const getMyExamList = (params) => get('/exam/my', params)
export const createExam = (data) => post('/exam', data)
export const updateExam = (id, data) => put(`/exam/${id}`, data)
export const deleteExam = (id) => del(`/exam/${id}`)
export const getExamDetail = (id) => get(`/exam/${id}/detail`)
export const startExam = (id) => post(`/exam/${id}/start`)
export const saveAnswer = (data) => post('/exam/answer/save', data)
export const submitExam = (data) => post('/exam/submit', data)