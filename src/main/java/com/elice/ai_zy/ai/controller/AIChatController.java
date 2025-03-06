package com.elice.ai_zy.ai.controller;

import com.elice.ai_zy.ai.dto.AIChatRequest;
import com.elice.ai_zy.ai.dto.AIChatResponse;
import com.elice.ai_zy.ai.service.AIChatService;
import com.elice.ai_zy.global.dto.ErrorResponseDTO;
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
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Tag(name = "AI Chat Secretary", description = "AI Chat 비서 API")
@RequestMapping("/api")
@RestController
public class AIChatController {

    private final AIChatService aiChatService;
    public AIChatController(AIChatService aiChatService) {
        this.aiChatService = aiChatService;
    }


    @Operation(summary = "AI Chat 비서", description = "AI Chat 비서 API입니다. (action 값 \n 요약 : SUMMARY_PROCEEDINGS, 생성 : CREATE_TODO)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "AI 비서 응답 성공", content = @Content(schema = @Schema(implementation = AIChatResponse.class))),
            @ApiResponse(responseCode = "404", description = "회의록을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/ai")
    public CompletableFuture<ResponseEntity<AIChatResponse>> getAIChat(
            @Valid @RequestBody AIChatRequest aiChatRequest,
            @AuthenticationPrincipal Jwt jwt
    ){
        log.info("AI Chat Request : {}", aiChatRequest);
        log.info("JWT : {}", jwt);
        return aiChatService.getAIChat(aiChatRequest, jwt)
                .thenApply(ResponseEntity::ok);
    }
}