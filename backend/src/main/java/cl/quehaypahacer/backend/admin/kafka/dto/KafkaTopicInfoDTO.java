package cl.quehaypahacer.backend.admin.kafka.dto;

import java.util.Map;

/**
 * DTO con el estado y configuracion de un topico Kafka inspeccionado en caliente.
 */
public record KafkaTopicInfoDTO(
        String name,
        int partitions,
        int replicationFactor,
        Map<String, String> configs
) {}
