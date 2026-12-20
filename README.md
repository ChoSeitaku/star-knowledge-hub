# KMP 知识管理平台（RuoYi 版）

基于 RuoYi 3.9.2 的 Java 多模块知识管理平台。项目在 RuoYi 原有后台能力之上，增加了自定义知识模块 `kmp-choseitaku`（包名 `com.choseitaku.kmp`），用于管理知识组、知识单元、文档导入、FAQ、直接问答、查询日志和问题簇等知识中台业务。

当前自定义模块处于早期阶段：**知识组接口已实现**，其余实体、DTO 和业务常量已经定义，但对应的业务实现尚未完成。

## 项目截图

以下为知识中台相关界面截图。

| 知识组管理 | 知识单元管理 |
| --- | --- |
| ![知识组管理](知识组管理.png) | ![知识单元管理](知识单元管理.png) |

| 知识权限管理 | 知识导入 |
| --- | --- |
| ![知识权限管理](知识权限管理.png) | ![知识导入](知识导入.png) |

| 知识查询 | 问题管理 |
| --- | --- |
| ![知识查询](知识查询.png) | ![问题管理](问题管理.png) |

| 知识缺失 | 知识看板 |
| --- | --- |
| ![知识缺失](知识缺失.png) | ![知识看板](看板.png) |

## 功能现状

### 已实现能力

**RuoYi 基础能力**

- 登录认证、验证码、JWT 令牌
- 用户、角色、菜单、部门、岗位、字典、参数、通知管理
- 操作日志、登录日志、在线用户
- 定时任务（Quartz）
- 代码生成器
- 接口文档（SpringDoc / Swagger）

**自定义知识模块**

| 能力 | 状态 |
| --- | --- |
| 知识组分页查询（按名称模糊过滤、创建时间倒序） | 已实现 |
| 新增知识组（支持默认组切换） | 已实现 |
| 知识单元、切片管理 | 仅定义实体/DTO |
| PDF/文档导入任务与轮询 | 仅定义实体/DTO/常量 |
| FAQ 访问日志与搜索 | 仅定义实体/DTO/配置 |
| 直接知识问答、查询日志与会话 | 仅定义实体/DTO/常量 |
| 问题簇检测、问答匹配与向量化 | 仅定义实体/DTO/常量/配置 |
| 知识看板统计（Redis Stream） | 仅定义配置与常量 |

### 已定义的领域对象

- **8 个实体**：知识组、知识单元、知识导入任务、FAQ 日志、查询日志、查询会话、问题簇、问题簇检测任务
- **12 组 DTO**：切片、外部知识任务、FAQ、反馈、查询日志、问题簇语义结果、Qwen Embedding/Rerank 等
- **6 组常量**：导入状态、查询回答类型与反馈、问题簇状态、知识看板、检测任务、知识单元校验

这些对象说明项目规划了“知识组 → 知识单元/切片 → 文档导入 → FAQ/问答 → 查询日志 → 问题簇与看板”的完整知识中台链路，但需要继续补齐 Controller、Service 和 Mapper。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 语言与构建 | Java 17、Maven 3.9+ |
| 基础框架 | RuoYi 3.9.2、Spring Boot 3.5.14 |
| 持久层 | MyBatis、MyBatis-Plus 3.5.17、PageHelper |
| 数据库 | MySQL 8+ |
| 缓存 | Redis |
| 认证 | JWT |
| 定时任务 | Quartz |
| 接口文档 | SpringDoc / Swagger UI |
| AI 接入 | Spring AI 1.1.8（OpenAI-compatible） |
| 向量检索 | Milvus 2.4、Qwen Embedding / Rerank |
| 全文检索 | Elasticsearch 8 |
| 文件存储 | MinIO |

## 模块结构

| 模块 | 说明 |
| --- | --- |
| `ruoyi-admin` | Web 启动入口、系统管理接口、全局配置 |
| `ruoyi-framework` | 安全认证、数据源、Redis、拦截器、JWT 等框架能力 |
| `ruoyi-system` | 系统管理业务 |
| `ruoyi-common` | 通用工具、注解、异常、统一响应、分页 |
| `ruoyi-quartz` | 定时任务 |
| `ruoyi-generator` | 代码生成 |
| `kmp-choseitaku` | 自定义知识管理模块（包 `com.choseitaku.kmp`） |

