package org.example.socialloginspa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    // 인증 토큰 (JWT 등), 로그인 후 클라이언트에 전달됨
    private String token;

    private String username;

    private String password;

    private Long id;

}
