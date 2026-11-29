package com.example.main.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())

            .securityContext(context -> context.securityContextRepository(securityContextRepository()))

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/index.html", "/*.html",
                    "/css/**", "/js/**", "/media/**", "/favicon.ico",
                    "/admin", "/admin/**"
                ).permitAll()

                .requestMatchers("/api/auth/**", "/auth/**", "/api/chatbot", "/api/chatbot/**", "/chatbot", "/chatbot/**").permitAll()

                .requestMatchers(org.springframework.http.HttpMethod.GET,
                    "/api/movies/**", "/movies/**",
                    "/api/genres/**", "/genres/**",
                    "/api/cinemas/**", "/cinemas/**",
                    "/api/cinema-systems/**", "/cinema-systems/**",
                    "/api/movie-system-links/**", "/movie-system-links/**",
                    "/api/showtimes/**", "/showtimes/**",
                    "/api/recommendations", "/api/recommendations/**", "/recommendations", "/recommendations/**",
                    "/api/user/ratings/all/**", "/user/ratings/all/**"
                ).permitAll()

                .requestMatchers(
                    "/api/user/ratings/**", "/user/ratings/**",
                    "/api/user/wishlist/**", "/user/wishlist/**",
                    "/api/user/**", "/user/**"
                ).authenticated()

                .requestMatchers(
                    "/api/admin/**", "/api/staff/**", "/admin/**", "/staff/**",
                    "/api/users/**", "/users/**"
                ).hasAnyRole("ADMIN", "STAFF")

                .anyRequest().authenticated()
            )

            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"success\":false,\"message\":\"Bạn chưa đăng nhập hoặc phiên làm việc đã hết hạn\"}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.getWriter().write("{\"success\":false,\"message\":\"Bạn không đủ quyền thực hiện thao tác này\"}");
                })
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            );

        return http.build();
    }
}
