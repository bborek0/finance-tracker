package repository;

import model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class ExpenseRepository {
    private static final Logger logger = LoggerFactory.getLogger(ExpenseRepository.class);
    private static final Path basicPath = Paths.get("data", "expenses");
    private final IUserRepo userRepo;

    public ExpenseRepository(IUserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public List<Expense> getExpenses(String userId) {

    }

    public void saveExpenses(String userId) {

    }

    public void deleteExpenses(String userId) {

    }

    private void loadExpenses(String userId) {

    }

    private boolean expensesExist(String userId) {
        return Files.exists(getUserExpensesPath(userId));
    }

    private Path getUserExpensesPath(String userId) {
        return basicPath.resolve("expenses_" + userRepo.getUserById(userId).getLogin());
    }

}
