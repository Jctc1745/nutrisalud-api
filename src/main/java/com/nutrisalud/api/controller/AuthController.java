package com.nutrisalud.api.controller;

import org.springframework.web.bind.annotation.*;
import com.nutrisalud.api.dto.LoginRequest;
import com.nutrisalud.api.dto.LoginResponse;
import com.nutrisalud.api.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }
}