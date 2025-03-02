package com.elice.ai_zy.proceedings.entity;

import com.elice.ai_zy.global.tag.GlobalTag;
import com.elice.ai_zy.projects.entity.Project;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        indexes = {
                @Index(name = "idx_proceedings_projectId", columnList = "projectId"),
                @Index(name = "idx_proceedings_projectId_createdAt", columnList = "projectId, createdAt DESC"),
        }
)public class Proceedings {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(columnDefinition = "CHAR(36)", updatable = false, nullable = false)
    private String proceedingsId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 30000)
    private String contents;

    @Column(nullable = true)
    private GlobalTag tags;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projectId", nullable = false)
    @JsonIgnore
    private Project project;

    private String owner;

    @ElementCollection
    @Column(nullable = false)
    private List<String> attendeeNames;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime updatedAt;

    @Column(nullable = true)
    private LocalDateTime deletedAt;
}
