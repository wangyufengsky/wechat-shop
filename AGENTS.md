# AGENTS.md

本文件是仓库根级 Agent 开发契约，适用于整个 `wechat-shop` 单仓库。任何 Agent 在分析、修改、测试或交付前都必须完整阅读本文件；若未来子目录存在更近的 `AGENTS.md`，则同时遵守，并以更具体的规则为准。

## 1. 项目状态与工作边界

本项目是单商户微信小程序商城的三端工程，采用 pnpm workspace 管理前端与生成客户端，后端是单独的 Maven 工程。

当前基线只实现 M01 的公共能力：应用启动、请求关联、Problem Details、安全默认拒绝、健康检查、OpenAPI 流水线和三端空壳。M02～M24 当前只存在模块与包边界，尚未实现业务页面、业务端点、数据库业务表、Mapper、状态机或业务服务。

Agent 不得因为目录已经存在就推断业务规则已经确定，也不得自行补全商品、运费、订单、支付、售后、对象存储、分销等未明确需求。影响领域行为、数据结构、外部供应商或安全策略的缺失信息，必须先查阅设计文档；文档仍未定义且不同选择会产生实质差异时，应向用户确认。

开始任务前完整阅读本文件和 `README.md`，再按任务选择最小必要文档上下文：

- 涉及技术选型、总体架构或部署时，读取 `docs/required/01-微信小程序商城技术栈与架构方案.md` 的相关章节。
- 涉及模块范围、阶段或验收口径时，读取 `docs/required/02-微信小程序商城模块需求规划.md` 的相关章节。
- 涉及 API、异常、状态机、模块依赖或设计模式时，读取 `docs/design/C00-横切架构治理.md` 的相关章节。
- 涉及具体业务模块时，完整读取对应的 `docs/design/Mxx-*.md`，并同时读取相关测试和一个相近实现。

不要为了“上下文充分”一次性加载全部业务文档；应围绕当前任务选择可信且直接相关的内容。

## 2. 强制的根因修复原则

每次修改都必须解决根因，禁止只对当前报错、当前测试样例或表面现象打补丁。

### 2.1 修改前必须完成

1. 用最小且稳定的方式复现问题，保存实际错误、输入、路径和运行环境。
2. 沿数据流和调用链定位事实所有者：输入从哪里产生、在哪一层失真、哪条合同或不变量被破坏。
3. 区分源码、生成代码、构建产物、运行进程、数据库和外部系统；不能用其中一层的成功替代另一层证据。
4. 查找同类路径和已有实现，判断问题是单点缺陷还是通用规则缺失。
5. 明确期望行为、失败行为和兼容边界，再开始修改。

### 2.2 修复必须落在权威层

- 合同错误修 OpenAPI 或公共类型，不在页面复制 DTO、路径或错误码规避。
- 领域规则错误修领域对象、状态机或应用用例，不在 Controller、Mapper 或前端补判断。
- 数据事实错误修服务端事务、约束或 Repository，不让前端猜价格、库存、权限或状态。
- 供应商差异修端口和 Adapter，不把 SDK DTO、异常或分支扩散到 Domain。
- 构建或依赖兼容问题修版本、配置或适配边界，不通过全局忽略 peer、关闭类型检查或跳过测试掩盖。
- 并发、幂等和未知结果问题修唯一约束、条件更新、幂等记录或查询补偿，不用任意 sleep、无限重试或静默成功兜底。

### 2.3 明确禁止的表面补丁

- 按某个测试类名、固定 ID、固定商品、固定路径或单个示例写特殊分支。
- 捕获异常后返回空对象、默认成功或伪造历史事实。
- 放宽断言、删除失败测试、关闭 lint/strict/ArchUnit 或增加无依据的忽略规则。
- 使用 `any`、`@ts-ignore`、未经解释的类型断言或原始 Map 绕过合同。
- 手工修改生成文件来掩盖 codegen 或源合同问题。
- 在调用方重复校验来掩盖被调用层的不变量缺失。
- 为了让一次构建通过而降级固定技术栈、替换基础框架或引入第二套请求/状态方案。

