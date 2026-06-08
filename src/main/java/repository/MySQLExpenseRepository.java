package repository;

import model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MySQLExpenseRepository implements IExpRepo {
    private static final Logger logger = LoggerFactory.getLogger(MySQLExpenseRepository.class);

    private static final String URL = "jdbc:mysql://beje.kylos.pl:3306/beje_samochody?useSSL=false&serverTimezone=UTC";
    private static final String LOGIN = "beje_php";
    private static final String PASSWORD = "!Qwe123!@";

    @Override
    public List<Expense> getExpenses(UUID userId) {
        List<Expense> expenses = loadExpenses(userId);
        if (expenses.isEmpty()) {
            logger.debug("No expenses found for user: {}. Returning empty list.", userId);
        }
        return expenses;
    }

    @Override
    public void saveExpense(UUID userId, Expense expense) {
        String sqlQuery = "INSERT INTO expenses (id, transaction_date, value, category, description, user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             PreparedStatement pst = con.prepareStatement(sqlQuery)) {

            pst.setString(1, expense.getId().toString());
            pst.setDate(2, Date.valueOf(expense.getTransactionDate()));
            pst.setDouble(3, expense.getValue());
            pst.setString(4, expense.getCategory());
            pst.setString(5, expense.getDescription());
            pst.setString(6, userId.toString());

            pst.executeUpdate();

            logger.debug("Successfully inserted expense {} into database for user {}", expense.getId(), userId);

        } catch (SQLException e) {
            logger.error("SQL error while saving expense for user {}: ", userId, e);
            throw new RuntimeException("Database error, could not save expense", e);
        }
    }

    @Override
    public void deleteExpenses(List<Expense> expenses) {
        if (expenses == null || expenses.isEmpty()) { return; }

        String sqlQuery = "DELETE FROM expenses WHERE id = ?";

        try (Connection con = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             PreparedStatement pst = con.prepareStatement(sqlQuery)) {

            for (Expense exp : expenses) {
                pst.setString(1, exp.getId().toString());
                pst.addBatch();
            }

            pst.executeBatch();

            logger.debug("Successfully deleted {} expenses.", expenses.size());

        } catch (SQLException e) {
            logger.error("SQL error while deleting expenses.", e);
            throw new RuntimeException("Database error, could not delete expenses", e);
        }
    }

    private List<Expense> loadExpenses(UUID userId) {
        String sqlQuery = "SELECT * FROM expenses WHERE user_id = ?";
        try (Connection con = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             PreparedStatement pst = con.prepareStatement(sqlQuery)) {

            pst.setString(1, userId.toString());

            try (ResultSet rs = pst.executeQuery()) {
                List<Expense> expenses = new ArrayList<>();

                while (rs.next()) {
                    UUID id = UUID.fromString(rs.getString("id"));
                    LocalDate transactionDate = rs.getDate("transaction_date").toLocalDate();
                    double value = rs.getDouble("value");
                    String category = rs.getString("category");
                    String description = rs.getString("description");
                    UUID rowUserId = UUID.fromString(rs.getString("user_id"));

                    Expense exp = new Expense(id, transactionDate, value, category, description, rowUserId);
                    expenses.add(exp);
                }
                logger.info("Successfully loaded expenses from database for user {}", userId);
                return expenses;
            }
        } catch (SQLException e) {
            logger.error("Failed to load expenses for user ID: {}", userId, e);
            throw new RuntimeException("Failed to load expenses from the database.", e);
        }
    }
}
