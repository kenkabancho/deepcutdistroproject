package com.deepcut.distro.notificacion.dto;

import com.deepcut.distro.notificacion.model.TipoNotificacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificacionRequest {

    @NotNull(message = "El id del destinatario es obligatorio")
    private Long destinatarioId;

    @NotNull(message = "El tipo de notificación es obligatorio")
    private TipoNotificacion tipo;

    @NotNull(message = "El id de referencia es obligatorio")
    private Long referenciaId;

    @NotBlank(message = "El mensaje es obligatorio")
    private String mensaje;
}
