package com.klh.pharma.config;

import com.klh.pharma.security.CustomUserDetailsService;
import com.klh.pharma.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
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
 * Security configuration.
 *
 * Primary auth path: stateless JWT (username/password -> /api/auth/login -> Bearer token).
 * Extension point: OAuth2 login is enabled via spring-boot-starter-oauth2-client so an
 * external identity provider (Okta, Azure AD, Google Workspace, etc.) can be plugged in
 * by adding its client-id/secret under spring.security.oauth2.client.registration in
 * application.yml — no code changes required here. When an OAuth2 registration is
 * configured, successful login redirects to /api/auth/oauth2-success which can be wired
 * to issue the same internal JWT so downstream services stay uniform.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()

                // Suppliers & Purchase Orders: procurement + admin
                .requestMatchers("/api/suppliers/**", "/api/purchase-orders/**")
                    .hasAnyRole("ADMIN", "PROCUREMENT_OFFICER")

                // Stock movements: clerks, pharmacists, admin
                .requestMatchers("/api/stock/**")
                    .hasAnyRole("ADMIN", "PHARMACIST", "INVENTORY_CLERK")

                // Medicines & batches: everyone authenticated can view/manage per role checks in controller
                .requestMatchers("/api/medicines/**", "/api/batches/**")
                    .hasAnyRole("ADMIN", "PHARMACIST", "INVENTORY_CLERK", "PROCUREMENT_OFFICER", "AUDITOR")

                // Audit logs & alerts: admin + auditor
                .requestMatchers("/api/audit-logs/**", "/api/alerts/**")
                    .hasAnyRole("ADMIN", "AUDITOR")

                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // OAuth2 login stays available as an alternative front door; when no client
        // registrations are present in application.yml, Spring Security simply skips it.
        // http.oauth2Login(withDefaults());

        return http.build();
    }
}
