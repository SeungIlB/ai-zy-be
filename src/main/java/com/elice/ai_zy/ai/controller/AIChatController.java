package com.elice.ai_zy.ai.controller;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.ai.service.impl.AIChatServiceImpl;
import com.elice.ai_zy.global.exception.ErrorResponseDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.nimbusds.jwt.JWT;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "AI Chat Secretary", description = "AI Chat 비서 API")
@RequestMapping("/api")
@RestController
public class AIChatController {

    private final AIChatService aiChatService;
    public AIChatController(AIChatService aiChatService) {
        this.aiChatService = aiChatService;
    }


    @Operation(summary = "AI Chat 비서", description = "AI Chat 비서 API입니다. (요약 : summary, 생성 : create)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "AI 비서 응답 성공", content = @Content(schema = @Schema(implementation = AIChatResponse.class))),
            @ApiResponse(responseCode = "404", description = "회의록을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/ai")
    public ResponseEntity<AIChatResponse> getAIChat(
            @Valid @RequestBody AIChatRequest aiChatRequest,
            @AuthenticationPrincipal JWT jwt
    ){
        log.info("AI Chat Request : {}", aiChatRequest);
        log.info("JWT : {}", jwt);
        AIChatResponse aiChatResponse = aiChatService.getAIChat(aiChatRequest);
        return ResponseEntity.ok(aiChatResponse);
    }
}