package com.elice.ai_zy.global.config;

import com.elice.ai_zy.ai.command.AIChatCommandFactory;
import com.elice.ai_zy.ai.command.CreateTodoCommand;
import com.elice.ai_zy.ai.command.SummaryProceedingsCommand;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.global.openai.ApiKeyImpl;
import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.apache.bcel.classfile.Module;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.ApiKey;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;

@Slf4j
@Configuration
public class OpenAIConfig {

    @Value("${spring.ai.openai.api-key}")
    private String openAIKey;

    @Bean
    public OpenAiChatModel chatClient() {

        String maskedKey = openAIKey.substring(0, 3) + "*****";
        log.info("OpenAI API Key: {}", maskedKey);

        String baseUrl = "http://api.openai.com";

        validateOpenAIkey(openAIKey);

//        OpenAiApi openAiApi = createOpenAiApi(baseUrl, openAIKey);

        OpenAiApi openAiApi = OpenAiApi.builder().apiKey(openAIKey).build();

        return createOpenAiChatModel(openAiApi, openAIKey);
    }

    public OpenAiApi createOpenAiApi(String baseUrl, String openAIKey){
        String maskedKey = openAIKey.substring(0, 3) + "*****";
        log.info("OpenAI API Key: {}", maskedKey);


        // 1. apiKey 객체 생성
        ApiKey apiKey = new ApiKeyImpl(openAIKey);
        log.info("API Key 생성 완료: {}", apiKey.getValue());


        // 2. HTTP header 설정(MultiValueMap)
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey.getValue());
//        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        log.info("HTTP Headers 설정 완료: {}", headers);

        // 3. completionPath와 embeddingsPath 설정
        String completionsPath = "/v1/chat/completions";
        String embeddingsPath = "/v1/embeddings";
        log.info("Completion Path: {}, Embeddings Path: {}", completionsPath, embeddingsPath);

        // 4. RestClient.Builder 설정
        RestClient.Builder restClientBuilder = RestClient.builder();
        log.info("RestClient.Builder 생성 완료");

        // 5. WebClient.Builder 설정
        WebClient.Builder webClientBuilder = WebClient.builder();
        log.info("WebClient.Builder 생성 완료");

        // 6. ResponseErrorHandler
        ResponseErrorHandler errorHandler = new ResponseErrorHandler() {
            @Override
            public boolean hasError(ClientHttpResponse response) throws IOException {
                return false;
            }

            @Override
            public void handleError(ClientHttpResponse response) throws IOException {

            }
        };

        return new OpenAiApi(
                baseUrl,
                apiKey,
                headers,
                completionsPath,
                embeddingsPath,
                restClientBuilder,
                webClientBuilder,
                errorHandler
        );
    }

    public OpenAiChatModel createOpenAiChatModel(OpenAiApi openAiApi, String openAIKey) {
        // 1. 기본 옵션 설정 (OpenAiChatOptions)
        OpenAiChatOptions defaultOptions = OpenAiChatOptions.builder()
                .model("gpt-3.5-turbo")
                .build();  // 기본 옵션 설정 (필요 시 수정)

        // 2. ToolCallingManager 설정 (기본 ToolCallingManager를 사용한다고 가정)
        ToolCallingManager toolCallingManager = new ToolCallingManager() {
            @Override
            public List<ToolDefinition> resolveToolDefinitions(ToolCallingChatOptions chatOptions) {
                return null;
            }

            @Override
            public ToolExecutionResult executeToolCalls(Prompt prompt, ChatResponse chatResponse) {
                return null;
            }
        };  // ToolCallingManager 구현체 생성 (필요에 따라 수정)

        // 3. RetryTemplate 설정 (기본 RetryTemplate을 사용)
        RetryTemplate retryTemplate = RetryTemplate.builder().build();  // RetryTemplate 객체 생성 (필요에 따라 수정)

        // 4. ObservationRegistry 설정 (기본 ObservationRegistry를 사용)
        ObservationRegistry observationRegistry = ObservationRegistry.create();  // ObservationRegistry 객체 생성 (필요에 따라 수정)

        // 5. OpenAiChatModel 생성
        OpenAiChatModel model = new OpenAiChatModel(openAiApi, defaultOptions, toolCallingManager, retryTemplate, observationRegistry);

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
