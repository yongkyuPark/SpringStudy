package org.example.socialloginspa.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.example.socialloginspa.entity.UserEntity;
import org.example.socialloginspa.security.vo.CustomUser;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

@Service
// JWT 토큰을 생성하고 검증하는 역할을 수행하는 클래스
public class TokenProvider {

    // JWT 서명에 사용할 비밀 키 (512비트 이상 추천) - 실무에서는 환경변수로 분리
    private static final String SECRET_KEY = "FlRpX30pMqDbiAkmlfArbrmVkDD4RqISskGZmBFax5oGVxzXXWUzTR5JyskiHMIV9M1Oicegkpi46AdvrcX1E6CmTUBc6IFbTPiD";

    // 비밀 키로부터 HMAC SHA 키 객체 생성
    private static final SecretKey SIGNING_KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    // 사용자 정보를 기반으로 JWT 토큰 생성
    public String create(UserEntity userEntity) {
        // 토큰 만료 시간을 현재 시각으로부터 1일 뒤로 설정
        Date expiryDate = Date.from(Instant.now().plus(1, ChronoUnit.DAYS));

        // JWT 생성 및 반환
        return Jwts.builder()
                .signWith(SIGNING_KEY, SignatureAlgorithm.HS512) // 서명 알고리즘과 키 설정
                .subject(String.valueOf(userEntity.getId())) // 사용자 ID를 subject로 설정
                .issuer("demo app") // 토큰 발급자 정보 설정
                .issuedAt(new Date()) // 토큰 발급 시간 설정
                .expiration(expiryDate) // 만료 시간 설정
                .compact(); // 토큰 생성 완료
    }

    // 토큰을 검증하고, 포함된 사용자 ID(subject)를 반환
    public String validateAndGetUserId(String token) {
        // 토큰 파싱 및 검증 (서명이 유효한지 확인)
        Claims claims = Jwts.parser()
                .verifyWith(SIGNING_KEY) // 서명 키 설정 (SecretKey 타입)
                .build()
                .parseSignedClaims(token) // 토큰 파싱
                .getPayload(); // Payload(Claims) 추출

        return claims.getSubject(); // 사용자 ID(subject) 반환
    }

    public String create(final Authentication authentication) {
        CustomUser userPrincipal = (CustomUser) authentication.getPrincipal();

        Date expiryDate = Date.from(Instant.now().plus(1, ChronoUnit.DAYS));

        return Jwts.builder()
                .setSubject(userPrincipal.getName())
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(SIGNING_KEY, SignatureAlgorithm.HS512)
                .compact();
    }

    // 사용자 ID만을 기반으로 토큰 생성 (예: OAuth 사용자 등)
    public String createByUserId(final Long userId) {
        // 만료일 1일 후 설정
        Date expiryDate = Date.from(Instant.now().plus(1, ChronoUnit.DAYS));

        // 토큰 생성
        return Jwts.builder()
                .subject(String.valueOf(userId)) // 사용자 ID 설정
                .issuedAt(new Date()) // 발급 시각
                .expiration(expiryDate) // 만료 시각
                .signWith(SIGNING_KEY, Jwts.SIG.HS512) // 서명
                .compact(); // 최종 토큰 문자열 생성
    }

}
