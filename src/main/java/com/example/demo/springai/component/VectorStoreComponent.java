package com.example.demo.springai.component;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class VectorStoreComponent {
    @Autowired
    private VectorStore vectorStore;
    @Autowired
    private ResourceLoader resourceLoader;

    @PostConstruct
    public void initVectorStore() throws Exception {
        log.info("initVectorStore begin");
        iniVectorStore();
        log.info("initVectorStore end");
    }

    private void iniVectorStore() throws Exception {
        Resource resource = resourceLoader.getResource("classpath:embedding/阿里云百炼系列手机产品介绍.docx");

        // 解析 docx -> 文本
        TikaDocumentReader documentReader = new TikaDocumentReader(resource);
        List<Document> documents = documentReader.get();
        log.info("initVectorStore text:{}", documents);

        // 文本分割
        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> splitDocuments = splitter.apply(documents);

        // 向量化入库
        vectorStore.add(splitDocuments);
    }
}
