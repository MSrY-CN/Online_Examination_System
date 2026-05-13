import { get, post, put, del } from '@/utils/request'

export const getPaperList = (params) => get('/paper/list', params)
export const getPaperDetail = (id) => get(`/paper/${id}`)
export const createPaper = (data) => post('/paper', data)
export const autoGenerate = (data) => post('/paper/auto-generate', data)
export const updatePaper = (id, data) => put(`/paper/${id}`, data)
export const deletePaper = (id) => del(`/paper/${id}`)
export const publishPaper = (id) => put(`/paper/${id}/publish`)