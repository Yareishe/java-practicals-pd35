package ua.duikt.orders.storage;

import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.OrderStatus;
import ua.duikt.orders.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    void save(Order<? extends Product> order);

    Optional<Order<? extends Product>> findById(UUID id);

    List<Order<? extends Product>> findAll();

    List<Order<? extends Product>> findByStatus(OrderStatus status);
}
