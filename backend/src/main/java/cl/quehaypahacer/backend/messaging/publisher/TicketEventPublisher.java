package cl.quehaypahacer.backend.messaging.publisher;

import cl.quehaypahacer.backend.messaging.event.TicketCocinaEvent;

public interface TicketEventPublisher {

    /**
     * Publica de forma asincrona y tras el commit de BD un evento de ticket de cocinado.
     *
     * @param event datos del ticket de cocinado
     */
    void publicarTicketCocina(TicketCocinaEvent event);
}
