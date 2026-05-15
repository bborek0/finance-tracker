package repository;

import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class UserRepository implements IUserRepo{
    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
    private Map<String, User> userMap;
    private static final String userFileName = "user.ser";

    public UserRepository() {
        userMap = new HashMap<>();
        loadUsers();
    }

    private void loadUsers() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(userFileName))) {
            Map<String, User> loadedUsers = (Map<String, User>) ois.readObject();
            userMap = loadedUsers;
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
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(userFileName)) {
        }) {
            oos.writeObject(userMap);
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
    public User getUser(String username) {
        return userMap.get(username);
    }

    @Override
    public void addUser(User user) {
        userMap.put(user.getUsername(), user);
        saveUsers();
    }


}
