import { decodeApiProblem } from '../src/shared/api/problem'

describe('decodeApiProblem', () => {
  it('rejects incomplete error payloads', () => {
    expect(decodeApiProblem({ status: 500 })).toBeUndefined()
  })
})
