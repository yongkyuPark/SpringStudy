package org.example.devproject.todo.service;

import lombok.RequiredArgsConstructor;
import org.example.devproject.todo.entity.User;
import org.example.devproject.todo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // 비밀번호 암호화를 위한 인코더

    public User registerUser(String username, String password) {
        // 이미 동일한 username이 존재하는지 확인
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists"); // 존재할 경우 예외 발생
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); // 비밀번호 암호화 후 설정

        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

}
