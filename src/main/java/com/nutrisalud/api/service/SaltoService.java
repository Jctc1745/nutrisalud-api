
package com.nutrisalud.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nutrisalud.api.dto.SaltoRequest;
import com.nutrisalud.api.dto.SaltoResponse;
import com.nutrisalud.api.dto.NotificacionResponse;
import com.nutrisalud.api.dto.SaltoCorreccionRequest;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.NotificacionCorreo;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.exception.RecursoNoEncontradoException;
import com.nutrisalud.api.exception.ReglaNegocioException;
import com.nutrisalud.api.repository.EvaluacionSaltoRepository;
import com.nutrisalud.api.repository.TrabajadorRepository;

@Service
public class SaltoService {

    private static final BigDecimal COEF_ALTURA = new BigDecimal("60.7");
    private static final BigDecimal COEF_PESO = new BigDecimal("45.3");
    private static final BigDecimal CONSTANTE = new BigDecimal("2055");

    private final TrabajadorRepository trabajadorRepository;
    private final EvaluacionSaltoRepository saltoRepository;
    private final CorreoService correoService;

    public SaltoService(TrabajadorRepository trabajadorRepository,
                        EvaluacionSaltoRepository saltoRepository,
                        CorreoService correoService) {
        this.trabajadorRepository = trabajadorRepository;
        this.saltoRepository = saltoRepository;
        this.correoService = correoService;
    }

    @Transactional
    public SaltoResponse registrar(SaltoRequest req) {
        Trabajador trabajador = trabajadorRepository.findById(req.trabajadorId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el trabajador con id " + req.trabajadorId()));

        if (req.alcanceSaltoCm().compareTo(req.alcancePieCm()) < 0) {
            throw new ReglaNegocioException(
                    "El alcance en salto no puede ser menor al alcance de pie");
        }

        BigDecimal altura = calcularAltura(req.alcancePieCm(), req.alcanceSaltoCm());
        BigDecimal indicador = calcularIndicador(altura, req.pesoKg());

        EvaluacionSalto ev = new EvaluacionSalto();
        ev.setTrabajador(trabajador);
        ev.setPesoKg(req.pesoKg());
        ev.setAlcancePieCm(req.alcancePieCm());
        ev.setAlcanceSaltoCm(req.alcanceSaltoCm());
        ev.setAlturaSaltoCm(altura);
        ev.setIndicadorRendimiento(indicador);

        EvaluacionSalto guardada = saltoRepository.save(ev);
        correoService.notificarSalto(guardada);
        return aRespuesta(guardada);
    }

    @Transactional
    public SaltoResponse corregir(Long id, SaltoCorreccionRequest req) {
        EvaluacionSalto ev = buscarActiva(id);

        if (req.alcanceSaltoCm().compareTo(req.alcancePieCm()) < 0) {
            throw new ReglaNegocioException(
                    "El alcance en salto no puede ser menor al alcance de pie");
        }

        BigDecimal altura = calcularAltura(req.alcancePieCm(), req.alcanceSaltoCm());
        ev.setPesoKg(req.pesoKg());
        ev.setAlcancePieCm(req.alcancePieCm());
        ev.setAlcanceSaltoCm(req.alcanceSaltoCm());
        ev.setAlturaSaltoCm(altura);
        ev.setIndicadorRendimiento(calcularIndicador(altura, req.pesoKg()));
        ev.setFechaModificacion(LocalDateTime.now());

        return aRespuesta(saltoRepository.save(ev));
    }

    @Transactional
    public void anular(Long id) {
        EvaluacionSalto ev = buscarActiva(id);
        ev.setAnulada(true);
        ev.setFechaModificacion(LocalDateTime.now());
        saltoRepository.save(ev);
    }

    private EvaluacionSalto buscarActiva(Long id) {
        EvaluacionSalto ev = saltoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la evaluacion de salto con id " + id));

        if (ev.isAnulada()) {
            throw new ReglaNegocioException("La evaluacion ya esta anulada");
        }

        return ev;
    }

    // Altura del salto = alcance en salto - alcance de pie (cm)
    public static BigDecimal calcularAltura(BigDecimal alcancePie, BigDecimal alcanceSalto) {
        return alcanceSalto.subtract(alcancePie).setScale(1, RoundingMode.HALF_UP);
    }

    // Potencia pico de Sayers (W) = 60.7 * altura(cm) + 45.3 * peso(kg) - 2055
    public static BigDecimal calcularIndicador(BigDecimal alturaCm, BigDecimal pesoKg) {
        BigDecimal potencia = COEF_ALTURA.multiply(alturaCm)
                .add(COEF_PESO.multiply(pesoKg))
                .subtract(CONSTANTE);

        if (potencia.signum() < 0) {
            potencia = BigDecimal.ZERO;
        }

        return potencia.setScale(2, RoundingMode.HALF_UP);
    }

    private SaltoResponse aRespuesta(EvaluacionSalto e) {
        Trabajador t = e.getTrabajador();
        return new SaltoResponse(e.getId(), t.getId(),
                t.getNombres() + " " + t.getApellidos(), t.getDni(),
                e.getPesoKg(), e.getAlcancePieCm(), e.getAlcanceSaltoCm(),
                e.getAlturaSaltoCm(), e.getIndicadorRendimiento(),
                e.getFechaEvaluacion());
    }
    
    @Transactional
    public NotificacionResponse reenviar(Long id) {
        EvaluacionSalto ev = buscarActiva(id);
        NotificacionCorreo n = correoService.notificarSalto(ev);
        return NotificacionResponse.de(n);
    }
}
