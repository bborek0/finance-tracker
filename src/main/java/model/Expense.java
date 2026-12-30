package model;

import java.time.LocalDate;
import java.util.UUID;

public class Expense {
    private final UUID id;
    private final LocalDate transactionDate;
    private final double value;
    private final Category category;
    private final String description;

    private Expense(UUID id, LocalDate transactionDate, double value, Category category, String description) {
        this.id = id;
        this.transactionDate = transactionDate;
        this.value = value;
        this.category = category;
        this.description = description;
    }

    public static Expense create(LocalDate transactionDate, double value, Category category, String description) {
        LocalDate date = (transactionDate != null) ? transactionDate : LocalDate.now();
        return new Expense(UUID.randomUUID(), date, value, category, description);
    }

    public static Expense fromDatabase(UUID id, LocalDate transactionDate, double value, Category category, String description) {
        return new Expense(id, transactionDate, value, category, description);
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }
    public double getValue() {
        return value;
    }
    public Category getCategory() {
        return category;
    }
    public String getDescription() {
        return description;
    }
    public UUID getId() {
        return id;
    }
}