通用修复不等于扩大任务范围。修复应覆盖同一根因影响的合理路径，并用代表性的正常、异常、边界或并发用例证明；不要顺手重构无关模块。若无法用证据确定根因，应报告已验证事实和阻塞点，而不是猜测后继续修改。

## 3. 固定技术栈

除非用户明确授权升级，否则保持精确版本和单一锁文件。

| 范围 | 技术基线 |
|---|---|
| 工具链 | Node.js 24.19.0、pnpm 10.28.0、Java 25、Maven Wrapper |
| 后端 | Spring Boot 4.1.0、Spring MVC、Spring Security、Validation、MyBatis Starter 4.1.0、Flyway、MySQL、Redis、Actuator、Micrometer |
| 后端测试 | JUnit Platform、MockMvc、Testcontainers、ArchUnit、AssertJ |
| 小程序 | Taro 4.2.1、React 19.2.8、TypeScript strict、TanStack Query、Zustand、Zod、Axios、SCSS、CSS Modules |
| 管理台 | React 19.2.8、Vite 8.2.2、Ant Design 6.6.1、React Router、TanStack Query、Zustand、Zod、React Hook Form、ECharts |
| 前端测试 | Vitest、Testing Library、jsdom |
| API 合同 | OpenAPI 3.1、Redocly、Hey API、oasdiff 1.28.x |
| 本地部署 | Docker Compose、MySQL 8.4.11、Redis 8.8.2、Nginx |

Taro 4.2.1 的 peer 范围仍声明 React 18，但本项目统一固定 React 19.2.8。这个兼容决定必须由 strict typecheck、Vitest 和 `weapp` 生产构建共同保护；不得仅为消除 peer warning 私自降级 React，也不得添加宽泛的 peer 忽略。

## 4. 总体架构与设计理念

### 4.1 架构原则

- 模块化单体优先：一个后端部署单元、一套主数据库，按业务模块隔离代码。
- API-first：OpenAPI 是 App/Admin 请求路径和 DTO 的唯一可执行合同。
- 服务端权威：价格、优惠、库存、运费、权限和交易状态由服务端计算与校验。
- MySQL 是交易事实来源；Redis 只承担会话、限流、短缓存、令牌和可重建协调状态。
- 默认安全关闭：未知请求拒绝，未知状态拒绝推进，结果未知时查询/对账，不能猜测成功。
- 显式优于隐式：状态机、幂等、事务边界、错误语义、时区和金额单位必须明确。
- 小而专用的抽象优先：使用组合、值对象和窄接口，避免万能基类和跨层工具箱。
- 可观测性内建：所有请求携带 `X-Request-Id`，错误、日志和后续任务可关联。
- 先保证正确性和可证明性，再做缓存、批处理、代码分割等性能优化。

### 4.2 后端依赖方向

每个业务模块保持以下结构：

```text
api -> application -> domain <- infrastructure
```

- `api`：Controller、协议 DTO、鉴权适配；只调用本模块 application。
- `application`：用例编排、事务、幂等和跨模块 Facade；不复制领域判断。
- `domain`：聚合、值对象、状态机、规则和端口；不依赖 Web、MyBatis、Redis 或供应商 SDK。
- `infrastructure`：Mapper、数据库记录和外部 Adapter；实现内层定义的端口。
- 跨模块同步协作只通过窄 Facade；可靠后续动作优先使用领域事件和 outbox。
- 禁止跨模块引用 Mapper、数据库 Record、内部实体或其他模块的 `infrastructure`。

根包固定为 `com.wangyufeng.wechatshop`。

### 4.3 设计模式使用规则

设计模式只服务于已经识别的变化点：

