package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.entity.AIChat;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class AIChatCommandFactory {

    private final Map<AIChat.Action, AIChatCommand> commandMap = new HashMap<>();

    @Autowired
    public AIChatCommandFactory(
            List<AIChatCommand> commands
    ) {
        for(AIChatCommand command : commands) {
            AICommand annotation = command.getClass().getAnnotation(AICommand.class);
            if(annotation != null) {
                commandMap.put(annotation.value(), command);
            }
        }
//        this.commandMap = Map.of(
//                AIChat.Action.SUMMARY_PROCEEDINGS, summaryProceedingsCommand,
//                AIChat.Action.CREATE_TODO, createTodoCommand
//        );
    }

    public AIChatCommand getCommand(AIChat.Action action) {
        return Optional.ofNullable(commandMap.get(action))
                .orElseThrow(() -> new CustomException(ErrorType.AI_CHAT_INVALID_ACTION));
    }

}
