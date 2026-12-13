package ua.duikt.orders.model;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Getter
@ToString
public final class Order<T extends Product> {
    private final UUID id;
    private final Instant createdAt;
    private final List<T> products;
    private final OrderStatus status;

    private Order(UUID id, Instant createdAt, List<T> products, OrderStatus status) {
        this.id = Objects.requireNonNull(id, "id");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.products = List.copyOf(Objects.requireNonNull(products, "products"));
        this.status = Objects.requireNonNull(status, "status");
    }

    public static <T extends Product> Order<T> of(T product) {
        return of(List.of(Objects.requireNonNull(product, "product")));
    }

    public static <T extends Product> Order<T> of(List<T> products) {
        return new Order<>(UUID.randomUUID(), Instant.now(), products, OrderStatus.RECEIVED);
    }

    public BigDecimal totalPrice() {
        return products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Order<T> withStatus(OrderStatus newStatus) {
        return new Order<>(id, createdAt, products, newStatus);
    }
}
