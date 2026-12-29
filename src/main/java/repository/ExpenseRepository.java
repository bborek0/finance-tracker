package repository;

import model.Expense;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseRepository {
    List<Expense> getExpenses(UUID userId);
    void saveExpense(UUID userId, Expense expense);
    boolean deleteExpense(UUID expId, UUID userId);
    Optional<Expense> findById(UUID expId);
    Map<String, Double> getMonthlyExpensesByCategory(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth);
    double getMonthlySumOfExpenses(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth);
}
