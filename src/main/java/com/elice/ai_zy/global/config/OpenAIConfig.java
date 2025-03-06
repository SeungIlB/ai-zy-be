package com.elice.ai_zy.global.config;

import com.elice.ai_zy.ai.command.AIChatCommandFactory;
import com.elice.ai_zy.ai.command.CreateTodoCommand;
import com.elice.ai_zy.ai.command.SummaryProceedingsCommand;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.apache.bcel.classfile.Module;
import org.springframework.ai.chat.prompt.Prompt;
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
    private String openAIKey;

    @Bean
    public OpenAiChatModel chatClient() {

        String maskedKey = openAIKey.substring(0, 3) + "*****";
        log.info("OpenAI API Key: {}", maskedKey);

        validateOpenAIkey(openAIKey);
        OpenAiApi openAiApi = new OpenAiApi(openAIKey);
        OpenAiChatModel model = new OpenAiChatModel(openAiApi);

        if(!isApiKeyValid(model)) {
            log.error("OpenAI API Key detected!");
            throw new CustomException(ErrorType.INVALID_OPENAI_KEY);
        }

        return model;
    }

    //openApiKey가 들어있지 않은 경우 예외처리
    private void validateOpenAIkey(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.error("OpenAI API Key is missing or empty.");
            throw new CustomException(ErrorType.INVALID_OPENAI_KEY);
        }
    }

    //잘못된 openApiKey가 들어온 경우 예외처리
    private boolean isApiKeyValid(OpenAiChatModel model) {
        try {
            model.call(new Prompt("Ping")).getResult();
            return true; // 정상 작동하면 유효한 키
        } catch (Exception e) {
            return false; // 예외 발생 시 키가 유효하지 않음
        }
    }
}
