package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.nutrisalud.api.dto.UsuarioActualizacionRequest;
import com.nutrisalud.api.dto.UsuarioRequest;
import com.nutrisalud.api.dto.UsuarioResponse;
import com.nutrisalud.api.entity.Usuario;
import com.nutrisalud.api.enums.Rol;
import com.nutrisalud.api.exception.RecursoDuplicadoException;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService service;

    private Usuario usuario(Long id, String username, Rol rol, boolean activo) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setUsername(username);
        u.setNombreCompleto(username);
        u.setRol(rol);
        u.setActivo(activo);
        return u;
    }

    @Test
    void creaUnUsuarioConLaContrasenaCifrada() {
        // Arrange
        when(repository.existsByUsername("nuevo.medico")).thenReturn(false);
        when(passwordEncoder.encode("Clave1234")).thenReturn("hash-bcrypt");
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        UsuarioResponse r = service.crear(
                new UsuarioRequest("Nuevo.Medico", "Clave1234", "Nuevo Medico", Rol.MEDICO));

        // Assert
        assertEquals("nuevo.medico", r.username());
        assertEquals("MEDICO", r.rol());
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());
        assertEquals("hash-bcrypt", captor.getValue().getPasswordHash());
    }

    @Test
    void rechazaUnUsuarioDuplicado() {
        // Arrange
        when(repository.existsByUsername("medico")).thenReturn(true);

        // Act y Assert
        assertThrows(RecursoDuplicadoException.class, () -> service.crear(
                new UsuarioRequest("medico", "Clave1234", "Medico", Rol.MEDICO)));
    }

    @Test
    void noPermiteDesactivarseASiMismo() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(usuario(1L, "admin", Rol.ADMIN, true)));

        // Act y Assert
        assertThrows(ReglaNegocioException.class, () -> service.cambiarEstado(1L, false, "admin"));
    }

    @Test
    void desactivaAOtroUsuario() {
        // Arrange
        when(repository.findById(2L)).thenReturn(Optional.of(usuario(2L, "medico", Rol.MEDICO, true)));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        UsuarioResponse r = service.cambiarEstado(2L, false, "admin");

        // Assert
        assertFalse(r.activo());
    }

    @Test
    void noPermiteQuitarseElRolDeAdministrador() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(usuario(1L, "admin", Rol.ADMIN, true)));

        // Act y Assert
        assertThrows(ReglaNegocioException.class, () -> service.actualizar(1L,
                new UsuarioActualizacionRequest("Admin", Rol.EVALUADOR, null), "admin"));
    }
}