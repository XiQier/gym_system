import axios, { type AxiosRequestConfig } from 'axios'
import { getStoredToken } from '../lib/authStorage'

interface ApiEnvelope<T = unknown> {
  code: number
  message: string
  data: T
}

const client = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
})

client.interceptors.request.use((config) => {
  const token = getStoredToken()
  if (token) {
    const headers = (config.headers ?? {}) as Record<string, string>
    headers.Authorization = `Bearer ${token}`
    config.headers = headers as any
  }
  return config
})

client.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status
    const data = error?.response?.data
    if (status === 401) {
      window.dispatchEvent(
        new CustomEvent('app:unauthorized', {
          detail: data?.message || '登录已过期，请重新登录'
        })
      )
    }
    if (status === 403) {
      window.dispatchEvent(
        new CustomEvent('app:forbidden', {
          detail: data?.message || '无权限访问该资源'
        })
      )
    }
    if (data?.code === 0 && data?.message && data?.message !== 'ok') {
      window.dispatchEvent(
        new CustomEvent('app:success', {
          detail: data.message
        })
      )
    }
    if (data?.code && data?.code !== 0) {
      window.dispatchEvent(
        new CustomEvent('app:error', {
          detail: data?.message || '请求失败，请稍后重试'
        })
      )
    }
    return Promise.reject(error)
  }
)

const isApiEnvelope = (value: unknown): value is ApiEnvelope => {
  return typeof value === 'object' && value !== null && 'code' in value && 'message' in value
}

export const request = async <T>(config: AxiosRequestConfig) => {
  const response = await client.request<T>(config)
  const payload = response.data

  if (isApiEnvelope(payload)) {
    if (payload.code !== 0) {
      window.dispatchEvent(
        new CustomEvent('app:error', {
          detail: payload.message || '请求失败，请稍后重试'
        })
      )
      throw new Error(payload.message || '请求失败，请稍后重试')
    }

    if (payload.message && payload.message !== 'ok') {
      window.dispatchEvent(
        new CustomEvent('app:success', {
          detail: payload.message
        })
      )
    }
  }

  return payload
}

export default client
