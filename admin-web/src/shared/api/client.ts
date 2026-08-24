import { create, isAxiosError } from 'axios'
import { client } from '@wechat-shop/admin-client'

import { ApiClientError, decodeApiProblem } from './problem'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://127.0.0.1:8080'
let csrfToken: string | undefined

export const adminAxios = create({
  baseURL: API_BASE_URL,
  timeout: 10_000,
  withCredentials: true,
})

adminAxios.interceptors.request.use((config) => {
  config.headers.set('X-Request-Id', createRequestId())
  if (csrfToken) config.headers.set('X-CSRF-TOKEN', csrfToken)
  return config
})

adminAxios.interceptors.response.use(undefined, (error: unknown) => {
  if (isAxiosError(error)) {
    const problem = decodeApiProblem(error.response?.data)
    if (problem) return Promise.reject(new ApiClientError(problem))
  }
  const reason = error instanceof Error ? error : new Error('管理台请求失败', { cause: error })
  return Promise.reject(reason)
})

export function configureAdminApiClient() {
  client.setConfig({
    axios: adminAxios,
    baseURL: API_BASE_URL,
    withCredentials: true,
  })
}

export function setAdminCsrfToken(token?: string) {
  csrfToken = token
}

function createRequestId() {
  return `${Date.now().toString(36)}-${crypto.randomUUID()}`.slice(0, 64)
}
