package service;

import exception.InvalidUserDataException;
import exception.UserAlreadyExistsException;
import exception.InvalidCredentialsException;
import model.User;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;

public class AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    private final UserRepository userRepo;

    public AuthenticationService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User login(String username, String password) {
        User currentUser = userRepo.findByUsername(username).orElseThrow(
                () -> new InvalidCredentialsException("Invalid credentials, try again."));

        if (!BCrypt.checkpw(password, currentUser.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials, try again.");
        }

        logger.info("User {} successfully authenticated.", currentUser.getId());
        return currentUser;
    }

    public void register(String username, String password) {
        if (username == null || username.length() < 3 || username.length() > 20) {
            throw new InvalidUserDataException("Username must be between 3 and 20 characters.");
        }
        if (password == null || password.length() < 8 || password.length() > 32) {
            throw new InvalidUserDataException("Password must be between 8 and 32 characters.");
        }
        if (userRepo.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException("Username is already taken.");
        }

        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        User newUser = User.create(username, passwordHash);
        userRepo.saveUser(newUser);

        logger.info("Successfully registered new user {}", newUser.getId());
    }
}
