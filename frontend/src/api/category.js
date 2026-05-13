import { get, post, put, del } from '@/utils/request'

export const getCategoryTree = () => get('/category/tree')
export const addCategory = (data) => post('/category', data)
export const updateCategory = (id, data) => put(`/category/${id}`, data)
export const deleteCategory = (id) => del(`/category/${id}`)