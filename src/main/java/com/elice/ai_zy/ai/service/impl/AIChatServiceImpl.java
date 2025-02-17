package com.elice.ai_zy.ai.service.impl;


import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AIChatServiceImpl implements AIChatService {

    private final OpenAiChatModel openAiChatModel;
    private final AIChatRepository aiChatRepository;
    private final ProceedingsService proceeduresService;


    public AIChatServiceImpl(
            OpenAiChatModel openAiChatModel,
            AIChatRepository aiChatRepository,
            ProceedingsService proceeduresService
    ) {
        this.openAiChatModel = openAiChatModel;
        this.aiChatRepository = aiChatRepository;
        this.proceeduresService = proceeduresService;
    }


    @Transactional
    public AIChatResponse getAIChat(AIChatRequest aiChatRequest) {

        Proceedings proceedings = proceeduresService.readProceedingById(aiChatRequest.getProceedingsId(), aiChatRequest.getProceedingsId());
        String promptText = "다음 회의록 내용을 요약해줘. \n\n" + proceedings.getContents();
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
