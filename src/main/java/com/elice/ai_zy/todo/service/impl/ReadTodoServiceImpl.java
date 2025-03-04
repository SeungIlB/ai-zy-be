package com.elice.ai_zy.todo.service.impl;

import com.auth0.json.mgmt.users.User;
import com.elice.ai_zy.global.service.EntityFinderService;
import com.elice.ai_zy.projects.entity.Project;
import com.elice.ai_zy.todo.dto.TodoResponseDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.repository.TodoRepository;
import com.elice.ai_zy.todo.service.ReadTodoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
@RequiredArgsConstructor
public class ReadTodoServiceImpl implements ReadTodoService {
    private final TodoRepository todoRepository;
    private final EntityFinderService entityFinderService;
    @Value("${pagination.proceedings.page-size}") // 환경 변수에서 가져오도록 수정 (기본값 7)
    private int pageSize;

    @Transactional(readOnly = true)
    public Todo readTodoById(String projectId, String todoId, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        log.info("Todo 조회 요청: projectId={}, todoId={}, username={}", projectId, todoId, owner);
        Project project = entityFinderService.findProjectById(projectId);
        Todo todo = entityFinderService.findTodoById(todoId);
        entityFinderService.checkTodoBelongsToProject(todo, projectId);

        return todo;
    }

    @Transactional(readOnly = true)
    public TodoResponseDTO readAllTodos(String projectId, int page, Jwt jwt) {
        User owner = entityFinderService.findUserByJwt(jwt);
        log.info("전체 Todo 조회 요청: projectId={}, page={}, username={}", projectId, page, owner);
        entityFinderService.findProjectById(projectId);

        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Todo> todoPage = todoRepository.findByProjectIdAndDeletedAtIsNull(projectId, pageRequest);

        log.info("조회된 Todo 개수: {}", todoPage.getNumberOfElements());

        TodoResponseDTO responseDTO = new TodoResponseDTO();
        responseDTO.setContent(todoPage.getContent()); // Page에서 content만 추출하여 DTO에 설정

        return responseDTO;
    }
}
