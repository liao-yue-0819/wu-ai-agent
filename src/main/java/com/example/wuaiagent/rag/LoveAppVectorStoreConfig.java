package com.example.wuaiagent.rag;

import com.example.wuaiagent.component.MyKeyWordEnricher;
import com.example.wuaiagent.component.MyTokenTextSplitter;
import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class LoveAppVectorStoreConfig {

//    @Resource
//    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Resource
    private MyTokenTextSplitter myTokenTextSplitter;

    @Resource
    private MyKeyWordEnricher myKeywordEnricher;

    @Bean
    VectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel)
                .build();
        // 加载文档
//        List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
        //自主切分
//        List<Document> splitDocuments = myTokenTextSplitter.splitCustomized(documents);
        //自动补充关键词的元信息
//        List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(splitDocuments);
//        simpleVectorStore.add(enrichedDocuments);
        return simpleVectorStore;
    }
}

