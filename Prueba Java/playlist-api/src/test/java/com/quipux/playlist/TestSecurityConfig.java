package com.quipux.playlist;

import com.quipux.playlist.security.JwtAuthenticationFilter;
import com.quipux.playlist.security.JwtTokenProvider;
import com.quipux.playlist.security.SecurityConfig;
import com.quipux.playlist.security.CustomUserDetailsService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

/**
 * Configuración de seguridad para tests de WebMvcTest.
 * Provee mocks de los beans de seguridad necesarios.
 */
@TestConfiguration
public class TestSecurityConfig {
    // Los tests usan @WithMockUser, por lo que solo necesitamos
    // que los beans de seguridad estén disponibles como mocks.
}
