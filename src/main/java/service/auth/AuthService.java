package service.auth;

import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.IUserRepo;

public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final IUserRepo userRepo;

    public AuthService(IUserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public User login(String login, String password) {
        User currentUser = userRepo.getUserByLogin(login);

        if (currentUser == null) {
            throw new IncorrectLoginException("Incorrect login!");
        }

        if (!currentUser.getPassword().equals(password)) {
            throw new IncorrectPasswordException("Incorrect password!");
        }

        logger.info("User {} authenticated", login);
        return currentUser;
    }

    public void register(String email, String login, String password) {
        if (login.length() > 8 || login.length() < 4) {
            throw new IncorrectLoginException("");
        }

        User newUser = new User(email, login, password);
        if (userRepo.getUserByLogin(login) != null) {
            throw new LoginAlreadyTakenException("Login is already used!");
        }

        userRepo.addUser(newUser);

        logger.info("User {} registered.", login);
    }
}
