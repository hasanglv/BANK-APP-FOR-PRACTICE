package com.banking.bank_app.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        System.out.println("=== HEADER: " + header);

        if(header != null && header.startsWith("Bearer")){
            String token = header.substring(7);
            System.out.println("=== TOKEN VALID?: " + jwtUtil.isTokenValid(token));
            if (jwtUtil.isTokenValid(token)){
                String username = jwtUtil.extractUsername(token);
                System.out.println("=== USERNAME FROM TOKEN: " + username);
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    System.out.println("=== USER FOUND: " + userDetails.getUsername());
                    var auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } catch (Throwable e) {
                    System.out.println("=== EXCEPTION IN loadUserByUsername: " + e.getMessage());
                }
            }
        }
        filterChain.doFilter(request,response);
    }
}
