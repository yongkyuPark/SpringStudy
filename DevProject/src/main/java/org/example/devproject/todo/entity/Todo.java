package org.example.devproject.todo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter // Lombok을 사용하여 getter 메서드 자동 생성
@Setter // Lombok을 사용하여 setter 메서드 자동 생성
@Entity // JPA에서 이 클래스가 엔티티임을 명시
@Table(name = "todos") // 이 엔티티가 매핑될 테이블 이름을 "todos"로 지정
public class Todo {

    @Id // 기본 키(primary key)로 지정
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 기본 키 값을 DB에서 자동 생성 (Auto Increment)
    private Long id; // 할 일의 고유 ID

    private String title; // 할 일 제목
    private String description; // 할 일 설명
    private boolean completed; // 완료 여부 (true: 완료됨, false: 미완료)

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false) // 외래 키로 user_id 칼럼을 사용하며, null을 허용하지 않음
    private User user; // 이 할 일을 소유한 사용자

}
