import { get, post, put, del } from '@/utils/request'

export const getRoleList = (params) => get('/role/list', params)
export const addRole = (data) => post('/role', data)
export const updateRole = (id, data) => put(`/role/${id}`, data)
export const deleteRole = (id) => del(`/role/${id}`)