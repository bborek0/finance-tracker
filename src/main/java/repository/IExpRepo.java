package repository;

import model.Expense;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IExpRepo {
    List<Expense> getExpenses(UUID userId);
    void saveExpense(UUID userId, Expense expense);
    boolean deleteExpense(UUID expId, UUID userId);
    Optional<Expense> findById(UUID expId);
}
