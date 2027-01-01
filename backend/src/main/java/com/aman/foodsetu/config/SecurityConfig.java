package com.aman.foodsetu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

import java.io.IOException;

/**
 * Central security rules: which endpoints are public, which need a
 * login, and which need a specific role.
 *
 * Auth is stateless: no server sessions, every request carries its JWT.
 * CSRF protection is disabled because we do not use cookies/sessions —
 * the token travels in the Authorization header, which a malicious
 * site cannot set for our API.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(JwtFilter jwtFilter,
                          CorsConfigurationSource corsConfigurationSource) {
        this.jwtFilter = jwtFilter;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public: register/login, browse, listing detail, impact stats
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/stats/public").permitAll()
                        // Donor's own listings must be matched BEFORE the public
                        // /listings/{id} pattern below, or "mine" would be
                        // treated as a listing id.
                        .requestMatchers(HttpMethod.GET, "/api/v1/listings/mine").hasRole("DONOR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/listings", "/api/v1/listings/*").permitAll()
                        // Donor-only writes
                        .requestMatchers(HttpMethod.POST, "/api/v1/listings").hasRole("DONOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/listings/*").hasRole("DONOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/listings/*").hasRole("DONOR")
                        // Receiver-only claim (verified check happens in the service)
                        .requestMatchers(HttpMethod.POST, "/api/v1/listings/*/claim").hasRole("RECEIVER")
                        // Admin area
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        // Everything else (claims, /auth/me, /stats/me) needs a login;
                        // finer ownership checks happen in the service layer.
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions
                        // 401 when not logged in, 403 when logged in but wrong role.
                        // Both return the same {error, status} JSON shape as the API.
                        .authenticationEntryPoint((request, response, ex) ->
                                writeError(response, HttpStatus.UNAUTHORIZED,
                                        "You must be logged in to do this."))
                        .accessDeniedHandler((request, response, ex) ->
                                writeError(response, HttpStatus.FORBIDDEN,
                                        "You do not have permission to do this."))
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void writeError(jakarta.servlet.http.HttpServletResponse response,
                            HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.getWriter().write(
                "{\"error\": \"" + message + "\", \"status\": " + status.value() + "}");
    }
}
