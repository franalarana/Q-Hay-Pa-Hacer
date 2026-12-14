package cl.quehaypahacer.backend.messaging.event;

import java.time.LocalDateTime;

public record NotificacionDespensaEvent(
        Long ingredienteUsuarioId,
        String ingredienteNombre,
        Double cantidad,
        String unidad,
        Accion accion,
        String usuarioCorreo,
        LocalDateTime ocurridoAt
) {

    /** Tipo de cambio realizado en la despensa. */
    public enum Accion {
        AGREGADO,
        ACTUALIZADO,
        ELIMINADO
    }
}
