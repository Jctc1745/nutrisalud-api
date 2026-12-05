package com.nutrisalud.api.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.HistorialItemResponse;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.service.HistorialService;

@RestController
@RequestMapping("/api/historial")
public class HistorialController {

    private final HistorialService service;

    public HistorialController(HistorialService service) {
        this.service = service;
    }

    @GetMapping
    public List<HistorialItemResponse> consultar(
            @RequestParam(required = false) String dni,
            @RequestParam(required = false) String empresa,
            @RequestParam(required = false) TipoEvaluacion tipo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.consultar(dni, empresa, tipo, desde, hasta);
    }
}