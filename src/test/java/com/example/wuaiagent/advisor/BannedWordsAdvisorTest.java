package com.example.wuaiagent.advisor;

import com.example.wuaiagent.exception.BusinessException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 不依赖 Spring 上下文的 BannedWordsAdvisor 单元测试
 */
class BannedWordsAdvisorTest {

    private final BannedWordsAdvisor advisor = new BannedWordsAdvisor();

    private AdvisedRequest request(String userText) {
        return AdvisedRequest.builder()
                .chatModel(Mockito.mock(ChatModel.class))
                .userText(userText)
                .build();
    }

    @Test
    void blocksBannedWords() {
        // 正常命中 + 绕过场景：空格、符号、全角字符
        for (String text : List.of("你这个傻逼，去死吧", "傻 逼", "傻*逼", "ＦＵＣＫ")) {
            AtomicReference<AdvisedRequest> passedToChain = new AtomicReference<>();
            BusinessException exception = Assertions.assertThrows(BusinessException.class,
                    () -> advisor.aroundCall(request(text), req -> {
                        passedToChain.set(req);
                        return null;
                    }), "应命中违禁词: " + text);
            Assertions.assertEquals(400, exception.getCode());
            Assertions.assertTrue(exception.getMessage().contains("违禁词"));
            Assertions.assertNull(passedToChain.get(), "命中违禁词后不应继续调用下一个 Advisor");
        }
    }

    @Test
    void allowsNormalText() {
        AdvisedRequest request = request("你好，我想咨询恋爱问题");
        AdvisedResponse expected = new AdvisedResponse(
                new ChatResponse(List.of(new Generation(new AssistantMessage("你好呀")))), Map.of());

        AdvisedResponse response = advisor.aroundCall(request, req -> expected);

        Assertions.assertSame(expected, response);
    }
}
