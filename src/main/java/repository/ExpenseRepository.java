package repository;

import model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ExpenseRepository implements IExpRepo {
    private static final Logger logger = LoggerFactory.getLogger(ExpenseRepository.class);
    private static final Path basicPath = Paths.get("data", "expenses");

    @Override
    public List<Expense> getExpenses(String userId) {
        if (!expensesExist(userId)) {
            return new ArrayList<>();
        }
        return loadExpenses(userId);
    }

    @Override
    public void saveExpenses(String userId, List<Expense> expenses) {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(getUserExpensesPath(userId)))) {
            oos.writeObject(expenses);
        }
        catch (FileNotFoundException e) {
            logger.error("File not found while saving expenses:\n{}",e.getMessage());
        }
        catch (IOException e) {
            logger.error("IO Exception while saving expenses:\n{}",e.getMessage());
        }
    }

    @Override
    public void deleteExpenses(String userId) {
        List<Expense> emptyList = new ArrayList<>();

        saveExpenses(userId, emptyList);
    }

    private List<Expense> loadExpenses(String userId) {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(getUserExpensesPath(userId)))) {
            List<Expense> expenses = (ArrayList<Expense>) ois.readObject();
            return expenses;
        }
        catch (ClassNotFoundException | IOException e) {
            logger.error("Error:\n{}",e.getMessage());
            return new ArrayList<>();
        }
    }

    private boolean expensesExist(String userId) {
        return Files.exists(getUserExpensesPath(userId));
    }

    private Path getUserExpensesPath(String userId) {
        return basicPath.resolve("expenses_" + userId);
    }

}
