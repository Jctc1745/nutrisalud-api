package com.nutrisalud.api.dto;

import java.time.LocalDateTime;
import com.nutrisalud.api.entity.NotificacionCorreo;

public record NotificacionResponse(
        String estado,
        String destinatario,
        LocalDateTime fechaEnvio,
        String mensajeError
) {

    public static NotificacionResponse de(NotificacionCorreo n) {

        return new NotificacionResponse(
                n.getEstado().name(),
                n.getDestinatario(),
                n.getFechaEnvio(),
                n.getMensajeError()
        );
    }
}