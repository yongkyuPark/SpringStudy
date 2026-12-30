package com.example.mallapi.repository;

import com.example.mallapi.domain.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * packageName    : com.example.mallapi.repository
 * fileName       : TodoRepository
 * author         : yongkyu1225.park
 * date           : 2026-12-30
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 2026-12-30        yongkyu1225.park       최초 생성
 */
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // title로 검색하는 페이징 처리
    Page<Todo> findByTitleContaining(String title, Pageable pageable);

}
