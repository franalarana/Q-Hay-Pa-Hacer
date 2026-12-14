package cl.quehaypahacer.backend.messaging.consumer.dlq;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class DeadLetterQueueConsumer {

    @RabbitListener(
            queues = {
                    "${app.rabbitmq.queues.tickets-dlq}",
                    "${app.rabbitmq.queues.notificaciones-dlq}",
                    "${app.rabbitmq.queues.favoritos-dlq}"
            },
            ackMode = "MANUAL",
            autoStartup = "${app.rabbitmq.dlq-auditor-enabled:true}"
    )
    public void auditar(Message message,
                        Channel channel,
                        @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            String cola = (message.getMessageProperties() != null && message.getMessageProperties().getConsumerQueue() != null)
                    ? message.getMessageProperties().getConsumerQueue()
                    : "desconocida";
            Object xDeath = message.getMessageProperties() != null
                    ? message.getMessageProperties().getHeader("x-death")
                    : null;
            String body = message.getBody() != null
                    ? new String(message.getBody(), StandardCharsets.UTF_8)
                    : "(vacio)";

            log.warn("[DLQ AUDIT] Mensaje en DLQ detectado | Cola: '{}' | x-death: {} | Body: {}",
                    cola, xDeath, body);
        } catch (Exception e) {
            log.error("[DLQ AUDIT] Error al procesar mensaje en auditoría DLQ: {}", e.getMessage(), e);
        } finally {
            channel.basicAck(tag, false);
        }
    }
}
