package com.example.wuaiagent.advisor;

import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.client.advisor.api.*;
import reactor.core.publisher.Flux;

public class MyCustomAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    @NotNull
    @Override
    public AdvisedResponse aroundCall(@NotNull AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        // 1. 处理请求（前置处理）
        AdvisedRequest modifiedRequest = processRequest(advisedRequest);

        // 2. 调用链中的下一个Advisor
        AdvisedResponse response = chain.nextAroundCall(modifiedRequest);

        // 3. 处理响应（后置处理）
        return processResponse(response);
    }

    private AdvisedResponse processResponse(AdvisedResponse response) {
        return response;
    }

    private AdvisedRequest processRequest(AdvisedRequest advisedRequest) {
        return advisedRequest;
    }


    @NotNull
    @Override
    public Flux<AdvisedResponse> aroundStream(@NotNull AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {

        // 1. 处理请求
        AdvisedRequest modifiedRequest = processRequest(advisedRequest);

        // 2. 调用链中的下一个Advisor并处理流式响应
        return chain.nextAroundStream(modifiedRequest)
                .map(this::processResponse);
    }


    @NotNull
    @Override
    public String getName() {
        return "老吴自定义的拦截器";
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
