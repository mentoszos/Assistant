# Campus-Oracle 后端

校园数字孪生助理后端，基于《技术架构设计文档》与《需求文档》搭建。

## 技术栈

- **Java 17** / **Spring Boot 3.3.x**
- **Spring AI**：VectorStore、LLM 调用、RAG
- **协议层**：MCP 封装场馆预约 REST API
- **数据库**：**PostgreSQL**（关系型 + **PgVector** 向量库同一实例）
- **ORM**：**MyBatis-Plus**
- **解析**：Apache PDFBox（PDF 转分片）

## 模块概览

| 模块 | 说明 |
|------|------|
| `knowledge` | 知识注入（众包情报）、RAG 检索、出处展示 |
| `mcp` | 场馆 MCP 客户端：list_venues / check_availability / create_booking |
| `agent` | Agent 控制器：场馆列表、余位、预约 REST |
| `chat` | 对话：普通问答 + SSE 流式（检索过程实时展示） |
| `parser` | PDF 解析（办事指南分片） |
| `crawler` | 官网公告定时爬虫（动态 RAG） |
| `entity` / `mapper` | 预约记录等实体与 MyBatis-Plus Mapper |

## 环境要求

- JDK 17+
- Maven 3.8+
- **PostgreSQL**（需启用扩展：`vector`、`hstore`、`uuid-ossp`，可用 `pgvector/pgvector` 镜像）
- 可选：OpenAI API Key

## 配置

- `application.yml`：PostgreSQL 数据源、Spring AI（OpenAI / PgVector）、MyBatis-Plus、爬虫 cron、场馆 API 基地址。
- 环境变量示例：`OPENAI_API_KEY`、`PG_HOST`、`PG_PORT`、`PG_USER`、`PG_PASSWORD`、`VENUE_API_BASE_URL`。
- 首次运行会执行 `schema.sql` 创建 `booking_record` 表；PgVector 表由 Spring AI 按配置初始化。

## 构建与运行

```bash
# 编译（若父 POM 无法解析，请检查 Maven 仓库与 settings.xml，或删除本地损坏的 .lock 文件后重试）
mvn clean compile

# 运行
mvn spring-boot:run

# 或指定 profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## 主要 API

- `POST /api/chat/ask` — 普通 RAG 问答（JSON）
- `GET /api/chat/stream?question=xxx` — SSE 流式问答
- `POST /api/knowledge/inject` — 众包情报注入
- `GET /api/agent/venue/list` — 场馆列表
- `GET /api/agent/venue/availability` — 余位查询
- `POST /api/agent/venue/book` — 预约下单

## 后续可做

- 接入真实场馆预约 API 与 MCP Server 实现
- 完善官网爬虫（WebClient/Jsoup + 公告解析）
- 办事指南 PDF 批量导入与标题分片策略
- Spring AI Advisors / 自定义任务循环实现自然语言预约 Agent
