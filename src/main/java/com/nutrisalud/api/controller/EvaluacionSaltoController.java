package com.nutrisalud.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.SaltoCorreccionRequest;
import com.nutrisalud.api.dto.SaltoRequest;
import com.nutrisalud.api.dto.SaltoResponse;
import com.nutrisalud.api.dto.NotificacionResponse;
import com.nutrisalud.api.service.SaltoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/evaluaciones/salto")
public class EvaluacionSaltoController {

    private final SaltoService service;

    public EvaluacionSaltoController(SaltoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaltoResponse registrar(
            @Valid @RequestBody SaltoRequest request) {

        return service.registrar(request);
    }

    @PutMapping("/{id}")
    public SaltoResponse corregir(
            @PathVariable Long id,
            @Valid @RequestBody SaltoCorreccionRequest request) {

        return service.corregir(id, request);
    }

    @PostMapping("/{id}/anular")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void anular(@PathVariable Long id) {

        service.anular(id);
    }

    @PostMapping("/{id}/reenviar")
    public NotificacionResponse reenviar(@PathVariable Long id) {

        return service.reenviar(id);
    }
}