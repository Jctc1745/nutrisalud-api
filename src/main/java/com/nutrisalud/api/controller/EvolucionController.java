package com.nutrisalud.api.controller;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.EvolucionResponse;
import com.nutrisalud.api.service.EvolucionService;

@RestController
@RequestMapping("/api/evolucion")
public class EvolucionController {

    private final EvolucionService service;

    public EvolucionController(EvolucionService service) {
        this.service = service;
    }

    @GetMapping
    public EvolucionResponse consultar(
            @RequestParam String dni,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.consultar(dni, desde, hasta);
    }
}