package ua.duikt.orders.processing;

import ua.duikt.orders.exception.OrderProcessingException;
import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.OrderStatus;
import ua.duikt.orders.model.Product;

import java.util.Objects;
import java.util.function.Consumer;

public final class OrderProcessor<T extends Product> {
    private final Consumer<Order<T>> processingAction;

    public OrderProcessor(Consumer<Order<T>> processingAction) {
        this.processingAction = Objects.requireNonNull(processingAction, "processingAction");
    }

    public Order<T> process(Order<T> order) throws OrderProcessingException {
        if (order == null) {
            throw new OrderProcessingException("Замовлення не може бути null", null);
        }
        if (order.getProducts().isEmpty()) {
            throw new OrderProcessingException("Замовлення не містить товарів", order.getId());
        }
        if (order.getStatus() != OrderStatus.RECEIVED) {
            throw new OrderProcessingException(
                    "Очікується замовлення у статусі RECEIVED", order.getId());
        }

        Order<T> processingOrder = order.withStatus(OrderStatus.PROCESSING);
        try {
            processingAction.accept(processingOrder);
        } catch (RuntimeException exception) {
            throw new OrderProcessingException(
                    "Не вдалося обробити замовлення " + order.getId(),
                    order.getId(),
                    exception);
        }
        return processingOrder.withStatus(OrderStatus.PROCESSED);
    }
}
