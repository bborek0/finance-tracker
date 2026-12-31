package repository;

import exception.RepositoryException;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class DbUserRepository implements UserRepository {
    private static final Logger logger = LoggerFactory.getLogger(DbUserRepository.class);
    private final DataSource dataSource;

    public DbUserRepository(DataSource source) {
        dataSource = source;
    }

    @Override
    public void saveUser(User user) {
        String sqlQuery = "INSERT INTO users (id, username, password_hash) VALUES(?,?,?)";

        try (Connection con = dataSource.getConnection();
                PreparedStatement pst = con.prepareStatement(sqlQuery)) {
            pst.setString(1, user.getId().toString());
            pst.setString(2, user.getUsername());
            pst.setString(3, user.getPasswordHash());

            pst.executeUpdate();
        } catch (SQLException e) {
            logger.error("Database error while saving user", e);
            throw new RepositoryException("Database error, please try again.", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sqlQuery = "SELECT id, username, password_hash FROM users WHERE username = ?";

        try (Connection con = dataSource.getConnection();
                PreparedStatement pst = con.prepareStatement(sqlQuery)) {

            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(User.fromDatabase(
                            UUID.fromString(rs.getString("id")),
                            rs.getString("username"),
                            rs.getString("password_hash")));
                }
            }
        } catch (SQLException e) {
            logger.error("Database error while finding user", e);
            throw new RepositoryException("Database error, please try again.", e);
        }
        return Optional.empty();
    }
}
