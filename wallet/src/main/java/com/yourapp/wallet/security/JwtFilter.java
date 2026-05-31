package com.yourapp.wallet.security;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component

public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtFilter(JwtUtil jwtUtil, @Lazy UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws jakarta.servlet.ServletException, java.io.IOException {

        // ดึง Header การยืนยันตัวตน
        String header = request.getHeader("Authorization");

        // ถ้ามี Bearer และ header ไม่มีค่าว่าง
        if (header != null && header.startsWith("Bearer ")) {

            try {
                // ตัด Bearer ออกเหลือ Token
                String token = header.substring(7);

                // ดึง username ออกมาจกา Token
                String username = jwtUtil.extractUsername(token);

                // ตรวจสอบว่ามี username และยังไม่มีการยืนยันตัวตนในระบบ
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // โหลดข้อมูล User
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // ตรวจ Token ว่าถูกต้องหรือไม่
                    if (jwtUtil.isTokenValid(token, userDetails)) {

                        // บอก Spring Security ว่า user Login แล้ว
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userDetails,
                                null, userDetails.getAuthorities());

                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }

            } catch (Exception e) {
                SecurityContextHolder.clearContext();
                // response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }
        }

        filterChain.doFilter(request, response);
    }
}
