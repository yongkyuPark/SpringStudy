package org.example.devproject.todo.security.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.example.devproject.todo.entity.User;
import org.example.devproject.todo.repository.UserRepository;
import org.example.devproject.todo.security.dto.OAuthAttributes;
import org.example.devproject.todo.security.vo.CustomUser;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClient;

@RequiredArgsConstructor
@Slf4j
@Service
// OAuth2 로그인 후 사용자 정보를 처리하는 커스텀 OAuth2UserService 구현 클래스
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
	
	private final UserRepository userRepository;
    private static final RestClient GITHUB_CLIENT = RestClient.create("https://api.github.com");

    // SecurityConfig에서 주입받는 대신 직접 생성하여 사용 (순환참조 방지)
	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // OAuth2 로그인 시 사용자 정보를 불러오고 처리하는 메서드
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    	log.info("loadUser");

        // 기본 OAuth2UserService를 통해 사용자 정보 조회
        OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
        OAuth2User oAuth2User = delegate.loadUser(userRequest);

        // OAuth2 서비스 등록 ID (예: google, kakao 등)
        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        // 사용자 식별 키 (예: sub, id)
        String userNameAttributeName = userRequest.getClientRegistration().getProviderDetails()
                .getUserInfoEndpoint().getUserNameAttributeName();
        
        log.info("loadUser registrationId = " + registrationId);
        log.info("loadUser userNameAttributeName = " + userNameAttributeName);

        // OAuthAttributes 객체로 사용자 정보 매핑
        OAuthAttributes attributes = OAuthAttributes.of(registrationId, userNameAttributeName, oAuth2User.getAttributes());

        // 속성 정보 추출
        String nameAttributeKey = attributes.getNameAttributeKey();
        String name = attributes.getName();
        String email = attributes.getEmail();
        String picture = attributes.getPicture();
        String id = attributes.getId();
        String socialType = "";
        
        if("naver".equals(registrationId)) {
        	socialType = "naver";
        }
        else if("kakao".equals(registrationId)) {
        	socialType = "kakao";
        }
        else if("github".equals(registrationId)) {
        	socialType = "github";
        	
        	if(email == null) {
        		log.info("loadUser userRequest.getAccessToken().getTokenValue() = " + userRequest.getAccessToken().getTokenValue());
            	
        		email = getEmailFromGitHub(userRequest.getAccessToken().getTokenValue());
            	
            	log.info("loadUser GitHub email = " + email);
        	}
        }
        else {
        	socialType = "google";
        }
        
        log.info("loadUser nameAttributeKey = " + nameAttributeKey);
        log.info("loadUser id = " + id);
        log.info("loadUser socialType = " + socialType);
        log.info("loadUser name = " + name);
        log.info("loadUser email = " + email);
        log.info("loadUser picture = " + picture);
        
        log.info("loadUser attributes = " + attributes);
        
        if(name == null) name = "";
        if(email == null) email = "";

        // 기본 권한 부여
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        // 일반 사용자 권한 부여
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
        authorities.add(authority);

        // 이메일로 사용자 존재 여부 조회
        Optional<User> optionalUser = userRepository.findByUsername(email);
        
        User createdUser = null;
        // 존재하지 않으면 새 사용자 생성 및 저장
        if(optionalUser.isEmpty()) {
        	User user = new User();
            user.setUsername(email); // 이메일을 username으로 사용
            user.setPassword(passwordEncoder.encode("1234")); // 기본 비밀번호 설정 (임시 값)
            user.setSocialId(id); // 소셜 서비스에서 받은 사용자 고유 ID
            user.setSocialType(socialType); // 소셜 로그인 유형 저장
            
            createdUser = userRepository.save(user); // DB에 저장
        }
        else {
            // 존재하면 해당 사용자 사용
        	createdUser = optionalUser.orElseThrow(); // Optional에서 User 꺼냄
        }

        // DB에 저장된 사용자 ID
        Long userId = createdUser.getId();

        // 사용자 정보를 담은 CustomUser 객체 생성
        CustomUser customUser = new CustomUser(userId, email, authorities, attributes);

        return customUser; // OAuth2User 리턴
    }
    
    private String getEmailFromGitHub(String accessToken) {
        List<GitHubEmail> emails = GITHUB_CLIENT.get()
                .uri("/user/emails")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .retrieve()
                .body(new ParameterizedTypeReference<List<GitHubEmail>>() {});

        if (emails == null) {
            return null;
        }

        return emails.stream()
                .filter(e -> e.primary() && e.verified())
                .map(GitHubEmail::email)
                .findFirst()
                .orElse(null);
    }

    private record GitHubEmail(String email, boolean primary, boolean verified) {}
}
