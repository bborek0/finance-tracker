package service;

import exception.UserAlreadyExistsException;
import exception.UserNotFoundException;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;

public class AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    private final UserRepository userRepo;

    public AuthenticationService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User login(String username) {
        User currentUser = userRepo.findByUsername(username).orElseThrow(() -> new UserNotFoundException("Login failed: User not found."));
        logger.info("User {} successfully authenticated.", currentUser.getId());
        return currentUser;
    }

    public void register(String username) {
        if (userRepo.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException("Username: " + username + " is already taken.");
        }

        User newUser = new User(username);
        userRepo.saveUser(newUser);
        logger.info("Successfully registered new user: {}", newUser.getId());
    }
}
