package cl.quehaypahacer.backend.messaging.event;

import java.time.LocalDateTime;

public record FavoritoEvent(
        Long favoritoId,
        Long recetaId,
        String recetaTitulo,
        String usuarioCorreo,
        Accion accion,
        LocalDateTime ocurridoAt
) {

    /** Tipo de cambio realizado en favoritos. */
    public enum Accion {
        AGREGADO,
        ELIMINADO
    }
}
