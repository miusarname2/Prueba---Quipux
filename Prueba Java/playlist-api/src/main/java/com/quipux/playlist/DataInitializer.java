package com.quipux.playlist;

import com.quipux.playlist.model.Usuario;
import com.quipux.playlist.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Inicializador de datos para cargar usuarios por defecto al arrancar la aplicación.
 */
@Component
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
            log.info("Usuario 'admin' creado con contraseña 'admin123'");
        }

        if (!usuarioRepository.existsByUsername("user")) {
            Usuario user = Usuario.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .email("user@quipux.com")
                    .roles(Set.of("USER"))
                    .build();
            usuarioRepository.save(user);
            log.info("Usuario 'user' creado con contraseña 'user123'");
        }

        log.info("=================================================");
        log.info("  Playlist API iniciada correctamente");
        log.info("  Puerto: 8080");
        log.info("  H2 Console: http://localhost:8080/h2-console");
        log.info("  JDBC URL: jdbc:h2:mem:playlistdb");
        log.info("  Usuario H2: sa / (sin contraseña)");
        log.info("=================================================");
        log.info("  Credenciales de prueba:");
        log.info("  Admin: admin / admin123");
        log.info("  User:  user / user123");
        log.info("=================================================");
    }
}
