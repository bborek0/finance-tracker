package repository;

import model.Expense;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface IExpRepo {
    List<Expense> getExpenses(UUID userId);
    void saveExpense(UUID userId, Expense expense);
    void deleteExpenses(List<Expense> expenses);
}
