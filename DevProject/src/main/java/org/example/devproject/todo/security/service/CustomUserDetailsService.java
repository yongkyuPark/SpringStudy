package org.example.devproject.todo.security.service;

import lombok.RequiredArgsConstructor;
import org.example.devproject.todo.entity.User;
import org.example.devproject.todo.repository.UserRepository;
import org.example.devproject.todo.security.vo.CustomUser;
import org.example.devproject.todo.security.vo.CustomUserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
// Spring Security에서 사용자 인증 정보를 불러오기 위한 서비스 클래스
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // username(email)을 기준으로 사용자 정보를 로딩하는 메서드
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("CustomUserDetailsService loadUserByUsername");

        // username으로 사용자 정보를 조회, 없으면 예외 발생
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Long userId = user.getId();
        String email = user.getUsername();
        String password = user.getPassword();

        // 권한 리스트 생성 및 "ROLE_USER" 권한 추가
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
        authorities.add(authority);

        // CustomUser 객체 생성: UserDetails 및 OAuth2User를 구현한 사용자 객체
        CustomUser customUser = new CustomUser(userId, email, password, authorities);

        return customUser; // 인증 처리를 위해 반환
    }
}
