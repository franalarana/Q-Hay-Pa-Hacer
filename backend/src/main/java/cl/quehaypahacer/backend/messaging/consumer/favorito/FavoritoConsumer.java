package cl.quehaypahacer.backend.messaging.consumer.favorito;

import cl.quehaypahacer.backend.messaging.event.FavoritoEvent;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class FavoritoConsumer {

    @RabbitListener(queues = "${app.rabbitmq.queues.favoritos}", ackMode = "MANUAL")
    public void onFavorito(FavoritoEvent event,
                           Channel channel,
                           @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        try {
            validar(event);
            procesarFavorito(event);
            channel.basicAck(deliveryTag, false);
            log.info("[ACK] Favorito procesado recetaId={} accion={}", event.recetaId(), event.accion());
        } catch (Exception e) {
            log.error("[NACK → DLQ] FavoritoEvent rechazado: {} | motivo: {}", event, e.getMessage());
            channel.basicNack(deliveryTag, false, false);
        }
    }

    /**
     * Valida el evento segun el contrato: recetaId > 0 y accion no nula.
     */
    private void validar(FavoritoEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("El evento FavoritoEvent no puede ser nulo");
        }
        if (event.recetaId() == null || event.recetaId() <= 0) {
            throw new IllegalArgumentException("recetaId es inválido (debe ser mayor a 0): " + event.recetaId());
        }
        if (event.accion() == null) {
            throw new IllegalArgumentException("La acción de favorito no puede ser nula");
        }
    }

    private void procesarFavorito(FavoritoEvent event) {
        log.info("⭐ [{}] receta '{}' (ID: {}) marcada como {}",
                event.usuarioCorreo(),
                event.recetaTitulo(),
                event.recetaId(),
                event.accion());
    }
}
