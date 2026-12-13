package ua.duikt.orders.model;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Getter
@ToString
public abstract class Product {
    private final UUID id;
    private final String name;
    private final BigDecimal price;

    protected Product(UUID id, String name, BigDecimal price) {
        this.id = Objects.requireNonNull(id, "id");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва товару не може бути порожньою");
        }
        this.name = name.trim();
        this.price = Objects.requireNonNull(price, "price");
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Ціна не може бути від'ємною");
        }
    }
}
