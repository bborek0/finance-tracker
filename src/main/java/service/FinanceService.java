package service;

import exception.ExpenseNotFoundException;
import exception.InvalidExpenseDataException;
import model.*;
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
    public static final double EXPENSE_MAX_VALUE = 9999999999.99;
    public static final LocalDate EXPENSE_EARLIEST_DATE = LocalDate.of(2000, 1, 1);

    public FinanceService(ExpenseRepository expRepo) {
        this.expRepo = expRepo;
    }

    public List<Expense> getExpenses(User user) {
        return expRepo.getExpenses(user.getId());
    }

    public void addExpense(LocalDate transactionDate, double value, Category category, String description, User user) {
        if (value <= 0 || value > EXPENSE_MAX_VALUE) {
            throw new InvalidExpenseDataException("Expense value must be between 0 and " + EXPENSE_MAX_VALUE);
        }
        if (category == null) {
            throw new InvalidExpenseDataException("Category must be selected.");
        }
        if (description == null || description.isBlank() || description.length() > 100) {
            throw new InvalidExpenseDataException("Description must be between 1 and 100 characters.");
        }
        if (transactionDate == null || transactionDate.isAfter(LocalDate.now()) || transactionDate.isBefore(EXPENSE_EARLIEST_DATE)) {
            throw new InvalidExpenseDataException("Date must be between " + EXPENSE_EARLIEST_DATE + " and " + LocalDate.now());
        }

        expRepo.saveExpense(user.getId(), Expense.create(transactionDate, value, category, description));
    }

    public void removeExpense(UUID expenseId, User user) {
        if (expenseId == null) {
            throw new InvalidExpenseDataException("Expense ID must not be null.");
        }

        if (!expRepo.deleteExpense(expenseId, user.getId())) {
            logger.warn("User '{}' failed to delete expense {} - not found or not owned.", user.getId(), expenseId);
            throw new ExpenseNotFoundException("Expense not found.");
        }
    }

    public Map<Category, Double> getMonthlyReportByCategory(User user, int year, int month) {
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