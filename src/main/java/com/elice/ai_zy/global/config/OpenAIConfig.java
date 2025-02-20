package com.elice.ai_zy.global.config;

import com.elice.ai_zy.ai.command.AIChatCommandFactory;
import com.elice.ai_zy.ai.command.CreateTodoCommand;
import com.elice.ai_zy.ai.command.SummaryProceedingsCommand;
import com.elice.ai_zy.ai.service.AIChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Configuration
public class OpenAIConfig {

    @Value("${spring.ai.openai.api-key}")
    private String openAiKey;

    @Bean
    public OpenAiChatModel chatClient() {
        return new OpenAiChatModel(new OpenAiApi(openAiKey));
    }
}
