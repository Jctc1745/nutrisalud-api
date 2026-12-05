package com.nutrisalud.api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.nutrisalud.api.entity.Usuario;
import com.nutrisalud.api.enums.Rol;
import com.nutrisalud.api.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        log.info("DataInitializer: verificando usuarios de prueba");
        crearSiNoExiste("admin", "Admin123", "Administrador del sistema", Rol.ADMIN);
        crearSiNoExiste("evaluador", "Evaluador123", "Evaluador de prueba", Rol.EVALUADOR);
        crearSiNoExiste("medico", "Medico123", "Medico ocupacional de prueba", Rol.MEDICO);
    }

    private void crearSiNoExiste(String username, String password, String nombre, Rol rol) {
        if (repository.findByUsername(username).isEmpty()) {
            Usuario u = new Usuario();
            u.setUsername(username);
            u.setPasswordHash(passwordEncoder.encode(password));
            u.setNombreCompleto(nombre);
            u.setRol(rol);
            u.setActivo(true);
            repository.save(u);
            log.info("DataInitializer: usuario creado -> {}", username);
        } else {
            log.info("DataInitializer: el usuario {} ya existe", username);
        }
    }
}