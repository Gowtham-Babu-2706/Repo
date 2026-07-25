package com.project.backend;

import com.project.backend.OauthGithub.OAuthSuccessHandler;
import com.project.backend.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * SecurityConfig — Spring Security configuration for the RepoSpec backend.
 *
 * Auth strategy:
 *   - STATELESS sessions: no server-side session is created or used.
 *     Each request must carry a valid JWT in the Authorization header.
 *   - JWT processing is handled by {@link JwtAuthenticationFilter}, which runs
 *     before the default UsernamePasswordAuthenticationFilter.
 *
 * OAuth2:
 *   - GitHub login is enabled via spring-security-oauth2-client.
 *   - On success, {@link OAuthSuccessHandler} mints a JWT and redirects to the frontend.
 *
 * CORS:
 *   - Allowed origin: http://localhost:5173  (Vite dev server)
 *   - Credentials allowed so the browser can send the Authorization header.
 *   - In production, replace with the deployed frontend domain.
 *
 * Public routes (no JWT required):
 *   /api/v3/auth/**  — login, register, /me
 *   /oauth2/**       — GitHub OAuth callback
 *   Swagger UI paths — for API documentation browsing
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final OAuthSuccessHandler oAuthSuccessHandler;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, OAuthSuccessHandler oAuthSuccessHandler) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.oAuthSuccessHandler = oAuthSuccessHandler;
    }

    /** BCrypt is the industry-standard password hashing algorithm. Cost factor defaults to 10. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Defines the security filter chain applied to all incoming HTTP requests.
     *
     * Filter order (relevant ones):
     *   1. CORS pre-flight check
     *   2. JwtAuthenticationFilter (custom) — validates Bearer token
     *   3. UsernamePasswordAuthenticationFilter — not used (stateless), but our filter is before it
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, OAuthSuccessHandler oAuthSuccessHandler) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable) // CSRF not needed for stateless JWT APIs
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v3/auth/**").permitAll()       // login / register / me
                        .requestMatchers("/oauth2/**").permitAll()             // GitHub OAuth flow
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .anyRequest().authenticated()                         // everything else needs JWT
                )
                .oauth2Login(auth -> auth.successHandler(oAuthSuccessHandler))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS configuration applied globally to all routes.
     *
     * NOTE: Update allowedOrigins when deploying to production.
     *       Using "*" for origins would break allowCredentials(true).
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173")); // Vite dev server
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true); // needed for Authorization header

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

