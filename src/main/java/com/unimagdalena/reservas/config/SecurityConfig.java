package com.unimagdalena.reservas.config;

import com.unimagdalena.reservas.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de Spring Security.
 *
 * Reglas de acceso por endpoint:
 * ┌─────────────────────────────────┬──────────────────────┐
 * │ Endpoint                        │ Acceso               │
 * ├─────────────────────────────────┼──────────────────────┤
 * │ POST /api/auth/**               │ Público              │
 * │ GET  /swagger-ui/**             │ Público              │
 * │ GET  /v3/api-docs/**            │ Público              │
 * │ GET  /api/espacios/disponibles  │ SOLICITANTE          │
 * │ POST /api/reservas              │ SOLICITANTE          │
 * │ GET  /api/reservas/mias         │ SOLICITANTE          │
 * │ PATCH /api/reservas//cancelar   │ SOLICITANTE          │
 * │ /api/espacios (CRUD)            │ ADMINISTRADOR        │
 * │ GET  /api/reservas/pendientes   │ ADMINISTRADOR        │
 * │ PATCH /api/reservas//aprobar    │ ADMINISTRADOR        │
 * │ PATCH /api/reservas//rechazar   │ ADMINISTRADOR        │
 * └─────────────────────────────────┴──────────────────────┘
 */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsPasswordService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Deshabilitamos CSRF porque usamos JWT (stateless), no cookies de sesión
                .csrf(AbstractHttpConfigurer::disable)

                // Sin sesión HTTP: cada request debe traer su token
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // ── Endpoints públicos -----------------------------------
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**").permitAll()

                        // ── Solo SOLICITANTE -------------------------------
                        .requestMatchers(HttpMethod.GET,   "/api/espacios/disponibles").hasRole("SOLICITANTE")
                        .requestMatchers(HttpMethod.POST,  "/api/reservas").hasRole("SOLICITANTE")
                        .requestMatchers(HttpMethod.GET,   "/api/reservas/mias").hasRole("SOLICITANTE")
                        .requestMatchers(HttpMethod.PATCH, "/api/reservas/*/cancelar").hasRole("SOLICITANTE")

                        // ── Solo ADMINISTRADOR ------------------------------------
                        .requestMatchers(HttpMethod.POST,  "/api/espacios").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PUT,   "/api/espacios/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/espacios/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET,   "/api/espacios").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET,   "/api/reservas/pendientes").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/reservas/*/aprobar").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/reservas/*/rechazar").hasRole("ADMINISTRADOR")

                        // Cualquier otro endpoint requiere autenticación
                        .anyRequest().authenticated()
                )

                // El filtro JWT se ejecuta ANTES del filtro estándar de usuario/contraseña
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsPasswordService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * BCrypt con strength 10 (valor por defecto, ~100ms por hash).
     * Es la función estándar para almacenar contraseñas de forma segura.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
