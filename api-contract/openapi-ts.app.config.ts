import { defineConfig } from '@hey-api/openapi-ts'

export default defineConfig({
  input: './api-contract/app-v1.yaml',
  output: {
    path: './api-contract/generated/app-client/src/generated',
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
