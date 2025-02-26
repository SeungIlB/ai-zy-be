package com.elice.ai_zy.global.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.dto.BaseProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.todo.dto.BaseTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.user.service.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntityFinderService {

    private final ProceedingsRepository proceedingsRepository;
    private final ProjectRepository projectRepository;
    private final UserServiceImpl userService;
    private final TodoRepository todoRepository;

    /**
     * ID로 엔티티를 조회하는 공통 메서드
     */
    private <T> T findEntityById(String id, JpaRepository<T, String> repository, ErrorType errorType, String entityName) {
        if (id == null) {
            log.warn("{} ID가 null입니다.", entityName);
            throw new CustomException(ErrorType.NULL_POINT_EXCEPTION);
        }

        return repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("{}을(를) 찾을 수 없음. ID={}", entityName, id);
                    return new CustomException(errorType);
                });
    }

    /**
     * DTO가 null인지 검증하는 공통 메서드
     */
    public <T> void validateDto(T dto, ErrorType errorType) {
        if (dto == null) {
            log.warn("DTO가 null입니다. 예외 발생: {}", errorType.name());
            throw new CustomException(errorType);
        }
    }

    public Project findProjectById(String projectId) {
        return findEntityById(projectId, projectRepository, ErrorType.PROJECT_NOT_FOUND, "Project");
    }

    public Proceedings findProceedingsById(String proceedingsId) {
        return findEntityById(proceedingsId, proceedingsRepository, ErrorType.PROCEEDINGS_NOT_FOUND, "Proceedings");
    }

    public Todo findTodoById(String todoId) {
        return findEntityById(todoId, todoRepository, ErrorType.TODO_NOT_FOUND, "Todo");
    }

    /**
     * TodoDTO 검증
     */
    public void validateTodoDto(BaseTodoDTO todoDTO) {
        validateFieldNotNullOrEmpty(todoDTO.getTitle(), "Todo title");
        validateFieldNotNull(todoDTO.getState(), "Todo state");

        // DTO 자체의 유효성 검증
        validateDto(todoDTO, ErrorType.INVALID_TODO_DTO);
    }

    private void validateFieldNotNullOrEmpty(String fieldValue, String fieldName) {
        if (fieldValue == null || fieldValue.isEmpty()) {
            log.warn("{}이 null이거나 비어 있습니다.", fieldName);
            throw new CustomException(ErrorType.NULL_POINT_EXCEPTION);
        }
    }

    private void validateFieldNotNull(Object fieldValue, String fieldName) {
        if (fieldValue == null) {
            log.warn("{}이(가) null입니다.", fieldName);
            throw new CustomException(ErrorType.NULL_POINT_EXCEPTION);
        }
    }
    private void validateAttendeesNotEmpty(List<String> attendees) {
        if (attendees != null && attendees.isEmpty()) {
            throw new CustomException(ErrorType.INVALID_PROCEEDINGS_ATTENDEES);
        }
    }
    public void validateProceedingsDto(BaseProceedingsDTO proceedingsDTO) {
        validateFieldNotNullOrEmpty(proceedingsDTO.getTitle(), "회의록 제목");
        validateFieldNotNullOrEmpty(proceedingsDTO.getContents(), "회의록 내용");
        validateFieldNotNull(proceedingsDTO.getTags(), "회의록 태그");
        validateFieldNotNull(proceedingsDTO.getAttendees(), "회의 참여자");
        validateAttendeesNotEmpty(proceedingsDTO.getAttendees());
        validateDto(proceedingsDTO, ErrorType.INVALID_PROCEEDINGS_DTO);
    }


    @Transactional(readOnly = true)
    public void alreadyDeleted(Proceedings proceedings) {
        if (proceedings == null) {
            log.warn("회의록 객체가 null입니다.");
            throw new CustomException(ErrorType.NULL_POINT_EXCEPTION);
        }

        if (proceedings.getDeletedAt() == null) {
            log.warn("이미 삭제된 Proceedings: proceedingsId={}", proceedings.getProceedingsId());
            throw new CustomException(ErrorType.ALREADY_DELETED);
        }
    }

    @Transactional(readOnly = true)
    public User findUserByJwt(Jwt jwt) {
        if (jwt == null) {
            throw new CustomException(ErrorType.UNAUTHORIZED);
        }

        User user = userService.findUserByAuth0Id(jwt.getSubject());
        if (user == null) {
            throw new CustomException(ErrorType.UNAUTHORIZED);
        }
        return user;
    }




    @Transactional(readOnly = true)
    public void checkTodoBelongsToProject(Todo todo, String projectId) {
        if (!todo.getProject().getId().equals(projectId)) {
            log.warn("Todo가 프로젝트에 속하지 않음. todoId={}, projectId={}", todo.getId(), projectId);
            throw new CustomException(ErrorType.FORBIDDEN);
        }
    }

    @Transactional(readOnly = true)
    public void validateTodoRestoration(Todo todo) {
        if (todo.getDeletedAt() == null) {
            throw new CustomException(ErrorType.ALREADY_TODO_RESTORED);
        }
    }
}
