import axios from 'axios'
import { useAuthStore } from '../stores/auth'

const http = axios.create({
  baseURL: '',
  timeout: 30000
})

http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers = config.headers || {}
    config.headers.Authorization = 'Bearer ' + auth.token
  }
  return config
})

http.interceptors.response.use((resp) => {
  // 下载文件时直接返回原始响应
  if (resp.config?.responseType === 'blob') {
    return resp
  }

  const res = resp.data

  // 你的后端统一返回格式：{ code, message, data }
  if (res && typeof res.code !== 'undefined') {
    if (res.code === 0) {
      return res
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  }

  return res
}, (err) => {
  const msg = err?.response?.data?.message || err.message || '请求失败'
  return Promise.reject(new Error(msg))
})

export default http