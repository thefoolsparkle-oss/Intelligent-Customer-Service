# Demo3 练习 — 多模态智能客服

基于微商城项目，实现 AI 智能客服功能，对接 SiliconFlow API 提供多模态对话能力。

## 技术栈

- **后端**: Spring Boot 3 + MyBatis-Plus + MySQL（数据库名 `demo3`）
- **前端**: Vue 3 (Composition API) + Vite + Vant + Axios
- **AI 服务**: SiliconFlow（兼容 OpenAI 协议）

## 启动方式

```bash
# 1. 导入数据库
mysql -u root -p < shop.sql

# 2. 启动后端
cd backend && mvn spring-boot:run

# 3. 启动前端
cd frontend && npm install && npm run dev
```

## 任务概览

### 必做：基础 AI 配置

1. **后端** — 实现 `AiConfigServiceImpl` 的所有 `get/set` 方法：
   - 优先读写 `shop_ai_config` 表
   - 数据库无值时回退 `application.yml` 的默认值
   - 调用方：`AdminAiConfigController`（已写好，无需修改）

2. **前端** — 实现 `Setting.vue` 的 AI 配置功能：
   - `loadAiConfig` — 加载配置到表单
   - `handleSave` — 保存配置到后端
   - `handleTest` — 测试 AI 连接
   - `handleClear` — 清除 API Key

### 必做：智能客服对话

1. **后端** — 实现 `AiServiceImpl.chatStream()`：
   - 创建/加载会话 → 保存用户消息 → 构建 prompt → 调用 `/chat/completions` → SSE 输出 → 保存助手消息
   - 支持图片输入（`imageBase64` 参数）

2. **前端** — `Chat.vue` 的 `streamChat` 已提供基础 SSE 解析，可直接使用

### 三选一增强

#### A. 工具调用与 RAG

|文件|任务|
|---|---|
|`EmbeddingService.embed`|调用 `/embeddings` 将文本转为向量|
|`RagService.retrieve`|向量检索 + cosine similarity 取 topK|
|`RagService.rebuildEmbeddings`|为知识库条目生成 embedding 向量|
|`KnowledgeServiceImpl.rebuildEmbeddings`|委托 RagService 重算 embedding|
|`AiServiceImpl.chatStream`|tool_calls 循环 + search_goods 函数|

#### B. 文生图与视觉识别

|文件|任务|
|---|---|
|`VisionService.analyze`|调用视觉模型 `/chat/completions` 分析图片|
|`AiServiceImpl.generateImage`|调用 `/images/generations` 生成图片|
|`Chat.vue.uploadImage`|图片选择 → Base64 → 发送识别或生成请求|

#### C. 语音识别与意图识别

|文件|任务|
|---|---|
|`AsrService.transcribe`|调用 `/audio/transcriptions` 将音频转文字|
|`Chat.vue.showVoiceMenu`|语音上传 → 识别 → 填充输入框|

## 提示

- 所有 TODO 标记为 `TODO(demo3)`、`TODO(demo3-A)`、`TODO(demo3-B)`、`TODO(demo3-C)`
- 方法签名、接口、实体类、Mapper 均已提供，**不要修改**
- `ShopProperties.Ai` 包含所有 SiliconFlow 配置字段（baseUrl/apiKey/各模型名）
- SiliconFlow API 文档见 `docs/siliconflow-api.md`
