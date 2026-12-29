package repository;

import model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    Optional<User> findById(UUID userId);
    void saveUser(User user);
    Optional<User> findByUsername(String username);
}
