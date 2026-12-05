package com.nutrisalud.api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.LoginRequest;
import com.nutrisalud.api.dto.LoginResponse;
import com.nutrisalud.api.entity.Usuario;
import com.nutrisalud.api.exception.CredencialesInvalidasException;
import com.nutrisalud.api.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Usuario u = usuarioRepository.findByUsername(req.username().trim())
                .filter(Usuario::isActivo)
                .filter(x -> passwordEncoder.matches(req.password(), x.getPasswordHash()))
                .orElseThrow(() -> new CredencialesInvalidasException(
                        "Usuario o contrasena incorrectos"));

        return new LoginResponse(tokenService.generar(u), "Bearer", u.getUsername(),
                u.getNombreCompleto(), u.getRol().name(), tokenService.getExpiracionSegundos());
    }
}