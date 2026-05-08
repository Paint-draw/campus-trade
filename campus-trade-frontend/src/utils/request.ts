import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  // 不设置默认 Content-Type，axios 会根据数据类型自动设置：
  // - JSON 对象 → application/json
  // - FormData  → multipart/form-data（浏览器自动加 boundary）
})

// 请求拦截器 - 自动携带 Token
request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一处理错误，直接返回后端 data 字段
request.interceptors.response.use(
  (response) => {
    const res = response.data
    // 后端返回格式: { code: 200, message: '操作成功', data: {...} }
    if (res.code === 200) {
      // 直接返回 data 字段，调用方可直接使用结果，无需再 .data 取值
      return res.data
    }
    // Token过期或无效
    if (res.code === 401) {
      const userStore = useUserStore()
      userStore.logout()
      ElMessage.error('登录已过期，请重新登录')
      setTimeout(() => {
        window.location.href = '/login'
      }, 500)
      return Promise.reject(new Error(res.message || '未授权'))
    }
    // 其他业务错误
    const errMsg = res.message || '请求失败'
    ElMessage.error(errMsg)
    return Promise.reject(new Error(errMsg))
  },
  (error) => {
    if (error.response) {
      const status = error.response.status
      const data = error.response.data
      const errMsg = data?.message || `请求失败(${status})`
      switch (status) {
        case 401: {
          ElMessage.error('未授权，请重新登录')
          const userStore = useUserStore()
          userStore.logout()
          setTimeout(() => { window.location.href = '/login' }, 500)
          break
        }
        case 403:
          ElMessage.error('拒绝访问')
          break
        case 404:
          ElMessage.error('请求资源不存在')
          break
        case 500:
          ElMessage.error(data?.message || '服务器内部错误')
          break
        default:
          ElMessage.error(errMsg)
      }
      return Promise.reject(new Error(errMsg))
    } else if (error.request) {
      ElMessage.error('网络错误，请检查后端服务是否已启动')
    } else {
      ElMessage.error('请求配置错误：' + error.message)
    }
    return Promise.reject(error)
  }
)

export default request
