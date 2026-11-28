package com.nutrisalud.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.ImcRequest;
import com.nutrisalud.api.dto.ImcResponse;
import com.nutrisalud.api.service.ImcService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/evaluaciones/imc")
public class EvaluacionImcController {

    private final ImcService service;

    public EvaluacionImcController(ImcService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ImcResponse registrar(@Valid @RequestBody ImcRequest request) {
        return service.registrar(request);
    }
}