import { get, post, put, del } from '@/utils/request'

export const getQuestionList = (params) => get('/question/list', params)
export const getQuestionDetail = (id) => get(`/question/${id}`)
export const addQuestion = (data) => post('/question', data)
export const updateQuestion = (id, data) => put(`/question/${id}`, data)
export const deleteQuestion = (id) => del(`/question/${id}`)
export const deleteQuestions = (ids) => del('/question/batch', { data: { ids } })
export const importQuestions = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return post('/question/import', formData)
}
export const exportTemplate = () => get('/question/template', undefined, { responseType: 'blob' })
