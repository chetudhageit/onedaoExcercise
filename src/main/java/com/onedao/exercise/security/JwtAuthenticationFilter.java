package com.onedao.exercise.security;

import com.onedao.exercise.repository.InMemoryUserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final InMemoryUserRepository users;

    public JwtAuthenticationFilter(JwtService jwtService, InMemoryUserRepository users) {
        this.jwtService = jwtService;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parse(header.substring(7));
                users.findByUsername(claims.getSubject())
                        .filter(u -> u.isVerified())
                        .ifPresent(u -> {
                            var auth = new UsernamePasswordAuthenticationToken(u.getUsername(), null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + u.getUserType().name())));
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        });
            } catch (JwtException | IllegalArgumentException e) {
                req.setAttribute("jwt_error", "Invalid or expired token");
            }
        }
        chain.doFilter(req, res);
    }
}
