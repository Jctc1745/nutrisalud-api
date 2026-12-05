package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.nutrisalud.api.dto.LoginRequest;
import com.nutrisalud.api.dto.LoginResponse;
import com.nutrisalud.api.entity.Usuario;
import com.nutrisalud.api.enums.Rol;
import com.nutrisalud.api.exception.CredencialesInvalidasException;
import com.nutrisalud.api.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService service;

    private Usuario usuario(boolean activo) {
        Usuario u = new Usuario();
        u.setUsername("evaluador");
        u.setPasswordHash("hash");
        u.setNombreCompleto("Evaluador de prueba");
        u.setRol(Rol.EVALUADOR);
        u.setActivo(activo);
        return u;
    }

    @Test
    void iniciaSesionConCredencialesValidas() {
        // Arrange
        Usuario u = usuario(true);
        when(usuarioRepository.findByUsername("evaluador")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Evaluador123", "hash")).thenReturn(true);
        when(tokenService.generar(u)).thenReturn("token-de-prueba");
        when(tokenService.getExpiracionSegundos()).thenReturn(28800L);

        // Act
        LoginResponse r = service.login(new LoginRequest("evaluador", "Evaluador123"));

        // Assert
        assertEquals("token-de-prueba", r.token());
        assertEquals("EVALUADOR", r.rol());
        assertEquals("Bearer", r.tipo());
    }

    @Test
    void rechazaContrasenaIncorrecta() {
        // Arrange
        when(usuarioRepository.findByUsername("evaluador")).thenReturn(Optional.of(usuario(true)));
        when(passwordEncoder.matches("incorrecta", "hash")).thenReturn(false);

        // Act y Assert
        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("evaluador", "incorrecta")));
        verifyNoInteractions(tokenService);
    }

    @Test
    void rechazaUsuarioInexistente() {
        // Arrange
        when(usuarioRepository.findByUsername("nadie")).thenReturn(Optional.empty());

        // Act y Assert
        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("nadie", "cualquiera")));
    }

    @Test
    void rechazaUsuarioInactivo() {
        // Arrange
        when(usuarioRepository.findByUsername("evaluador")).thenReturn(Optional.of(usuario(false)));

        // Act y Assert
        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("evaluador", "Evaluador123")));
        verifyNoInteractions(tokenService);
    }
}