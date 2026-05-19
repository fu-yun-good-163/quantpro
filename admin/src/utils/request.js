import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000
})

function getValidToken() {
  const token = localStorage.getItem('admin_token')
  if (!token || token === 'undefined' || token === 'null') return ''
  return token
}

service.interceptors.request.use(
  config => {
    const token = getValidToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 0) {
      if (res.code === 401) {
        localStorage.removeItem('admin_token')
        location.reload()
        return Promise.reject(new Error(res.message || 'Error'))
      }
      return Promise.reject(res)
    }
    return res
  },
  error => {
    console.error('Response error:', error)
    if (error.response?.status === 401) {
      ElMessageBox.confirm('登录状态已过期，请重新登录', '提示', {
        confirmButtonText: '重新登录',
        showCancelButton: false,
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('admin_token')
        location.reload()
      })
    }
    return Promise.reject(error)
  }
)

export default service
