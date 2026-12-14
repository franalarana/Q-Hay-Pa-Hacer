package cl.quehaypahacer.backend.messaging.event;

import java.time.LocalDateTime;

public record TicketCocinaEvent(
        Long historialId,
        Long recetaId,
        String recetaNombre,
        String usuarioCorreo,
        String notas,
        LocalDateTime cocinadoAt
) {
}
