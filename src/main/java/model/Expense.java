package model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

public class Expense {
    private static final Logger logger = LoggerFactory.getLogger(Expense.class);

    private LocalDate transactionDate;
    private double value;
    private String category;
    private String description;

    public Expense(LocalDate transactionDate, double value, String category, String description) {
        this.transactionDate = transactionDate;
        this.value = value;
        this.category = category;
        this.description = description;
    }

    public Expense(double value, String category, String description) {
        transactionDate = LocalDate.now();
        this.value = value;
        this.category = category;
        this.description = description;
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
}
