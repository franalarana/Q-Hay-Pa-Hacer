package cl.quehaypahacer.backend.admin.rabbitmq.controller;

import cl.quehaypahacer.backend.config.rabbitmq.RabbitMQProperties;
import cl.quehaypahacer.backend.messaging.event.FavoritoEvent;
import cl.quehaypahacer.backend.messaging.event.NotificacionDespensaEvent;
import cl.quehaypahacer.backend.messaging.event.TicketCocinaEvent;
import cl.quehaypahacer.backend.messaging.publisher.FavoritoEventPublisher;
import cl.quehaypahacer.backend.messaging.publisher.NotificacionEventPublisher;
import cl.quehaypahacer.backend.messaging.publisher.TicketEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/rabbitmq/test")
@PreAuthorize("hasRole('Admin')")
@RequiredArgsConstructor
public class RabbitTestController {

    private final TicketEventPublisher ticketEventPublisher;
    private final NotificacionEventPublisher notificacionEventPublisher;
    private final FavoritoEventPublisher favoritoEventPublisher;
    private final RabbitMQProperties props;

    @PostMapping("/ticket-valido")
    public ResponseEntity<Map<String, String>> publicarTicketValido() {
        TicketCocinaEvent event = new TicketCocinaEvent(
                999L,
                1L,
                "Receta de Prueba Válida",
                "admin@quehaypahacer.cl",
                "Prueba de publicación manual - flujo normal",
                LocalDateTime.now()
        );
        ticketEventPublisher.publicarTicketCocina(event);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "mensaje", "Evento válido publicado",
                "routingKey", props.routingKeys().tickets()
        ));
    }

    @PostMapping("/ticket-invalido")
    public ResponseEntity<Map<String, String>> publicarTicketInvalido() {
        TicketCocinaEvent event = new TicketCocinaEvent(
                999L,
                -1L,
                "Receta de Prueba Inválida",
                "admin@quehaypahacer.cl",
                "Prueba de envío forzado a Dead Letter Queue (DLQ)",
                LocalDateTime.now()
        );
        ticketEventPublisher.publicarTicketCocina(event);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "mensaje", "Evento inválido publicado",
                "routingKey", props.routingKeys().tickets()
        ));
    }

    @PostMapping("/notificacion-invalida")
    public ResponseEntity<Map<String, String>> publicarNotificacionInvalida() {
        NotificacionDespensaEvent event = new NotificacionDespensaEvent(
                999L,
                "Ingrediente Desconocido",
                1.0,
                "UNIDAD",
                null,
                "admin@quehaypahacer.cl",
                LocalDateTime.now()
        );
        notificacionEventPublisher.publicarNotificacionDespensa(event);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "mensaje", "Notificación inválida publicada",
                "routingKey", props.routingKeys().notificaciones()
        ));
    }

    @PostMapping("/favorito-invalido")
    public ResponseEntity<Map<String, String>> publicarFavoritoInvalido() {
        FavoritoEvent event = new FavoritoEvent(
                999L,
                -1L,
                "Receta Favorita Inválida",
                "admin@quehaypahacer.cl",
                FavoritoEvent.Accion.AGREGADO,
                LocalDateTime.now()
        );
        favoritoEventPublisher.publicarFavorito(event);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "mensaje", "Favorito inválido publicado",
                "routingKey", props.routingKeys().favoritos()
        ));
    }
}
