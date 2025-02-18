package com.elice.ai_zy.ai.service.impl;


import com.elice.ai_zy.ai.command.AIChatCommand;
import com.elice.ai_zy.ai.command.AIChatCommandFactory;
import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.ai.repository.AIChatRepository;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
public class AIChatServiceImpl implements AIChatService {

    private final OpenAiChatModel openAiChatModel;
    private final AIChatRepository aiChatRepository;
    private final ProceedingsService proceeduresService;
    private final AIChatCommandFactory aiChatCommandFactory;


    public AIChatServiceImpl(
            OpenAiChatModel openAiChatModel,
            AIChatRepository aiChatRepository,
            ProceedingsService proceeduresService,
            AIChatCommandFactory aiChatCommandFactory
    ) {
        this.openAiChatModel = openAiChatModel;
        this.aiChatRepository = aiChatRepository;
        this.proceeduresService = proceeduresService;
        this.aiChatCommandFactory = aiChatCommandFactory;
    }


    public AIChatResponse getAIChat(AIChatRequest aiChatRequest) {

        AIChat.Mode mode = AIChat.Mode.valueOf(aiChatRequest.getMode().toUpperCase());
        AIChatCommand command = aiChatCommandFactory.getCommand(mode);
        if(command == null){
            log.error("Invalid mode : {}", aiChatRequest.getMode());
            throw new CustomException(ErrorType.AI_CHAT_INVALID_MODE);
        }

        AIChat savedAIChat = command.execute(aiChatRequest);

        return AIChatResponse.builder()
                .response(savedAIChat.getResponse())
                .createdAt(savedAIChat.getCreatedAt())
                .build();
    }


    public String generateSummaryFromProceedings(AIChatRequest aiChatRequest){

        try {
            Proceedings proceedings = proceeduresService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getProceedingsId());
            String promptText = "다음 회의록 내용을 요약해줘. \n\n" + proceedings.getContents();
            Prompt prompt = new Prompt(promptText);

            return openAiChatModel.call(prompt).getResult().getOutput().getContent();
        } catch (CustomException e) {
            log.error("AI Chat Error : {}", e.getMessage());
            throw new CustomException(ErrorType.AI_CHAT_ERROR);
        }
    }

    public String generateTodo(AIChatRequest aiChatRequest){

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
