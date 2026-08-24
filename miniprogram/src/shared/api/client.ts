import { create, isAxiosError, type InternalAxiosRequestConfig } from 'axios'
import { client } from '@wechat-shop/app-client'

import { ApiClientError, decodeApiProblem } from './problem'

const API_BASE_URL = process.env.TARO_APP_API_BASE_URL ?? 'http://127.0.0.1:8080'
const MAX_CONCURRENCY = 8

class RequestLimiter {
  private active = 0
  private readonly waiting: Array<() => void> = []

  async acquire(): Promise<() => void> {
    if (this.active >= MAX_CONCURRENCY) {
      await new Promise<void>((resolve) => this.waiting.push(resolve))
    }
    this.active += 1
    let released = false
    return () => {
      if (released) return
      released = true
      this.active -= 1
      this.waiting.shift()?.()
    }
  }
}

const limiter = new RequestLimiter()
const releases = new WeakMap<InternalAxiosRequestConfig, () => void>()
let accessToken: string | undefined

export const miniProgramAxios = create({
  baseURL: API_BASE_URL,
  timeout: 10_000,
})

miniProgramAxios.interceptors.request.use(async (config) => {
  releases.set(config, await limiter.acquire())
  config.headers.set('X-Request-Id', createRequestId())
  if (accessToken) {
    config.headers.set('Authorization', `Bearer ${accessToken}`)
  }
  return config
})

miniProgramAxios.interceptors.response.use(
  (response) => {
    releases.get(response.config)?.()
    return response
  },
  (error: unknown) => {
    if (isAxiosError(error) && error.config) {
      releases.get(error.config)?.()
      const problem = decodeApiProblem(error.response?.data)
      if (problem) return Promise.reject(new ApiClientError(problem))
    }
    return Promise.reject(error)
  },
)

export function configureMiniProgramApiClient() {
  client.setConfig({
    axios: miniProgramAxios,
    baseURL: API_BASE_URL,
    auth: () => accessToken ?? '',
  })
}

export function setMiniProgramAccessToken(token?: string) {
  accessToken = token
}

function createRequestId() {
  return `${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 14)}`
}
