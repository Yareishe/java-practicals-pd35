package ua.duikt.orders.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@ToString(callSuper = true)
public final class Electronics extends Product {
    private final String brand;
    private final int warrantyMonths;

    @Builder
    public Electronics(UUID id, String name, BigDecimal price, String brand, int warrantyMonths) {
        super(id, name, price);
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Виробник не може бути порожнім");
        }
        if (warrantyMonths < 1) {
            throw new IllegalArgumentException("Гарантія має бути не меншою за один місяць");
        }
        this.brand = brand.trim();
        this.warrantyMonths = warrantyMonths;
    }
}
