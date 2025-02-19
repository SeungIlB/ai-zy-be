package com.elice.ai_zy.todo.service;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.projects.repository.ProjectRepository;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TodoService {
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final TodoRepository todoRepository;

    @Transactional
    public Todo createTodo(CreateTodoDTO dto, String projectId, Jwt jwt) {
        User owner = userService.findUserByAuth0Id(jwt.getSubject());
        if (owner == null) {
            log.error("유저 정보를 찾을 수 없음: auth0Id={}", jwt.getSubject());
            throw new CustomException(ErrorType.UNAUTHORIZED);
        }

        String username = owner.getName();

        if(projectId == null){
            log.error("프로젝트 정보를 찾을 수 없음: projectId={}", projectId);
            throw new CustomException(ErrorType.PROJECT_NOT_FOUND);
        }

        log.info("Todo 생성 요청: projectId={}, username={}", projectId, username);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        Todo todo = Todo.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .state(dto.getState())
                .assigneeName(username)
                .project(project)
                .createdAt(LocalDateTime.now())
                .build();

        Todo savedTodo = todoRepository.save(todo);
        log.info("Proceedings 생성 완료: proceedingsId={}", savedTodo.getId());

        return savedTodo;
    }

    @Transactional(readOnly = true)
    public Todo readTodoById(String projectId, String todoId) {
        log.info("Todo 조회 요청: projectId={}, todoId={}", projectId, todoId);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        return todoRepository.findById(todoId)
                .filter(todo -> {
                    boolean isSameProject = todo.getProject().equals(project);
                    if (!isSameProject) {
                        log.warn("해당 프로젝트의 Todo가 아님: todoId={}, projectId={}", todoId, projectId);
                    }
                    return isSameProject;
                })
                .orElseThrow(() -> {
                    log.error("Todo를 찾을 수 없음: todoId={}", todoId);
                    return new CustomException(ErrorType.TODO_NOT_FOUND);
                });
    }

    @Transactional(readOnly = true)
    public Page<Todo> readAllTodos(String projectId, int page) {
        log.info("전체 Todo 조회 요청: projectId={}, page={}", projectId, page);

        projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        PageRequest pageRequest = PageRequest.of(page, 7, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Todo> todoPage = todoRepository.findByProjectId(projectId, pageRequest);

        log.info("조회된 Todo 개수: {}", todoPage.getNumberOfElements());
        return todoPage;
    }

    @Transactional
    public Todo updateTodo(String todoId, UpdateTodoDTO dto, String projectId, Jwt jwt) {
        User owner = userService.findUserByAuth0Id(jwt.getSubject());
        if (owner == null) {
            log.error("유저 정보를 찾을 수 없음: auth0Id={}", jwt.getSubject());
            throw new CustomException(ErrorType.UNAUTHORIZED);
        }

        String username = owner.getName();

        if(projectId == null){
            log.error("프로젝트 정보를 찾을 수 없음: projectId={}", projectId);
            throw new CustomException(ErrorType.PROJECT_NOT_FOUND);
        }

        log.info("Todo 수정 요청: todoId={}, projectId={}, username={}", todoId, projectId, username);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> {
                    log.error("Todo를 찾을 수 없음: todoId={}", todoId);
                    return new CustomException(ErrorType.TODO_NOT_FOUND);
                });

        if (!todo.getProject().getId().equals(projectId)) {
            log.warn("수정 권한 없음: todoId={}, 요청한 projectId={}, 실제 projectId={}", todoId, projectId, todo.getProject().getId());
            throw new CustomException(ErrorType.FORBIDDEN);
        }

        // builder를 사용해서 id는 그대로 두고 다른 필드를 업데이트
        todo = Todo.builder()
                .id(todo.getId()) // 기존 id 유지
                .title(dto.getTitle() != null ? dto.getTitle() : todo.getTitle())
                .content(dto.getContent() != null ? dto.getContent() : todo.getContent())
                .state(dto.getState())
                .assigneeName(username)
                .project(project)
                .createdAt(todo.getCreatedAt()) // 생성일은 그대로 유지
                .updatedAt(LocalDateTime.now())  // 수정일자만 업데이트
                .build();

        Todo updatedTodo = todoRepository.save(todo);
        log.info("Todo 수정 완료: todoId={}", todoId);

        return updatedTodo;
    }
    @Transactional
    public String deleteTodo(String todoId, String projectId) {
        log.info("Todo 삭제 요청: todoId={}, projectId={}", todoId, projectId);

        projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("프로젝트를 찾을 수 없음: projectId={}", projectId);
                    return new CustomException(ErrorType.PROJECT_NOT_FOUND);
                });

        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> {
                    log.error("Todo를 찾을 수 없음: todoId={}", todoId);
                    return new CustomException(ErrorType.TODO_NOT_FOUND);
                });

        todoRepository.delete(todo);
        log.info("Todo 삭제 완료: todoId={}", todoId);

        return todoId;
    }
}
