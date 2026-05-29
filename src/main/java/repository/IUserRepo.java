package repository;

import model.Expense;

import java.util.List;

public interface IUserRepo {
    List<Expense> getExpenses(String userId);
    void saveExpenses(String userId, List<Expense> expenses);
    void deleteExpenses(String userId);
}
