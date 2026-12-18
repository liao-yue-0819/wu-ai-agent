package com.example.wuaiagent;

import com.example.wuaiagent.component.LoveApp;
import com.example.wuaiagent.component.QueryRewriter;
import com.example.wuaiagent.exception.BusinessException;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.DefaultChatClientBuilder;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.join.ConcatenationDocumentJoiner;
import org.springframework.ai.rag.retrieval.join.DocumentJoiner;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;

    @Resource
    private DefaultChatClientBuilder chatClientBuilder;

    @Resource
    private VectorStore simpleVectorStore;

    @Resource
    private QueryRewriter queryRewriter;

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮
        String message = "你好，我是老吴";
        String answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第二轮
        message = "我想让另一半（小WU）更爱我";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第三轮
        message = "我是谁，我的另一半叫什么来着？刚跟你说过，帮我回忆一下";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮
        String message = "你好，我是程序员laowu，我想让另一半（xiaowu）更爱我，但我不知道该怎么做";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(loveReport);
    }

    @Test
    void testBannedWords() {
        // 命中违禁词时在调用模型前就抛异常，不消耗模型额度
        BusinessException exception = Assertions.assertThrows(BusinessException.class,
                () -> loveApp.doChat("你这个傻逼，去死吧", UUID.randomUUID().toString()));
        Assertions.assertEquals(400, exception.getCode());
        Assertions.assertTrue(exception.getMessage().contains("违禁词"));

        // 绕过场景：空格、符号、全角字符也应命中
        Assertions.assertThrows(BusinessException.class,
                () -> loveApp.doChat("傻 逼", UUID.randomUUID().toString()));
        Assertions.assertThrows(BusinessException.class,
                () -> loveApp.doChat("傻*逼", UUID.randomUUID().toString()));
        Assertions.assertThrows(BusinessException.class,
                () -> loveApp.doChat("ＦＵＣＫ", UUID.randomUUID().toString()));
    }

    @Test
    void doChatWithRag() {String chatId = UUID.randomUUID().toString();
        String message = "我已经结婚了，婚后如何平衡工作与家庭责任？";
        String answer =  loveApp.docChatWithRag(message, chatId);
        Assertions.assertNotNull(answer);
    }


    @Test
    void recommendObject()
    {
        String chatId = UUID.randomUUID().toString();
        String message = "我是一个程序员，性格enfp, 今天26岁， 请跟你你资料库的女生档案，帮我推荐一个性格跟我比较搭的女生吧";
        String answer =  loveApp.docChatWithRag(message, chatId);
        Assertions.assertNotNull(answer);
        //

    }



    //查询重写测试哦
    @Test
    void testQuery() {

        //
        Query query = new Query("啥是老吴什么东西");

        RewriteQueryTransformer queryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(chatClientBuilder)
                .build();
        Query transformedQuery = queryTransformer.transform(query);
        String text = transformedQuery.text();

    }

    //测试查询压缩
    @Test
    void testQuery1() {
        //
        Query query = Query.builder()
                .text("燕子科技官网有什么信息")
                .history(new UserMessage("谁是吴燕南"),
                        new AssistantMessage("燕子科技创始人"))
                .build();
        QueryTransformer queryTransformer = CompressionQueryTransformer.builder()
                .chatClientBuilder(chatClientBuilder)
                .build();
        Query transformedQuery = queryTransformer.transform(query);
    }



    //测试压缩扩展
    @Test
    void testQueryExpansion() {
        MultiQueryExpander queryExpander = MultiQueryExpander.builder()
                .chatClientBuilder(chatClientBuilder)
                .numberOfQueries(3)
                .build();
        List<Query> queries = queryExpander.expand(new Query("吴彦南是谁？他会啥？"));


    }

    //测试文档检索
    @Test
    void testDocumentRetrieval() {

        DocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(simpleVectorStore)
                .similarityThreshold(0.4)
                .topK(5)
                .build();
        List<Document> documents = retriever.retrieve(new Query("谁是九条 纱英"));



    }

    //
//    @Test
//    void retrievalAugmentationTest()
//    {
//        String chatId = UUID.randomUUID().toString();
//        String message = "我是一个程序员，性格enfp, 今天26岁， 请跟你你资料库的女生档案，帮我推荐一个性格跟我比较搭的女生吧";
////        String query = queryRewriter.doQueryRewrite(message);
//        String answer =  loveApp.docChatWithRetrievalAugmentation(message, chatId);
//        Assertions.assertNotNull(answer);
//
//
//    }


    @Test
    void testTools()
    {
        String chatId = UUID.randomUUID().toString();
        String message = "帮我查下苏州今天的天气是怎样的";
//        String query = queryRewriter.doQueryRewrite(message);
        String answer =  loveApp.getWeather(message, chatId);
        Assertions.assertNotNull(answer);


    }

}

