package ua.duikt.finance;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Bank transaction: positive amount is income, negative amount is expense. */
@Getter
@ToString
public final class Transaction {
    private final LocalDate date;
    private final BigDecimal amount;
    private final String description;
    private final String category;

    public Transaction(LocalDate date, BigDecimal amount, String description, String category) {
        this.date = Objects.requireNonNull(date, "date");
        this.amount = Objects.requireNonNull(amount, "amount");
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Опис не може бути порожнім");
        }
        this.description = description.trim();
        this.category = category == null || category.isBlank() ? "Інше" : category.trim();
    }
}
