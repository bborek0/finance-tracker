package service;

import exception.ExpenseNotFoundException;
import exception.InvalidExpenseException;
import exception.ServiceSecurityException;
import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.IExpRepo;
import exception.RepositoryException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FinanceService {
    private static final Logger logger = LoggerFactory.getLogger(FinanceService.class);
    private final IExpRepo expRepo;

    public FinanceService(IExpRepo expRepo) {
        this.expRepo = expRepo;
    }

    public List<Expense> getExpenses(User user) {
        return expRepo.getExpenses(user.getId());
    }

    public void addExpense(LocalDate transactionDate, double value, String category, String description, User user) {
        if (value <= 0 || value >= Double.MAX_VALUE) {
            logger.info("User '{}' tried to add expense with value: {} zł.",user.getUsername(),value);
            throw new InvalidExpenseException("The value of expense must be positive!");
        }
        if (category == null || category.isBlank() || category.length() > 20) {
            logger.info("User '{}' attempted to use a category that is empty/too long.",user.getUsername());
            throw new InvalidExpenseException("The category length must be between 1 and 20 characters!");
        }
        if (description == null || description.isBlank() || description.length() > 100) {
            logger.info("User '{}' attempted to use a description that is empty/too long.",user.getUsername());
            throw new InvalidExpenseException("The description length must be between 1 and 100 characters!");
        }
        if (transactionDate != null && transactionDate.isAfter(LocalDate.now())) {
            logger.info("User '{}' attempted to use a date after today's date.",user.getUsername());
            throw new InvalidExpenseException("The transaction date cannot be from the future!");
        }

        Expense newExp = (transactionDate == null)
                ? new Expense(value, category, description, user.getId())
                : new Expense(transactionDate, value, category, description, user.getId());

        expRepo.saveExpense(user.getId(), newExp);

        logger.info("User '{}' successfully added expense: {} zł.", user.getUsername(), value);
    }

    public void removeExpense(UUID expenseId, User user) {
        if (expenseId == null) {
            return;
        }
        Expense toRemove = expRepo.findById(expenseId).orElseThrow(() -> new ExpenseNotFoundException("Expense with ID: {} was not found."));

        if (!toRemove.getUserId().equals(user.getId())) {
            logger.warn("User '{}' tried to delete an expense, that is not their's!",user.getUsername());
            throw new ServiceSecurityException("You do not have permission to delete this expense.");
        }
        boolean removed = expRepo.deleteExpense(expenseId, user.getId());

        if (!removed) {
            logger.error("Data inconsistency: Expense {} disappeared before deletion!", expenseId);
            throw new RepositoryException("Failed to delete an expense. Please try again later.");
        }
        else {
            logger.info("User '{}' succesfully deleted an expense.",user.getUsername());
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