| 模式 | 适用场景 | 禁止用法 |
|---|---|---|
| State/状态机 | 订单、支付、退款、履约、提现等生命周期 | 通用 `setStatus(target)`、无 guard 的字符串更新、每个状态一个无意义 Spring Bean |
| Strategy | 计价、运费、优惠、佣金、风控 | 用策略掩盖固定不变量，简单 `if` 也层层抽象 |
| Adapter | 微信、支付、对象存储、物流、通知 | Domain 直接依赖 SDK DTO 或供应商异常 |
| Factory/Registry | 按明确枚举选择真实存在的策略或 Adapter | 反射类名、字符串魔法、静默选择默认供应商 |
| Pipeline/Chain | 有固定顺序的回调校验、风控或发布校验 | 步骤隐式改共享状态或失败后继续放行 |
| Domain Event + Outbox | 事务提交后的通知、统计和佣金 | 替代必须同事务完成的库存、金额和状态事实 |
| Specification | 复杂且需要组合和解释失败原因的资格规则 | 为单个布尔条件制造对象体系 |
| Facade | 跨模块的最小同步合同 | 暴露 Mapper、数据库模型或万能 Service |

引入模式前必须回答：真实变化点是什么、替代实现是否存在、如何契约测试、增加的间接层是否值得。回答不了时使用直接实现。

## 5. 仓库目录

```text
wechat-shop/
├── backend/                     # Spring Boot 模块化单体
│   ├── .mvn/、mvnw              # 固定 Maven Wrapper
│   └── src/
│       ├── main/java/com/wangyufeng/wechatshop/
│       │   ├── bootstrap/       # 启动、安全与框架装配
│       │   ├── common/          # API 包络、Problem Details、requestId
│       │   ├── infrastructure/  # 全局基础设施边界
│       │   └── <module>/        # api/application/domain/infrastructure
│       ├── main/resources/      # 环境配置和 Flyway 接线
│       └── test/                # MockMvc、Testcontainers、ArchUnit
├── miniprogram/                 # Taro 微信小程序
│   ├── config/                  # Taro dev/prod 构建配置
│   ├── src/pages/               # 小程序页面
│   ├── src/shared/api/          # 唯一请求适配与 Problem 解码
│   ├── src/platform/wechat/     # 微信平台特有能力隔离
│   ├── src/store/               # Zustand 客户端状态
│   └── src/styles/              # SCSS Token 与全局样式
├── admin-web/                   # React 管理台
│   ├── src/app/                 # Provider、Router、错误边界
│   ├── src/layouts/             # 管理台布局
│   ├── src/pages/               # 路由页面
│   ├── src/shared/api/          # Cookie/CSRF/错误解码请求适配
│   ├── src/store/               # Zustand 客户端状态
│   └── src/styles/              # 全局样式和动效约束
├── api-contract/
│   ├── app-v1.yaml              # 小程序 API，生成 App Client
│   ├── admin-v1.yaml            # 管理台 API，生成 Admin Client
│   ├── callback-v1.yaml         # 外部回调合同，不生成前端 Client
│   ├── internal-v1.yaml         # 内部运维合同
│   ├── errors.yaml              # 成功、分页和 Problem Details 公共 Schema
│   ├── bundled/                 # Redocly 生成并纳入版本管理
│   └── generated/               # Hey API 生成客户端 workspace 包
├── deploy/compose.yaml          # 本地四服务编排
├── scripts/                     # 本地与 CI 共用门禁
├── docs/required/               # 产品范围与技术架构
├── docs/design/                 # C00 与 M01～M24 详细设计
└── .github/workflows/ci.yml     # CI 和 Secret 扫描
```

业务模块包括：`auth/user/admin/catalog/inventory/content/cart/checkout/order/payment/fulfillment/refund/media/audit/coupon/review/notification/analytics/affiliate/commission/withdrawal/risk`。M06/M14 归属 `content`，M20/M21 归属 `affiliate`。

`api-contract/generated/*/src/generated/` 和 `api-contract/bundled/` 是生成结果，不得手工编辑。需要变化时先修改源合同或生成配置，再运行生成命令。生成包自己的 `src/index.ts` 是显式导出边界，可以人工维护。

## 6. 开发规范与代码风格

### 6.1 通用规范

