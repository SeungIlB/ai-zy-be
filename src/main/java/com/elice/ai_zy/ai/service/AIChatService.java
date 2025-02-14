package com.elice.ai_zy.ai.service;


import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.dto.AIRequest;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AIChatService {

    private final OpenAiChatModel openAiChatModel;
    private final AIChatRepository aiChatRepository;


    public AIChatService(OpenAiChatModel openAiChatModel, AIChatRepository aiChatRepository) {
        this.openAiChatModel = openAiChatModel;
        this.aiChatRepository = aiChatRepository;
    }


    @Transactional
    public AIChatResponse getAIChat(AIRequest aiChatRequest) {
        String promptText = "다음 회의록 내용을 요약해줘. 모든 대답은 '습니다'를 사용해줘. \n\n" + aiChatRequest.getProceedingsId();
        Prompt prompt = new Prompt(promptText);

        String result = openAiChatModel.call(prompt).getResult().getOutput().getContent();

        aiChatRepository.save(AIChat.builder()
                .mode(AIChat.Mode.SUMMARY)
                .rawCommand(aiChatRequest.getRawCommand())
                .response(result)
                .build()
        );

        return AIChatResponse.builder()
                .response(result)
                .build();
    }

}
