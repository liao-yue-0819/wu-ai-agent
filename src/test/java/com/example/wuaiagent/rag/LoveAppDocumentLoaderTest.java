//package com.example.wuaiagent.rag;
//
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//import org.springframework.ai.document.Document;
//import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
//
//import java.util.List;
//
///**
// * 验证女生档案文档能被 classpath:document/*.md 加载，并按水平线切成独立档案分片。
// * 不依赖 Spring 上下文，避免数据库与外部服务影响。
// */
//class LoveAppDocumentLoaderTest {
//
//    @Test
//    void girlProfileDocumentShouldBeSplitIntoIndependentChunks() {
//        LoveAppDocumentLoader loader = new LoveAppDocumentLoader(new PathMatchingResourcePatternResolver());
//        List<Document> documents = loader.loadMarkdowns();
//
//        List<Document> girlDocs = documents.stream()
//                .filter(doc -> "女生档案 - 二次元篇.md".equals(doc.getMetadata().get("filename")))
//                .toList();
//
//        // 资料库说明（简介、推荐方法、速览表）+ 10 位女生档案；reader 会去掉 Markdown 标记
//        List<Document> profiles = girlDocs.stream()
//                .filter(doc -> doc.getText().contains("档案编号：G-"))
//                .toList();
//        Assertions.assertEquals(10, profiles.size());
//
//        for (Document profile : profiles) {
//            String text = profile.getText();
//            Assertions.assertTrue(text.contains("MBTI"), "档案应包含 MBTI 字段");
//            Assertions.assertTrue(text.contains("价值观细节"), "档案应包含价值观细节");
//            Assertions.assertTrue(text.contains("推荐匹配提示"), "档案应包含推荐匹配提示");
//            Assertions.assertTrue(text.contains("姓名"), "档案应包含姓名字段");
//        }
//    }
//}
