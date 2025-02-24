package com.elice.ai_zy.global.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(description = "에러 타입 정의")
public enum ErrorType {

    // Global
    BAD_REQUEST("400","잘못된 요청입니다."),
    NOT_FOUND("404","요청한 리소스를 찾을 수 없습니다."),
    INTERNAL_SERVER_ERROR("500","서버 내부 오류가 발생했습니다."),
    UNAUTHORIZED("401","권한이 없습니다."),
    FORBIDDEN("403","접근이 금지되었습니다."),
    USER_NOT_FOUND("404","사용자를 찾을 수 없습니다."),
    INVALID_TOKEN("401","유효하지 않은 토큰입니다."),
    ALREADY_EXISTS("409","이미 존재하는 데이터입니다."),
    INVALID_INPUT("400","유효하지 않은 입력값입니다."),
    NULL_POINT_EXCEPTION("500", "null값 입니다."),

    // Proceedings
    PROJECT_NOT_FOUND("404","프로젝트를 찾을 수 없습니다."),
    PROCEEDINGS_NOT_FOUND("404", "회의록을 찾을 수 없습니다."),
    ALREADY_DELETED("404", "이미 삭제된 회의록입니다."),
    NOT_DELETED("400", "회의록이 삭제되지 않았습니다."),
    ALREADY_PROCEEDINGS_RESTORED("409", "이미 복구된 회의록입니다."),
    NOT_ELIGIBLE_FOR_HARD_DELETE("400", "회의록은 7일 이상 삭제되지 않아 하드 삭제할 수 없습니다."),

    //AI Chat
    AI_CHAT_ERROR("503","AI 모델 호출 중 오류가 발생했습니다."),
    AI_CHAT_INVALID_MODE("400","유효하지 않은 입력값입니다."),
    AI_CHAT_INTERNAL_SERVER_ERROR("500","데이터 저장 중 오류가 발생했습니다."),

    // Auth0
    AUTH0_API_ERROR("500", "인증 서비스 연동 중 오류가 발생했습니다."),

    // Todo error
    TODO_NOT_FOUND("404", "Todo 목록을 찾을 수 없습니다."),
    TODO_SAVE_FAILED("503", "Todo 저장에 실패했습니다."),
    ALREADY_TODO_RESTORED("400", "이미 복구된 Todo입니다.");

    private final String code;
    private final String message;
}