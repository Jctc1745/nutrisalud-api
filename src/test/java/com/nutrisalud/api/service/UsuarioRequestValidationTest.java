package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import com.nutrisalud.api.dto.UsuarioRequest;
import com.nutrisalud.api.enums.Rol;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class UsuarioRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<String> propiedadesInvalidas(UsuarioRequest req) {
        return validator.validate(req).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void aceptaUnUsuarioValido() {
        assertTrue(validator.validate(
                new UsuarioRequest("evaluador2", "Clave1234", "Evaluador Dos", Rol.EVALUADOR)).isEmpty());
    }

    @Test
    void rechazaUnaContrasenaSinNumeros() {
        Set<String> props = propiedadesInvalidas(
                new UsuarioRequest("evaluador2", "SoloLetras", "Evaluador Dos", Rol.EVALUADOR));
        assertTrue(props.contains("password"));
    }

    @Test
    void rechazaUnUsuarioMuyCorto() {
        Set<String> props = propiedadesInvalidas(
                new UsuarioRequest("ab", "Clave1234", "Evaluador Dos", Rol.EVALUADOR));
        assertTrue(props.contains("username"));
    }
}