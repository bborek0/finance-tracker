package service;

import exception.ExpenseNotFoundException;
import exception.InvalidExpenseException;
import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.ExpenseRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FinanceService {
    private static final Logger logger = LoggerFactory.getLogger(FinanceService.class);
    private final ExpenseRepository expRepo;

    public FinanceService(ExpenseRepository expRepo) {
        this.expRepo = expRepo;
    }

    public List<Expense> getExpenses(User user) {
        return expRepo.getExpenses(user.getId());
    }

    public void addExpense(LocalDate transactionDate, double value, String category, String description, User user) {
        if (value <= 0 || value >= Double.MAX_VALUE) {
            throw new InvalidExpenseException("Expense value must be greater than 0.");
        }
        if (category == null || category.isBlank() || category.length() > 20) {
            throw new InvalidExpenseException("Category must be between 1 and 20 characters.");
        }
        if (description == null || description.isBlank() || description.length() > 100) {
            throw new InvalidExpenseException("Description must be between 1 and 100 characters.");
        }
        if (transactionDate != null && transactionDate.isAfter(LocalDate.now())) {
            throw new InvalidExpenseException("Transaction date cannot be in the future.");
        }

        Expense newExp = (transactionDate == null)
                ? new Expense(value, category, description, user.getId())
                : new Expense(transactionDate, value, category, description, user.getId());

        expRepo.saveExpense(user.getId(), newExp);
    }

    public void removeExpense(UUID expenseId, User user) {
        if (expenseId == null) {
            throw new InvalidExpenseException("Expense ID must not be null.");
        }

        if (!expRepo.deleteExpense(expenseId, user.getId())) {
            logger.warn("User '{}' failed to delete expense {} - not found or not owned.", user.getId(), expenseId);
            throw new ExpenseNotFoundException("Expense not found.");
        }
    }

    public Map<String, Double> getMonthlyReportByCategory(User user, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        return expRepo.getMonthlyExpensesByCategory(user.getId(), start, end);
    }

    public double getMonthlyTotalValue(User user, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        return expRepo.getMonthlySumOfExpenses(user.getId(), start, end);
    }
}