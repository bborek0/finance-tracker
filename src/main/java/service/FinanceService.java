package service;

import model.Expense;
import model.IUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.IExpRepo;

import java.time.LocalDate;
import java.util.List;

public class FinanceService {
    private static final Logger logger = LoggerFactory.getLogger(FinanceService.class);
    private final IExpRepo expRepo;

    public FinanceService(IExpRepo expRepo) {
        this.expRepo = expRepo;
    }
    public void addExpense(LocalDate transactionDate, double value, String category, String description, IUser user) {
        Expense newExp;
        if (transactionDate == null) {
            newExp = new Expense(value, category, description, user.getId());
        }
        else {
            newExp = new Expense(transactionDate, value, category, description, user.getId());
        }

        List<Expense> expenses = expRepo.getExpenses(user.getId());
        expenses.add(newExp);
        expRepo.saveExpenses(user.getId(), expenses);

        logger.info("User {} added new expense.",user.getUsername());
    }

    public void removeExpense(String expenseId, IUser user) {
        List<Expense> expenses = expRepo.getExpenses(user.getId());
        Expense toRemove = expenses.stream().filter(expense -> expense.getId().equals(expenseId)).findFirst().orElse(null);
        if (toRemove == null) {
            throw new ExpenseNotFoundException("Expense with id: " + expenseId + " not found!");
        }
        expenses.remove(toRemove);
        expRepo.saveExpenses(user.getId(), expenses);

        logger.info("User {} deleted an expense with id: {}.", user.getUsername(), expenseId);
    }

    public List<Expense> getExpenses(IUser user) {
        return expRepo.getExpenses(user.getId());
    }

    public double getSumOfExpenses(IUser user) {
        List<Expense> expenses = expRepo.getExpenses(user.getId());
        double sum = expenses.stream().mapToDouble(Expense::getValue).sum();

        return sum;
    }

    public double getMaxExpense(IUser user) {
        List<Expense> expenses = expRepo.getExpenses(user.getId());
        double max = expenses.stream().mapToDouble(Expense::getValue).max().orElse(0.0);

        return max;
    }


}
