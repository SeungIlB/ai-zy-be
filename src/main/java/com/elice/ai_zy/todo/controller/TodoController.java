package com.elice.ai_zy.todo.controller;

import com.elice.ai_zy.global.dto.ErrorResponseDTO;
import com.elice.ai_zy.todo.dto.CreateTodoDTO;
import com.elice.ai_zy.todo.dto.TodoResponseDTO;
import com.elice.ai_zy.todo.dto.UpdateTodoDTO;
import com.elice.ai_zy.todo.entity.Todo;
import com.elice.ai_zy.todo.service.CreateAndUpdateTodoService;
import com.elice.ai_zy.todo.service.DeleteAndRestoreTodoService;
import com.elice.ai_zy.todo.service.impl.ReadTodoServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class TodoController {

    private final CreateAndUpdateTodoService createAndUpdateTodoService;
    private final ReadTodoServiceImpl readTodoService;
    private final DeleteAndRestoreTodoService deleteAndRestoreTodoService;

    @Operation(summary = "할 일 생성", description = "프로젝트 ID에 해당하는 새로운 할 일을 생성합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "할 일 생성 성공", content = @Content(schema = @Schema(implementation = Todo.class))),
            @ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "권한 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "프로젝트를 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/{projectId}/todo")
    public ResponseEntity<Todo> createTodo(@PathVariable String projectId, @RequestBody @Valid CreateTodoDTO createTodoDTO, @AuthenticationPrincipal Jwt jwt) {
        Todo todo = createAndUpdateTodoService.createTodo(createTodoDTO, projectId, jwt);
        return new ResponseEntity<>(todo, HttpStatus.CREATED);
    }

    @Operation(summary = "할 일 조회", description = "특정 프로젝트의 할 일을 ID를 통해 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "할 일 조회 성공", content = @Content(schema = @Schema(implementation = Todo.class))),
            @ApiResponse(responseCode = "404", description = "할 일을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{projectId}/todos/{todoId}")
    public ResponseEntity<Todo> readTodoById(@PathVariable String projectId, @PathVariable String todoId, @AuthenticationPrincipal Jwt jwt) {
        Todo todo = readTodoService.readTodoById(projectId, todoId, jwt);
        return new ResponseEntity<>(todo, HttpStatus.OK);
    }

    @Operation(summary = "할 일 목록 조회", description = "특정 프로젝트의 모든 할 일을 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "할 일 목록 조회 성공", content = @Content(schema = @Schema(implementation = Todo.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{projectId}/todos")
    public ResponseEntity<TodoResponseDTO> readAllTodos(@PathVariable String projectId, @RequestParam int page, @AuthenticationPrincipal Jwt jwt) {
        TodoResponseDTO todos = readTodoService.readAllTodos(projectId, page, jwt);
        return new ResponseEntity<>(todos, HttpStatus.OK);
    }

    @Operation(summary = "할 일 수정", description = "특정 프로젝트의 특정 할 일을 수정합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "할 일 수정 성공", content = @Content(schema = @Schema(implementation = Todo.class))),
            @ApiResponse(responseCode = "404", description = "할 일을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{projectId}/todos/{todoId}")
    public ResponseEntity<Todo> updateTodo(@PathVariable String projectId, @PathVariable String todoId, @RequestBody @Valid UpdateTodoDTO updateTodoDTO, @AuthenticationPrincipal Jwt jwt) {
        Todo updatedTodo = createAndUpdateTodoService.updateTodo(todoId, updateTodoDTO, projectId, jwt);
        return new ResponseEntity<>(updatedTodo, HttpStatus.OK);
    }


    @Operation(summary = "할 일 삭제", description = "특정 프로젝트의 특정 할 일을 삭제합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "할 일 삭제 성공"),
            @ApiResponse(responseCode = "404", description = "할 일을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{projectId}/todos/{todoId}/delete")
    public ResponseEntity<String> deleteTodo(@PathVariable String projectId, @PathVariable String todoId, @AuthenticationPrincipal Jwt jwt) {
        String deletedTodoId = deleteAndRestoreTodoService.deleteTodo(todoId, projectId, jwt);
        return new ResponseEntity<>(deletedTodoId, HttpStatus.NO_CONTENT);
    }


    @Operation(summary = "Todo 복구", description = "삭제된 Todo를 복구합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "할 일 복구 성공", content = @Content(schema = @Schema(implementation = Todo.class))),
            @ApiResponse(responseCode = "400", description = "이미 복구된 할 일", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "권한 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "할 일 또는 프로젝트를 찾을 수 없음", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "서버 오류", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{projectId}/todos/{todoId}/restore")
    public ResponseEntity<Todo> restoreTodo(@PathVariable String todoId, @PathVariable String projectId, @AuthenticationPrincipal Jwt jwt) {

        Todo restoredTodo = deleteAndRestoreTodoService.restoreTodo(todoId, projectId, jwt);
        return ResponseEntity.ok(restoredTodo);
    }

}
