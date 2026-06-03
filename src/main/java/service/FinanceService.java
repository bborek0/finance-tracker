package service;

import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.IExpRepo;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FinanceService {
    private static final Logger logger = LoggerFactory.getLogger(FinanceService.class);
    private final IExpRepo expRepo;

    public FinanceService(IExpRepo expRepo) {
        this.expRepo = expRepo;
    }

    public void addExpense(LocalDate transactionDate, double value, String category, String description, User user) {
        Expense newExp = (transactionDate == null)
                ? new Expense(value, category, description, user.getId())
                : new Expense(transactionDate, value, category, description, user.getId());

        try {
            expRepo.saveExpense(user.getId(), newExp);

            logger.info("User '{}' successfully added new expense: {} zł in category '{}'.",
                    user.getUsername(), value, category);

        } catch (RuntimeException e) {
            logger.error("Failed to add expense for user '{}' due to repository error.", user.getUsername(), e);
            throw new RuntimeException("Could not save the expense. Please try again later.", e);
        }
    }

        public void removeExpenses(List<UUID> expensesIds, User user) {
        try {
            if (expensesIds == null || expensesIds.isEmpty()) {
                return;
            }

            List<Expense> expenses = expRepo.getExpenses(user.getId());
            List<Expense> toRemove = new ArrayList<>();

            for (UUID expId: expensesIds) {
                Expense expToRem = expenses.stream()
                        .filter(expense -> expense.getId().equals(expId))
                        .findFirst().orElse(null);
                if (expToRem == null) {
                    logger.warn("User '{}' tried to delete non-existent expenses.", user.getUsername());
                    throw new ExpensesNotFoundException("Could not remove expenses that don't exist!");
                }
                toRemove.add(expToRem);
            }

            expRepo.deleteExpenses(toRemove);

            logger.info("User '{}' successfully deleted {} expenses.", user.getUsername(), toRemove.size());

        } catch (RuntimeException e) {
            logger.error("Failed to delete expenses for user '{}' due to repository error.", user.getUsername(), e);
            throw new RuntimeException("Could not delete the expense. Please try again later.", e);
        }
    }

    public List<Expense> getExpenses(User user) {
        try {
            return expRepo.getExpenses(user.getId());
        } catch (RuntimeException e) {
            logger.error("Failed to get expenses for user '{}'.", user.getUsername(), e);
            return new ArrayList<>();
        }
    }

    public double getSumOfExpenses(User user) {
        return getExpenses(user).stream()
                .mapToDouble(Expense::getValue)
                .sum();
    }

    public double getMaxExpense(User user) {
        return getExpenses(user).stream()
                .mapToDouble(Expense::getValue)
                .max()
                .orElse(0.0);
    }
}