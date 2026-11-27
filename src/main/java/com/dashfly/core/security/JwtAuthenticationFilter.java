package com.dashfly.core.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService uds) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = uds;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String accessToken = authHeader.substring(7);
            if (jwtUtil.validateToken(accessToken)) {
                String username = jwtUtil.extractUsername(accessToken);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);

                // ✅ Role 추출
                String role = null;
                if (userDetails instanceof CustomUserDetails) {
                    role = ((CustomUserDetails) userDetails).getRole(); // ADMIN, USER 등
                }

                // ✅ 토큰 재발급
                if (jwtUtil.isTokenExpiringSoon(accessToken)) {
                    String refreshToken = request.getHeader("X-Refresh-Token");

                    if (refreshToken != null && jwtUtil.validateToken(refreshToken) && role != null) {
                        String newAccessToken = jwtUtil.generateAccessToken(username, role);
                        response.setHeader("Authorization", "Bearer " + newAccessToken);
                    }
                }
            }
        }

        chain.doFilter(request, response);
    }
}