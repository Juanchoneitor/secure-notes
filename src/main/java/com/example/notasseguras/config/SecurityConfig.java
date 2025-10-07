package com.example.securenotes.config;

import com.example.securenotes.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService uds) {
        this.userDetailsService = uds;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt cost = 12 (recomendado ≥12)
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Desactivamos CSRF para permitir pruebas con curl sin token (en APIs reales no hacerlo así,
            // o usar CSRF + token). Para pruebas locales con curl dejamos disabled.
            .csrf(csrf -> csrf.disable())

            // Autorizaciones
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/register", "/login", "/h2-console/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )

            // Login por formulario (procesado en /login con form-urlencoded)
            .formLogin(form -> form
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .permitAll()
            )

            .logout(logout -> logout.permitAll())

            // Cabeceras de seguridad
            .headers(headers -> headers
                .contentSecurityPolicy("default-src 'self'")
                .and()
                .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000))
                .and()
                .contentTypeOptions() // X-Content-Type-Options: nosniff
                .and()
                .referrerPolicy(policy -> policy.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
            );

        // For H2 console: frame options disabled (solo para desarrollo)
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        // configure our userDetailsService (for auth)
        http.userDetailsService(userDetailsService);

        return http.build();
    }
}
