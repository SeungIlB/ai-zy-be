package com.elice.ai_zy.ai.dto;

import com.elice.ai_zy.ai.entity.AIChat;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;




@Data
public class AIRequest {
    private String model;
    private List<Message> messages;

    @Builder
    public AIRequest(String model, String prompt) {
        this.model = model;
        this.messages =  new ArrayList<>();
        this.messages.add(new Message("user", prompt));
    }
}