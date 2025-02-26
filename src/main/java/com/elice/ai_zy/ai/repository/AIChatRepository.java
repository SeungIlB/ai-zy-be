package com.elice.ai_zy.ai.repository;

import com.elice.ai_zy.ai.entity.AIChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AIChatRepository extends JpaRepository<AIChat, String> {
}
