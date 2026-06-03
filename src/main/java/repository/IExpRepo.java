package repository;

import model.Expense;

import java.util.List;

public interface IExpRepo {
    List<Expense> getExpenses(String userId);
    void saveExpenses(String userId, List<Expense> expenses);
    void deleteExpenses(String userId);
}
