package cl.quehaypahacer.backend.messaging.kafka.publisher;

import cl.quehaypahacer.backend.messaging.kafka.event.IngredienteCocinaAnaliticaEvent;
import cl.quehaypahacer.backend.messaging.kafka.event.IngredienteDespensaAnaliticaEvent;

public interface KafkaAnaliticaEventPublisher {

    /**
     * Publica un evento de actividad de despensa en el topico correspondiente.
     */
    void publicarEventoDespensa(IngredienteDespensaAnaliticaEvent event);

    /**
     * Publica un evento de ingrediente consumido al cocinar en el topico correspondiente.
     */
    void publicarEventoCocina(IngredienteCocinaAnaliticaEvent event);
}
