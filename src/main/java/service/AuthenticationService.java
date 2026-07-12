package service;

import exception.ServiceException;
import exception.UserAlreadyExistsException;
import exception.UserNotFoundException;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.IUserRepo;

public class AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    private final IUserRepo userRepo;

    public AuthenticationService(IUserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public User login(String username) {
        User currentUser = userRepo.findByUsername(username).orElseThrow(() -> new UserNotFoundException("Login failed: User not found."));
        logger.info("User {} successfully authenticated.",username);
        return currentUser;
    }

    public void register(String username) {
        if (userRepo.findByUsername(username).isPresent()) {
            logger.warn("User tried to use username that is already taken.");
            throw new UserAlreadyExistsException("Username: " + username + " is already taken.");
        }

        User newUser = new User(username);
        userRepo.saveUser(newUser);
        logger.info("Successfully registered new user {}, id: {}",username,newUser.getId());
    }
}
