package org.example.devproject.todo.security.vo;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
// Spring Security에서 사용자 정보를 담는 커스텀 UserDetails 구현 클래스
public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L; // 직렬화 버전 UID

    private final Long userId; // 사용자 고유 ID
    private final String username; // 사용자 이름 (예: 이메일)
    private final String password; // 사용자 비밀번호

    // 사용자의 권한 목록 (ex. ROLE_USER, ROLE_ADMIN 등)
    private final Collection<? extends GrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public Long getUserId() {
        return userId;
    }
}
