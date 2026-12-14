package cl.quehaypahacer.backend.messaging.publisher;

import cl.quehaypahacer.backend.messaging.event.NotificacionDespensaEvent;

public interface NotificacionEventPublisher {

    /**
     * Publica de forma asincrona y tras el commit de BD un evento de despensa.
     *
     * @param event datos del cambio de despensa
     */
    void publicarNotificacionDespensa(NotificacionDespensaEvent event);
}
