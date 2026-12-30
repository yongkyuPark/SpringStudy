package com.example.mallapi.service;

import com.example.mallapi.dto.TodoDTO;

/**
 * packageName    : com.example.mallapi.service
 * fileName       : TodoService
 * author         : yongkyu1225.park
 * date           : 2026-12-30
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 2026-12-30        yongkyu1225.park       최초 생성
 */
public interface TodoService {

    Long register(TodoDTO todoDTO);

    TodoDTO get(Long tno);

}
