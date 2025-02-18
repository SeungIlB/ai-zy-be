package com.elice.ai_zy.ai.command;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.entity.AIChat;

public interface AIChatCommand {

    AIChat execute(AIChatRequest aiChatRequest);
}