### kmp-choseitaku 模块

```text
kmp-choseitaku/
├── pom.xml
└── src/main/java/com/choseitaku/kmp/
    ├── config/       # MyBatis-Plus 配置、Mapper 扫描、分页插件
    ├── constant/     # 知识导入、查询、问题簇、看板等常量
    ├── controller/   # 知识组控制器
    ├── dto/          # 外部接口契约模型
    ├── entity/       # 知识领域实体
    ├── mapper/       # MyBatis-Plus Mapper
    └── service/      # 知识组服务
```

## 环境要求

- JDK 17
- Maven 3.9+
- MySQL 8+
- Redis（RuoYi 登录、缓存等功能依赖）
- 可选：Milvus、Elasticsearch、MinIO（用于后续知识单元、问题簇、文档导入能力）

## 快速开始

### 1. 准备数据库

在 MySQL 中创建数据库（默认库名 `kmp`）：

```sql
CREATE DATABASE IF NOT EXISTS kmp
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

> 仓库中未包含 SQL 初始化脚本。首次运行需要准备 RuoYi 系统表（`sys_*` 等）以及知识模块相关表（`kmp_*`）。知识模块表名可从 `com.choseitaku.kmp.entity` 下的实体注解中查到。

### 2. 修改配置

数据库配置位于 [ruoyi-admin/src/main/resources/application-druid.yml](ruoyi-admin/src/main/resources/application-druid.yml)，按本机环境修改：

- MySQL 地址、用户名、密码
- 数据库名（默认 `kmp`）

主配置位于 [ruoyi-admin/src/main/resources/application.yml](ruoyi-admin/src/main/resources/application.yml)：

- `server.port`：默认 `8080`
- `spring.data.redis.*`：Redis 连接
- `token.secret`、`token.expireTime`：JWT 配置
- `spring.ai.openai.*`：OpenAI-compatible 模型配置（默认指向 DashScope）
- `kmp.*`：MinIO、外部知识切片服务、Elasticsearch、Milvus、Qwen Embedding/Rerank、知识导入、问题簇检测等配置

模型和向量服务密钥通过环境变量注入：

| 环境变量 | 用途 |
| --- | --- |
| `OPENAI_API_KEY` | Spring AI 模型 API Key |
| `OPENAI_BASE_URL` | Spring AI OpenAI-compatible 地址（可选） |
| `DASHSCOPE_API_KEY` | 千问 Embedding / Rerank API Key |
| `DASHSCOPE_API_BASE_URL` | 千问 API 地址（可选） |
| `KMP_MILVUS_HOST` / `KMP_MILVUS_PORT` | Milvus 地址 |
| `KMP_MILVUS_USERNAME` / `KMP_MILVUS_PASSWORD` | Milvus 账号 |

> 配置文件里的数据库和 Redis 连接信息是开发环境默认值，部署前请改为环境变量或本机配置，避免把真实凭据提交到版本库。

### 3. 编译项目

在项目根目录执行：

```bash
# 仅编译
mvn clean compile -DskipTests

# 或打包
mvn clean package -DskipTests
```

打包产物：

```text
ruoyi-admin/target/ruoyi-admin.jar
```

### 4. 启动服务

方式一：直接运行 JAR

```bash
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

方式二：使用脚本

```bash
# Windows
bin\run.bat
# 或交互式管理脚本
ry.bat

# Linux
./ry.sh
```

方式三：在 IDE 中运行 `ruoyi-admin` 模块的 `com.ruoyi.RuoYiApplication`。

### 5. 访问地址

| 入口 | 地址 |
| --- | --- |
| 后端服务 | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Druid 监控 | http://localhost:8080/druid/ |

登录接口为 `POST /login`（需要验证码，验证码接口为 `/captchaImage`），登录成功后使用返回的 Token 访问受保护接口。

## 接口说明

### 知识组接口

接口前缀：`/kmp/knowledgeGroup`，需要携带登录 Token：

```http
Authorization: Bearer <token>
```

#### 分页查询知识组

```http
GET /kmp/knowledgeGroup/list?pageNum=1&pageSize=10&knowledgeGroupName=商品
```

