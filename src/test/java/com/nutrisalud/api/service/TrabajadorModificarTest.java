package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.nutrisalud.api.dto.TrabajadorRequest;
import com.nutrisalud.api.dto.TrabajadorResponse;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.exception.RecursoDuplicadoException;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.repository.TrabajadorRepository;

@ExtendWith(MockitoExtension.class)
class TrabajadorModificarTest {

    @Mock
    private TrabajadorRepository repository;

    @InjectMocks
    private TrabajadorService service;

    private TrabajadorRequest request() {
        return new TrabajadorRequest("Carlos", "Mendoza Ruiz", "45678912",
                "Carlos.Mendoza@Correo.com", "Minera Andes SAC");
    }

    @Test
    void modificaTrabajadorExistente() {
        // Arrange
        Trabajador existente = new Trabajador();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByDniAndIdNot("45678912", 1L)).thenReturn(false);
        when(repository.existsByCorreoAndIdNot("carlos.mendoza@correo.com", 1L)).thenReturn(false);
        when(repository.save(any(Trabajador.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        TrabajadorResponse r = service.modificar(1L, request());

        // Assert
        assertEquals("Carlos", r.nombres());
        assertEquals("carlos.mendoza@correo.com", r.correo());
    }

    @Test
    void rechazaDniDuplicadoAlModificar() {
        // Arrange
        Trabajador existente = new Trabajador();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByDniAndIdNot("45678912", 1L)).thenReturn(true);

        // Act
        assertThrows(RecursoDuplicadoException.class, () -> service.modificar(1L, request()));

        // Assert
        verify(repository, never()).save(any(Trabajador.class));
    }

    @Test
    void lanzaErrorSiElTrabajadorNoExiste() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act y Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.modificar(99L, request()));
    }
}