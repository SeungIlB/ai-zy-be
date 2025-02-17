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


    public AIChatResponse getAIChat(AIChatRequest aiChatRequest) {
        String result = "";
        AIChat savedAIChat = null;

        if(aiChatRequest.getMode().toUpperCase().equals(AIChat.Mode.SUMMARY.toString())){
            result = getProdeedingsSummaryResponse(aiChatRequest);
            savedAIChat = saveAIChat(aiChatRequest, AIChat.Mode.SUMMARY, result);
        }

        if(aiChatRequest.getMode().toUpperCase().equals(AIChat.Mode.CREATE.toString())){
            result = getTodoCreateResponse(aiChatRequest);
            savedAIChat = saveAIChat(aiChatRequest, AIChat.Mode.CREATE, result);
        }

        return AIChatResponse.builder()
                .response(savedAIChat.getResponse())
                .createdAt(savedAIChat.getCreatedAt())
                .build();
    }


    public String getProdeedingsSummaryResponse(AIChatRequest aiChatRequest){

        Proceedings proceedings = proceeduresService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getProceedingsId());
        String promptText = "다음 회의록 내용을 요약해줘. \n\n" + proceedings.getContents();
        Prompt prompt = new Prompt(promptText);

        return openAiChatModel.call(prompt).getResult().getOutput().getContent();
    }

    public String getTodoCreateResponse(AIChatRequest aiChatRequest){

        //Todo : 투두 리스트 자동 생성 메서드 구현

        return null;
    }

    @Transactional
    public AIChat saveAIChat(AIChatRequest aiChatRequest, AIChat.Mode mode, String result){

        return aiChatRepository.save(AIChat.builder()
                .mode(mode)
                .rawCommand(aiChatRequest.getRawCommand())
                .response(result)
                .build());
    }
}
