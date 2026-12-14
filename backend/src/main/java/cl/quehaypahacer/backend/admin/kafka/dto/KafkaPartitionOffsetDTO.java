package cl.quehaypahacer.backend.admin.kafka.dto;

public record KafkaPartitionOffsetDTO(
        String topic,
        int partition,
        long committedOffset,
        long endOffset,
        long lag,
        String consumerId
) {}
