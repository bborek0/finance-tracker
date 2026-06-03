package model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Expense implements Serializable {
    @Serial
    private static final long serialVersionUID = 42L;

    private final UUID id;
    private UUID userId;
    private LocalDate transactionDate;
    private double value;
    private String category;
    private String description;

    public Expense(LocalDate transactionDate, double value, String category, String description, UUID userId) {
        this.transactionDate = transactionDate;
        this.value = value;
        this.category = category;
        this.description = description;
        this.userId = userId;
        id = UUID.randomUUID();
    }

    public Expense(UUID id, LocalDate transactionDate, double value, String category, String description, UUID userId) {
        this.transactionDate = transactionDate;
        this.value = value;
        this.category = category;
        this.description = description;
        this.userId = userId;
        this.id = id;
    }

    public Expense(double value, String category, String description, UUID userId) {
        transactionDate = LocalDate.now();
        this.value = value;
        this.category = category;
        this.description = description;
        this.userId = userId;
        id = UUID.randomUUID();
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }
}
