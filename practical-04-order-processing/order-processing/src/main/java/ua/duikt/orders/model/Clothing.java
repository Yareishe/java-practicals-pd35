package ua.duikt.orders.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@ToString(callSuper = true)
public final class Clothing extends Product {
    private final String size;
    private final String material;

    @Builder
    public Clothing(UUID id, String name, BigDecimal price, String size, String material) {
        super(id, name, price);
        if (size == null || size.isBlank()) {
            throw new IllegalArgumentException("Розмір не може бути порожнім");
        }
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("Матеріал не може бути порожнім");
        }
        this.size = size.trim();
        this.material = material.trim();
    }
}
