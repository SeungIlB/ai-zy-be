package com.elice.ai_zy.proceedings.controller;

import com.elice.ai_zy.global.dto.ErrorResponseDTO;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.ProceedingsResponseDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.CreateAndUpdateProceedingsService;
import com.elice.ai_zy.proceedings.service.impl.DeleteAndRestoreProceedingsServiceImpl;
import com.elice.ai_zy.proceedings.service.impl.ReadProceedingsServiceImpl;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Proceedings API", description = "프로젝트의 회의록을 관리하는 API")
public class ProceedingsController {

    private final CreateAndUpdateProceedingsService createAndUpdateProceedingsService;
    private final ReadProceedingsServiceImpl readProceedingsService;
    private final DeleteAndRestoreProceedingsServiceImpl deleteAndRestoreProceedings;

    @Operation(summary = "회의록 생성", description = "프로젝트 ID에 해당하는 새로운 회의록을 생성합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회의록 생성 성공", content = @Content(schema = @Schema(implementation = Proceedings.class))),
            @ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "권한 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "프로젝트를 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/{projectId}/proceedings")
    public ResponseEntity<Proceedings> createProceeding(
            @RequestBody @Valid CreateProceedingsDTO dto,
            @Parameter(description = "프로젝트 ID", required = true) @PathVariable String projectId,  @AuthenticationPrincipal Jwt jwt) {
        System.out.println("jwt: " + jwt);
        return ResponseEntity.ok(createAndUpdateProceedingsService.createProceedings(dto, projectId, jwt));
    }

    @Operation(summary = "회의록 조회", description = "특정 프로젝트의 회의록을 ID를 통해 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회의록 조회 성공", content = @Content(schema = @Schema(implementation = Proceedings.class))),
            @ApiResponse(responseCode = "404", description = "회의록을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{projectId}/proceedings/{proceedingsId}")
    public ResponseEntity<Proceedings> getProceedingById(
            @Parameter(description = "프로젝트 ID", required = true) @PathVariable String projectId,
            @Parameter(description = "회의록 ID", required = true) @PathVariable String proceedingsId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(readProceedingsService.readProceedingById(projectId, proceedingsId, jwt));
    }

    @Operation(summary = "회의록 목록 조회", description = "특정 프로젝트의 모든 회의록을 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회의록 목록 조회 성공", content = @Content(schema = @Schema(implementation = Proceedings.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{projectId}/proceedings")
    public ResponseEntity<ProceedingsResponseDTO> getAllProceedings(
            @Parameter(description = "프로젝트 ID", required = true) @PathVariable String projectId,
            @Parameter(description = "페이지 번호", required = true, example = "?page=0") @RequestParam int page,
            @AuthenticationPrincipal Jwt jwt) {
        ProceedingsResponseDTO responseDTO = readProceedingsService.readAllProceedings(projectId, page, jwt);
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(summary = "회의록 수정", description = "특정 프로젝트의 특정 회의록을 수정합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회의록 수정 성공", content = @Content(schema = @Schema(implementation = Proceedings.class))),
            @ApiResponse(responseCode = "404", description = "회의록을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{projectId}/proceedings/{proceedingsId}")
    public ResponseEntity<Proceedings> updateProceeding(
            @Parameter(description = "회의록 ID", required = true) @PathVariable String proceedingsId,
            @RequestBody @Valid UpdateProceedingsDTO dto,
            @Parameter(description = "프로젝트 ID", required = true) @PathVariable String projectId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(createAndUpdateProceedingsService.updateProceeding(proceedingsId, dto, projectId, jwt));
    }

    @Operation(summary = "회의록 삭제", description = "특정 프로젝트의 특정 회의록을 삭제합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회의록 삭제 성공"),
            @ApiResponse(responseCode = "404", description = "회의록을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{projectId}/proceedings/{proceedingsId}/delete")
    public ResponseEntity<String> deleteProceeding(
            @Parameter(description = "회의록 ID", required = true) @PathVariable String proceedingsId,
            @Parameter(description = "프로젝트 ID", required = true) @PathVariable String projectId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(deleteAndRestoreProceedings.deleteProceeding(proceedingsId, projectId, jwt));
    }

    @Operation(summary = "회의록 복구", description = "소프트 삭제된 회의록을 복구합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "회의록 복구 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })    @PutMapping("/{projectId}/proceedings/{proceedingId}/restore")
    public ResponseEntity<Proceedings> restoreProceedings(@PathVariable String projectId, @PathVariable String proceedingId,  @AuthenticationPrincipal Jwt jwt) {
        try {
            Proceedings restoredProceeding = deleteAndRestoreProceedings.restoreProceedings(proceedingId, projectId, jwt);
            return ResponseEntity.ok(restoredProceeding);
        } catch (CustomException e) {
            // 오류 발생 시
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }
}