- 文件使用 UTF-8、LF、末尾换行；默认 2 空格，Java 使用 4 空格；不保留行尾空白。
- 使用清晰的业务名称，避免 `data/info/handle/process/common/utils` 等无法表达职责的命名。
- 保持函数和类单一职责；优先早返回和小的组合对象，不建立深层继承。
- 注释解释原因、约束和安全边界，不复述代码表面行为。
- 不提交真实 Secret、Cookie、Token、AppSecret、支付私钥、生产域名或个人数据。
- 不直接编辑锁文件或批量改写生成文件；锁文件由 pnpm 命令生成。
- 新增依赖前检查是否已有等价能力、许可证、运行时体积、版本兼容和维护状态，并固定精确版本。
- 保留用户已有和并发修改；开始前执行 `git status --short`，不得重置、覆盖或顺手吸收无关变更。
- 未经用户明确要求，不创建提交、不推送、不打标签、不发布版本。

### 6.2 Java/Spring 规范

- 使用 Java 25 语言级别和 Maven Wrapper，禁止改用系统 Maven 或降低 Enforcer。
- 生产代码使用构造器注入；禁止字段注入和隐藏的静态 Service Locator。
- DTO、值对象和分页结果优先不可变 record/final 类型；集合在边界复制并校验。
- Controller 只做协议转换、鉴权上下文传递和调用 application；不得直接访问 Mapper 或写交易规则。
- 事务边界放在 application；Domain 不使用 Spring MVC/MyBatis/Redis/供应商类型。
- 数据库异常在 Repository/Application 翻译；全局异常处理器不得解析 SQL 文本猜业务错误。
- 金额使用人民币分的 `long/BIGINT`，数量使用整数，时间存 UTC、API 用 ISO-8601。
- 状态改变通过表达业务意图的命令和源状态 + 版本条件更新；禁止通用状态 Setter。
- MyBatis 禁止使用未经白名单控制的 `${}`；所有查询明确所有者和权限边界。
- Flyway 迁移只向前新增；已应用迁移不可修改。本项目尚未占用 V1，除非任务明确要求，不创建业务迁移。
- 普通失败响应统一使用 RFC 9457 和 `ProblemDetailFactory`；认证/授权也必须保持同一合同。

### 6.3 React/TypeScript 规范

- TypeScript 必须保持 `strict`，不得使用隐式 `any`、`@ts-ignore` 或通过关闭规则解决类型问题。
- 默认使用函数组件、Hooks 和组合；只有 React 框架要求的错误边界等场景可使用 class。
- 服务端数据使用 TanStack Query；少量跨页面客户端状态使用 Zustand；组件私有状态优先 `useState/useReducer`。
- 不把 Query 数据复制进 Zustand，不为简单局部状态建立全局 Store。
- App/Admin 页面只能使用生成客户端导出的类型和 SDK；禁止手写业务 API 路径或重复 DTO。
- API 域名、认证、requestId、超时和 Problem Details 解码只能在 `shared/api` 请求层统一处理。
- 样式使用 Token 和 CSS Modules；全局样式保持最小。交互必须支持键盘、语义标签和 `prefers-reduced-motion`。
- 管理台复用 Ant Design 与根级 Provider/Router，不在页面重复创建主题、QueryClient 或 Router。
- 管理台路由集中维护，页面不自行解析权限；未来权限必须由服务端事实和路由边界共同控制。

### 6.4 小程序专项规范

- 不使用浏览器 DOM、Node.js 运行时 API、Next.js、RSC 或仅浏览器可用的组件库。
- 微信专有 API 统一放在 `src/platform/wechat/`，不得散落在业务页面。
- 请求必须复用现有 Axios/Taro 适配层和 8 并发队列；页面不得直接调用 `wx.request`。
- AppSecret、支付私钥和上游管理 Token 永远不得进入小程序代码或构建产物。
- 使用 `touristappid` 只用于本地骨架预览；真机和发布使用环境提供的合法 AppID。

### 6.5 文档同步规范

