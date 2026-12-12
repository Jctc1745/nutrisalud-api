
package com.nutrisalud.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.ImcRequest;
import com.nutrisalud.api.dto.ImcResponse;
import com.nutrisalud.api.dto.NotificacionResponse;
import com.nutrisalud.api.dto.ImcCorreccionRequest;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.NotificacionCorreo;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionImcRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@Service
public class ImcService {

    private final TrabajadorRepository trabajadorRepository;
    private final EvaluacionImcRepository imcRepository;
    private final CorreoService correoService;

    public ImcService(TrabajadorRepository trabajadorRepository,
                      EvaluacionImcRepository imcRepository,
                      CorreoService correoService) {
        this.trabajadorRepository = trabajadorRepository;
        this.imcRepository = imcRepository;
        this.correoService = correoService;
    }

    @Transactional
    public ImcResponse registrar(ImcRequest req) {
        Trabajador trabajador = trabajadorRepository.findById(req.trabajadorId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el trabajador con id " + req.trabajadorId()));

        BigDecimal imc = calcularImc(req.pesoKg(), req.tallaM());

        EvaluacionImc ev = new EvaluacionImc();
        ev.setTrabajador(trabajador);
        ev.setPesoKg(req.pesoKg());
        ev.setTallaM(req.tallaM());
        ev.setImc(imc);
        ev.setClasificacion(ClasificacionImc.desde(imc));

        EvaluacionImc guardada = imcRepository.save(ev);
        correoService.notificarImc(guardada);
        return aRespuesta(guardada);
    }

    @Transactional
    public ImcResponse corregir(Long id, ImcCorreccionRequest req) {
        EvaluacionImc ev = buscarActiva(id);

        BigDecimal imc = calcularImc(req.pesoKg(), req.tallaM());
        ev.setPesoKg(req.pesoKg());
        ev.setTallaM(req.tallaM());
        ev.setImc(imc);
        ev.setClasificacion(ClasificacionImc.desde(imc));
        ev.setFechaModificacion(LocalDateTime.now());

        return aRespuesta(imcRepository.save(ev));
    }

    @Transactional
    public void anular(Long id) {
        EvaluacionImc ev = buscarActiva(id);
        ev.setAnulada(true);
        ev.setFechaModificacion(LocalDateTime.now());
        imcRepository.save(ev);
    }

    private EvaluacionImc buscarActiva(Long id) {
        EvaluacionImc ev = imcRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la evaluacion de IMC con id " + id));

        if (ev.isAnulada()) {
            throw new ReglaNegocioException("La evaluacion ya esta anulada");
        }

        return ev;
    }

    // IMC = peso (kg) / talla (m) ^ 2, redondeado a 2 decimales
    public static BigDecimal calcularImc(BigDecimal pesoKg, BigDecimal tallaM) {
        return pesoKg.divide(tallaM.multiply(tallaM), 2, RoundingMode.HALF_UP);
    }

    private ImcResponse aRespuesta(EvaluacionImc e) {
        Trabajador t = e.getTrabajador();
        return new ImcResponse(e.getId(), t.getId(),
                t.getNombres() + " " + t.getApellidos(), t.getDni(),
                e.getPesoKg(), e.getTallaM(), e.getImc(),
                e.getClasificacion().getEtiqueta(), e.getFechaEvaluacion());
    }
    
    @Transactional
    public NotificacionResponse reenviar(Long id) {
        EvaluacionImc ev = buscarActiva(id);
        NotificacionCorreo n = correoService.notificarImc(ev);
        return NotificacionResponse.de(n);
    }
}
