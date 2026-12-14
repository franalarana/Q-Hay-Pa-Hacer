package cl.quehaypahacer.backend.admin.kafka.dto;

/**
 * DTO para la inspeccion de grupos de consumidores de Kafka via API REST.
 */
public record KafkaConsumerGroupDTO(
        String groupId,
        String state,
        boolean isSimpleConsumerGroup
) {}
