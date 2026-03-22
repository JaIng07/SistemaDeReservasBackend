package com.unimagdalena.reservas.config;

import com.unimagdalena.reservas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Configuración de la aplicación.
 *
 * Aquí definimos el UserDetailsService: el bean que Spring Security usa
 * para cargar un usuario desde la base de datos a partir de su username (email).
 * Al tenerlo aquí separado de SecurityConfig, evitamos dependencias circulares.
 */
@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

    private final UsuarioRepository usuarioRepository;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> usuarioRepository.findByEmail(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado: " + username));
    }
}
