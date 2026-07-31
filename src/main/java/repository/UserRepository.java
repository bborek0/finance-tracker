package repository;

import config.DatabaseConnectionManager;
import exception.RepositoryException;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class UserRepository implements IUserRepo {
    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);

    @Override
    public Optional<User> findById(UUID userId) {
        String sqlQuery = "SELECT id, username FROM users WHERE id = ?";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setString(1, userId.toString());

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        String username = rs.getString("username");

                        logger.debug("Successfully found user by ID: {}", userId);
                        return Optional.of(new User(username, userId));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("SQL error during fetch operation: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to retrieve data");
        }
        return Optional.empty();
    }

    @Override
    public void saveUser(User user) {
        String sqlQuery = "INSERT INTO users (id, username) VALUES(?,?)";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setString(1, user.getId().toString());
                pst.setString(2, user.getUsername());

                pst.executeUpdate();
                logger.info("Successfully inserted user {} into database", user.getId());
            }
        } catch (SQLException e) {
            logger.error("SQL error during database modification: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to modify data");
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sqlQuery = "SELECT id, username FROM users WHERE username = ?";

        try {
            Connection con = DatabaseConnectionManager.getConnection();
            try (PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setString(1, username);

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        logger.debug("Successfully found user by username: {}", username);
                        return Optional.of(new User(username, UUID.fromString(rs.getString("id"))));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("SQL error during fetch operation: {}", e.getMessage(), e);
            throw new RepositoryException("Database error: unable to retrieve data");
        }
        return Optional.empty();
    }
}
