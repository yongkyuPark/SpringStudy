package org.example.devproject.todo.security.vo;

import org.example.devproject.todo.security.dto.OAuthAttributes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;

import java.util.Collection;

public class CustomOAuth2User extends DefaultOAuth2User {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String nickname;

    public CustomOAuth2User(
            Long userId,
            String username,
            String nickname,
            Collection<? extends GrantedAuthority> authorities,
            OAuthAttributes attributes
    ) {
        super(authorities, attributes.getAttributes(), attributes.getNameAttributeKey());

        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
    }

    // DefaultOAuth2User의 getName() 오버라이딩 -> 사용자명 반환
    @Override
    public String getName() {
        return username;
    }

    public String getUsername() {
        return username;
    }

    public String getNickname() {
        return nickname;
    }

    public Long getUserId() {
        return userId;
    }
}
