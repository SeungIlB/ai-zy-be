package com.elice.ai_zy.global.exception;

import com.auth0.json.mgmt.users.User;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class EntityFinderService {

    private final ProceedingsRepository proceedingsRepository;
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final TodoRepository todoRepository;


    public Project findProjectById(String projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> ExceptionHandlerUtil.logAndThrow("프로젝트를 찾을 수 없음: projectId=" + projectId, ErrorType.PROJECT_NOT_FOUND));
    }

    public Proceedings findProceedingsById(String proceedingsId) {
        return proceedingsRepository.findById(proceedingsId)
                .orElseThrow(() -> ExceptionHandlerUtil.logAndThrow("회의록을 찾을 수 없음: proceedingsId=" + proceedingsId, ErrorType.PROCEEDINGS_NOT_FOUND));
    }

    public User findUserByJwt(Jwt jwt) {
        User user = userService.findUserByAuth0Id(jwt.getSubject());
        if (user == null) {
            throw ExceptionHandlerUtil.logAndThrow("유저 정보를 찾을 수 없음: auth0Id=" + jwt.getSubject(), ErrorType.UNAUTHORIZED);
        }
        return user;
    }
    public Todo findTodoById(String todoId) {
        return todoRepository.findById(todoId)
                .orElseThrow(() -> ExceptionHandlerUtil.logAndThrow("Todo를 찾을 수 없음: todoId=" + todoId, ErrorType.TODO_NOT_FOUND));
    }

}
