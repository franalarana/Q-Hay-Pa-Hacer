package cl.quehaypahacer.backend.admin.kafka.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO para aumentar el numero total de particiones de un topico.
 * Kafka solo permite AUMENTAR particiones, nunca disminuirlas.
 */
public record KafkaPartitionsRequestDTO(
        @NotNull(message = "Debe indicar el total de particiones")
        @Min(value = 1, message = "Debe tener al menos 1 partición")
        Integer totalPartitions
) {}
