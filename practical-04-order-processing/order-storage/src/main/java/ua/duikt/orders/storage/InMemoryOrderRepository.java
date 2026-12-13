package ua.duikt.orders.storage;

import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.OrderStatus;
import ua.duikt.orders.model.Product;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class InMemoryOrderRepository implements OrderRepository {
    private final ConcurrentMap<UUID, Order<? extends Product>> orders = new ConcurrentHashMap<>();

    @Override
    public void save(Order<? extends Product> order) {
        if (order == null) {
            throw new IllegalArgumentException("Замовлення не може бути null");
        }
        orders.put(order.getId(), order);
    }

    @Override
    public Optional<Order<? extends Product>> findById(UUID id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order<? extends Product>> findAll() {
        return orders.values().stream()
                .sorted(Comparator.comparing(Order::getCreatedAt))
                .toList();
    }

    @Override
    public List<Order<? extends Product>> findByStatus(OrderStatus status) {
        return orders.values().stream()
                .filter(order -> order.getStatus() == status)
                .sorted(Comparator.comparing(Order::getCreatedAt))
                .toList();
    }
}
