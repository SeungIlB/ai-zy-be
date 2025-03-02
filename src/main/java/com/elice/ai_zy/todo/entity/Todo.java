package com.elice.ai_zy.todo.entity;

import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.State;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
        indexes = {
                @Index(name = "idx_todo_projectId", columnList = "projectId"),
                @Index(name = "idx_todo_projectId_state", columnList = "projectId, state"),
                @Index(name = "idx_todo_createdAt", columnList = "createdAt DESC"),
        }
)
public class Todo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)", unique = true, nullable = false)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    @NotNull(message = "State 값은 필수입니다.")
    private State state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projectId", nullable = false)
    @JsonIgnore
    private Project project;

    @Column(nullable = false)
    private String assigneeName;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime updatedAt;

    @Column(nullable = true)
    private LocalDateTime deletedAt;
}
