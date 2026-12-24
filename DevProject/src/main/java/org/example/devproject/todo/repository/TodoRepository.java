package org.example.devproject.todo.repository;

import org.example.devproject.todo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 투두 엔티티를 위한 JPA Repository 인터페이스
// 기본적인 CRUD 메서드를 JpaRepository에서 상속받아 사용할 수 있음
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // 특정 사용자 ID에 해당하는 할 일 목록을 조회하는 메서드
    // 메서드 이름을 기반으로 Spring Data JPA가 쿼리를 자동 생성함
    List<Todo> findByUserId(Long userId); // user_id로 할 일 목록을 조회

    // SELECT * FROM todos WHERE user_id = ?;
}
