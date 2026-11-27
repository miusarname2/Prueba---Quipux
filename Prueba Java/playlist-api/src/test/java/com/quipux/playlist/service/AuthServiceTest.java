package com.quipux.playlist.service;

import com.quipux.playlist.dto.AuthRequestDTO;
import com.quipux.playlist.dto.AuthResponseDTO;
import com.quipux.playlist.dto.RegisterRequestDTO;
import com.quipux.playlist.model.Usuario;
import com.quipux.playlist.repository.UsuarioRepository;
import com.quipux.playlist.security.JwtTokenProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - Pruebas Unitarias")
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("login: con credenciales válidas debe retornar JWT y username")
    void login_conCredencialesValidas_debeRetornarAuthResponse() {
        AuthRequestDTO request = new AuthRequestDTO("admin", "admin123");
        Authentication authMock = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authMock);
        when(tokenProvider.generateToken(authMock)).thenReturn("jwt-token-mock");

        AuthResponseDTO response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token-mock");
        assertThat(response.getUsername()).isEqualTo("admin");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(authMock);
    }

    @Test
    @DisplayName("login: con credenciales inválidas debe propagar BadCredentialsException")
    void login_conCredencialesInvalidas_debeLanzarBadCredentials() {
        AuthRequestDTO request = new AuthRequestDTO("admin", "wrong");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
        verifyNoInteractions(tokenProvider);
    }

    @Test
    @DisplayName("registrar: con datos válidos debe codificar contraseña y guardar usuario con rol USER")
    void registrar_conDatosValidos_debeGuardarUsuarioConRolUser() {
        RegisterRequestDTO request = new RegisterRequestDTO("oscar", "secret123", "oscar@quipux.com");
        when(usuarioRepository.existsByUsername("oscar")).thenReturn(false);
        when(usuarioRepository.existsByEmail("oscar@quipux.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$encoded");

        String resultado = authService.registrar(request);

        assertThat(resultado).isEqualTo("Usuario registrado exitosamente");
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario guardado = captor.getValue();
        assertThat(guardado.getUsername()).isEqualTo("oscar");
        assertThat(guardado.getPassword()).isEqualTo("$2a$encoded");
        assertThat(guardado.getEmail()).isEqualTo("oscar@quipux.com");
        assertThat(guardado.getRoles()).containsExactly("USER");
    }

    @Test
    @DisplayName("registrar: con username duplicado debe lanzar IllegalArgumentException")
    void registrar_conUsernameDuplicado_debeLanzarExcepcion() {
        RegisterRequestDTO request = new RegisterRequestDTO("admin", "secret123", "nuevo@quipux.com");
        when(usuarioRepository.existsByUsername("admin")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("admin");
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("registrar: con email duplicado debe lanzar IllegalArgumentException")
    void registrar_conEmailDuplicado_debeLanzarExcepcion() {
        RegisterRequestDTO request = new RegisterRequestDTO("nuevo", "secret123", "admin@quipux.com");
        when(usuarioRepository.existsByUsername("nuevo")).thenReturn(false);
        when(usuarioRepository.existsByEmail("admin@quipux.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("admin@quipux.com");
        verify(usuarioRepository, never()).save(any());
    }
}
