import { z } from 'zod'

const fieldErrorSchema = z.object({
  field: z.string(),
  code: z.string(),
  message: z.string(),
})

export const apiProblemSchema = z
  .object({
    type: z.string(),
    title: z.string(),
    status: z.number().int(),
    detail: z.string().optional(),
    instance: z.string().optional(),
    code: z.string(),
    requestId: z.string(),
    retryable: z.boolean(),
    errors: z.array(fieldErrorSchema),
  })
  .passthrough()

export type ApiProblem = z.infer<typeof apiProblemSchema>

export class ApiClientError extends Error {
  constructor(public readonly problem: ApiProblem) {
    super(problem.detail ?? problem.title)
    this.name = 'ApiClientError'
  }
}

export function decodeApiProblem(value: unknown): ApiProblem | undefined {
  const result = apiProblemSchema.safeParse(value)
  return result.success ? result.data : undefined
}
