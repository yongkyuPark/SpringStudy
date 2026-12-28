package org.example.devproject.todo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String password;

    private String socialType; // 소셜 로그인 유형 (예: GOOGLE, KAKAO 등)

    private String socialId; // 소셜 로그인 ID (외부 제공자에서 받은 사용자 식별자)

    // 사용자와 할 일 간의 1:N 관계 매핑
    // mappedBy는 투두 엔티티의 "user" 필드를 기준으로 관계를 설정함
    @OneToMany(mappedBy = "user")
    private Set<Todo> todos; // 사용자가 소유한 할 일 목록

}
