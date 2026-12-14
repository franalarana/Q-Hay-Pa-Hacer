package cl.quehaypahacer.backend.messaging.publisher;

import cl.quehaypahacer.backend.messaging.event.FavoritoEvent;

public interface FavoritoEventPublisher {

    /**
     * Publica de forma asincrona y tras el commit de BD un evento de favorito.
     *
     * @param event datos del cambio de favorito
     */
    void publicarFavorito(FavoritoEvent event);
}
