package com.example.wuaiagent.advisor;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.dfa.WordTree;
import com.example.wuaiagent.common.ErrorCode;
import com.example.wuaiagent.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.model.MessageAggregator;
import reactor.core.publisher.Flux;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Slf4j
public class BannedWordsAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    /**
     * 违禁词词树（DFA），类加载时从 classpath:banned-words.txt 加载一次，之后只读，线程安全
     */
    private static final WordTree WORD_TREE = new WordTree();

    static {
        try (InputStream is = BannedWordsAdvisor.class.getResourceAsStream("/banned-words.txt")) {
            if (is == null) {
                throw new IllegalStateException("违禁词库文件 banned-words.txt 不存在");
            }
            List<String> words;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                words = reader.lines()
                        .map(String::trim)
                        .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                        .toList();
            }
            WORD_TREE.addWords(words);
            log.info("违禁词库加载完成，共 {} 个词", words.size());
        } catch (IOException e) {
            throw new IllegalStateException("加载违禁词库失败", e);
        }
    }

    //非流式处理
    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        advisedRequest = this.before(advisedRequest);
        AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);
        this.observeAfter(advisedResponse);
        return advisedResponse;
    }

    //流式处理
    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
       advisedRequest =  this.before(advisedRequest);
        Flux<AdvisedResponse> advisedResponseFlux = chain.nextAroundStream(advisedRequest);
        return (new MessageAggregator()).aggregateAdvisedResponse(advisedResponseFlux,this::observeAfter);
    }

    @NotNull
    @Override
    public String getName() {
        return  "违禁词拦截器";
    }


    @Override
    public int getOrder() {
        return 0;
    }

    private AdvisedRequest before(AdvisedRequest advisedRequest){
        String userText = advisedRequest.userText();
        if (StrUtil.isBlank(userText)) {
            return advisedRequest;
        }
        // 去干扰：全角转半角、转小写、去掉空白/标点/符号，防止“傻 逼”“傻*逼”这类绕过
        String normalized = Convert.toDBC(userText)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[\\s\\p{P}\\p{S}]", "");
        List<String> foundWords = WORD_TREE.matchAll(normalized);
        if (!foundWords.isEmpty()) {
            // 只记录日志，不回显给用户，避免被用来探测词库
            log.warn("用户输入命中违禁词: {}", foundWords);
            throw new BusinessException(ErrorCode.PARAMS_ERROR.getCode(), "输入包含违禁词，请修改后重试");
        }
        return advisedRequest;
    }

    private void observeAfter(AdvisedResponse advisedResponse){
    }
}
