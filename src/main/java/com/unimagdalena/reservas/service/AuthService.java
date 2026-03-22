package com.unimagdalena.reservas.service;

import com.unimagdalena.reservas.domain.entity.Usuario;
import com.unimagdalena.reservas.domain.enums.Rol;
import com.unimagdalena.reservas.dto.request.LoginRequest;
import com.unimagdalena.reservas.dto.request.RegistroRequest;
import com.unimagdalena.reservas.dto.response.AuthResponse;
import com.unimagdalena.reservas.exception.EmailAlreadyExistsException;
import com.unimagdalena.reservas.repository.UsuarioRepository;
import com.unimagdalena.reservas.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService — Sprint 1 (PBI-007, PBI-008)
 *
 * Responsabilidades:
 *  - Registro: valida email único, hashea contraseña, persiste usuario, retorna tokens
 *  - Login: valida credenciales, genera access token + refresh token
 *
 * Nota: el rol ADMINISTRADOR no se puede autoregistrar.
 * Los administradores deben ser creados directamente en la BD o por un admin existente.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Registra un nuevo usuario con rol SOLICITANTE.
     * Lanza EmailAlreadyExistsException (→ 409) si el email ya está en uso.
     */
    @Transactional
    public AuthResponse registro(RegistroRequest request) {
        // Verificar email único (PBI-007 criterio: email duplicado → 409)
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        // Construir entidad con contraseña hasheada con BCrypt
        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(Rol.SOLICITANTE)    // El registro público siempre crea SOLICITANTE
                .build();

        usuarioRepository.save(usuario);
        log.info("Nuevo usuario registrado: {}", usuario.getEmail());

        // Generar tokens inmediatamente para que el usuario quede autenticado
        String accessToken  = jwtService.generateAccessToken(usuario);
        String refreshToken = jwtService.generateRefreshToken(usuario);

        return buildAuthResponse(usuario, accessToken, refreshToken);
    }

    /**
     * Autentica al usuario con email y contraseña.
     * Spring Security lanza BadCredentialsException si las credenciales son inválidas,
     * que el GlobalExceptionHandler convierte en 401.
     */
    public AuthResponse login(LoginRequest request) {
        // authenticationManager verifica email + contraseña contra la BD
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Si llegamos aquí, las credenciales son válidas
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow();

        String accessToken  = jwtService.generateAccessToken(usuario);
        String refreshToken = jwtService.generateRefreshToken(usuario);

        log.info("Login exitoso: {}", usuario.getEmail());
        return buildAuthResponse(usuario, accessToken, refreshToken);
    }

    // Helper ----------------------------------------
    private AuthResponse buildAuthResponse(Usuario usuario,
                                           String accessToken,
                                           String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .rol(usuario.getRol().name())
                .build();
    }
}
