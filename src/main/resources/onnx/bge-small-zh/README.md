# 本地向量嵌入模型文件

此目录需要放置 BGE-small-zh-v1.5 的 ONNX 模型文件：

- `model.onnx` —— ONNX 模型权重
- `tokenizer.json` —— HuggingFace 分词器配置

## 生成方式（推荐）

用 `optimum-cli` 导出（需要 Python）：

```bash
pip install optimum onnx onnxruntime sentence-transformers
optimum-cli export onnx --model BAAI/bge-small-zh-v1.5 onnx-output-folder
```

将导出的 `model.onnx` 和 `tokenizer.json` 复制到本目录即可。

> 注意：
> - `application.properties` 中的 `spring.ai.embedding.transformer.onnx.modelOutputName`
>   需与导出模型的输出节点名一致（常见为 `last_hidden_state` 或 `token_embeddings`）。
> - 若启动时报 "Supplied array is ragged"，说明分词器未开启 padding，可在
>   `AiConfig#embeddingModel()` 中通过 `setTokenizerOptions(Map.of("padding", "true"))` 调整（已默认开启）。

## 参考文档
https://springdoc.cn/spring-ai/api/embeddings/onnx.html