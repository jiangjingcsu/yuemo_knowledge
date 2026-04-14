import axios from 'axios'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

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

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      message.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    console.error('请求错误详情:', {
      message: error.message,
      status: error.response?.status,
      data: error.response?.data,
      url: error.config?.url
    })
    
    if (error.response?.status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      router.push('/login')
      message.error('登录已过期，请重新登录')
    } else if (error.response?.status === 404) {
      message.error('请求的接口不存在')
    } else if (error.response?.status === 500) {
      message.error('服务器内部错误')
    } else if (error.code === 'ECONNREFUSED') {
      message.error('服务器不可用，请检查后端服务是否启动')
    } else {
      message.error(error.response?.data?.message || error.message || '网络异常，请检查网络后重试')
    }
    return Promise.reject(error)
  }
)

export default request