参数：

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `pageNum` | Long | 页码，必填 |
| `pageSize` | Long | 每页条数，必填 |
| `knowledgeGroupName` | String | 知识组名称模糊查询，可选 |

响应为 `TableDataInfo`：

```json
{
  "total": 1,
  "rows": [
    {
      "id": 1,
      "knowledgeGroupName": "商品知识",
      "knowledgeGroupDesc": "商品相关规则",
      "isDefault": 1,
      "createUserId": 1,
      "createTime": "2026-12-20 12:30:00",
      "updateUserId": 1,
      "updateTime": "2026-12-20 12:30:00",
      "isDeleted": 0
    }
  ],
  "code": 200,
  "msg": "查询成功"
}
```

查询结果按 `createTime` 倒序排列，并过滤逻辑删除的数据。

#### 新增知识组

```http
POST /kmp/knowledgeGroup
Content-Type: application/json
Authorization: Bearer <token>

{
  "knowledgeGroupName": "商品知识",
  "knowledgeGroupDesc": "商品相关规则",
  "isDefault": 1
}
```

请求字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `knowledgeGroupName` | String | 是 | 知识组名称，最长 100 字符 |
| `knowledgeGroupDesc` | String | 否 | 知识组说明，最长 500 字符 |
| `isDefault` | Integer | 是 | 是否默认：0-否，1-是 |

响应为 `AjaxResult`：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 1
}
```

新增行为：

- 创建人 ID 由当前登录用户自动写入
- `isDefault=1` 时，系统会将其他未删除的知识组置为非默认组
- 支持逻辑删除（`isDeleted`）

### 其他接口

RuoYi 自带的系统管理、监控、定时任务、代码生成接口均在各自的 Controller 中提供，可通过 Swagger 查看。自定义模块的 Swagger 分组名称为“智能体中台”，扫描包为 `com.choseitaku.kmp.controller`。

## 数据表

实体对应的数据表：

| 表名 | 说明 |
| --- | --- |
| `kmp_knowledge_group` | 知识组 |
| `kmp_knowledge_unit` | 知识单元（外部文档、原文件、SHA-256、切片数等） |
| `kmp_knowledge_import_task` | 知识导入任务 |
| `kmp_knowledge_faq_log` | FAQ 成功访问日志 |
| `kmp_knowledge_query_log` | 直接知识查询日志 |
| `kmp_knowledge_query_session` | 知识查询会话 |
| `kmp_knowledge_question_cluster` | 问题簇 |
| `kmp_knowledge_question_cluster_check_task` | 问题簇检测批次 |

> 部分查询日志字段（如 `rewrittenQuery`、`clusterCheckStatus`、`questionClusterId`）在原实体注释中标注为“数据库表里没有这个字段”，启用相关功能前需要先同步数据库表结构。

## 开发说明

- 项目已统一使用 `choseitaku` 命名：Maven 模块为 `kmp-choseitaku`，Java 包为 `com.choseitaku.kmp`，日志配置、Swagger 扫描和定时任务白名单均已同步
- 新增 Controller 时放在 `com.choseitaku.kmp.controller` 下；新增实体/Mapper/Service 分别放在对应子包
- MyBatis-Plus 分页插件在 `MyBatisPlusConfig` 中注册，Mapper 扫描包为 `com.choseitaku.kmp.mapper`
- 接口返回统一使用 RuoYi 的 `AjaxResult` / `TableDataInfo`、`BaseController` 分页与用户身份能力
- 当前仓库没有单元测试；修改后可执行 `mvn clean compile -DskipTests` 验证编译
- 参考文档：[doc/若依环境使用手册.docx](doc/若依环境使用手册.docx)

## 后续工作

1. 补齐知识单元、切片、导入任务的 Controller / Service / Mapper
2. 接入外部知识切片服务与 MinIO，实现文档解析、切片和建档
3. 实现 FAQ 查询、直接问答、查询日志与用户反馈
4. 实现问题簇检测、Qwen Embedding/Rerank 与 Milvus 向量存储
5. 接入 Redis Stream 实现知识看板日志的异步聚合
6. 为自定义模块补充初始化 SQL 和单元测试

## 许可证

本项目基于 RuoYi 3.9.2，遵循 MIT 许可，详见 [LICENSE](LICENSE)。
