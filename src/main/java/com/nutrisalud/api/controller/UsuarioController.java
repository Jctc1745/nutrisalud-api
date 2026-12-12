package com.nutrisalud.api.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.UsuarioActualizacionRequest;
import com.nutrisalud.api.dto.UsuarioRequest;
import com.nutrisalud.api.dto.UsuarioResponse;
import com.nutrisalud.api.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id,
                                      @Valid @RequestBody UsuarioActualizacionRequest request,
                                      @AuthenticationPrincipal Jwt jwt) {
        return service.actualizar(id, request, jwt.getSubject());
    }

    @PostMapping("/{id}/desactivar")
    public UsuarioResponse desactivar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.cambiarEstado(id, false, jwt.getSubject());
    }

    @PostMapping("/{id}/activar")
    public UsuarioResponse activar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.cambiarEstado(id, true, jwt.getSubject());
    }
}