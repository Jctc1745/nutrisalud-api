
package com.nutrisalud.api.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.TrabajadorRequest;
import com.nutrisalud.api.dto.TrabajadorResponse;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.exception.RecursoDuplicadoException;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.repository.TrabajadorRepository;

@Service
public class TrabajadorService {

    private final TrabajadorRepository repository;

    public TrabajadorService(TrabajadorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TrabajadorResponse registrar(TrabajadorRequest req) {
        String dni = req.dni().trim();
        String correo = req.correo().trim().toLowerCase();

        if (repository.existsByDni(dni)) {
            throw new RecursoDuplicadoException("Ya existe un trabajador con el DNI " + dni);
        }
        if (repository.existsByCorreo(correo)) {
            throw new RecursoDuplicadoException("Ya existe un trabajador con el correo " + correo);
        }

        Trabajador t = new Trabajador();
        t.setNombres(req.nombres().trim());
        t.setApellidos(req.apellidos().trim());
        t.setDni(dni);
        t.setCorreo(correo);
        t.setEmpresa(req.empresa().trim());

        return aRespuesta(repository.save(t));
    }

    @Transactional(readOnly = true)
    public List<TrabajadorResponse> listar() {
        return repository.findAll().stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public TrabajadorResponse buscarPorDni(String dni) {
        return repository.findByDni(dni)
                .map(this::aRespuesta)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un trabajador con el DNI " + dni));
    }

    @Transactional
    public TrabajadorResponse modificar(Long id, TrabajadorRequest req) {
        Trabajador t = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el trabajador con id " + id));

        String dni = req.dni().trim();
        String correo = req.correo().trim().toLowerCase();

        if (repository.existsByDniAndIdNot(dni, id)) {
            throw new RecursoDuplicadoException("Ya existe un trabajador con el DNI " + dni);
        }
        if (repository.existsByCorreoAndIdNot(correo, id)) {
            throw new RecursoDuplicadoException("Ya existe un trabajador con el correo " + correo);
        }

        t.setNombres(req.nombres().trim());
        t.setApellidos(req.apellidos().trim());
        t.setDni(dni);
        t.setCorreo(correo);
        t.setEmpresa(req.empresa().trim());

        return aRespuesta(repository.save(t));
    }

    @Transactional(readOnly = true)
    public List<String> listarEmpresas() {
        return repository.listarEmpresas();
    }

    private TrabajadorResponse aRespuesta(Trabajador t) {
        return new TrabajadorResponse(t.getId(), t.getNombres(), t.getApellidos(),
                t.getDni(), t.getCorreo(), t.getEmpresa(), t.getFechaRegistro());
    }
}
