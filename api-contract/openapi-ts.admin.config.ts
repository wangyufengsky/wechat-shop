import { defineConfig } from '@hey-api/openapi-ts'

export default defineConfig({
  input: './api-contract/admin-v1.yaml',
  output: {
    path: './api-contract/generated/admin-client/src/generated',
  },
  plugins: [
    {
      name: '@hey-api/client-axios',
      bundle: true,
    },
    '@hey-api/typescript',
    '@hey-api/sdk',
  ],
})
