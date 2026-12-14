package cl.quehaypahacer.backend.config.rabbitmq;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.rabbitmq")
public record RabbitMQProperties(
        @Valid @NotNull Exchanges exchanges,
        @Valid @NotNull Queues queues,
        @Valid @NotNull RoutingKeys routingKeys
) {

    public record Exchanges(
            @NotBlank String principal,
            @NotBlank String deadLetter
    ) {
    }

    public record Queues(
            @NotBlank String tickets,
            @NotBlank String notificaciones,
            @NotBlank String favoritos,
            @NotBlank String ticketsDlq,
            @NotBlank String notificacionesDlq,
            @NotBlank String favoritosDlq
    ) {
    }

    /** Routing keys usadas por los bindings y por los publicadores. */
    public record RoutingKeys(
            @NotBlank String tickets,
            @NotBlank String notificaciones,
            @NotBlank String favoritos,
            @NotBlank String ticketsDlq,
            @NotBlank String notificacionesDlq,
            @NotBlank String favoritosDlq
    ) {
    }
}
