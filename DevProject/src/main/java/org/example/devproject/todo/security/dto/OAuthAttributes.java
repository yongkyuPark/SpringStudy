package org.example.devproject.todo.security.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
// OAuth 인증 후 반환된 사용자 정보를 담는 DTO 클래스
public class OAuthAttributes {

    // OAuth 제공자로부터 전달받은 사용자 정보 전체 Map
    private Map<String, Object> attributes;

    // OAuth 사용자 식별 키 (예: sub, id)
    private String nameAttributeKey;

    // 사용자 이름
    private String name;

    // 사용자 이메일
    private String email;

    // 사용자 프로필 사진
    private String picture;

    // 사용자 고유 ID
    private String id;

    @Builder
    public OAuthAttributes(
            Map<String, Object> attributes,
            String nameAttributeKey,
            String name,
            String email,
            String picture,
            String id
    ) {
        this.attributes = attributes;
        this.nameAttributeKey = nameAttributeKey;
        this.name = name;
        this.email = email;
        this.picture = picture;
        this.id = id;
    }

    // OAuthAttributes 객체를 생성하는 정적 패토리 메서드
    public static OAuthAttributes of(String registrationId, String userNameAttributeName, Map<String, Object> attributes) {
        if("naver".equals(registrationId)) {
            return ofNaver("id", attributes);
        }
        else if("kakao".equals(registrationId)) {
            return ofKakao("id", attributes);
        }
        else if("github".equals(registrationId)) {
            return ofGitHub("id", attributes);
        }

        return ofGoogle(userNameAttributeName, attributes);
    }

    private static OAuthAttributes ofGoogle(String userNameAttributeName, Map<String, Object> attributes) {
        return OAuthAttributes.builder()
                .name((String) attributes.get("name"))
                .email((String) attributes.get("email"))
                .picture((String) attributes.get("picture"))
                .id((String) attributes.get(userNameAttributeName))
                .attributes(attributes)
                .nameAttributeKey(userNameAttributeName)
                .build();
    }

    private static OAuthAttributes ofNaver(String userNameAttributeName, Map<String, Object> attributes) {
        Map<String, Object> response = (Map<String, Object>)attributes.get("response");

        return OAuthAttributes.builder()
                .name((String) response.get("name"))
                .email((String) response.get("email"))
                .picture((String) response.get("profile_image"))
                .id((String) response.get(userNameAttributeName))
                .attributes(response)
                .nameAttributeKey(userNameAttributeName)
                .build();
    }

    private static OAuthAttributes ofKakao(String userNameAttributeName, Map<String, Object> attributes) {
        Long id = (Long)attributes.get("id");

        Map<String, Object> kakaoAccount = (Map<String, Object>)attributes.get("kakao_account");

        Map<String, Object> profile = (Map<String, Object>)kakaoAccount.get("profile");
        String nickname = (String)profile.get("nickname");
        String profileImageUrl = (String)profile.get("profile_image_url");

        String email = (String)kakaoAccount.get("email");

        return OAuthAttributes.builder()
                .name(nickname)
                .email(email)
                .picture(profileImageUrl)
                .id("" + id)
                .attributes(attributes)
                .nameAttributeKey(userNameAttributeName)
                .build();
    }

    private static OAuthAttributes ofGitHub(String userNameAttributeName, Map<String, Object> attributes) {
        String username = (String)attributes.get("login");
        Integer id = (Integer)attributes.get("id");
        String profileImageUrl = (String)attributes.get("avatar_url");
        String email = (String)attributes.get("email");

        String nickname = username;

        return OAuthAttributes.builder()
                .name(nickname)
                .email(email)
                .picture(profileImageUrl)
                .id("" + id)
                .attributes(attributes)
                .nameAttributeKey(userNameAttributeName)
                .build();
    }

}
