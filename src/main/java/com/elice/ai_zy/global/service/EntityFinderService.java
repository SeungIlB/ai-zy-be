package com.elice.ai_zy.global.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.repository.ProceedingsRepository;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntityFinderService {

    private final ProceedingsRepository proceedingsRepository;
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final TodoRepository todoRepository;

    @Transactional(readOnly = true)
    public Project findProjectById(String projectId) {
        if (projectId == null) {
            log.warn("프로젝트 ID가 null입니다.");
            throw new CustomException(ErrorType.NULL_POINT_EXCEPTION);
        }
        return projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.warn("프로젝트를 찾을 수 없음. projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });
    }

    @Transactional(readOnly = true)
    public Proceedings findProceedingsById(String proceedingsId) {
        if (proceedingsId == null) {
            log.warn("회의록 ID가 null입니다.");
            throw new CustomException(ErrorType.NULL_POINT_EXCEPTION);
        }
        return proceedingsRepository.findById(proceedingsId)
                .orElseThrow(() -> {
                    log.warn("회의록을 찾을 수 없음. proceedingsId={}", proceedingsId);
                    return new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND);
                });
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
    public Todo findTodoById(String todoId) {
        if (todoId == null) {
            log.warn("할 일(Todo) ID가 null입니다.");
            throw new CustomException(ErrorType.NULL_POINT_EXCEPTION);
        }
        return todoRepository.findById(todoId)
                .orElseThrow(() -> {
                    log.warn("할 일을 찾을 수 없음. todoId={}", todoId);
                    return new CustomException(ErrorType.TODO_NOT_FOUND);
                });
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
