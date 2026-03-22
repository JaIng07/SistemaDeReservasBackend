package com.unimagdalena.reservas.controller;

import com.unimagdalena.reservas.dto.request.LoginRequest;
import com.unimagdalena.reservas.dto.request.RegistroRequest;
import com.unimagdalena.reservas.dto.response.AuthResponse;
import com.unimagdalena.reservas.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController
 *
 * Endpoints públicos (no requieren token JWT):
 *   POST /api/auth/registro  → crear cuenta nueva
 *   POST /api/auth/login     → obtener tokens de acceso
 *
 * El @Valid en cada método activa las validaciones de los DTOs
 * (NotBlank, Email, etc.). Si alguna falla, Spring lanza
 * MethodArgumentNotValidException y el GlobalExceptionHandler
 * la convierte en 400 con detalle de los campos inválidos.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Registra un nuevo usuario con rol SOLICITANTE.
     *
     * Respuestas:
     *   201 Created         → registro exitoso, retorna tokens
     *   400 Bad Request     → campos inválidos
     *   409 Conflict        → email ya registrado
     */
    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registro(
            @Valid @RequestBody RegistroRequest request) {

        AuthResponse response = authService.registro(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Autentica al usuario y retorna access token + refresh token.
     *
     * Respuestas:
     *   200 OK              → login exitoso, retorna tokens
     *   400 Bad Request     → campos inválidos
     *   401 Unauthorized    → credenciales incorrectas
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
