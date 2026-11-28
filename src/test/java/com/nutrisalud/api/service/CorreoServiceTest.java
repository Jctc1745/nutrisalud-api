package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import com.nutrisalud.api.entity.EvaluacionImc;
import com.nutrisalud.api.entity.NotificacionCorreo;
import com.nutrisalud.api.entity.Trabajador;
import com.nutrisalud.api.enums.ClasificacionImc;
import com.nutrisalud.api.enums.EstadoEnvio;
import com.nutrisalud.api.enums.TipoEvaluacion;
import com.nutrisalud.api.repository.NotificacionCorreoRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

@ExtendWith(MockitoExtension.class)
class CorreoServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private SpringTemplateEngine templateEngine;

    @Mock
    private NotificacionCorreoRepository notificacionRepository;

    private CorreoService service;

    @BeforeEach
    void init() {
        service = new CorreoService(mailSender, templateEngine,
                notificacionRepository, "nutrisalud@test.com");
    }

    private EvaluacionImc evaluacion() {
        Trabajador t = new Trabajador();
        t.setId(1L);
        t.setNombres("Juan");
        t.setApellidos("Perez");
        t.setCorreo("juan@correo.com");

        EvaluacionImc e = new EvaluacionImc();
        e.setId(10L);
        e.setTrabajador(t);
        e.setPesoKg(new BigDecimal("70"));
        e.setTallaM(new BigDecimal("1.75"));
        e.setImc(new BigDecimal("22.86"));
        e.setClasificacion(ClasificacionImc.NORMAL);
        e.setFechaEvaluacion(LocalDateTime.of(2026, 11, 20, 9, 0));
        return e;
    }

    @Test
    void registraEnviadoCuandoElCorreoSale() {
        when(templateEngine.process(eq("email/resultado-imc"), any(Context.class)))
                .thenReturn("<html></html>");
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));

        service.notificarImc(evaluacion());

        ArgumentCaptor<NotificacionCorreo> captor = ArgumentCaptor.forClass(NotificacionCorreo.class);
        verify(notificacionRepository).save(captor.capture());
        assertEquals(EstadoEnvio.ENVIADO, captor.getValue().getEstado());
        assertEquals(TipoEvaluacion.IMC, captor.getValue().getTipoEvaluacion());
        assertEquals("juan@correo.com", captor.getValue().getDestinatario());
        assertNull(captor.getValue().getMensajeError());
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void registraFallidoSiElEnvioFalla() {
        when(templateEngine.process(eq("email/resultado-imc"), any(Context.class)))
                .thenReturn("<html></html>");
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));
        doThrow(new MailSendException("fallo smtp")).when(mailSender).send(any(MimeMessage.class));

        service.notificarImc(evaluacion());

        ArgumentCaptor<NotificacionCorreo> captor = ArgumentCaptor.forClass(NotificacionCorreo.class);
        verify(notificacionRepository).save(captor.capture());
        assertEquals(EstadoEnvio.FALLIDO, captor.getValue().getEstado());
        assertEquals("fallo smtp", captor.getValue().getMensajeError());
    }
}