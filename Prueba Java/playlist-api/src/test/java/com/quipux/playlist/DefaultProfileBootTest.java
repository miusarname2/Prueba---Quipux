package com.quipux.playlist;

import com.quipux.playlist.repository.UsuarioRepository;
import com.quipux.playlist.security.H2ConsoleSecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que la aplicación arranca sin especificar perfiles explícitos,
 * activando el perfil 'dev' mediante spring.profiles.default=dev.
 */
@SpringBootTest
@DisplayName("Default Profile Boot - Verificación de arranque sin flags")
class DefaultProfileBootTest {

    @Autowired
    private Environment environment;

    @Autowired
    private ApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("El contexto debe arrancar con perfil por defecto 'dev', H2ConsoleSecurityConfig y DataInitializer")
    void contextLoads_conPerfilPorDefectoDev() {
        assertThat(environment.getDefaultProfiles()).contains("dev");
        assertThat(environment.acceptsProfiles(Profiles.of("dev"))).isTrue();
        assertThat(context.getBean(H2ConsoleSecurityConfig.class)).isNotNull();
        assertThat(context.getBean(DataInitializer.class)).isNotNull();
        assertThat(usuarioRepository.existsByUsername("admin")).isTrue();
    }
}
