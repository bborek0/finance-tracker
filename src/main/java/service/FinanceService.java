package service;

import model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.ExpenseRepository;

import java.time.LocalDate;

public class FinanceService {
    private static final Logger logger = LoggerFactory.getLogger(FinanceService.class);
    private final ExpenseRepository expRepo;

    public FinanceService(ExpenseRepository expRepo) {
        this.expRepo = expRepo;
    }
    public void addExpense(LocalDate transactionDate, double value, String category, String description, String userId) {
        Expense newExp;
        if (transactionDate == null) {
            newExp = new Expense(value, category, description, userId);
        }
        else {
            newExp = new Expense(transactionDate, value, category, description, userId);
        }
    }


}
