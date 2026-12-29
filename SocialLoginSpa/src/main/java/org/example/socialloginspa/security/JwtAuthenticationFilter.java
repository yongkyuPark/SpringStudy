package org.example.socialloginspa.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * packageName    : org.example.socialloginspa.security
 * fileName       : JwtAuthenticationFilter
 * author         : yongkyu1225.park
 * date           : 2026-12-29
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 2026-12-29        yongkyu1225.park       최초 생성
 */
@Slf4j
@RequiredArgsConstructor
@Component
// HTTP 요청에서 JWT 토큰을 추출하고 인증 정보를 설정하는 필터 클래스
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenProvider tokenProvider; // 토큰 검증 및 사용자 ID 추출을 위한 TokenProvider 의존성

    // OPTIONS 요청은 필터를 건너뛰도록 설정 (CORS 사전 요청 등 무시)
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        if (request.getMethod().equals("OPTIONS")) {
            return true; // OPTIONS 메서드는 필터 대상 아님
        }
        return false;
    }

    // 필터 내부 로직: 요청에서 JWT 파싱 -> 검증 -> 인증 객체 생성 -> SecurityContext 설정
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {

        try {
            String token = parseBearerToken(request); // Authorization 헤더에서 JWT 토큰 파싱

            log.info("doFilterInternal");

            if (token != null && !token.equalsIgnoreCase("null")) {
                String userId = tokenProvider.validateAndGetUserId(token); // 토큰 검증 및 사용자 ID 추출
                log.info("Authenticated user ID : " + userId);

                // 사용자 ID를 기반으로 인증 객체 생성 (권한 없음)
                AbstractAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userId, null,
                    AuthorityUtils.NO_AUTHORITIES);

                // 요청 정보 추가 (IP, 세션 등)
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 새로운 SecurityContext 생성 및 인증 객체 설정
                SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
                securityContext.setAuthentication(authentication);

                // 현재 쓰레드에 SecurityContext 등록
                SecurityContextHolder.setContext(securityContext);
            }
        } catch (Exception e) {
            log.error("Could not set user authentication in security context", e);
        }

        // 다음 필터로 요청 전달
        filterChain.doFilter(request, response);
    }

    // Authorization 헤더에서 Bearer 토큰만 추출하는 메서드
    private String parseBearerToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        if(StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // "Bearer " 이후 문자열 추출
        }

        return null;
    }


}
