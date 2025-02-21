package com.elice.ai_zy.ai.entity;


import com.elice.ai_zy.user.entity.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Getter
@Table(name = "ai")
@Entity
public class AIChat {

    @Column(name = "ai_chat_id", columnDefinition = "CHAR(36) UNIQUE NOT NULL")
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
    private Mode mode;

    @Column
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum Mode {
        SUMMARY, CREATE
    }

    @Builder
    public AIChat(String userId, String rawCommand, String response, Mode mode) {
        this.userId = userId;
        this.rawCommand = rawCommand;
        this.response = response;
        this.mode = mode;
    }
}
