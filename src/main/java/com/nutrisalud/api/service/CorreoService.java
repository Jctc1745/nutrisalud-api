package com.nutrisalud.api.service;

import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.EvaluacionSalto;
import com.nutrisalud.api.entity.NotificacionCorreo;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.EstadoEnvio;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.repository.NotificacionCorreoRepository;
import jakarta.mail.internet.MimeMessage;

@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final NotificacionCorreoRepository notificacionRepository;
    private final String remitente;

    public CorreoService(JavaMailSender mailSender,
                         SpringTemplateEngine templateEngine,
                         NotificacionCorreoRepository notificacionRepository,
                         @Value("${spring.mail.username}") String remitente) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.notificacionRepository = notificacionRepository;
        this.remitente = remitente;
    }

    public NotificacionCorreo notificarImc(EvaluacionImc ev) {
        Trabajador t = ev.getTrabajador();
        Context ctx = new Context();
        ctx.setVariable("nombre", t.getNombres() + " " + t.getApellidos());
        ctx.setVariable("fecha", ev.getFechaEvaluacion().format(FORMATO));
        ctx.setVariable("peso", ev.getPesoKg());
        ctx.setVariable("talla", ev.getTallaM());
        ctx.setVariable("imc", ev.getImc());
        ctx.setVariable("clasificacion", ev.getClasificacion().getEtiqueta());

        return enviar(t, TipoEvaluacion.IMC, ev.getId(),
                "Resultado de tu evaluacion de IMC - NutriSalud",
                "email/resultado-imc", ctx);
    }

    public NotificacionCorreo notificarSalto(EvaluacionSalto ev) {
        Trabajador t = ev.getTrabajador();
        Context ctx = new Context();
        ctx.setVariable("nombre", t.getNombres() + " " + t.getApellidos());
        ctx.setVariable("fecha", ev.getFechaEvaluacion().format(FORMATO));
        ctx.setVariable("peso", ev.getPesoKg());
        ctx.setVariable("altura", ev.getAlturaSaltoCm());
        ctx.setVariable("indicador", ev.getIndicadorRendimiento());

        return enviar(t, TipoEvaluacion.SALTO, ev.getId(),
                "Resultado de tu prueba de salto vertical - NutriSalud",
                "email/resultado-salto", ctx);
    }

    private NotificacionCorreo enviar(Trabajador t, TipoEvaluacion tipo, Long evaluacionId,
                                      String asunto, String plantilla, Context ctx) {
        EstadoEnvio estado;
        String error = null;
        try {
            String html = templateEngine.process(plantilla, ctx);
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, "UTF-8");
            helper.setFrom(remitente);
            helper.setTo(t.getCorreo());
            helper.setSubject(asunto);
            helper.setText(html, true);
            mailSender.send(mensaje);
            estado = EstadoEnvio.ENVIADO;
        } catch (Exception e) {
            estado = EstadoEnvio.FALLIDO;
            error = recortar(e.getMessage());
            log.warn("No se pudo enviar el correo a {}: {}", t.getCorreo(), error);
        }

        NotificacionCorreo n = new NotificacionCorreo();
        n.setTrabajador(t);
        n.setTipoEvaluacion(tipo);
        n.setEvaluacionId(evaluacionId);
        n.setDestinatario(t.getCorreo());
        n.setEstado(estado);
        n.setMensajeError(error);
        return notificacionRepository.save(n);
    }

    private String recortar(String texto) {
        if (texto == null) return "Error desconocido";
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }
}