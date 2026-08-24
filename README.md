# 微信小程序商城工程骨架

这是一个只包含工程基线的 pnpm 单仓库。当前仅实现 M01 的请求关联、统一错误、安全默认拒绝和健康检查；M02～M24 只建立模块边界，不包含商城页面、业务接口、数据库表、Mapper、状态机或业务服务。

## 固定技术版本

| 工程 | 基线 |
|---|---|
| 运行时 | Node.js 24.19.0、pnpm 10.28.0、Java 25 |
| 后端 | Spring Boot 4.1.0、MyBatis Starter 4.1.0 |
| 小程序 | Taro 4.2.1、React 19.2.8、TypeScript strict |
| 管理台 | React 19.2.8、Vite 8.2.2、Ant Design 6.6.1 |
| 本地基础设施 | MySQL 8.4.11、Redis 8.8.2 |

Taro 4.2.1 的官方 peer 范围仍声明 React 18。本仓库按统一 React 19 的决定固定为 19.2.8，并通过严格类型检查、Vitest 渲染测试及 `weapp` 生产构建作为当前兼容门禁；升级 Taro 时应重新验证。

## 目录

- `backend/`：Java 模块化单体及薄层 M01。
- `miniprogram/`：Taro 微信小程序占位首页。
- `admin-web/`：Ant Design 管理台空仪表盘。
- `api-contract/`：五类 OpenAPI 3.1 合同、bundle 和生成客户端。
- `deploy/`：MySQL、Redis、后端和管理台的 Docker Compose。
- `docs/`：需求、架构与 M01～M24 详细设计。

## 开始使用

```bash
cp .env.example .env
corepack enable
pnpm install --frozen-lockfile
```

开发命令：

```bash
pnpm dev:backend
pnpm dev:miniprogram
pnpm dev:admin
```

合同和全量门禁：

```bash
pnpm api:lint
pnpm api:bundle
pnpm api:generate
pnpm verify
```

`pnpm verify` 要求本机使用 Java 25、Node.js 24 和 pnpm 10。OpenAPI 生成代码和 bundle 纳入版本管理；修改合同后必须重新生成，CI 会检查漂移。

启动本地四服务：

```bash
docker compose --env-file .env -f deploy/compose.yaml up --build
```

- 后端 liveness：`http://127.0.0.1:8080/internal/health/liveness`
- 后端 readiness：`http://127.0.0.1:8080/internal/health/readiness`
- 管理台：`http://127.0.0.1:4173/`

仓库只保存测试 AppID 和本地占位配置，不得提交真实 AppSecret、微信支付、对象存储或生产数据库凭据。
