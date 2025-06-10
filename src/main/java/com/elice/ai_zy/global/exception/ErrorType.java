package com.elice.ai_zy.global.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
@Schema(description = "에러 타입 정의")
public enum ErrorType {

    // Global
    BAD_REQUEST(HttpStatus.BAD_REQUEST,"잘못된 요청입니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND,"요청한 리소스를 찾을 수 없습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR,"서버 내부 오류가 발생했습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED,"권한이 없습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN,"접근이 금지되었습니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND,"사용자를 찾을 수 없습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED,"유효하지 않은 토큰입니다."),
    ALREADY_EXISTS(HttpStatus.CONFLICT,"이미 존재하는 데이터입니다."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "유효하지 않은 입력값입니다."),
    NULL_POINT_EXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR, "null값 입니다."),
    MISSING_REQUIRED_VALUE(HttpStatus.BAD_REQUEST, "필수 입력 값이 누락되었습니다."),


    // Proceedings
    PROJECT_NOT_FOUND(HttpStatus.NOT_FOUND,"프로젝트를 찾을 수 없습니다."),
    PROCEEDINGS_NOT_FOUND(HttpStatus.NOT_FOUND, "회의록을 찾을 수 없습니다."),
    ALREADY_DELETED(HttpStatus.NOT_FOUND, "이미 삭제된 회의록입니다."),
    NOT_DELETED(HttpStatus.BAD_REQUEST, "회의록이 삭제되지 않았습니다."),
    ALREADY_PROCEEDINGS_RESTORED(HttpStatus.CONFLICT, "이미 복구된 회의록입니다."),
    NOT_ELIGIBLE_FOR_HARD_DELETE(HttpStatus.BAD_REQUEST, "회의록은 7일 이상 삭제되지 않아 하드 삭제할 수 없습니다."),
    INVALID_PROCEEDINGS_DTO(HttpStatus.BAD_REQUEST, "유효하지 않은 회의록 DTO 입니다. "),
    INVALID_PROCEEDINGS_ATTENDEES(HttpStatus.BAD_REQUEST,"참여자가 없으면 안됩니다."),

    //AI Chat
    AI_CHAT_ERROR(HttpStatus.INTERNAL_SERVER_ERROR,"AI 모델 호출 중 오류가 발생했습니다."),
    AI_CHAT_INVALID_ACTION(HttpStatus.BAD_REQUEST,"유효하지 않은 입력값입니다."),
    AI_CHAT_INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR,"데이터 저장 중 오류가 발생했습니다."),
    INVALID_OPENAI_KEY(HttpStatus.BAD_REQUEST, "유효하지 않은 OpenAI key입니다."),

    // Auth0
    AUTH0_API_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "인증 서비스 연동 중 오류가 발생했습니다."),
    AUTH0_TOKEN_REFRESH_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "인증 토큰 갱신에 실패했습니다."),
    AUTH0_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "인증 토큰이 만료되었습니다."),

    // Todo error
    TODO_NOT_FOUND(HttpStatus.NOT_FOUND, "Todo 목록을 찾을 수 없습니다."),
    TODO_SAVE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Todo 저장에 실패했습니다."),
    ALREADY_TODO_RESTORED(HttpStatus.BAD_REQUEST, "이미 복구된 Todo 입니다."),
    INVALID_TODO_DTO(HttpStatus.BAD_REQUEST, "유효하지 않은 TODO DTO 입니다."),

    //Invite
    EMAIL_NOT_SENT(HttpStatus.INTERNAL_SERVER_ERROR, "이메일 전송에 실패했습니다."),
    NOT_SIGN_MEMBER(HttpStatus.BAD_REQUEST, "가입되어 있는 회원이 아닙니다."),
    ALREADY_JOIN_PROJECT(HttpStatus.CONFLICT, "이미 프로젝트에 참여하였습니다."),
    REMOVE_NOT_MEMBER(HttpStatus.BAD_REQUEST,"해당 유저를 삭제 하지 못하였습니다."),
    FOUND_NOT_PM(HttpStatus.BAD_REQUEST,"현재 PM을 찾을 수 없습니다."),
    FOUND_NOT_NEW_PM(HttpStatus.BAD_REQUEST,"새로운 PM으로 지정할 사용자를 찾을 수 없습니다."),
    EMAIL_NOT_MAKE(HttpStatus.BAD_REQUEST,"이메일 메시지 생성 중 오류가 발생했습니다"),
    EMAIL_NOT_ENCODE(HttpStatus.BAD_REQUEST,"이메일 인코딩 중 오류가 발생했습니다"),
    EMAIL_NOT_SEND(HttpStatus.BAD_REQUEST,"이메일 전송중  오류가 발생했습니다"),
    TOKEN_NOT_BUILD(HttpStatus.BAD_REQUEST,"초대 토큰 생성 중 오류가 발생했습니다"),
    TOKEN_NOT_FOUND(HttpStatus.BAD_REQUEST,"초대 링크가 만료되었습니다. 새로운 초대를 요청해주세요."),
    TOKEN_INVALIDATION(HttpStatus.BAD_REQUEST,"유효하지 않은 초대 링크입니다."),
    TOKEN_NOT_PARSE(HttpStatus.BAD_REQUEST,"토큰을 파싱하지 못하였습니다."),
    DELETE_NOT_MEMBER(HttpStatus.BAD_REQUEST,"회원탈퇴에 오류가 발생하였습니다."),
    NOT_PM(HttpStatus.BAD_REQUEST,"해당 유저는 권한 위임이 불가합니다."),
    UPDATE_NOT_ROLE(HttpStatus.BAD_REQUEST,"권한 변경중에 오류가 발생하였습니다.");



    private final HttpStatus code;
    private final String message;
}