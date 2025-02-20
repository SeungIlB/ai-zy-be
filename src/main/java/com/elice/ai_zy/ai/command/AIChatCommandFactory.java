package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.entity.AIChat;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AIChatCommandFactory {

    private final Map<AIChat.Mode, AIChatCommand> commandMap;

    public AIChatCommandFactory(
            SummaryProceedingsCommand summaryProceedingsCommand,
            CreateTodoCommand createTodoCommand
    ) {
        this.commandMap = Map.of(
                AIChat.Mode.SUMMARY, summaryProceedingsCommand,
                AIChat.Mode.CREATE, createTodoCommand
        );
    }

    public AIChatCommand getCommand(AIChat.Mode mode) {
        return commandMap.getOrDefault(mode, null);
    }

}
