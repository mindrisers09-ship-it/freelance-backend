
package com.certed.trainerbackend.config;

import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // =========================================================
    // DISABLE AUTOMATIC SERVLET FILTER REGISTRATION
    // =========================================================

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(filter);
        registration.setEnabled(false);

        return registration;
    }

    // =========================================================
    // PASSWORD ENCODER
    // =========================================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // =========================================================
    // SECURITY FILTER CHAIN
    // =========================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // CSRF
            .csrf(csrf -> csrf.disable())

            // CORS
            .cors(cors ->
                cors.configurationSource(corsConfigurationSource())
            )

            // SESSION
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // =================================================
            // AUTHORIZATION RULES
            // IMPORTANT: ORDER MATTERS
            // =================================================

            .authorizeHttpRequests(auth -> auth

                // -------------------------------------------------
                // ERROR
                // -------------------------------------------------

                .requestMatchers("/error").permitAll()

                // -------------------------------------------------
                // OPTIONS / CORS PREFLIGHT
                // -------------------------------------------------

                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // =================================================
                // EMPLOYEE APIs
                // =================================================

                // Admin and Employee can access their own profile
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/employees/my-profile"
                ).hasAnyRole("ADMIN", "EMPLOYEE")

                // Admin and Employee can reach employee list.
                // Employee page permission must be checked in controller.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/employees"
                ).hasAnyRole("ADMIN", "EMPLOYEE")

                // Only Admin can create employees
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/employees"
                ).hasRole("ADMIN")

                // Only Admin can assign employee permissions
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/employees/*/permissions"
                ).hasRole("ADMIN")

                // All other employee management APIs are Admin-only
                .requestMatchers(
                    "/api/employees",
                    "/api/employees/**"
                ).hasRole("ADMIN")

                // =================================================
                // AUTH APIs
                // =================================================

                // Only Admin can view all user accounts
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/users"
                ).hasRole("ADMIN")

                // Public authentication APIs
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password"
                ).permitAll()

                // =================================================
                // ADMIN APIs
                // =================================================
// Training requirements: Admin and Employee can reach the API.
// Employee permission must be validated in the controller.
.requestMatchers(
    HttpMethod.GET,
    "/api/training-requirements",
    "/api/training-requirements/**"
).hasAnyRole("ADMIN", "EMPLOYEE")
             // Employees may request these pages' data.
// Their assigned page permissions must also be checked in the controllers.
.requestMatchers(
    HttpMethod.GET,
    "/api/admin/invitations",
    "/api/admin/invitations/pending",
    "/api/admin/jobs/recent",
    "/api/admin/dashboard/summary"
).hasAnyRole("ADMIN", "EMPLOYEE")



.requestMatchers("/api/admin", "/api/admin/**")
.hasRole("ADMIN")

// All other admin APIs remain ADMIN-only.

                // =================================================
                // TRAINER APIs
                // =================================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/trainers/approved"
                ).permitAll()

                .requestMatchers(
                    "/api/trainers/all",
                    "/api/trainers/save"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/trainers/*/resume-file"
                ).authenticated()

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/trainers/*/resume-file"
                ).authenticated()

                // Partner sends invitations to trainers
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/trainers/*/invite"
                ).hasRole("PARTNER")

                // Partner views trainer profile
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/trainers/*/view"
                ).hasRole("PARTNER")

                // Partner and Admin can download trainer resumes
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/trainers/resume/*"
                ).hasAnyRole("PARTNER", "ADMIN")

                // Only Admin can update trainer account status
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/trainers/*/account-status"
                ).hasRole("ADMIN")

                // =================================================
                // PARTNER APIs
                // =================================================

                // Public partner registration
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/partners/save"
                ).permitAll()

                // Public partner listing and email check
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/partners/all",
                    "/api/partners/check-email"
                ).permitAll()

                // Admin can update partner status
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/partners/*/status"
                ).hasRole("ADMIN")

                // Partner and Admin can update partner profile
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/partners/*"
                ).hasAnyRole("PARTNER", "ADMIN")

                // Only Admin can update partner account status
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/partners/*/account-status"
                ).hasRole("ADMIN")

                // =================================================
                // DEPARTMENT APIs
                // =================================================

                .requestMatchers(
                    "/api/departments",
                    "/api/departments/**"
                ).permitAll()

                // =================================================
                // JOB APIs
                // =================================================

                // Anyone can view jobs
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/jobs",
                    "/api/jobs/**"
                ).permitAll()

                // Partner can create jobs
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/jobs"
                ).hasRole("PARTNER")

                // Partner and Admin can update jobs
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/jobs/*"
                ).hasAnyRole("PARTNER", "ADMIN")

                // Partner and Admin can update job status
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/jobs/*/status"
                ).hasAnyRole("PARTNER", "ADMIN")

                // Partner and Admin can delete jobs
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/jobs/*"
                ).hasAnyRole("PARTNER", "ADMIN")

                // =================================================
                // JOB APPLICATION APIs
                // =================================================

                .requestMatchers(
                    "/api/job-applications",
                    "/api/job-applications/**"
                ).permitAll()

                // =================================================
                // FOLLOW-UP APIs
                // =================================================

                .requestMatchers(
                    "/api/followups",
                    "/api/followups/**"
                ).permitAll()

                // =================================================
                // LEAD APIs
                // =================================================

                .requestMatchers(
                    "/api/leads",
                    "/api/leads/**"
                ).permitAll()

                // =================================================
                // INTERVIEW APIs
                // =================================================

                .requestMatchers(
                    "/api/interviews",
                    "/api/interviews/**"
                ).permitAll()

                // =================================================
                // NOTIFICATION APIs
                // =================================================

                .requestMatchers(
                    "/api/notifications",
                    "/api/notifications/**"
                ).permitAll()

                // =================================================
                // SUBSCRIPTION APIs
                // =================================================

                .requestMatchers(
                    "/api/user-subscriptions",
                    "/api/user-subscriptions/**"
                ).permitAll()

                .requestMatchers(
                    "/api/subscription-products",
                    "/api/subscription-products/**"
                ).permitAll()

                .requestMatchers(
                    "/api/subscription-purchases",
                    "/api/subscription-purchases/**"
                ).hasAnyRole("PARTNER", "ADMIN", "EMPLOYEE")

                // =================================================
                // FREELANCE APIs
                // =================================================

                .requestMatchers(
                    "/api/freelance/projects",
                    "/api/freelance/projects/**"
                ).permitAll()

                // =================================================
                // COMPANY DETAILS APIs
                // =================================================

                // Admin, Partner and Employee can view company details
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/company-details/partner/**"
                ).hasAnyRole("ADMIN", "PARTNER", "EMPLOYEE")

                // Only Admin can update company verification
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/company-details/partner/**"
                ).hasRole("ADMIN")

                // =================================================
                // PARTNER JOB ALERTS
                // =================================================

                .requestMatchers(
                    "/api/partner/job-alerts",
                    "/api/partner/job-alerts/**"
                ).hasRole("PARTNER")

                // =================================================
                // UPLOAD FILES
                // =================================================

                .requestMatchers(
                    "/uploads/**"
                ).permitAll()

                // =================================================
                // DEFAULT
                // =================================================
// =================================================
// CONTACT MESSAGE APIs
// =================================================

// Public: Submit Contact Us message
.requestMatchers(
    HttpMethod.POST,
    "/api/contact-messages"
).permitAll()

// Admin: View and manage Contact Us messages
// Admin and Employee can reach Contact Messages API.
// Employee permission must be validated in the controller.
.requestMatchers(
    "/api/contact-messages",
    "/api/contact-messages/**"
).hasAnyRole("ADMIN", "EMPLOYEE")
                .anyRequest().authenticated()
            );

        // Register JWT filter in Spring Security chain
        http.addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }

    // =========================================================
    // CORS CONFIGURATION
    // =========================================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
    List.of(
        "http://localhost:3000",
        "http://localhost:5173",
        "https://freelance.certedtechnologies.com",
        "https://workdofreelance.com",
        "https://www.workdofreelance.com"
    )
);
        configuration.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "PATCH",
                "OPTIONS"
            )
        );

        configuration.setAllowedHeaders(
            List.of("*")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**",
            configuration
        );

        return source;
    }
}
