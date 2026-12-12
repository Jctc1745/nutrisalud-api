package com.nutrisalud.api.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.UsuarioActualizacionRequest;
import com.nutrisalud.api.dto.UsuarioRequest;
import com.nutrisalud.api.dto.UsuarioResponse;
import com.nutrisalud.api.entity.Usuario;
import com.nutrisalud.api.enums.Rol;
import com.nutrisalud.api.exception.RecursoDuplicadoException;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll(Sort.by("username")).stream().map(UsuarioResponse::de).toList();
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        String username = req.username().trim().toLowerCase();
        if (repository.existsByUsername(username)) {
            throw new RecursoDuplicadoException("Ya existe un usuario con el nombre " + username);
        }

        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setNombreCompleto(req.nombreCompleto().trim());
        u.setRol(req.rol());
        u.setActivo(true);
        return UsuarioResponse.de(repository.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioActualizacionRequest req, String usernameActual) {
        Usuario u = buscar(id);

        if (esElMismo(u, usernameActual) && u.getRol() == Rol.ADMIN && req.rol() != Rol.ADMIN) {
            throw new ReglaNegocioException("No puedes quitarte el rol de administrador");
        }

        u.setNombreCompleto(req.nombreCompleto().trim());
        u.setRol(req.rol());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.de(repository.save(u));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo, String usernameActual) {
        Usuario u = buscar(id);
        if (!activo && esElMismo(u, usernameActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propio usuario");
        }
        u.setActivo(activo);
        return UsuarioResponse.de(repository.save(u));
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    private boolean esElMismo(Usuario u, String usernameActual) {
        return usernameActual != null && u.getUsername().equalsIgnoreCase(usernameActual);
    }
}