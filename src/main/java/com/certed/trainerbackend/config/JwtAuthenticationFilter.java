
package com.certed.trainerbackend.config;

import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.UserRepository;
import com.certed.trainerbackend.service.JwtService;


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
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return path.equals("/api/trainers/save")
                || path.equals("/api/trainers/all")
                || path.equals("/api/trainers/approved")
                || path.equals("/api/partners/save")
                || path.equals("/api/partners/all")
                || path.equals("/api/partners/check-email");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {

            System.out.println("========== JWT FILTER HIT ==========");
System.out.println("REQUEST: " + request.getMethod() + " " + request.getRequestURI());
System.out.println("AUTH HEADER PRESENT: " +
    (request.getHeader("Authorization") != null));
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        System.out.println(
    "REQUEST: " + request.getMethod() +
    " " + request.getServletPath() +
    " | AUTH HEADER PRESENT: " + (authHeader != null)
);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();

        if (token.isEmpty()) {
            SecurityContextHolder.clearContext();
            sendUnauthorized(response, "Authentication token is empty");
            return;
        }

        System.out.println("========== JWT DEBUG ==========");
System.out.println("METHOD: " + request.getMethod());
System.out.println("PATH: " + request.getServletPath());
System.out.println("AUTH HEADER PRESENT: " + (authHeader != null));
System.out.println("BEARER PREFIX PRESENT: " +
        (authHeader != null && authHeader.startsWith("Bearer ")));

        try {

            // Validate JWT.
            Claims claims = jwtService.validateAndGetClaims(token);

            String email = claims.getSubject();
            String tokenRole = claims.get("role", String.class);

            if (email == null || email.isBlank()
                    || tokenRole == null || tokenRole.isBlank()) {

                SecurityContextHolder.clearContext();
                sendUnauthorized(response, "Invalid authentication claims");
                return;
            }

            // Find current user in database.
            Optional<User> optionalUser =
                    userRepository.findByEmailIgnoreCase(email.trim());

            if (optionalUser.isEmpty()) {
                SecurityContextHolder.clearContext();
                sendUnauthorized(response, "User account not found");
                return;
            }

            User user = optionalUser.get();

            // Reject inactive accounts.
            if (!Boolean.TRUE.equals(user.getEnabled())) {

                SecurityContextHolder.clearContext();

                sendUnauthorized(
                        response,
                        "Your account is inactive. Please contact the administrator."
                );

                return;
            }

            // Get current role from database.
            String databaseRole = user.getRole();

            if (databaseRole == null || databaseRole.isBlank()) {
                SecurityContextHolder.clearContext();
                sendUnauthorized(response, "User role is missing");
                return;
            }

            String normalizedTokenRole = normalizeRole(tokenRole);
            String normalizedDatabaseRole = normalizeRole(databaseRole);

            // Reject outdated role in JWT.
            if (!normalizedTokenRole.equals(normalizedDatabaseRole)) {
                SecurityContextHolder.clearContext();
                sendUnauthorized(
                        response,
                        "User role has changed. Please login again."
                );
                return;
            }

            // Authenticate using current database role.
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email.trim(),
                            null,
                            List.of(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + normalizedDatabaseRole
                                    )
                            )
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            System.out.println("JWT EMAIL: " + email);
            System.out.println("DATABASE ROLE: " + normalizedDatabaseRole);
            System.out.println("ACCOUNT ENABLED: " + user.getEnabled());
            System.out.println("AUTHORITIES: " + authentication.getAuthorities());

        } catch (JwtException | IllegalArgumentException e) {

            SecurityContextHolder.clearContext();

            sendUnauthorized(
                    response,
                    "Invalid or expired authentication token"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    private String normalizeRole(String role) {

        String normalized = role.trim().toUpperCase();

        if (normalized.startsWith("ROLE_")) {
            normalized = normalized.substring(5);
        }

        return normalized;
    }

    private void sendUnauthorized(
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"message\":\"" + message + "\"}"
        );
    }
}
