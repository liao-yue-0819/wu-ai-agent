package com.example.wuaiagent.component;

import com.example.wuaiagent.advisor.BannedWordsAdvisor;
import com.example.wuaiagent.advisor.MyLoggerAdvisor;
import com.example.wuaiagent.chatmemory.FileBasedChatMemory;
import com.example.wuaiagent.factory.LoveAppRagCustomAdvisorFactory;
import com.example.wuaiagent.tools.WeatherTools;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

// 取消注释即可在 SpringBoot 项目启动时执行
@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    @Resource
    private VectorStore simpleVectorStore;




//    @Resource
//    private Advisor loveAppRagCloudAdvisor;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。"
            + "当用户提供了自身条件（年龄、MBTI、职业、性格、价值观、兴趣爱好等）并请求推荐对象时，" +
            "必须使用知识库中的女生档案进行匹配：即使用户信息不完整，也要先基于已知信息推荐 1-3 位最合适的女生" +
            "（标注姓名与档案编号），再逐一说明匹配点、可能的磨合点、相处建议和首次约会建议，" +
            "最后简要说明补充哪些信息可以让匹配更准确；不要以信息不足为由拒绝推荐或只反问问题；" +
            "不要编造档案中不存在的信息，也不要一次性罗列全部女生。";

//    public LoveApp(ChatModel dashscopeChatModel){
//        ChatMemory chatMemory = new InMemoryChatMemory();
//        chatClient = ChatClient.builder(dashscopeChatModel)
//                .defaultSystem(SYSTEM_PROMPT)
//                .defaultAdvisors(
//                        new MessageChatMemoryAdvisor(chatMemory),
//                        //自定义日志增强器
//                        new MyLoggerAdvisor()
//                )
//                .build();
//    }


    public LoveApp(ChatModel dashscopeChatModel) {
        // 初始化基于文件的对话记忆
        String fileDir = System.getProperty("user.dir") + "/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(chatMemory)
                        // 违禁词拦截
//                        new BannedWordsAdvisor()
                        ,
                        new MyLoggerAdvisor()
                )
//                .defaultTools(new WeatherTools())
                .build();
    }


    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec
                        .param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 1)
                )
                .call()
                .chatResponse();
        String text = chatResponse.getResult().getOutput().getText();
        log.info("text:{}", text);
        return text;
    }

    public record LoveReport(String title, String content, List<String> suggestions) {

    }

    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient.prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果，标题为（用户名）的恋爱报告，内容为建议列表")
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport:{}", loveReport);
        return loveReport;
    }

    public String docChatWithRag(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec
                        .param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10)
                )
                //开启日志， 便于观察效果
                .advisors(new MyLoggerAdvisor())
                //应用知识库回答：女生存档按档案分片，topK 需要足够大才能召回候选人
//                .advisors(new QuestionAnswerAdvisor(simpleVectorStore,
//                        SearchRequest.builder()
//                                .topK(30)
//                                .similarityThreshold(0.0)
//                                .build()))
                //基于建造者模式设置更细的参数
                .advisors(
                        QuestionAnswerAdvisor
                                .builder(simpleVectorStore)
                                .searchRequest(SearchRequest.builder()
                                        .similarityThreshold(0.4d)
                                        .topK(6)
                                        .build())
                                .build()
                )
                                //应用增强检索服务（云知识库服务）
//                .advisors(loveAppRagCloudAdvisor)
                                .call()
                                .chatResponse();
        String text = chatResponse.getResult().getOutput().getText();
        log.info("text:{}", text);
        return text;
    }

    //查询增强方法
    public String docChatWithRetrievalAugmentation(String message, String chatId) {
//        RetrievalAugmentationAdvisor  retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
//                .queryTransformers(RewriteQueryTransformer.builder()
//                        .chatClientBuilder(chatClient.mutate())
//                        .build())
//                .documentRetriever(VectorStoreDocumentRetriever.builder()
//                        .similarityThreshold(0.4)
//                        .vectorStore(simpleVectorStore)
//                        .build())
//                .build();
        String content = chatClient.prompt()
                .advisors(LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(simpleVectorStore, "女生档案 - 二次元篇."))
                .user(message)
                .call()
                .content();
        return content;
    }


    public String getWeather(String message, String chatId) {
        String content = chatClient.prompt()
                .tools(new WeatherTools())
                .user(message)
                .call()
                .content();
        return content;
    }


}

