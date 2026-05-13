import { get, post, put, del } from '@/utils/request'

export const getUserList = (params) => get('/user/list', params)
export const addUser = (data) => post('/user', data)
export const updateUser = (id, data) => put(`/user/${id}`, data)
export const deleteUser = (id) => del(`/user/${id}`)
export const updateUserStatus = (id, data) => put(`/user/${id}/status`, data)