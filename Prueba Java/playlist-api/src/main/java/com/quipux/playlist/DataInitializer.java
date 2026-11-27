package com.quipux.playlist;

import com.quipux.playlist.model.Usuario;
import com.quipux.playlist.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Inicializador de datos para cargar usuarios de prueba únicamente en perfiles dev/test.
 * No imprime credenciales en texto plano en los logs.
 */
@Component
@Profile({"dev", "test"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByUsername("admin")) {
            Usuario admin = Usuario.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@quipux.com")
                    .roles(Set.of("USER", "ADMIN"))
                    .build();
            usuarioRepository.save(admin);
            log.info("Usuario de prueba 'admin' inicializado (perfil dev/test)");
        }

        if (!usuarioRepository.existsByUsername("user")) {
            Usuario user = Usuario.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .email("user@quipux.com")
                    .roles(Set.of("USER"))
                    .build();
            usuarioRepository.save(user);
            log.info("Usuario de prueba 'user' inicializado (perfil dev/test)");
        }

        log.info("Playlist API iniciada en puerto 8080 (perfil dev/test activo)");
    }
}
