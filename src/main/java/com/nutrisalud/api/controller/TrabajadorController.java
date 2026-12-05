
package com.nutrisalud.api.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.TrabajadorRequest;
import com.nutrisalud.api.dto.TrabajadorResponse;
import com.nutrisalud.api.service.TrabajadorService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/trabajadores")
public class TrabajadorController {

    private final TrabajadorService service;

    public TrabajadorController(TrabajadorService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrabajadorResponse registrar(@Valid @RequestBody TrabajadorRequest request) {
        return service.registrar(request);
    }

    @GetMapping
    public List<TrabajadorResponse> listar() {
        return service.listar();
    }

    @GetMapping("/dni/{dni}")
    public TrabajadorResponse buscarPorDni(@PathVariable String dni) {
        return service.buscarPorDni(dni);
    }

    @PutMapping("/{id}")
    public TrabajadorResponse modificar(@PathVariable Long id,
                                        @Valid @RequestBody TrabajadorRequest request) {
        return service.modificar(id, request);
    }

    @GetMapping("/empresas")
    public List<String> empresas() {
        return service.listarEmpresas();
    }
}
