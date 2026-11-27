package com.quipux.playlist.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtTokenProvider - Pruebas Unitarias")
class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(tokenProvider, "jwtSecret",
                "test-secret-key-for-hmac-sha256-signing-at-least-32-bytes");
        ReflectionTestUtils.setField(tokenProvider, "jwtExpiration", 60_000L);
    }

    @Test
    @DisplayName("generateTokenFromUsername y getUsernameFromToken: ciclo completo válido")
    void generarYValidarToken_debeExtraerUsernameCorrectamente() {
        String token = tokenProvider.generateTokenFromUsername("oscar");

        assertThat(token).isNotBlank();
        assertThat(tokenProvider.validateToken(token)).isTrue();
        assertThat(tokenProvider.getUsernameFromToken(token)).isEqualTo("oscar");
    }

    @Test
    @DisplayName("validateToken: debe retornar false para token manipulado o malformado")
    void validarToken_conTokenInvalido_debeRetornarFalse() {
        assertThat(tokenProvider.validateToken("token.invalido.firmado")).isFalse();
        assertThat(tokenProvider.validateToken("")).isFalse();
    }

    @Test
    @DisplayName("validateToken: debe retornar false para token expirado")
    void validarToken_conTokenExpirado_debeRetornarFalse() {
        ReflectionTestUtils.setField(tokenProvider, "jwtExpiration", -1_000L);
        String expiredToken = tokenProvider.generateTokenFromUsername("oscar");

        assertThat(tokenProvider.validateToken(expiredToken)).isFalse();
    }
}
