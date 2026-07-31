package repository;

import config.DatabaseConnectionManager;
import exception.RepositoryException;
import model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class ExpenseRepository implements IExpRepo {
    private static final Logger logger = LoggerFactory.getLogger(ExpenseRepository.class);

    @Override
    public List<Expense> getExpenses(UUID userId) {
        return loadExpenses(userId);
    }

    @Override
    public void saveExpense(UUID userId, Expense expense) {
        String sqlQuery = "INSERT INTO expenses (id, transaction_date, value, category, description, user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setString(1, expense.getId().toString());
                pst.setDate(2, Date.valueOf(expense.getTransactionDate()));
                pst.setDouble(3, expense.getValue());
                pst.setString(4, expense.getCategory());
                pst.setString(5, expense.getDescription());
                pst.setString(6, userId.toString());

                pst.executeUpdate();

                logger.info("Successfully inserted expense {} into database for user {}", expense.getId(), userId);
            }
        } catch (SQLException e) {
            logger.error("SQL error during database modification: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to modify data");
        }
    }

    @Override
    public boolean deleteExpense(UUID expId, UUID userId) {
        String sqlQuery = "DELETE FROM expenses WHERE id = ? AND user_id = ?";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setString(1, expId.toString());
                pst.setString(2, userId.toString());

                int count = pst.executeUpdate();

                if (count == 1) {
                    logger.info("Successfully deleted an expense for user {}", userId);
                    return true;
                } else {
                    logger.info("No expense with ID: {} was found for user {}", expId, userId);
                    return false;
                }
            }
        } catch (SQLException e) {
            logger.error("SQL error during database modification: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to modify data");
        }
    }

    @Override
    public Optional<Expense> findById(UUID expId) {
        String sqlQuery = "SELECT * FROM expenses WHERE id = ?";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setString(1, expId.toString());

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        LocalDate transactionDate = rs.getDate("transaction_date").toLocalDate();
                        double value = rs.getDouble("value");
                        String category = rs.getString("category");
                        String description = rs.getString("description");
                        UUID rowUserId = UUID.fromString(rs.getString("user_id"));

                        logger.debug("Successfully found expense by ID: {}", expId);
                        return Optional.of(new Expense(expId, transactionDate, value, category, description, rowUserId));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("SQL error during fetch operation: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to retrieve data");
        }
        return Optional.empty();
    }

    public Map<String, Double> getMonthlyExpensesByCategory(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth) {
        String sqlQuery = "SELECT category, SUM(value) AS total_value FROM expenses " +
                "WHERE user_id = ? AND transaction_date BETWEEN ? AND ? " +
                "GROUP BY category " +
                "ORDER BY total_value DESC";

        Map<String, Double> report = new LinkedHashMap<>();

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {
                pst.setString(1, userId.toString());
                pst.setDate(2, Date.valueOf(startOfMonth));
                pst.setDate(3, Date.valueOf(endOfMonth));

                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        report.put(rs.getString("category"), rs.getDouble(2));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("SQL error during fetch operation: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to retrieve data");
        }
        return report;
    }

    @Override
    public double getMonthlySumOfExpenses(UUID userId, LocalDate startOfMonth, LocalDate endOfMonth) {
        String sqlQuery = "SELECT SUM(value) AS total_value FROM expenses " +
                "WHERE user_id = ? AND transaction_date BETWEEN ? AND ?";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {
                pst.setString(1, userId.toString());
                pst.setDate(2, Date.valueOf(startOfMonth));
                pst.setDate(3, Date.valueOf(endOfMonth));

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        return rs.getDouble("total_value");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("SQL error during fetch operation: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to retrieve data");
        }
        return 0.0;
    }

    private List<Expense> loadExpenses(UUID userId) {
        String sqlQuery = "SELECT * FROM expenses WHERE user_id = ?";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {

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
                    logger.debug("Successfully loaded expenses from database for user {}", userId);
                    return expenses;
                }
            }
        } catch (SQLException e) {
            logger.error("SQL error during fetch operation: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to retrieve data");
        }
    }
}
