package org.example.socialloginspa.controller;

import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.socialloginspa.dto.ResponseDTO;
import org.example.socialloginspa.dto.TodoDTO;
import org.example.socialloginspa.entity.TodoEntity;
import org.example.socialloginspa.service.TodoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * packageName    : org.example.socialloginspa.controller
 * fileName       : TodoController
 * author         : yongkyu1225.park
 * date           : 2026-12-29
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 2026-12-29        yongkyu1225.park       최초 생성
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/todo")
public class TodoController {

    private final TodoService todoService;

    // 할 일 생성 API
    @PostMapping
    public ResponseEntity<?> createTodo(@AuthenticationPrincipal String userId, @RequestBody
        TodoDTO dto) {
        try {
            TodoEntity entity = TodoDTO.toEntity(dto); // DTO -> Entity 변환
            entity.setId(null);
            entity.setUserId(Long.parseLong(userId));

            List<TodoEntity> entities = todoService.create(entity);

            // 엔티티 리스트 -> DTO 리스트로 변환
            List<TodoDTO> dtos = entities.stream()
                .map(TodoDTO::new)
                .toList();

            // 정상 응답 객체 생성
            ResponseDTO<TodoDTO> response = ResponseDTO.<TodoDTO>builder().data(dtos).build();

            return ResponseEntity.ok().body(response); // 200 OK 응답
        } catch (Exception e) {
            String error = e.getMessage();
            ResponseDTO<TodoDTO> response = ResponseDTO.<TodoDTO>builder().error(error)
                .build();// 에러 응답 객체 생성
            return ResponseEntity.badRequest().body(response); // 400 Bad Request 응답
        }
    }

    // 할 일 목록 조회 API
    @GetMapping
    public ResponseEntity<?> retrieveTodoList(@AuthenticationPrincipal String userId) {
        List<TodoEntity> entities = todoService.retrieve(Long.parseLong(userId)); // 사용자 ID로 할 일 목록 조회

        List<TodoDTO> dtos = entities.stream()
            .map(TodoDTO::new)
            .toList();

        ResponseDTO<TodoDTO> response = ResponseDTO.<TodoDTO>builder().data(dtos).build();

        return ResponseEntity.ok().body(response);
    }

    // 할 일 수정 API
    @PutMapping
    public ResponseEntity<?> updateTodo(@AuthenticationPrincipal String userId,
        @RequestBody TodoDTO dto) {
        TodoEntity entity = TodoDTO.toEntity(dto);
        entity.setUserId(Long.parseLong(userId));

        List<TodoEntity> entities = todoService.update(entity);

        List<TodoDTO> dtos = entities.stream()
            .map(TodoDTO::new)
            .toList();

        ResponseDTO<TodoDTO> response = ResponseDTO.<TodoDTO>builder().data(dtos).build();

        return ResponseEntity.ok().body(response);
    }

    // 할 일 삭제 API
    public ResponseEntity<?> deleteTodo(@AuthenticationPrincipal String userId,
        @RequestBody TodoDTO dto) {
        try {
            TodoEntity entity = TodoDTO.toEntity(dto);
            entity.setUserId(Long.parseLong(userId));

            List<TodoEntity> entities = todoService.delete(entity);

            List<TodoDTO> dtos = entities.stream()
                .map(TodoDTO::new)
                .toList();

            ResponseDTO<TodoDTO> response = ResponseDTO.<TodoDTO>builder().data(dtos).build();

            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            String error = e.getMessage();
            ResponseDTO<TodoDTO> response = ResponseDTO.<TodoDTO>builder().error(error)
                .build();// 에러 응답 객체 생성
            return ResponseEntity.badRequest().body(response); // 400 Bad Request 응답
        }
    }

}
