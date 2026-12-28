package org.example.socialloginspa.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.socialloginspa.entity.TodoEntity;
import org.example.socialloginspa.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public List<TodoEntity> create(final TodoEntity entity) {
        validate(entity); // 유효성 검사

        todoRepository.save(entity); // DB에 저장

        log.info("Entity Id : {} is saved.", entity.getId());

        return todoRepository.findByUserId(entity.getUserId());
    }

    private void validate(final TodoEntity entity) {
        if (entity == null) {
            log.warn("Entity cannot be null.");
            throw new RuntimeException("Entity cannot be null.");
        }

        if (entity.getUserId() == null) {
            log.warn("Unknown user.");
            throw new RuntimeException("Unknown user.");
        }
    }

    // 특정 사용자의 모든 할일 목록을 조회
    public List<TodoEntity> retrieve(final Long userId) {
        return todoRepository.findByUserId(userId);
    }

    // 기존 할일 항목을 수정하고, 수정 후 해당 사용자 ID의 할일 목록 반환
    public List<TodoEntity> update(final TodoEntity entity) {
        validate(entity); // 유효성 검사

        // DB에서 기존 엔티티 조회
        final Optional<TodoEntity> original = todoRepository.findById(entity.getId());

        // 존재할 경우 제목과 완료 여부만 수정
        original.ifPresent(todo -> {
            todo.setTitle(entity.getTitle());
            todo.setDone(entity.isDone());

            todoRepository.save(todo);
        });

        return retrieve(entity.getUserId());
    }

    // 할일 항목을 삭제하고, 삭제 후 해당 사용자 ID의 할일 목록 반환
    public List<TodoEntity> delete(final TodoEntity entity) {
        validate(entity); // 유효성 검사

        try {
            todoRepository.delete(entity);
        } catch (Exception e) {
            log.error("error deleting entity ", entity.getId(), e);
            throw new RuntimeException("error deleting entity " + entity.getId());
        }

        return retrieve(entity.getUserId());
    }

}
