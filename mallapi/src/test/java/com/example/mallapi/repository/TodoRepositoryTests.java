package com.example.mallapi.repository;

import com.example.mallapi.domain.QTodo;
import com.example.mallapi.domain.Todo;
import com.querydsl.jpa.JPQLQueryFactory;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * packageName    : com.example.mallapi.repository
 * fileName       : TodoRepositoryTests
 * author         : yongkyu1225.park
 * date           : 2026-12-30
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 2026-12-30        yongkyu1225.park       최초 생성
 */
@SpringBootTest
@Log4j2
public class TodoRepositoryTests {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private JPQLQueryFactory queryFactory;

    @Test
    @Disabled
    public void testInsert() {

        for (int i = 1; i <= 100; i++) {
            Todo todo = Todo.builder()
                .title("Title..." + i)
                .dueDate(LocalDate.of(2026, 12, 31))
                .writer("user00")
                .build();
            todoRepository.save(todo);
        }
    }

    @Test
    @Disabled
    public void testRead() {
        Long tno = 1L;

        Optional<Todo> result = todoRepository.findById(tno);

        Todo todo = result.orElseThrow();

        log.info(todo);
    }

    @Test
    @Disabled
    public void testUpdate() {
        //먼저 로딩하고 엔티티 객체를 변경
        Long tno = 1L;

        Optional<Todo> result = todoRepository.findById(tno);

        Todo todo = result.orElseThrow();

        todo.changeTitle("Title...Updated");
        todo.changeComplete(true);
        todo.changeDueDate(LocalDate.of(2024, 10, 10));

        todoRepository.save(todo);
    }

    @Test
    @Disabled
    public void testDelete() {
        Long tno = 1L;

        todoRepository.deleteById(tno);
    }

    @Test
    public void testPaging() {

        Pageable pageable = PageRequest.of(0, 10, Sort.by("tno").descending());

        Page<Todo> result = todoRepository.findAll(pageable);

        log.info(result.getTotalPages());
        log.info(result.getTotalElements());

    }

    @Test
    public void testSearch1() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("tno").descending());

        Page<Todo> result = todoRepository.findByTitleContaining("1", pageable);

        result.stream().forEach(todo -> log.info(todo));
    }

    // QTodo를 이용해서 title로 '11'이라는 글자가 있는 데이터 검색
    @Test
    public void testSearch2() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("tno").descending());

        // JPQLQueryFactory를 이용해서 검색
        QTodo qTodo = QTodo.todo;
        List<Todo> list = queryFactory.selectFrom(qTodo)
            .where(qTodo.title.contains("11")).fetch();

        log.info(list);
    }

}
