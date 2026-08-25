package com.rikkeipay.config;

import io.langfuse.client.LangfuseClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangfuseConfig {

    private final LangfuseProperties properties;

    public LangfuseConfig(LangfuseProperties properties) {
        this.properties = properties;
    }

    @Bean
    public LangfuseClient langfuseClient() {
        // Khoi tao SDK client an toan su dung cau hinh tu properties file
        return new LangfuseClient(
            properties.getPublicKey(),
            properties.getSecretKey(),
            properties.getHost()
        );
    }
}