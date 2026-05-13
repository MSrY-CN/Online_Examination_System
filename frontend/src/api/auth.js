import { post, get } from '@/utils/request'

export const login = (data) => post('/auth/login', data)
export const register = (data) => post('/auth/register', data)
export const logout = () => post('/auth/logout')
export const getInfo = () => get('/auth/info')