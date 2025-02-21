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
                .orElseThrow(() -> new CustomException(ErrorType.PROJECT_NOT_FOUND));
    }


    public Proceedings findProceedingsById(String proceedingsId) {
        return proceedingsRepository.findById(proceedingsId)
                .orElseThrow(() -> new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));
    }

    public User findUserByJwt(Jwt jwt) {
        User user = userService.findUserByAuth0Id(jwt.getSubject());
        if (user == null) {
            throw new CustomException(ErrorType.UNAUTHORIZED);
        }
        return user;
    }

    public Todo findTodoById(String todoId) {
        return todoRepository.findById(todoId)
                .orElseThrow(() -> new CustomException(ErrorType.TODO_NOT_FOUND));
    }
}
