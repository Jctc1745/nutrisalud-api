package com.nutrisalud.api.controller;

import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.ComparacionResponse;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.service.ComparacionService;

@RestController
@RequestMapping("/api/comparacion")
public class ComparacionController {

    private final ComparacionService service;

    public ComparacionController(ComparacionService service) {
        this.service = service;
    }

    @GetMapping
    public ComparacionResponse comparar(@RequestParam String empresa,
                                        @RequestParam TipoEvaluacion tipo,
                                        @RequestParam(defaultValue = "desc") String orden) {
        return service.comparar(empresa, tipo, "asc".equalsIgnoreCase(orden));
    }
}