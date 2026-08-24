FROM node:24.19.0-alpine AS build

WORKDIR /workspace
RUN corepack enable && corepack prepare pnpm@10.28.0 --activate
COPY package.json pnpm-lock.yaml pnpm-workspace.yaml ./
COPY admin-web/package.json admin-web/package.json
COPY api-contract/generated/admin-client/package.json api-contract/generated/admin-client/package.json
COPY api-contract/generated/app-client/package.json api-contract/generated/app-client/package.json
RUN pnpm install --frozen-lockfile
COPY admin-web admin-web
COPY api-contract/generated api-contract/generated
ARG VITE_API_BASE_URL=http://127.0.0.1:8080
ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}
RUN pnpm --filter @wechat-shop/admin-web build

FROM nginx:1.28-alpine

COPY admin-web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/admin-web/dist /usr/share/nginx/html
EXPOSE 80
HEALTHCHECK --interval=10s --timeout=3s --start-period=5s --retries=5 \
  CMD wget --quiet --tries=1 --spider http://127.0.0.1/healthz || exit 1
