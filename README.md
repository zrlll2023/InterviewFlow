# InterviewFlow 后端服务

AI 驱动的智能求职模拟与面经管理平台 — 后端 API 服务。

## 技术栈

| 组件        | 技术                                                                 |
| ----------- | -------------------------------------------------------------------- |
| 基础框架    | Spring Boot 3.2.5 / Java 17                                         |
| ORM         | MyBatis-Plus 3.5.5                                                   |
| 数据库      | MySQL 8.0 + (utf8mb4)                                                |
| AI 客户端   | OkHttp 4.12（支持同步/SSE 流式）                                     |
| PDF 解析    | Apache PDFBox 3.0                                                     |
| 认证授权    | JWT (jjwt 0.12.5) + Spring Security Crypto（BCrypt）                 |
| API 文档    | Knife4j 4.4 (Swagger 3 / OpenAPI 3)                                  |
| JSON 处理   | Fastjson2 2.0.47 + Jackson                                           |
| 构建工具    | Maven                                                                |
| 部署        | Docker (Alpine JDK 17)                                               |

## 快速开始

### 前置条件

- JDK 17+
- Maven 3.8+
- MySQL 8.0+

### 数据库初始化

```sql
-- 执行项目根目录的 SQL 脚本
source sql/init.sql;
```

脚本自动创建 `interview_flow` 库及所有表：`tb_user`、`tb_resume`、`tb_experience`、`tb_interview_session`、`tb_interview_message`、`tb_interview_report`、`tb_jd_match_history`。

### 配置

编辑 `src/main/resources/application.yml`：

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/interview_flow?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: root

ai:
  default-timeout: 120       # AI 接口超时（秒）
  max-chat-rounds: 8         # 单次面试最大回合数

jwt:
  secret: YourSecretKey      # JWT 签名密钥，生产环境请替换
  expiration: 86400000       # Token 过期时间（毫秒，默认 24h）
```

### 运行

```bash
# 编译
mvn clean package -DskipTests

# 运行
java -jar target/backend-0.0.1-SNAPSHOT.jar

# 或使用 Maven 插件
mvn spring-boot:run
```

启动后访问：
- API 首页 → http://localhost:8080/doc.html

## 项目结构

```
backend/
├── Dockerfile
├── pom.xml
├── sql/
│   └── init.sql              # 数据库初始化脚本
└── src/
    └── main/
        ├── java/com/interviewflow/
        │   ├── InterviewFlowApplication.java    # 启动入口
        │   ├── common/
        │   │   ├── Result.java                  # 统一 API 响应封装
        │   │   ├── BusinessException.java        # 业务异常
        │   │   └── GlobalExceptionHandler.java   # 全局异常处理
        │   ├── config/
        │   │   ├── CorsConfig.java               # CORS 跨域配置
        │   │   ├── WebMvcConfig.java             # 拦截器注册
        │   │   ├── JwtUtil.java                  # JWT 工具类
        │   │   ├── JwtAuthenticationFilter.java  # JWT 认证过滤器
        │   │   ├── UserContext.java              # 线程级用户上下文
        │   │   ├── AiConfigHolder.java           # 线程级 AI 配置
        │   │   ├── AiConfigInterceptor.java      # AI 配置请求拦截器
        │   │   ├── Knife4jConfig.java            # API 文档配置
        │   │   └── RedisConfig.java              # Redis 占位（已移除）
        │   ├── controller/
        │   │   ├── AuthController.java           # 登录/注册
        │   │   ├── ResumeController.java         # 简历 CRUD + PDF 解析
        │   │   ├── ExperienceController.java     # 面经知识库 CRUD
        │   │   ├── InterviewController.java      # 模拟面试（开始/对话/结束/SSE）
        │   │   ├── JdMatchController.java        # JD 智能匹配
        │   │   ├── JdMatchHistoryController.java # 匹配历史 CRUD
        │   │   ├── ReportController.java         # 面试复盘报告
        │   │   └── AiController.java             # AI 连接测试/健康检查
        │   ├── dto/                              # 请求/响应 DTO
        │   ├── entity/                           # MyBatis-Plus 实体
        │   ├── mapper/                           # MyBatis-Plus Mapper
        │   └── service/
        │       ├── UserService.java              # 用户认证
        │       ├── ResumeService.java            # 简历管理
        │       ├── ExperienceService.java        # 面经管理
        │       ├── PdfParseService.java          # PDF 解析（含 AI 增强）
        │       ├── InterviewService.java         # 面试核心逻辑
        │       ├── InterviewContextService.java  # 面试上下文管理（内存缓存）
        │       ├── AiClientService.java          # AI API 客户端（同步/SSE）
        │       ├── PromptTemplateService.java    # Prompt 模板管理
        │       ├── ReportService.java            # 报告查询
        │       ├── ReportGeneratorService.java   # 报告异步生成
        │       └── JdMatchHistoryService.java    # 匹配历史管理
        └── resources/
            └── application.yml                   # 应用配置
