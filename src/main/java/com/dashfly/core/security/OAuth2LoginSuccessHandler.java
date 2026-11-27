package com.dashfly.core.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.dashfly.core.domain.User;
import com.dashfly.core.repository.UserRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler  implements AuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    
    public OAuth2LoginSuccessHandler(com.dashfly.core.security.JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        // OAuth2User로부터 사용자 정보 추출
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("사용자 없음"));

        // JWT 토큰 생성
        String accessToken = jwtUtil.generateAccessToken(user.getName(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getName());

        // JSON 응답으로 토큰 보내기
        response.setContentType("application/json;charset=UTF-8");
        String json = String.format(
            "{\"accessToken\":\"%s\", \"refreshToken\":\"%s\"}",
            accessToken,
            refreshToken
        );
        response.getWriter().write(json);
    }
}
