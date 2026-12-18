package com.example.wuaiagent;

import org.springframework.ai.autoconfigure.vectorstore.pgvector.PgVectorStoreAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = PgVectorStoreAutoConfiguration.class)
public class WuAiAgentApplication {

    //这是featuRE001分支

    public static void main(String[] args) {
        SpringApplication.run(WuAiAgentApplication.class, args);
    }

}

