import { decodeApiProblem } from '../src/shared/api/problem'

describe('decodeApiProblem', () => {
  it('accepts the shared RFC 9457 extension shape', () => {
    const problem = decodeApiProblem({
      type: 'https://api.wechat-shop.invalid/problems/common-1401',
      title: '未认证',
      status: 401,
      code: 'COMMON_1401',
      requestId: '01J00000000000000000000000',
      retryable: false,
      errors: [],
    })

    expect(problem?.code).toBe('COMMON_1401')
  })
})
