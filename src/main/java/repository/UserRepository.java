package repository;

import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class UserRepository implements IUserRepo{
    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
    private Map<String, User> usersByLogin;
    private Map<String, User> usersById;
    private static final Path usersFilePath = Paths.get("data", "users.ser");

    public UserRepository() {
        usersByLogin = new HashMap<>();
        usersById = new HashMap<>();
        loadUsers();
    }

    private void loadUsers() {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(usersFilePath))) {
            Map<String, User> loadedUsers = (Map<String, User>) ois.readObject();
            usersByLogin = loadedUsers;

            usersByLogin.values().forEach(user -> usersById.put(user.getId(), user));
            logger.info("Users loaded successfully");
        }
        catch (FileNotFoundException e) {
            logger.error("Users file not found! {}", e);
        }
        catch (ClassNotFoundException e) {
            logger.error("Class not found! {}", e);
        }
        catch (IOException e) {
            logger.error(e.toString());
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(usersFilePath)) {
        }) {
            oos.writeObject(usersByLogin);
            logger.info("Users saved successfully");
        }
        catch (FileNotFoundException e) {
            logger.error("Users file not found! {}", e);
        }
        catch (IOException e) {
            logger.error(e.toString());
        }
    }

    @Override
    public User getUserByLogin(String login) {
        return usersByLogin.get(login);
    }

    @Override
    public User getUserById(String userId) {
        return usersById.get(userId);
    }

    @Override
    public void addUser(User user) {
        usersByLogin.put(user.getLogin(), user);
        usersById.put(user.getId(), user);
        saveUsers();
    }
}
