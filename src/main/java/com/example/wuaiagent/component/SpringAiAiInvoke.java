package com.example.wuaiagent.component;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.CommandLineRunner;


// 取消注释即可在 SpringBoot 项目启动时执行
//@Component
public class SpringAiAiInvoke implements CommandLineRunner {

    @Resource
    private ChatModel dashscopeChatModel;

    @Override
    public void run(String... args) {
//        AssistantMessage output = dashscopeChatModel.call(new Prompt("你好，我是老吴"))
//                .getResult()
//                .getOutput();
//        System.out.println(output.getText());
        ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem("你是恋爱大师")
//                .defaultAdvisors(
//                       new MessageChatMemoryAdvisor(null)
//                )
                .build();
        String response = chatClient.prompt().
                advisors(advisor -> advisor
                                //指定会话记忆的·id
                                .param("chat_memory_conversation_id", "678")
                               //指定会话记忆的返回结果数量
                                .param("chat_memory_reponse_size", 10)


                ).
                user("你好").call().content();
        System.out.println(response);
    }
}

