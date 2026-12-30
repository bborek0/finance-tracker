package repository;

import exception.RepositoryException;
import model.Category;
import model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class DbExpenseRepository implements ExpenseRepository {
    private static final Logger logger = LoggerFactory.getLogger(DbExpenseRepository.class);
    private final DataSource dataSource;

    public DbExpenseRepository(DataSource source) {
        dataSource = source;
    }

    @Override
    public List<Expense> getExpenses(UUID userId) {
        return loadExpenses(userId);
    }

    @Override
    public void saveExpense(UUID userId, Expense expense) {
        String sqlQuery = "INSERT INTO expenses (id, transaction_date, amount, category, description, user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = dataSource.getConnection();
                PreparedStatement pst = con.prepareStatement(sqlQuery)) {

            pst.setString(1, expense.getId().toString());
            pst.setDate(2, Date.valueOf(expense.getTransactionDate()));
            pst.setDouble(3, expense.getValue());
            pst.setString(4, expense.getCategory().name());
            pst.setString(5, expense.getDescription());
            pst.setString(6, userId.toString());

            pst.executeUpdate();
        } catch (SQLException e) {
            logger.error("Database error while saving expense", e);
            throw new RepositoryException("Database error, please try again.", e);
        }
    }

    @Override
    public boolean deleteExpense(UUID expId, UUID userId) {
        String sqlQuery = "DELETE FROM expenses WHERE id = ? AND user_id = ?";

        try (Connection con = dataSource.getConnection();
                PreparedStatement pst = con.prepareStatement(sqlQuery)) {
            pst.setString(1, expId.toString());
            pst.setString(2, userId.toString());

            return pst.executeUpdate() == 1;
        } catch (SQLException e) {
            logger.error("Database error while deleting expense", e);
            throw new RepositoryException("Database error, please try again.", e);
        }
    }

    @Override
    public Map<Category, Double> getMonthlyExpensesByCategory(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth) {
        String sqlQuery = "SELECT category, SUM(amount) AS total_value FROM expenses " +
                "WHERE user_id = ? AND transaction_date BETWEEN ? AND ? " +
                "GROUP BY category " +
                "ORDER BY total_value DESC";

        Map<Category, Double> report = new LinkedHashMap<>();

        try (Connection con = dataSource.getConnection();
                PreparedStatement pst = con.prepareStatement(sqlQuery)) {
            pst.setString(1, userId.toString());
            pst.setDate(2, Date.valueOf(startOfMonth));
            pst.setDate(3, Date.valueOf(endOfMonth));

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    report.put(parseCategory(rs.getString("category")), rs.getDouble("total_value"));
                }
            }
        } catch (SQLException e) {
            logger.error("Database error while loading monthly report (by category)", e);
            throw new RepositoryException("Database error, please try again.", e);
        }
        return report;
    }

    @Override
    public double getMonthlySumOfExpenses(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth) {
        String sqlQuery = "SELECT SUM(amount) AS total_value FROM expenses " +
                "WHERE user_id = ? AND transaction_date BETWEEN ? AND ?";

        try (Connection con = dataSource.getConnection();
                PreparedStatement pst = con.prepareStatement(sqlQuery)) {
            pst.setString(1, userId.toString());
            pst.setDate(2, Date.valueOf(startOfMonth));
            pst.setDate(3, Date.valueOf(endOfMonth));

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_value");
                }
            }
        } catch (SQLException e) {
            logger.error("Database error while loading monthly report (sum)", e);
            throw new RepositoryException("Database error, please try again.", e);
        }
        return 0.0;
    }

    private List<Expense> loadExpenses(UUID userId) {
        String sqlQuery = "SELECT id, transaction_date, amount, category, description FROM expenses WHERE user_id = ?";

        try (Connection con = dataSource.getConnection();
                PreparedStatement pst = con.prepareStatement(sqlQuery)) {
            pst.setString(1, userId.toString());

            try (ResultSet rs = pst.executeQuery()) {
                List<Expense> expenses = new ArrayList<>();

                while (rs.next()) {
                    UUID id = UUID.fromString(rs.getString("id"));
                    LocalDate transactionDate = rs.getDate("transaction_date").toLocalDate();
                    double value = rs.getDouble("amount");
                    Category category = parseCategory(rs.getString("category"));
                    String description = rs.getString("description");

                    Expense exp = Expense.fromDatabase(id, transactionDate, value, category, description);
                    expenses.add(exp);
                }
                return expenses;
            }
        } catch (SQLException e) {
            logger.error("Database error while loading expenses", e);
            throw new RepositoryException("Database error, please try again.", e);
        }
    }

    private Category parseCategory(String value) {
        try {
            return Category.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException e) {
            logger.warn("Unknown category '{}' in database, returning OTHER", value);
            return Category.OTHER;
        }
    }
}