```

## API 文档

启动后访问 `http://localhost:8080/doc.html` (Knife4j) 查看完整 API 文档，所有端点以 `/api` 前缀。

### 认证

| 方法   | 路径              | 说明         | 认证 |
| ------ | ----------------- | ------------ | ---- |
| POST   | /api/auth/login   | 用户登录     | 否   |
| POST   | /api/auth/register| 用户注册     | 否   |
| GET    | /api/health       | 健康检查     | 否   |

其他接口均需在 Header 携带 `Authorization: Bearer <token>`。

### 核心接口

| 方法   | 路径                              | 说明                           |
| ------ | --------------------------------- | ------------------------------ |
| GET    | /api/resumes                      | 简历列表                       |
| POST   | /api/resumes                      | 创建简历                       |
| POST   | /api/resumes/parse-pdf            | PDF 简历解析                   |
| GET    | /api/experiences                  | 面经列表                       |
| POST   | /api/experiences                  | 创建面经                       |
| POST   | /api/interviews/start             | 开始模拟面试                   |
| POST   | /api/interviews/chat              | 面试对话（同步）               |
| POST   | /api/interviews/chat/stream       | 面试对话（SSE 流式）           |
| POST   | /api/interviews/finish            | 结束面试                       |
| GET    | /api/interviews/reports           | 报告列表                       |
| GET    | /api/interviews/report/{sessionId}| 报告详情                       |
| POST   | /api/jd/match                     | JD 匹配分析                    |
| GET    | /api/jd/history                   | 匹配历史列表                   |
| POST   | /api/ai/test-connection           | AI 服务连接测试                |

### AI 配置传递

AI 配置（API Key、Base URL、Model）通过请求头传递，由 `AiConfigInterceptor` 解析到 `AiConfigHolder` 线程上下文，供 `AiClientService` 使用：

- `X-AI-Key` — API Key
- `X-AI-Base-Url` — Base URL
- `X-AI-Model` — 模型名称

## 核心功能说明

### 1. 模拟面试

- 支持小厂/中厂/大厂三档难度，各有不同面试风格 Prompt
- 面试上下文以 `ConcurrentHashMap` 内存缓存，面试结束时异步持久化到 MySQL
- 支持 SSE 流式对话（`/chat/stream`）
- 面试结束后异步调用 AI 生成复盘报告

### 2. JD 智能匹配

- AI 分析简历与岗位 JD 的匹配度，生成评分、短板、优势、优化建议
- 匹配结果自动保存到 `tb_jd_match_history`，支持历史查看、编辑、删除

### 3. PDF 简历解析

- 使用 PDFBox 提取文本，对提取内容不足的返回扫描件提示
- 提取到足够文本后，调用 AI 结构化整理为 Markdown 格式

### 4. 用户认证

- JWT Token 认证，`JwtAuthenticationFilter` 解析 Token 并设置 `UserContext`
- `UserContext.requireUserId()` 在需要登录校验的地方统一抛出异常

## 架构亮点

- **无外部缓存依赖**：Redis 已移除，自用场景下面试上下文使用 `ConcurrentHashMap` + `CopyOnWriteArrayList` 内存缓存，面试结束时持久化到 MySQL
- **线程安全配置**：AI 配置使用 `ThreadLocal`（`AiConfigHolder`）存储，避免多用户并发冲突
- **异步报告生成**：使用 `@Async` 异步生成面试复盘报告，不阻塞对话流程
- **统一响应格式**：所有 API 返回 `Result<T>` 结构（code / message / data）
- **全局异常处理**：`@RestControllerAdvice` 统一捕获业务异常、参数校验异常、系统异常

## Docker 部署

```bash
# 1. 编译
mvn clean package -DskipTests

# 2. 构建镜像
docker build -t interviewflow-backend .

# 3. 运行（需先启动 MySQL 并执行 init.sql）
docker run -d -p 8080:8080 --name interviewflow-backend \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/interview_flow?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  interviewflow-backend
```
