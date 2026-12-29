package org.example.socialloginspa.repository;

import org.example.socialloginspa.entity.TodoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<TodoEntity, Long> {

    List<TodoEntity> findByUserId(Long userId);

    @Query("SELECT t FROM TodoEntity t WHERE t.userId = :userId")
    List<TodoEntity> findByUserIdQuery(@Param("userId") Long userId);

}
