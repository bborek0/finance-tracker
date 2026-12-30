package repository;

import model.Category;
import model.Expense;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ExpenseRepository {
    List<Expense> getExpenses(UUID userId);
    void saveExpense(UUID userId, Expense expense);
    boolean deleteExpense(UUID expId, UUID userId);
    Map<Category, Double> getMonthlyExpensesByCategory(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth);
    double getMonthlySumOfExpenses(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth);
}
