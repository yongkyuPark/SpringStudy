package org.example.devproject.todo.security.vo;

import java.util.Collection;
import java.util.Map;
import lombok.Getter;
import org.example.devproject.todo.security.dto.OAuthAttributes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

/**
 * packageName    : org.example.devproject.todo.security.vo
 * fileName       : CustomUser
 * author         : yongkyu1225.park
 * date           : 2026-12-28
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 2026-12-28        yongkyu1225.park       최초 생성
 */
@Getter
// 일반 로그인과 OAuth2 로그인을 모두 처리할 수 있는 사용자 인증 객체
public class CustomUser implements UserDetails, OAuth2User {

    private static final long serialVersionUID = 1L;

    // DB의 사용자 고유 ID
    private Long userId;

    // 사용자명 (email로 사용)
    private String username;

    // 일반 로그인 사용자만 사용 (OAuth2는 null)
    private String password;

    // 사용자 권한 목록
    private Collection<? extends GrantedAuthority> authorities;

    // OAuth2에서 전달된 사용자 정보
    private Map<String, Object> attributes;

    // 일반 로그인 사용자를 위한 생성자
    public CustomUser(Long userId, String username, String password, Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.authorities = authorities;
        this.attributes = null; // 일반 로그인은 OAuth2 속성이 없으므로 null
    }

    // OAuth2 로그인 사용자를 위한 생성자
    public CustomUser(Long userId, String username, Collection<? extends GrantedAuthority> authorities, OAuthAttributes oAuthAttributes) {
        this.userId = userId;
        this.username = username;
        this.authorities = authorities;
        this.attributes = oAuthAttributes.getAttributes(); // OAuth2에서 받은 속성 정보 저장
        this.password = null; // OAuth2 로그인 사용자는 비밀번호가 필요 없음
    }

    @Override
    public String getName() {
        return username;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 계정이 만료되지 않았음을 명시
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // 계정이 잠겨 있지 않음을 명시
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 자격 증명이 만료되지 않았음을 명시
    }

    @Override
    public boolean isEnabled() {
        return true; // 계정이 활성화되어 있음을 명시
    }

    public Long getUserId() {
        return userId;
    }

}
