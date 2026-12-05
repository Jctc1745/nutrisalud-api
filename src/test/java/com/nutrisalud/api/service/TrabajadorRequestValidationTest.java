package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import org.junit.jupiter.api.Test;
import com.nutrisalud.api.dto.TrabajadorRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class TrabajadorRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void aceptaDatosValidos() {
        TrabajadorRequest req = new TrabajadorRequest(
                "Juan", "Perez", "12345678", "juan@correo.com", "Minera Andes SAC");

        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void rechazaDniConMenosDeOchoDigitos() {
        TrabajadorRequest req = new TrabajadorRequest(
                "Juan", "Perez", "123", "juan@correo.com", "Minera Andes SAC");

        Set<ConstraintViolation<TrabajadorRequest>> errores = validator.validate(req);

        assertEquals(1, errores.size());
        assertEquals("dni", errores.iterator().next().getPropertyPath().toString());
    }

    @Test
    void rechazaCorreoConFormatoInvalido() {
        TrabajadorRequest req = new TrabajadorRequest(
                "Juan", "Perez", "12345678", "abc", "Minera Andes SAC");

        Set<ConstraintViolation<TrabajadorRequest>> errores = validator.validate(req);

        assertEquals(1, errores.size());
        assertEquals("correo", errores.iterator().next().getPropertyPath().toString());
    }
}