- 任何非纯文档的开发变动，都必须在同一次任务中同步修改与之直接相关的文档；代码、配置、合同、依赖、目录、脚本、部署或测试流程发生变化而文档不变，视为任务未完成。
- 技术栈或依赖版本变化时，更新本文件、README 和技术架构文档中的对应版本与兼容说明。
- API、公共类型或错误语义变化时，先更新 OpenAPI 源合同，再同步模块设计和调用说明；生成产物不能替代文档更新。
- 业务规则、状态机、数据结构或模块依赖变化时，更新对应 `docs/design/Mxx-*.md`；横切约束变化时更新 `docs/design/C00-横切架构治理.md`。
- 启动命令、环境变量、容器、CI、验证脚本或目录结构变化时，更新 README、本文件及相关运维/架构章节。
- 缺陷修复即使不改变外部合同，也必须在最近的设计文档中记录被恢复的不变量、根因边界或新增回归场景，确保后来者能理解代码为什么这样实现。
- 文档必须描述修改后的真实行为，不能只添加“已更新”记录，也不能用修改文档来掩盖实现与既有需求不一致。

## 7. OpenAPI 与公共合同规范

- 公共前缀固定为 `/api/app/v1`、`/api/admin/v1`、`/api/callback/v1` 和 `/internal`。
- 成功响应为 `ApiResponse<T> { data, requestId }`；分页为外层 ApiResponse 包裹 `PageData<T> { items, total, page, pageSize }`。
- 普通失败为 RFC 9457，扩展 `code/requestId/retryable/errors`，媒体类型为 `application/problem+json`。
- 每个新操作必须有唯一 `operationId`、鉴权、安全响应、请求/响应 Schema 和稳定错误语义。
- 先改 OpenAPI，再运行 `pnpm api:lint && pnpm api:bundle && pnpm api:generate`，最后实现后端和前端。
- 生成后必须检查 `api-contract/bundled` 和 `api-contract/generated` 漂移；禁止页面维护合同副本。
- 破坏字段类型、含义、必填性、错误语义或删除端点时必须通过版本迁移或兼容期，不能绕过 oasdiff。

## 8. 项目启动流程

### 8.1 首次准备

```bash
cp .env.example .env
corepack enable
pnpm install --frozen-lockfile
java -version       # 必须是 25
node --version      # 必须是 24.x
pnpm --version      # 必须是 10.x
```

若本机安装了多个 JDK，显式设置 `JAVA_HOME` 指向 Java 25；不要修改 POM 绕过版本门禁。

### 8.2 分别启动开发服务

基础设施：

```bash
docker compose --env-file .env -f deploy/compose.yaml up -d mysql redis
```

分别使用独立终端启动：

```bash
pnpm dev:backend
pnpm dev:admin
pnpm dev:miniprogram
```

- 后端：`http://127.0.0.1:8080`。
- 管理台开发服务器：`http://127.0.0.1:5173`。
- 后端探针：`/internal/health/liveness` 和 `/internal/health/readiness`。
- 小程序启动后，在微信开发者工具导入仓库中的 `miniprogram/`；`project.config.json` 会将运行目录指向 `dist/`。

当前占位页面没有业务请求，因此只查看管理台或小程序外观时可以不启动后端和基础设施。

### 8.3 使用容器启动完整骨架

```bash
docker compose --env-file .env -f deploy/compose.yaml up --build
```

容器模式下管理台地址为 `http://127.0.0.1:4173`。首次启动应等待 MySQL、Redis 和后端健康检查通过。

## 9. 标准开发流程

