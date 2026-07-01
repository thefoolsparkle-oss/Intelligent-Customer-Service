import axios from 'axios'
import config from '../config'
import { useTokenStore } from '../stores/token'
import { useUserStore } from '../stores/user'

const service = axios.create({
  baseURL: config.baseURL,
  timeout: 15000
})

service.interceptors.request.use(
  (config) => {
    const tokenStore = useTokenStore()
    console.log('[Request]', config.method.toUpperCase(), config.url, 'has token:', !!tokenStore.token)
    if (tokenStore.token) {
      config.headers.jwt = tokenStore.token
    }
    return config
  },
  (error) => Promise.reject(error)
)
service.interceptors.response.use(
  (response) => {
    const { errno, errmsg, data } = response.data
    console.log('[Response]', response.config.url, 'errno:', errno, 'errmsg:', errmsg)

    if (errno === undefined && errmsg === undefined) {
      return response.data
    }

    if (errno === 2) {
      const userStore = useUserStore()
      userStore.removeUser()
      const tokenStore = useTokenStore()
      tokenStore.removeToken()
      window.location.href = '/#/login'
      return Promise.reject(new Error(errmsg || '请求失败'))
    }

    if (errno !== 0) {
      console.error('[Response] error:', errmsg)
      return Promise.reject(new Error(errmsg || '请求失败'))
    }

    return data
  },
  (error) => {
    console.error('[Response] network error:', error.message)
    return Promise.reject(error)
  }
)

export default service
