package com.my.EduAgent.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.List;

@Configuration
public class DataLoader {
    @Value("classpath:/docs/공무원수당규정.txt")
    private Resource txtResource;

    private final VectorStore vectorStore;

    public DataLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void load() {
        // pgvector에 이미 데이터 있으면 스킵
        List<Document> existing = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("공무원수당")
                        .topK(1)
                        .build()
        );

        if (!existing.isEmpty()) {
            System.out.println("✅ 이미 임베딩 완료 — 스킵");
            return;
        }

        // 1단계: txt 문서 로드
        TextReader textReader = new TextReader(txtResource);
        List<Document> documents = textReader.get();

        // 2단계: 문서 분할
        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> splitDocuments = splitter.apply(documents);

        // 3단계: 임베딩 후 pgvector에 저장
        vectorStore.add(splitDocuments);
        System.out.println("✅ 임베딩 완료: " + splitDocuments.size() + "개 청크");
    }
}
