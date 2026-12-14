package cl.quehaypahacer.backend.admin.rabbitmq.exception;

public class RabbitResourceProtectedException extends RuntimeException {

    public RabbitResourceProtectedException(String message) {
        super(message);
    }
}
