package org.example.socialloginspa.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.socialloginspa.entity.UserEntity;
import org.example.socialloginspa.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;

    // 새 사용자를 등록하는 메서드
    public UserEntity create(final UserEntity userEntity) {
        // 사용자 정보가 null이거나 username이 없으면 예외 발생
        if (userEntity == null || userEntity.getUsername() == null) {
            throw new RuntimeException("Invalid arguments");
        }

        final String username = userEntity.getUsername();

        // 이미 같은 사용자명이 존재하는지 확인
        if(userRepository.existsByUsername(username)) {
            log.warn("Username already exists {}", username);
            throw new RuntimeException("Username already exists");
        }

        return userRepository.save(userEntity);
    }

    // 사용자 인증 메서드: username과 password를 비교하여 사용자 반환
    public UserEntity getByCredentials(final String username, final String password, final PasswordEncoder encoder) {
        final UserEntity originalUser = userRepository.findByUsername(username);

        if (originalUser != null && encoder.matches(password, originalUser.getPassword())) {
            return originalUser; // 인증 성공 시 사용자 객체 반환
        }

        return null;
    }

}
