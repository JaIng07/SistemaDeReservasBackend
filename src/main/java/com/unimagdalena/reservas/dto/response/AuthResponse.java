package com.unimagdalena.reservas.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private String accessToken;

    private String refreshToken;

    private String email;

    private String nombre;

    private String rol;
}
