# Ktor Sample Api

Ktor Sample Api 是一个使用 **Kotlin** 与 **Ktor** 框架构建的高性能后端样例服务，为物理学家卡片平台提供完整的 RESTful API 和 WebSocket 实时通信能力。项目采用现代化的技术栈，支持身份认证、用户管理、作品征集、社区互动、实时聊天等功能，并提供完整的 OpenAPI 文档和 Docker 容器化部署方案。

## 📋 目录

- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [开发指南](#开发指南)
- [构建与部署](#构建与部署)
- [API 文档](#api-文档)
- [数据库迁移](#数据库迁移)
- [测试](#测试)
- [常见问题](#常见问题)
- [贡献指南](#贡献指南)
- [许可证](#许可证)

## ✨ 功能特性

### 🔐 身份认证系统
- **多种登录方式**
  - 邮箱/手机号 + 密码登录
  - 邮箱/手机号 + 验证码登录
  - 第三方登录（微信、QQ、抖音）
- **安全机制**
  - JWT（JSON Web Token）访问令牌和刷新令牌
  - Bcrypt 密码哈希加密
  - 验证码有效期管理
  - Token 自动清理机制
- **账户管理**
  - 用户注册（邮箱/手机号）
  - 密码重置
  - 绑定/解绑邮箱和手机号
  - 用户登出

### 👤 用户管理
- 获取和更新用户资料
- 用户头像上传和管理
- 用户角色管理（普通用户、管理员等）
- 用户公开信息查询

### 🎨 作品征集系统
- **作品管理**
  - 提交作品（支持标题、描述、标签、附件）
  - 更新已发布的作品
  - 作品审核流程（管理员审核）
  - 作品搜索和筛选
- **互动功能**
  - 点赞/取消点赞
  - 收藏/取消收藏
  - 评分和投票
  - 分享功能
- **评论系统**
  - 作品评论
  - 评论回复（多级回复）
  - 评论点赞
  - 评论删除（作者/管理员）

### 🌐 社区系统
- **帖子管理**
  - 发布社区帖子
  - 更新帖子内容
  - 帖子列表和详情
  - 帖子搜索
- **社区互动**
  - 帖子点赞/收藏
  - 帖子评论和回复
  - 帖子分享
- **内容管理**
  - 附件上传（图片、文档等）
  - 内容审核

### 💬 实时通信
- **好友系统**
  - 发送好友请求
  - 接受/拒绝好友请求
  - 好友列表查询
- **WebSocket 聊天**
  - 实时消息推送
  - 点对点聊天
  - 消息历史记录

### 🔔 通知系统
- 系统通知推送
- 通知查询和筛选
- 标记通知为已读
- 清除已读通知
- 删除通知

### 📁 文件上传
- 用户头像上传
- 作品图片上传
- 社区附件上传
- 图片处理和压缩

### 📊 管理功能
- 作品审核管理
- 内容审核和删除
- 用户管理
- 系统通知发布

## 🛠 技术栈

### 核心框架
- **[Ktor 3.1.2](https://ktor.io/)** - Kotlin 异步服务端框架
- **[Kotlin 2.0.10](https://kotlinlang.org/)** - 主开发语言
- **[Koin 3.5.6](https://insert-koin.io/)** - 轻量级依赖注入框架

### 数据存储
- **[Exposed 0.53.0](https://github.com/JetBrains/Exposed)** - Kotlin SQL 框架
- **[PostgreSQL](https://www.postgresql.org/)** - 关系型数据库
- **[HikariCP 5.1.0](https://github.com/brettwooldridge/HikariCP)** - 高性能 JDBC 连接池

### 缓存与消息队列
- **[Redis (Lettuce 6.3.1)](https://redis.io/)** - 内存数据库，用于缓存和会话存储
- **[Apache Kafka 3.7.1](https://kafka.apache.org/)** - 分布式消息队列
- **[Ehcache 3.10.8](https://www.ehcache.org/)** - Java 缓存框架

### 数据库迁移
- **[Liquibase 4.29.1](https://www.liquibase.org/)** - 数据库版本控制和迁移工具

### 安全与认证
- **[Bcrypt 0.10.2](https://github.com/patrickfav/bcrypt)** - 密码哈希加密
- **JWT** - JSON Web Token 认证

### 第三方服务集成
- 邮件服务 - 邮件发送（可配置）
- 短信服务 - 短信验证码发送（可配置）

### 文档与工具
- **[OpenAPI Tools 5.1.0](https://github.com/smiley4/ktor-openapi)** - OpenAPI 文档生成
- **[Swagger UI 4.1.6](https://swagger.io/tools/swagger-ui/)** - API 交互式文档界面

### 图像处理
- **[Scrimage 4.1.1](https://github.com/sksamuel/scrimage)** - 图像处理和操作

### 其他工具
- **[Dotenv Kotlin 6.5.1](https://github.com/cdimascio/dotenv-kotlin)** - 环境变量管理
- **[Kotlinx Coroutines 1.8.0](https://github.com/Kotlin/kotlinx.coroutines)** - 协程支持
- **[Logback 1.5.18](https://logback.qos.ch/)** - 日志框架

### 部署
- **Docker** - 容器化部署
- **Docker Compose** - 多容器编排

## 📁 项目结构

```
ktor-sample-api/
├── src/main/
│   ├── kotlin/com/example/
│   │   ├── Application.kt              # 应用程序入口和依赖注入配置
│   │   ├── models/                     # 数据模型
│   │   │   ├── databaseTableModels/    # 数据库表模型
│   │   │   │   ├── auth/               # 认证相关表
│   │   │   │   │   ├── authToken/      # Token 表
│   │   │   │   │   └── verification/   # 验证码表
│   │   │   │   ├── collection/         # 作品征集相关表
│   │   │   │   │   ├── interaction/    # 互动关系表（点赞、收藏等）
│   │   │   │   │   ├── Attachments.kt  # 附件表
│   │   │   │   │   ├── Categories.kt   # 分类表
│   │   │   │   │   ├── Reviews.kt      # 审核表
│   │   │   │   │   ├── Tags.kt         # 标签表
│   │   │   │   │   └── Works.kt        # 作品表
│   │   │   │   ├── community/          # 社区相关表
│   │   │   │   │   ├── interaction/    # 社区互动表
│   │   │   │   │   └── post/           # 帖子相关表
│   │   │   │   └── common/             # 通用表
│   │   │   │       ├── Notifications.kt # 通知表
│   │   │   │       ├── SocialLogins.kt  # 第三方登录表
│   │   │   │       └── Users.kt         # 用户表
│   │   │   └── transmissionModels/     # 传输模型（DTO）
│   │   │       ├── auth/               # 认证相关 DTO
│   │   │       ├── collection/         # 作品征集相关 DTO
│   │   │       ├── community/          # 社区相关 DTO
│   │   │       ├── notification/       # 通知相关 DTO
│   │   │       └── user/               # 用户相关 DTO
│   │   ├── routes/                      # API 路由定义
│   │   │   ├── authRoutes.kt           # 认证路由
│   │   │   ├── userRoutes.kt           # 用户路由
│   │   │   ├── collectionRoutes.kt     # 作品征集路由
│   │   │   ├── communityRoutes.kt      # 社区路由
│   │   │   ├── chatRoutes.kt           # 聊天路由
│   │   │   ├── notificationRoutes.kt   # 通知路由
│   │   │   ├── uploadRoutes.kt         # 文件上传路由
│   │   │   └── utils/                  # 路由工具类
│   │   │       ├── getAuthenticatedUserId.kt # 获取认证用户 ID
│   │   │       └── WebSocketManager.kt      # WebSocket 管理器
│   │   ├── services/                    # 业务服务层
│   │   │   ├── dataAccessServices/     # 数据访问服务
│   │   │   │   ├── auth/               # 认证服务
│   │   │   │   ├── collection/         # 作品征集服务
│   │   │   │   ├── community/          # 社区服务
│   │   │   │   └── common/             # 通用服务
│   │   │   ├── resourceUploadService/  # 资源上传服务
│   │   │   ├── runtimeService/         # 运行时服务（清理任务等）
│   │   │   └── thirdPartyProviderServices/ # 第三方服务集成
│   │   │       ├── AliyunEmailService.kt   # 邮件服务
│   │   │       └── AliyunSmsService.kt     # 短信服务
│   │   ├── repositories/               # 数据仓库层（Repository 模式）
│   │   │   ├── auth/                    # 认证相关仓库
│   │   │   ├── collection/              # 作品征集相关仓库
│   │   │   ├── community/               # 社区相关仓库
│   │   │   ├── notification/            # 通知相关仓库
│   │   │   └── common/                  # 通用仓库
│   │   ├── pluginsConfigure/           # Ktor 插件配置
│   │   │   ├── AutoHeadResponseConfig.kt      # 自动 HEAD 响应配置
│   │   │   ├── CallLoggingConfig.kt          # 调用日志配置
│   │   │   ├── ConfigureOpenApi.kt           # OpenAPI 配置
│   │   │   ├── ConfigureSocialAuth.kt        # 第三方认证配置
│   │   │   ├── ContentNegotiationConfig.kt   # 内容协商配置
│   │   │   ├── DoubleReceiveConfig.kt        # 双重接收配置
│   │   │   ├── RateLimitConfig.kt            # 请求限流配置
│   │   │   ├── StatusPagesConfig.kt         # 状态页面配置
│   │   │   ├── WebSocketsConfig.kt          # WebSocket 配置
│   │   │   └── XHttpMethodOverrideConfig.kt  # HTTP 方法覆盖配置
│   │   └── utils/                        # 工具类
│   │       ├── database/                 # 数据库工具
│   │       │   ├── DatabaseConfig.kt     # 数据库配置
│   │       │   └── DatabaseTables.kt     # 数据库表定义
│   │       ├── etc/                      # 其他工具
│   │       │   ├── DotenvLoader.kt       # 环境变量加载器
│   │       │   ├── Env.kt                # 环境变量工具
│   │       │   └── HashUtil.kt           # 哈希工具
│   │       └── serializer/               # 序列化器
│   │           ├── AttachmentTypeSerializer.kt
│   │           ├── InstantSerializer.kt
│   │           ├── LocalDateSerializer.kt
│   │           ├── LocalDateTimeSerializer.kt
│   │           ├── SingletonMapSerializer.kt
│   │           └── UUIDSerializer.kt
│   └── resources/
│       ├── application.conf             # Ktor 应用配置
│       ├── logback.xml                  # Logback 日志配置
│       └── error*.html                  # 错误页面模板
├── docs/                                 # 文档目录
│   ├── README.md                        # API 接口详细说明
│   └── openapi.json                     # OpenAPI 规范文件
├── gradle/                              # Gradle Wrapper
├── build.gradle.kts                     # Gradle 构建脚本
├── gradle.properties                    # Gradle 属性配置（依赖版本）
├── settings.gradle.kts                  # Gradle 设置
├── docker-compose.yml                   # Docker Compose 配置
├── Dockerfile                           # Docker 镜像构建文件
└── README.md                            # 项目说明文档（本文件）
```

## 🔧 环境要求

### 必需环境
- **JDK 17+** （推荐 JDK 23）
- **Gradle 8.x+** （项目包含 Gradle Wrapper，无需单独安装）
- **PostgreSQL 12+**
- **Docker** 和 **Docker Compose**（用于容器化部署）

### 可选环境（用于生产环境）
- **Redis 6+** （用于缓存和会话存储）
- **Apache Kafka** （用于消息队列）

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd ktor-sample-api
```

### 2. 配置环境变量

在项目根目录创建 `.env` 文件，配置必要的环境变量：

```bash
# ============================================
# 必需配置（应用启动必须）
# ============================================

# 数据库配置
JDBC_URL=jdbc:postgresql://localhost:5432/physicists_card
DB_USER=postgres
DB_PASSWORD=<YOUR_DB_PASSWORD>

# JWT 配置
JWT_SECRET=<YOUR_JWT_SECRET_MIN_32_CHARS>
JWT_ISSUER=physicists-card-server
JWT_ACCESS_TOKEN_VALIDITY_MS=3600000
JWT_REFRESH_TOKEN_VALIDITY_MS=2592000000

# ============================================
# 可选配置（根据功能需求启用）
# ============================================

# JWT Realm（可选，如果使用）
# JWT_REALM=physicists-card

# 第三方登录配置（可选）
WECHAT_CLIENT_ID=<YOUR_WECHAT_CLIENT_ID>
WECHAT_CLIENT_SECRET=<YOUR_WECHAT_CLIENT_SECRET>
QQ_CLIENT_ID=<YOUR_QQ_CLIENT_ID>
QQ_CLIENT_SECRET=<YOUR_QQ_CLIENT_SECRET>
DOUYIN_CLIENT_ID=<YOUR_DOUYIN_CLIENT_ID>
DOUYIN_CLIENT_SECRET=<YOUR_DOUYIN_CLIENT_SECRET>

# Redis 配置（可选，用于缓存和会话存储）
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=<YOUR_REDIS_PASSWORD>

# Kafka 配置（可选，用于消息队列）
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
```

**配置说明：**
- `<YOUR_*>` 表示需要替换为实际值的占位符
- 以 `#` 开头的行表示注释或可选配置
- 必需配置项如果缺失会导致应用启动失败
- 可选配置项如果不设置，相关功能将不可用

**快速生成 JWT_SECRET：**
```bash
# Linux/macOS
openssl rand -base64 32

# Windows PowerShell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))

# 或使用在线工具生成随机字符串（至少32个字符）
```

> ⚠️ **安全提示**: 
> - 请勿将包含真实敏感信息的 `.env` 文件提交到版本控制系统
> - 确保 `.env` 文件已添加到 `.gitignore` 中
> - 可以使用 `.env.example` 文件作为模板（不包含真实值）
> - 生产环境建议使用密钥管理服务（如 AWS Secrets Manager、HashiCorp Vault）

### 3. 启动数据库

使用 Docker Compose 启动 PostgreSQL：

```bash
docker compose up -d
```

这将启动一个 PostgreSQL 容器，数据库名称为 `physicists_card`。

### 4. 运行数据库迁移

项目使用 Liquibase 进行数据库迁移。首次运行前需要执行迁移：

```bash
# 确保数据库已创建
# 迁移脚本会在应用启动时自动执行（如果配置了 Liquibase）
```

### 5. 运行应用

#### 方式一：使用 Gradle 直接运行

```bash
# Windows
gradlew.bat run

# Linux/macOS
./gradlew run
```

#### 方式二：构建后运行 JAR

```bash
# 构建项目
./gradlew build

# 运行 JAR（Windows 使用 gradlew.bat）
java -jar build/libs/ktor-physicists-card-server-all.jar
```

应用将在 `http://localhost:8080` 启动。

### 6. 验证安装

访问以下 URL 验证服务是否正常运行：

- **API 文档（Swagger UI）**: http://localhost:8080/swagger-ui
- **OpenAPI JSON**: http://localhost:8080/swagger/openapi.json
- **健康检查**: http://localhost:8080/ （如果配置了健康检查端点）

## ⚙️ 配置说明

### ⚠️ 安全注意事项

在配置环境变量时，请务必注意以下安全事项：

1. **保护敏感信息**
   - 所有包含密码、密钥、令牌的配置项都是敏感信息
   - 请使用强密码和随机生成的密钥
   - 不要在代码、日志或公开文档中暴露真实值

2. **版本控制**
   - 确保 `.env` 文件已添加到 `.gitignore`
   - 不要将包含真实敏感信息的配置文件提交到版本控制系统
   - 可以使用 `.env.example` 文件作为模板（不包含真实值）

3. **生产环境**
   - 使用环境变量管理系统（如 Kubernetes Secrets、AWS Secrets Manager）
   - 定期轮换密钥和密码
   - 限制访问权限，仅授权人员可查看敏感配置

### 环境变量详解

#### 数据库配置
- `JDBC_URL`: PostgreSQL 数据库连接 URL
  - 格式：`jdbc:postgresql://host:port/database`
  - 示例：`jdbc:postgresql://localhost:5432/physicists_card`
- `DB_USER`: 数据库用户名
- `DB_PASSWORD`: 数据库密码（敏感信息，请妥善保管）

#### JWT 配置
- `JWT_SECRET`: JWT 签名密钥（敏感信息，至少 32 个字符，建议使用强随机字符串）
- `JWT_ISSUER`: JWT 发行者标识
- `JWT_REALM`: JWT Realm（可选，用于第三方认证）
- `JWT_ACCESS_TOKEN_VALIDITY_MS`: 访问令牌有效期（毫秒），默认 1 小时（3600000）
- `JWT_REFRESH_TOKEN_VALIDITY_MS`: 刷新令牌有效期（毫秒），默认 30 天（2592000000）

#### 第三方登录配置
- `WECHAT_CLIENT_ID` / `WECHAT_CLIENT_SECRET`: 微信开放平台应用 ID 和密钥（敏感信息）
- `QQ_CLIENT_ID` / `QQ_CLIENT_SECRET`: QQ 开放平台应用 ID 和密钥（敏感信息）
- `DOUYIN_CLIENT_ID` / `DOUYIN_CLIENT_SECRET`: 抖音开放平台应用 ID 和密钥（敏感信息）

#### Redis 配置（可选）
- `REDIS_HOST`: Redis 服务器地址
- `REDIS_PORT`: Redis 端口（默认 6379）
- `REDIS_PASSWORD`: Redis 密码（敏感信息，如果设置了请妥善保管）

#### Kafka 配置（可选）
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka 服务器地址（格式：host:port）

### 应用配置

`src/main/resources/application.conf` 文件包含 Ktor 应用的基本配置：

```hocon
ktor {
  deployment {
    port = 8080
    port = ${?PORT}  # 可通过环境变量 PORT 覆盖
  }
  application {
    modules = [ com.example.ApplicationKt.module ]
  }
}
```

端口可以通过环境变量 `PORT` 进行覆盖。

## 💻 开发指南

### 代码结构说明

项目采用分层架构：

1. **Routes 层** (`routes/`): 定义 API 端点，处理 HTTP 请求和响应
2. **Services 层** (`services/`): 业务逻辑处理
3. **Repositories 层** (`repositories/`): 数据访问抽象
4. **Models 层** (`models/`): 数据模型定义

### 添加新功能

1. **定义数据模型**
   - 在 `models/databaseTableModels/` 中定义数据库表
   - 在 `models/transmissionModels/` 中定义 DTO

2. **创建 Repository**
   - 在 `repositories/` 中创建接口和实现

3. **创建 Service**
   - 在 `services/dataAccessServices/` 中实现业务逻辑

4. **定义路由**
   - 在 `routes/` 中创建路由文件
   - 在 `Application.kt` 中注册路由

5. **配置插件**（如需要）
   - 在 `pluginsConfigure/` 中添加插件配置

### 代码风格

- 遵循 Kotlin 官方编码规范
- 使用 4 个空格缩进
- 类名使用 PascalCase
- 函数和变量名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE

### 日志记录

项目使用 Logback 进行日志记录。日志配置位于 `src/main/resources/logback.xml`。

日志级别：
- `DEBUG`: 详细的调试信息
- `INFO`: 一般信息
- `WARN`: 警告信息
- `ERROR`: 错误信息

## 🏗 构建与部署

### 本地构建

```bash
# 清理并构建
./gradlew clean build

# 跳过测试构建
./gradlew build -x test

# 构建可执行 JAR
./gradlew shadowJar
```

构建产物位于 `build/libs/` 目录。

### Docker 部署

#### 1. 构建 Docker 镜像

```bash
# 先构建项目
./gradlew build

# 构建 Docker 镜像
docker build -t physicistscard-server:latest .
```

#### 2. 运行容器

```bash
# 使用环境变量文件运行
docker run --env-file .env -p 8080:8080 physicistscard-server:latest

# 或直接传递环境变量（不推荐，建议使用 --env-file）
# 注意：以下示例仅展示格式，实际使用时请替换所有 <YOUR_*> 占位符
docker run \
  -e JDBC_URL=jdbc:postgresql://host.docker.internal:5432/physicists_card \
  -e DB_USER=postgres \
  -e DB_PASSWORD=<YOUR_DB_PASSWORD> \
  -e JWT_SECRET=<YOUR_JWT_SECRET> \
  -e JWT_ISSUER=physicists-card-server \
  -e JWT_ACCESS_TOKEN_VALIDITY_MS=3600000 \
  -e JWT_REFRESH_TOKEN_VALIDITY_MS=2592000000 \
  -p 8080:8080 \
  physicistscard-server:latest
```

#### 3. 使用 Docker Compose（推荐）

创建 `docker-compose.prod.yml`：

```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "8080:8080"
    env_file:
      - .env
    depends_on:
      - postgres
    restart: unless-stopped

  postgres:
    image: postgres:latest
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: ${DB_PASSWORD}  # 从 .env 文件读取，请确保已配置
      POSTGRES_DB: physicists_card
    volumes:
      - pg_data:/var/lib/postgresql/data
    restart: unless-stopped

volumes:
  pg_data:
```

运行：

```bash
docker compose -f docker-compose.prod.yml up -d
```

### 生产环境部署建议

1. **使用反向代理**
   - 推荐使用 Nginx 或 Traefik 作为反向代理
   - 配置 SSL/TLS 证书（HTTPS）

2. **数据库优化**
   - 使用连接池（已配置 HikariCP）
   - 定期备份数据库
   - 监控数据库性能

3. **缓存策略**
   - 配置 Redis 用于缓存热点数据
   - 使用 Ehcache 进行本地缓存

4. **监控和日志**
   - 配置日志聚合（如 ELK Stack）
   - 设置应用监控（如 Prometheus + Grafana）
   - 配置告警机制

5. **安全建议**
   - 使用强密码和密钥
   - 定期更新依赖包
   - 配置防火墙规则
   - 启用 HTTPS
   - 实施请求限流（已配置）

## 📚 API 文档

### Swagger UI

启动应用后，访问 http://localhost:8080/swagger-ui 查看交互式 API 文档。

### OpenAPI 规范

OpenAPI 规范文件位于 `docs/openapi.json`，可以通过以下方式获取：

```bash
# 通过 API
curl http://localhost:8080/swagger/openapi.json

# 或直接查看文件
cat docs/openapi.json
```

### API 接口说明

详细的 API 接口说明文档位于 `docs/README.md`，包含：

- 登录认证接口
- 作品征集系统接口
- 社区系统接口
- 通知系统接口
- 好友通信接口
- 用户信息接口

### API 认证

大部分 API 需要 JWT 认证。在请求头中添加：

```
Authorization: Bearer <access_token>
```

获取访问令牌：

1. 通过登录接口获取 `accessToken` 和 `refreshToken`
2. 使用 `accessToken` 访问受保护的 API
3. 当 `accessToken` 过期时，使用 `refreshToken` 刷新令牌

## 🗄 数据库迁移

项目使用 Liquibase 进行数据库版本控制。迁移脚本应位于 `src/main/resources/db/changelog/` 目录。

### 创建迁移脚本

```bash
# 生成变更日志
liquibase generateChangeLog
```

### 执行迁移

迁移通常在应用启动时自动执行。也可以手动执行：

```bash
liquibase update
```

### 回滚迁移

```bash
liquibase rollback <tag>
```

## 🧪 测试

### 运行测试

```bash
# 运行所有测试
./gradlew test

# 运行特定测试类
./gradlew test --tests "com.example.SomeTest"

# 查看测试报告
# 报告位于 build/reports/tests/test/index.html
```

### 测试覆盖率

```bash
# 生成测试覆盖率报告
./gradlew test jacocoTestReport
```

## ❓ 常见问题

### Q: 如何重置数据库？

A: 停止应用，删除数据库，然后重新启动应用（会自动执行迁移）。

```bash
# 使用 Docker Compose
docker compose down -v
docker compose up -d
```

### Q: JWT Token 过期怎么办？

A: 使用刷新令牌接口 `/user/refresh-token` 获取新的访问令牌。

### Q: 如何修改端口？

A: 设置环境变量 `PORT` 或修改 `application.conf` 文件。

### Q: 验证码发送失败？

A: 检查第三方服务配置是否正确，确保账户有足够的余额和权限。

### Q: WebSocket 连接失败？

A: 确保客户端使用正确的 WebSocket URL 格式：`ws://localhost:8080/chat?userId=xxx&userId=yyy`

### Q: 数据库连接失败？

A: 
1. 检查数据库是否运行：`docker ps`
2. 验证 `JDBC_URL`、`DB_USER`、`DB_PASSWORD` 配置（注意：密码是敏感信息，请确保正确配置但不要泄露）
3. 检查网络连接和防火墙设置

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. **Fork 项目**
2. **创建功能分支**
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **提交更改**
   ```bash
   git commit -m "Add: 描述你的更改"
   ```
4. **推送到分支**
   ```bash
   git push origin feature/your-feature-name
   ```
5. **创建 Pull Request**

### 提交规范

提交信息应遵循以下格式：

```
<type>: <subject>

<body>

<footer>
```

类型（type）：
- `Add`: 新功能
- `Fix`: 修复 bug
- `Update`: 更新功能
- `Remove`: 删除功能
- `Refactor`: 重构代码
- `Docs`: 文档更新
- `Style`: 代码格式调整
- `Test`: 测试相关
- `Chore`: 构建/工具相关

### 代码审查

所有 Pull Request 都需要经过代码审查。请确保：

- 代码符合项目规范
- 添加了必要的测试
- 更新了相关文档
- 通过了所有 CI 检查

## 📄 许可证

本项目暂无指定协议，默认保留所有权利。

## 📞 联系方式

如有问题或建议，请通过以下方式联系：

- 提交 Issue: [GitHub Issues](https://github.com/iammm0/issues)
- 发送邮件: wisewater5419@gmial.com

## 🙏 致谢

感谢所有为本项目做出贡献的开发者和用户！

---

**最后更新**: 2025-11-26