1. 执行 `git status --short`，确认并保护已有修改。
2. 阅读本文件、相关需求/设计、目标源文件、现有测试和一个相近实现。
3. 复现问题或把需求转换成可验证的行为，明确根因、事实所有者和依赖边界。
4. 若涉及 App/Admin API，先修改 OpenAPI 并重新生成客户端。
5. 在所属模块实现最小完整改动；保持 `api/application/domain/infrastructure` 依赖方向。
6. 增加能证明根因已修复的代表性测试，至少包含原失败路径和一个邻近/边界路径。
7. 先运行聚焦测试，再运行受影响端的 lint、typecheck、test 和 build。
8. 交付前运行 `pnpm verify`；若环境缺少 Docker，明确标注 Testcontainers 或容器运行验证未执行，不能宣称其通过。
9. 对任何非纯文档变动，同步更新至少一份直接相关的 README、OpenAPI、模块设计、架构或运维文档，并检查所有受影响文档；不得为了代码方便篡改需求含义。
10. 检查 `git diff --check` 和 `git status --short`，确认没有 Secret、构建产物和无关文件。
11. 最终报告必须说明：根因/设计依据、主要修改、验证命令与结果、跳过项或剩余风险。未经授权不提交或发布。

## 10. 测试流程与命令

### 10.1 聚焦测试

后端全部测试：

```bash
cd backend
./mvnw test
```

后端单个测试：

```bash
cd backend
./mvnw -Dtest=RequestIdFilterTest test
```

小程序：

```bash
pnpm --filter @wechat-shop/miniprogram lint
pnpm --filter @wechat-shop/miniprogram typecheck
pnpm --filter @wechat-shop/miniprogram test
pnpm --filter @wechat-shop/miniprogram build
```

管理台：

```bash
pnpm --filter @wechat-shop/admin-web lint
pnpm --filter @wechat-shop/admin-web typecheck
pnpm --filter @wechat-shop/admin-web test
pnpm --filter @wechat-shop/admin-web build
```

合同：

```bash
pnpm api:lint
pnpm api:bundle
pnpm api:generate
pnpm api:breaking
```

### 10.2 全量门禁

```bash
pnpm verify
```

全量门禁包含：

- 五份 OpenAPI lint、bundle、客户端生成、breaking-change 和生成漂移检查。
- Java 25 Enforcer、后端编译、JUnit/MockMvc/Testcontainers/ArchUnit。
- 两端 ESLint、TypeScript strict、Vitest 和生产构建。
- 小程序 `weapp` 构建。
- Docker Compose 配置检查。
- `git diff --check`。

Docker 守护进程未运行时，带 `disabledWithoutDocker` 的 MySQL Testcontainers 测试会跳过。Agent 必须报告跳过数量和原因；CI 应在可用 Docker 环境中执行它。Compose `config` 成功只证明清单语法有效，不证明容器镜像、健康检查和 HTTP 服务已经运行。

### 10.3 测试编写要求

- 测试验证可观察行为和稳定合同，不绑定私有实现细节。
- 修复缺陷必须先让代表性用例失败或证明现有覆盖缺口，再验证修复后通过。
- 后端覆盖正常、校验失败、认证/授权、幂等、并发、回滚和敏感信息不泄露。
- 状态机覆盖全部合法边、非法边、重复、乱序、越权和 CAS 冲突。
- 前端覆盖 Provider/Router 渲染、用户交互、Problem Details 解码和关键错误状态。
- 外部 Adapter 使用端口契约测试；Stub 和真实实现遵守相同时间、金额、幂等和错误分类。
- 不使用只提升覆盖率但没有断言业务效果的测试，也不得用快照掩盖重要语义。
- 新增警告应视为需要解释的问题；不得让警告数量无控制增长。

## 11. 完成定义

一次修改只有同时满足以下条件才算完成：

- 修改落在正确的事实所有层，并解释了根因，不是样例特判或表面兜底。
- 模块边界、API 合同、安全默认值和数据不变量未被破坏。
- 新增或更新了足以防止同类回归的测试。
- 聚焦验证通过，并执行了与风险相称的全量验证。
- 每项非纯文档开发变动都已同步更新直接相关文档，且文档描述与最终实现一致。
- 生成代码、bundle、锁文件和文档与源码一致。
- `git diff --check` 通过，无 Secret、构建产物或无关修改。
- 所有未执行、跳过或依赖外部环境的验证都被明确说明。
