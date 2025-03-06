package com.elice.ai_zy.ai.entity;


import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.Arrays;

@Getter
@Table(name = "ai")
@Entity
public class AIChat {

    @Column(name = "ai_chat_id", columnDefinition = "CHAR(36)")
    @GeneratedValue
    @UuidGenerator
    @Id
    private String aiChatId;

    @Column
    private String userId;

    @Column
    private String rawCommand;

    @Column(nullable = false, length = 30000)
    private String response;

    @Column
    private Action action;

    @Column
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum Action {
        SUMMARY_PROCEEDINGS,
        CREATE_TODO;

        public static Action fromString(String action) {
            return Arrays.stream(Action.values())
                    .filter(m -> m.name().equalsIgnoreCase(action))
                    .findFirst()
                    .orElseThrow(() -> new CustomException(ErrorType.AI_CHAT_INVALID_ACTION));
        }
    }

    @Builder
    public AIChat(String userId, String rawCommand, String response, Action action) {
        this.userId = userId;
        this.rawCommand = rawCommand;
        this.response = response;
        this.action = action;
    }
}
