# rag-springai-demo

基于 [rag-demo](../rag-demo) 改造的 **RAG 手机导购聊天应用**，将底层 AI 框架由 **LangChain4j** 迁移为 **Spring AI**，其余功能保持一致。

## 一、技术栈

| 组件 | 原 rag-demo | 本项目 |
| --- | --- | --- |
| AI 框架 | LangChain4j 1.10.0-beta18 | Spring AI 1.0.6 |
| Spring Boot | 3.2.12 | 3.5.14 |
| 聊天模型 | DeepSeek / 千问（OpenAI 兼容端点） | 不变 |
| 向量嵌入 | langchain4j 内置 BGE-small-zh ONNX | Spring AI `TransformersEmbeddingModel`（本地 ONNX） |
| RAG 检索 | `EmbeddingStoreContentRetriever` | `QuestionAnswerAdvisor` + `SimpleVectorStore` |
| 对话记忆 | `ChatMemoryStore` + `MessageWindowChatMemory` | `ChatMemory` + `MessageWindowChatMemory` |
| 工具调用 | langchain4j `@Tool` | Spring AI `@Tool` / `@ToolParam` |
| 文档解析 | `ApachePoiDocumentParser` | `TikaDocumentReader` |
| 存储 | MongoDB | 不变 |

## 二、langchain4j → Spring AI 映射关系

| 原实现（langchain4j） | 新实现（Spring AI） |
| --- | --- |
| `AiServices.builder(FluxChatService.class)` 接口代理 | `ChatClient` 流式调用 |
| `@SystemMessage` / `@MemoryId` / `@UserMessage` | `.defaultSystem(...)` / `.advisors(advisorParam(chatId))` / `.user(...)` |
| `StreamingChatModel`（OpenAiStreamingChatModel） | `StreamingChatModel`（OpenAiChatModel） |
| `ContentRetriever`（EmbeddingStoreContentRetriever） | `QuestionAnswerAdvisor` |
| `InMemoryEmbeddingStore` | `SimpleVectorStore` |
| `BgeSmallZhV15EmbeddingModel` | `TransformersEmbeddingModel` |
| `EmbeddingStoreIngestor` + `DocumentSplitters.recursive(300,50)` + `ApachePoiDocumentParser` | `TikaDocumentReader` + `TokenTextSplitter` + `vectorStore.add(...)` |
| `ChatMemoryStore`（自定义） | `ChatMemory`（自定义 `CustomChatMemoryStore`） |
| `ChatModelListener` | `SimpleLoggerAdvisor` |
| `ChatMessageType.USER / AI` | `MessageType.USER / ASSISTANT` |
| `dev.langchain4j.internal.Json` | Lombok `@Data` 的 `toString()` |

## 三、核心代码结构

```
com.example.demo.springai
├── annotation/BeanType            # 策略注解（同原版）
├── component/
│   ├── ChatModelComponent         # 按 AiType 选择 StreamingChatModel
│   ├── CustomChatMemoryStore      # 自定义对话记忆（实现 ChatMemory）
│   └── VectorStoreComponent       # docx 解析 + 切分 + 向量化入库
├── config/
│   ├── AiConfig                   # ChatMemory / EmbeddingModel / VectorStore / QuestionAnswerAdvisor
│   ├── AiModelConfig              # DeepSeek、千问 StreamingChatModel Bean
│   ├── CorsConfig                 # CORS（同原版）
│   └── ListenerConfig             # SimpleLoggerAdvisor（请求/响应日志）
├── controller/AIController        # REST 接口（同原版）
├── entity/                        # ChatItem / ChatMessage / User（同原版，MessageType 替换）
├── enums/AiTypeEnum               # 模型枚举（同原版）
├── factory/AiServiceFactory       # 按 AiType 构建 ChatClient
├── operator/                      # 策略模式（同原版）
├── pojo/QueryVo                   # 请求体（同原版）
├── service/
│   ├── AiService                  # 策略分发 + 消息落库（同原版逻辑）
│   ├── ChatItemService            # 会话 CRUD（同原版）
│   ├── ChatMessageService         # 消息 CRUD（同原版）
│   └── ai/FluxChatService         # 基于 ChatClient 的流式对话
└── tools/PhonePriceTool           # 工具调用（@Tool 注解替换）
```

## 四、本地 ONNX 向量模型（重要）

本项目沿用「本地嵌入、无需额外 API Key」的思路，但 Spring AI 没有内置 BGE 模型，**需要自行提供模型文件**：

1. 用 `optimum-cli` 导出 BGE-small-zh-v1.5：

   ```bash
   pip install optimum onnx onnxruntime sentence-transformers
   optimum-cli export onnx --model BAAI/bge-small-zh-v1.5 onnx-output-folder
   ```

2. 将 `model.onnx` 与 `tokenizer.json` 放入：

   ```
   src/main/resources/onnx/bge-small-zh/
   ```

3. 若模型输出节点名不同，调整 `application.properties` 中
   `spring.ai.embedding.transformer.onnx.modelOutputName`。

> 详情见 `src/main/resources/onnx/bge-small-zh/README.md`。

## 五、运行

- 需要 **JDK 17+**（推荐 21）与 **MongoDB**（默认 `mongodb://localhost:27017/ai`）。
- 配置环境变量：`deepseek.api-key`、`qianwen.api-key`。

```bash
./gradlew bootRun
```

应用启动后访问 `src/main/resources/H5/chat.html`（或直接打开该文件）即可使用聊天界面。

## 六、接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/ai/streamChat` | 流式聊天（SSE） |
| GET | `/ai/chatItems` | 会话列表 |
| POST | `/ai/chatItem` | 新建会话 |
| PUT | `/ai/chatItem` | 重命名会话 |
| DELETE | `/ai/chatItem/{chatId}` | 删除会话 |
| GET | `/ai/chatMessages?chatId=` | 会话消息 |

## 七、与原版的行为差异说明

1. **Spring Boot 版本**：3.2.12 → 3.5.14（Spring AI 1.0.x 对 Boot 3.5 的兼容基线）。
2. **向量嵌入**：由 langchain4j 内置 ONNX 模型改为 Spring AI `TransformersEmbeddingModel`，需手动放置模型文件（见第四节）。
3. **文本切分**：由「300 字符 / 50 重叠」的字符切分改为 `TokenTextSplitter`（默认 800 token），如需按字符切分可自行替换 `TextSplitter` 实现。
4. **超时**：原 langchain4j 显式设置 120s，本项目使用 Spring AI 默认值，如遇长响应超时可在 `OpenAiApi.builder()` 上追加 `readTimeout(...)`。
5. **日志**：`ChatModelListener` 由 `SimpleLoggerAdvisor` 替代。
