package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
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
class TrabajadorServiceTest {

    @Mock
    private TrabajadorRepository repository;

    @InjectMocks
    private TrabajadorService service;

    private TrabajadorRequest request() {
        return new TrabajadorRequest("Carlos", "Mendoza Ruiz", "45678912",
                "Carlos.Mendoza@Correo.com", "Minera Andes SAC");
    }

    @Test
    void registraTrabajadorValidoYNormalizaElCorreo() {
        // Arrange
        when(repository.existsByDni("45678912")).thenReturn(false);
        when(repository.existsByCorreo("carlos.mendoza@correo.com")).thenReturn(false);
        when(repository.save(any(Trabajador.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        TrabajadorResponse r = service.registrar(request());

        // Assert
        assertEquals("45678912", r.dni());
        assertEquals("carlos.mendoza@correo.com", r.correo());
        verify(repository).save(any(Trabajador.class));
    }

    @Test
    void rechazaDniDuplicado() {
        // Arrange
        when(repository.existsByDni("45678912")).thenReturn(true);

        // Act
        RecursoDuplicadoException ex = assertThrows(RecursoDuplicadoException.class,
                () -> service.registrar(request()));

        // Assert
        assertEquals("Ya existe un trabajador con el DNI 45678912", ex.getMessage());
        verify(repository, never()).save(any(Trabajador.class));
    }

    @Test
    void rechazaCorreoDuplicado() {
        // Arrange
        when(repository.existsByDni("45678912")).thenReturn(false);
        when(repository.existsByCorreo("carlos.mendoza@correo.com")).thenReturn(true);

        // Act
        RecursoDuplicadoException ex = assertThrows(RecursoDuplicadoException.class,
                () -> service.registrar(request()));

        // Assert
        assertEquals("Ya existe un trabajador con el correo carlos.mendoza@correo.com", ex.getMessage());
        verify(repository, never()).save(any(Trabajador.class));
    }

    @Test
    void lanzaErrorSiElDniNoExiste() {
        // Arrange
        when(repository.findByDni("00000000")).thenReturn(Optional.empty());

        // Act
        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> service.buscarPorDni("00000000"));

        // Assert
        assertEquals("No existe un trabajador con el DNI 00000000", ex.getMessage());
    }

    @Test
    void listaTodosLosTrabajadores() {
        // Arrange
        Trabajador t = new Trabajador();
        t.setDni("12345678");
        when(repository.findAll()).thenReturn(List.of(t));

        // Act
        List<TrabajadorResponse> lista = service.listar();

        // Assert
        assertEquals(1, lista.size());
        assertEquals("12345678", lista.get(0).dni());
    }
}