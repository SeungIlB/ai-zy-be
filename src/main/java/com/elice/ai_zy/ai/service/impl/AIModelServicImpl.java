package com.elice.ai_zy.ai.service.impl;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.service.AIModelService;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Service
public class AIModelServicImpl implements AIModelService {

    private final OpenAiChatModel openAiChatModel;
    private final ProceedingsService proceeduresService;

    public AIModelServicImpl(OpenAiChatModel openAiChatModel, ProceedingsService proceeduresService) {
        this.openAiChatModel = openAiChatModel;
        this.proceeduresService = proceeduresService;
    }


    public String generateSummaryFromProceedings(AIChatRequest aiChatRequest){

        try {
            Proceedings proceedings = proceeduresService.readProceedingById(aiChatRequest.getProjectId(), aiChatRequest.getInfo());
            String promptText = "다음 회의록 내용을 요약해줘. \n\n" + proceedings.getContents();
            Prompt prompt = new Prompt(promptText);

            return openAiChatModel.call(prompt).getResult().getOutput().getText();
        } catch (CustomException e) {
            log.error("AI Chat Error : {}", e.getMessage());
            throw new CustomException(ErrorType.AI_CHAT_ERROR);
        }
    }

    public String generateTodo(AIChatRequest aiChatRequest) {
//        String response = ChatClient.create(aiChatRequest)
//                .prompt("다음 입력에서 할 일과 날짜를 추출하세요." + aiChatRequest.getRawCommand())
//                .tools(new TodoTools())  // 수정된 Tool 적용
//                .call()
//                .content();

        return "";
    }

//    class TodoTools {
//
//        @Tool(description = "주어진 문장에서 할 일의 내용과 날짜를 추출하여 데이터베이스에 저장하세요.")
//        public void saveTodo(
//                @Param("task") String task,
//                @Param("date") String date) {
//
//            Todo todo = new Todo(task, LocalDate.parse(date));
//            todoService.save(todo);  // 저장 로직 실행
//        }
//    }

}
