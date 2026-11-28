package org.routineslim.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class GroqConfig {

    // Groq API 호출에 사용할 WebClient 등록
    @Bean
    public WebClient webClient() {
        return WebClient.builder().build();
    }
}
