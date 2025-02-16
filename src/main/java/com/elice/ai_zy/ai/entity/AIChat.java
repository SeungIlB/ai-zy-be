package com.elice.ai_zy.ai.entity;


import com.elice.ai_zy.user.entity.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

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

    @Column
    private String response;

    @Column
    private Mode mode;

    @Column
    private LocalDateTime createAt;

    public enum Mode {
        SUMMARY,
    }

    @Builder
    public AIChat(String userId, String rawCommand, String response, Mode mode) {
        this.userId = userId;
        this.rawCommand = rawCommand;
        this.response = response;
        this.mode = mode;
        this.createAt = LocalDateTime.now();
    }
}
