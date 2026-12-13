package ua.duikt.orders.exception;

import java.util.UUID;

public final class OrderProcessingException extends Exception {
    private static final long serialVersionUID = 1L;

    private final UUID orderId;

    public OrderProcessingException(String message, UUID orderId) {
        super(message);
        this.orderId = orderId;
    }

    public OrderProcessingException(String message, UUID orderId, Throwable cause) {
        super(message, cause);
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
